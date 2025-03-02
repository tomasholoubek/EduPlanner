db = db.getSibling("eduplanner");

db.createCollection("user");

db.user.insertMany(userInit.json);

db.createCollection("subject");
db.createCollection("subject_plan");
db.createCollection("subject_plan_version");

print("Collections created successfully!");