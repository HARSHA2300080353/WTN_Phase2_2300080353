import json, time, uuid, urllib.request, urllib.error
cases = json.loads(r'''[
  [
    "Register student",
    "POST",
    "students",
    201,
    {
      "studentName": "Harsha",
      "email": "harsha-{{run}}@example.org",
      "department": "CSE"
    },
    "sid",
    "studentName=Harsha"
  ],
  [
    "Duplicate email",
    "POST",
    "students",
    409,
    {
      "studentName": "Harsha",
      "email": "harsha-{{run}}@example.org",
      "department": "CSE"
    },
    null,
    ""
  ],
  [
    "Invalid email",
    "POST",
    "students",
    400,
    {
      "studentName": "Harsha",
      "email": "bad",
      "department": "CSE"
    },
    null,
    ""
  ],
  [
    "Blank name",
    "POST",
    "students",
    400,
    {
      "studentName": " ",
      "email": "harsha-{{run}}@example.org",
      "department": "CSE"
    },
    null,
    ""
  ],
  [
    "Read student",
    "GET",
    "students/{{sid}}",
    200,
    null,
    null,
    "department=CSE"
  ],
  [
    "Change department",
    "PUT",
    "students/{{sid}}",
    200,
    {
      "studentName": "Harsha",
      "email": "harsha-{{run}}@example.org",
      "department": "AIDS"
    },
    null,
    "department=AIDS"
  ],
  [
    "Add course",
    "POST",
    "courses",
    201,
    {
      "courseName": "Spring-{{run}}",
      "credits": 4
    },
    "cid",
    ""
  ],
  [
    "Read course",
    "GET",
    "courses/{{cid}}",
    200,
    null,
    null,
    "credits=4"
  ],
  [
    "Change credits",
    "PUT",
    "courses/{{cid}}",
    200,
    {
      "courseName": "Spring-{{run}}",
      "credits": 3
    },
    null,
    "credits=3"
  ],
  [
    "Course lookup via student service",
    "GET",
    "students/catalog",
    200,
    null,
    null,
    "available=true"
  ],
  [
    "Record marks",
    "POST",
    "marks",
    201,
    {
      "studentId": "{{sid}}",
      "courseId": "{{cid}}",
      "marks": 88
    },
    "mid",
    "marks=88"
  ],
  [
    "Above maximum",
    "POST",
    "marks",
    400,
    {
      "studentId": "{{sid}}",
      "courseId": "{{cid}}",
      "marks": 101
    },
    null,
    ""
  ],
  [
    "Below minimum",
    "POST",
    "marks",
    400,
    {
      "studentId": "{{sid}}",
      "courseId": "{{cid}}",
      "marks": -1
    },
    null,
    ""
  ],
  [
    "Read marks",
    "GET",
    "marks/{{mid}}",
    200,
    null,
    null,
    "marks=88"
  ],
  [
    "Update marks",
    "PUT",
    "marks/{{mid}}",
    200,
    {
      "studentId": "{{sid}}",
      "courseId": "{{cid}}",
      "marks": 100
    },
    null,
    "marks=100"
  ],
  [
    "List students",
    "GET",
    "students",
    200,
    null,
    null,
    ""
  ],
  [
    "List courses",
    "GET",
    "courses",
    200,
    null,
    null,
    ""
  ],
  [
    "List marks",
    "GET",
    "marks",
    200,
    null,
    null,
    ""
  ],
  [
    "Kafka registration received",
    "GET",
    "marks/registrations",
    200,
    null,
    null,
    "event"
  ],
  [
    "Prevent deleting student with marks",
    "DELETE",
    "students/{{sid}}",
    409,
    null,
    null,
    ""
  ],
  [
    "Delete marks",
    "DELETE",
    "marks/{{mid}}",
    204,
    null,
    null,
    ""
  ],
  [
    "Delete courses",
    "DELETE",
    "courses/{{cid}}",
    204,
    null,
    null,
    ""
  ],
  [
    "Delete students",
    "DELETE",
    "students/{{sid}}",
    204,
    null,
    null,
    ""
  ],
  [
    "Deleted student",
    "GET",
    "students/{{sid}}",
    404,
    null,
    null,
    ""
  ]
]''')
values = {"run":uuid.uuid4().hex}
def request(url,method="GET",body=None):
    data = json.dumps(body).encode() if body else None
    req = urllib.request.Request(url,data,{"Content-Type":"application/json"},method=method)
    try:
        with urllib.request.urlopen(req,timeout=10) as resp:
            return resp.status, json.loads(resp.read() or b"null")
    except urllib.error.HTTPError as exc:
        return exc.code, exc.read().decode()[:300]

base = "http://gateway:8080/api/"
def ready():
    for name in ("students","marks","courses"):
        if request(base+name)[0]!=200: return False
        code,doc = request("http://"+name+":8080/v3/api-docs")
        if code!=200 or "/api/"+name not in doc["paths"]: return False
    return request(base+"students/catalog")[1]["available"]

print("Waiting for Eureka, the gateway and Swagger ...")
for attempt in range(90):
    try:
        if ready(): break
    except Exception as error:
        if attempt % 10 == 0: print(error)
    time.sleep(3)
else: raise SystemExit("Discovery or Swagger timed out. Check docker compose logs.")
for n,case in enumerate(cases,1):
    raw=json.dumps(case)
    for key,value in values.items(): raw=raw.replace("{{"+key+"}}",value)
    name,method,path,expected,body,save,check=json.loads(raw)
    code,data=request(base+path,method,body)
    assert code==expected,(name,code,data)
    if save: values[save]=data["id"]
    if check=="event":
        for _ in range(30):
            if any(row["studentId"]==values["sid"] for row in data): break
            time.sleep(2)
            code,data=request(base+path)
        else: raise SystemExit("Kafka event missing for "+values["sid"])
        print("Kafka registration received:",values["sid"])
    elif check:
        key,value=check.split("=")
        assert str(data[key]).lower()==value.lower(),(name,data)
    print("PASS",n,name,code)
print("All",len(cases),"API checks passed")
