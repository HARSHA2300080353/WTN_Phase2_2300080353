param(
    [ValidateSet('Start', 'Stop', 'Status', 'Restart')]
    [string]$Action = 'Start'
)

$ErrorActionPreference = 'Stop'
$Root = $PSScriptRoot
$Backend = Join-Path $Root 'backend'
$Frontend = Join-Path $Root 'frontend\shopverse-web-new'
$Runtime = Join-Path $env:LOCALAPPDATA 'ShopVerse'
$StateFile = Join-Path $Runtime 'managed-processes.json'

# Explicit Windows CMD path, including on machines where ComSpec is missing.
$env:ComSpec = Join-Path ([Environment]::SystemDirectory) 'cmd.exe'
if (-not (Test-Path -LiteralPath $env:ComSpec -PathType Leaf)) {
    throw 'Windows Command Prompt executable was not found.'
}

# Local simulation settings. Existing environment overrides take precedence.
$defaults = @{
    SHOPVERSE_AUTO_DELIVERY_ENABLED = 'true'
    SHOPVERSE_AUTO_DELIVERY_FROM = '2026-12-28T00:00:00'
    SHOPVERSE_AUTO_DELIVERY_DURATION = '172800'
    SHOPVERSE_AUTO_DELIVERY_POLL_MS = '10000'
}
foreach ($name in $defaults.Keys) {
    if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($name, 'Process'))) {
        [Environment]::SetEnvironmentVariable($name, $defaults[$name], 'Process')
    }
}

$Services = @(
    @{ Name = 'service-registry';     Port = 8761 }
    @{ Name = 'auth-service';         Port = 8081 }
    @{ Name = 'user-service';         Port = 8082 }
    @{ Name = 'product-service';      Port = 8083 }
    @{ Name = 'inventory-service';    Port = 8087 }
    @{ Name = 'cart-service';         Port = 8084 }
    @{ Name = 'order-service';        Port = 8085 }
    @{ Name = 'payment-service';      Port = 8086 }
    @{ Name = 'notification-service'; Port = 8089 }
    @{ Name = 'delivery-service';     Port = 8088 }
    @{ Name = 'api-gateway';          Port = 8080 }
    @{ Name = 'frontend';             Port = 5173 }
)

function Test-Port {
    param([int]$Port)
    $listeners = @(Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)
    return ($listeners.Count -gt 0)
}

function Read-State {
    if (-not (Test-Path -LiteralPath $StateFile)) { return }
    $saved = Get-Content -LiteralPath $StateFile -Raw | ConvertFrom-Json
    # Explicit enumeration also works in Windows PowerShell 5.1.
    foreach ($entry in $saved) {
        if ($null -ne $entry) { Write-Output $entry }
    }
}

function Write-State {
    param($Records)
    New-Item -ItemType Directory -Path $Runtime -Force | Out-Null
    ConvertTo-Json -InputObject @($Records) -Depth 4 |
        Set-Content -LiteralPath $StateFile -Encoding UTF8
}

function Get-ManagedProcess {
    param($Record)
    try {
        $process = Get-Process -Id $Record.ProcessId -ErrorAction Stop
        $ticks = $process.StartTime.ToUniversalTime().Ticks.ToString()
        if ($ticks -eq [string]$Record.StartTicks) { return $process }
    } catch { return }
}

function Wait-Port {
    param(
        [string]$Name,
        [int]$Port,
        $Record = $null,
        [int]$Timeout = 180
    )
    $deadline = (Get-Date).AddSeconds($Timeout)
    while ((Get-Date) -lt $deadline) {
        if ($null -ne $Record -and -not (Get-ManagedProcess $Record)) {
            throw "$Name exited before startup completed. Inspect its service log or run Maven directly to see the cause."
        }
        if (Test-Port $Port) {
            Write-Host "$Name is listening on port $Port" -ForegroundColor Green
            return
        }
        Start-Sleep -Seconds 3
    }
    throw "$Name did not start on port $Port within $Timeout seconds."
}

function Test-RequiredVariables {
    $loader = Join-Path $Root 'Load-ShopVerseCredentials.ps1'
    if (-not (Test-Path -LiteralPath $loader -PathType Leaf)) {
        throw "Credential loader not found: $loader"
    }
    # The loader runs in this PowerShell process; children inherit its variables.
    & $loader

    $required = @(
        Get-ChildItem -Path "$Backend\*\src\main\resources\application.properties" -File |
        ForEach-Object {
            [regex]::Matches((Get-Content $_.FullName -Raw), '\$\{([A-Z][A-Z0-9_]*)\}') |
            ForEach-Object { $_.Groups[1].Value }
        } | Sort-Object -Unique
    )
    $required = @($required + @('DB_PASSWORD', 'JWT_SECRET', 'INTERNAL_SERVICE_KEY', 'RAZORPAY_KEY_ID', 'RAZORPAY_KEY_SECRET') | Sort-Object -Unique)
    if ($env:SHOPVERSE_AUTO_DELIVERY_ENABLED -eq 'true') {
        $required = @($required + 'SHOPVERSE_DELIVERY_INTERNAL_KEY' | Sort-Object -Unique)
    }

    $missing = @($required | Where-Object {
        [string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($_, 'Process'))
    })
    if ($missing.Count -gt 0) {
        Write-Host 'Missing environment variables:' -ForegroundColor Red
        $missing | ForEach-Object { Write-Host "  $_" }
        throw 'Configure the missing variables before startup.'
    }

    if ($env:SHOPVERSE_AUTO_DELIVERY_ENABLED -eq 'true') {
        if ($env:SHOPVERSE_DELIVERY_INTERNAL_KEY.Length -lt 32) {
            throw 'The delivery internal key must have at least 32 characters.'
        }
        if ($env:SHOPVERSE_AUTO_DELIVERY_DURATION -notin @('120', '172800')) {
            throw 'Automatic delivery duration must be 120 or 172800 seconds.'
        }
        $cutoff = [datetime]::MinValue
        if (-not [datetime]::TryParseExact($env:SHOPVERSE_AUTO_DELIVERY_FROM, 'yyyy-MM-ddTHH:mm:ss', [Globalization.CultureInfo]::InvariantCulture, [Globalization.DateTimeStyles]::None, [ref]$cutoff)) {
            throw 'Delivery confirmation cutoff must use yyyy-MM-ddTHH:mm:ss.'
        }
    }
    Write-Host 'Required environment variables are available.' -ForegroundColor Green
}

function Start-Infrastructure {
    if (-not (Test-Port 3306)) {
        throw 'MySQL is not listening on port 3306. Start MySQL first.'
    }
    Write-Host 'MySQL is listening.' -ForegroundColor Green
    $containers = @(
        @{ Name = 'shopverse-kafka'; Port = 9092 }
        @{ Name = 'shopverse-mailpit'; Port = 1025 }
    )
    foreach ($container in $containers) {
        if (-not (Test-Port $container.Port)) {
            Write-Host "Starting $($container.Name)..." -ForegroundColor Cyan
            & docker start $container.Name
            if ($LASTEXITCODE -ne 0) { throw "Unable to start $($container.Name)." }
            Wait-Port -Name $container.Name -Port $container.Port -Timeout 120
        } else {
            Write-Host "$($container.Name) port is already listening." -ForegroundColor Green
        }
    }
}

function Show-Status {
    $records = @(Read-State)
    Write-Host ''
    Write-Host 'SHOPVERSE SERVICE STATUS' -ForegroundColor Cyan
    Write-Host ''
    $Services | ForEach-Object {
        $service = $_
        $record = $records | Where-Object { $_.Name -eq $service.Name } | Select-Object -First 1
        $managed = $false
        if ($null -ne $record) { $managed = [bool](Get-ManagedProcess $record) }
        $listening = Test-Port $service.Port
        $status = if ($listening -and $managed) { 'RUNNING - MANAGED' }
                  elseif ($listening) { 'LISTENING - UNMANAGED' }
                  elseif ($managed) { 'STARTING / NOT READY' }
                  else { 'STOPPED' }
        [PSCustomObject]@{ Service = $service.Name; Port = $service.Port; Status = $status }
    } | Format-Table -AutoSize | Out-String -Width 160 | Write-Host
    Write-Host 'Customer: http://localhost:5173/'
    Write-Host 'Admin:    http://localhost:5173/admin'
    Write-Host 'Gateway:  http://localhost:8080/'
    Write-Host 'Eureka:   http://localhost:8761/'
    Write-Host 'Mailpit:  http://localhost:8025/'
}

function Start-ShopVerse {
    Write-Host ''
    Write-Host 'STARTING SHOPVERSE' -ForegroundColor Cyan
    Write-Host ''
    Get-Command mvn -ErrorAction Stop | Out-Null
    Get-Command npm -ErrorAction Stop | Out-Null
    Test-RequiredVariables

    $records = @(Read-State | Where-Object { Get-ManagedProcess $_ })
    foreach ($service in $Services) {
        $record = $records | Where-Object { $_.Name -eq $service.Name } | Select-Object -First 1
        if ((Test-Port $service.Port) -and ($null -eq $record)) {
            throw "Port $($service.Port) is occupied by an unmanaged process. Close that server before automated startup."
        }
    }
    Start-Infrastructure

    foreach ($service in $Services) {
        $name = $service.Name
        $port = $service.Port
        $existing = $records | Where-Object { $_.Name -eq $name } | Select-Object -First 1
        if ($null -ne $existing) {
            Wait-Port -Name $name -Port $port -Record $existing
            continue
        }
        if ($name -eq 'frontend') {
            $directory = $Frontend
            $command = '/d /c npm run dev'
        } else {
            $directory = Join-Path $Backend $name
            $command = '/d /c mvn spring-boot:run'
        }
        if (-not (Test-Path -LiteralPath $directory -PathType Container)) {
            throw "Project directory not found: $directory"
        }
        Write-Host "Starting $name..." -ForegroundColor Yellow
        $process = Start-Process -FilePath $env:ComSpec -ArgumentList $command -WorkingDirectory $directory -WindowStyle Normal -PassThru
        $record = [PSCustomObject]@{
            Name = $name
            Port = $port
            ProcessId = $process.Id
            StartTicks = $process.StartTime.ToUniversalTime().Ticks.ToString()
        }
        $records += $record
        Write-State -Records $records
        Wait-Port -Name $name -Port $port -Record $record
    }
    Write-Host ''
    Write-Host 'SHOPVERSE STARTUP COMPLETED' -ForegroundColor Green
    Show-Status
}

function Stop-ShopVerse {
    $records = @(Read-State)
    $failed = @()
    Write-Host ''
    Write-Host 'STOPPING SHOPVERSE' -ForegroundColor Yellow
    for ($i = $records.Count - 1; $i -ge 0; $i--) {
        $record = $records[$i]
        $process = Get-ManagedProcess $record
        if ($null -eq $process) { continue }
        Write-Host "Stopping $($record.Name)..."
        & taskkill.exe /PID $record.ProcessId /T /F
        if ($LASTEXITCODE -ne 0) {
            $failed += $record
            Write-Warning "Could not stop $($record.Name)."
        }
    }
    Write-State -Records $failed
    if ($failed.Count -gt 0) { throw 'Some managed processes could not be stopped.' }
    Write-Host 'Managed ShopVerse processes stopped.' -ForegroundColor Green
    Write-Host 'MySQL, Kafka and Mailpit were not stopped.'
}

switch ($Action) {
    'Start' { Start-ShopVerse }
    'Stop' { Stop-ShopVerse }
    'Status' { Show-Status }
    'Restart' {
        # Confirm credentials before stopping the existing managed services.
        Test-RequiredVariables
        Stop-ShopVerse
        Start-ShopVerse
    }
}
