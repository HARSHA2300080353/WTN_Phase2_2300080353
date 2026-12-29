export function formatMoney(amount, currency = 'INR') {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: currency || 'INR'
  }).format(Number(amount || 0))
}

export function formatDate(value) {
  if (!value) return '—'

  return new Date(value).toLocaleString('en-IN')
}
