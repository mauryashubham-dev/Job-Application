"""Run only against a disposable local database. Creates synthetic accounts and records."""

import os, uuid, requests
from io import BytesIO
from reportlab.pdfgen.canvas import Canvas

base = os.getenv("PORTAL_API", "http://127.0.0.1:8080/api")
tag = uuid.uuid4().hex[:9]
accounts = {}


def call(who, method, path, data=None, expected=200, **kwargs):
    headers = {"Authorization": "Bearer " + accounts[who]["token"]} if who else {}
    r = requests.request(
        method, base + path, json=data, headers=headers, timeout=10, **kwargs
    )
    assert r.status_code == expected, (method, path, r.status_code, expected)
    return r


password = uuid.uuid4().hex
for who, name, role in [
    ("company", "Northstar Studio", "COMPANY"),
    ("other", "Fieldwork Labs", "COMPANY"),
    ("user", "Avery Singh", "USER"),
    ("peer", "Jamie Liu", "USER"),
]:
    data = dict(
        name=name, email=who + tag + "@example.invalid", password=password, role=role
    )
    call(None, "POST", "/auth/signup", data)
    accounts[who] = call(None, "POST", "/auth/login", data).json()
    accounts[who]["email"] = data["email"]
call(None, "POST", "/auth/signup", {**data, "role": "ADMIN"}, 400)
c = call("company", "GET", "/me").json()["companyId"]
company = "/companies/" + str(c)
call(
    "company",
    "PUT",
    company,
    dict(
        name="Northstar Studio",
        location="Bengaluru",
        industry="Technology",
        description="We build tools for independent design teams.",
    ),
)
job = dict(
    title="Product designer",
    description="Design and test collaborative workspaces with our research team.",
    location="Bengaluru",
    jobType="Hybrid",
    employmentType="Full-time",
    minSalary="900000",
    maxSalary="1400000",
    minExperience=2,
    maxExperience=5,
    skills=["Figma", "Prototyping", "User research"],
)
call("user", "POST", "/jobs", job, 403)
j = call("company", "POST", "/jobs", job).json()["id"]
path = "/jobs/" + str(j)
call("other", "PUT", path, job, 403)
call("other", "DELETE", path, expected=403)
call("user", "POST", "/saved-jobs/" + str(j))
assert j in call("user", "GET", "/saved-jobs/ids").json()["data"]
call("user", "DELETE", "/saved-jobs/" + str(j))
review = dict(
    title="Supportive team",
    description="Thoughtful feedback and flexible hours.",
    rating=5,
)
reviews = company + "/reviews"
rid = call("user", "POST", reviews, review).json()["id"]
call("user", "POST", reviews, review, 409)
call("peer", "DELETE", reviews + "/" + str(rid), expected=403)
call("user", "PUT", reviews + "/" + str(rid), review)
call(
    "user",
    "PUT",
    "/me",
    dict(
        name="Avery Singh",
        skills="Figma, prototyping",
        experience="3 years in product design",
    ),
)
apply = path + "/applications"
call("user", "POST", apply, {}, 400)


def upload(title):
    buf = BytesIO()
    doc = Canvas(buf)
    doc.drawString(50, 700, title)
    doc.save()
    call(
        "user",
        "POST",
        "/resume",
        files={"file": ("resume.pdf", buf.getvalue(), "application/pdf")},
    )
    return buf.getvalue()


original = upload("Sample resume")
a = call(
    "user", "POST", apply, dict(letter="I enjoy working on collaborative tools.")
).json()["id"]
call("user", "POST", apply, {}, 409)
upload("Updated resume")
app = "/applications/" + str(a)
assert call("company", "GET", app + "/resume").content == original
call("other", "GET", app + "/resume", expected=403)
call("other", "PUT", app, dict(status="REJECTED"), 403)
call("company", "PUT", app, dict(status="SELECTED"), 400)
for status in ["UNDER_REVIEW", "SHORTLISTED", "INTERVIEW", "SELECTED"]:
    call("company", "PUT", app, dict(status=status))
call("company", "PUT", app, dict(status="REJECTED"), 400)
assert len(call("user", "GET", "/notifications").json()) == 4
call("company", "PUT", path, {**job, "closed": True})
call("company", "PUT", path, {**job, "closed": False})
call("user", "GET", "/users", expected=403)
call(
    "peer",
    "POST",
    "/resume",
    files={"file": ("resume.pdf", original, "application/pdf")},
)
call("company", "PUT", path, {**job, "closed": True})
call("peer", "POST", apply, {}, 400)
call("company", "PUT", path, {**job, "closed": False})
second = call("peer", "POST", apply, {}).json()["id"]
call("company", "PUT", "/applications/" + str(second), dict(status="REJECTED"))
note = call("peer", "GET", "/notifications").json()[0]["id"]
call("user", "PUT", "/notifications/" + str(note), expected=403)
call("peer", "PUT", "/notifications/" + str(note))
print("Workflow checks passed")
