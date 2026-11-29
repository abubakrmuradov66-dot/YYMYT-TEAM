const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const PRIMARY_UID = "coach_1_uid";
const PRIMARY_EMAIL = "abubakr.muradov66@gmail.com";
const SECOND_UID = "coach_2_uid";
const SECOND_EMAIL = "bakr.coach@gmail.com";
const STRANGER_UID = "parent_or_student_uid";
const STRANGER_EMAIL = "parent123@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function primaryDb(verified = true) {
  return testEnv.authenticatedContext(PRIMARY_UID, {
    email: PRIMARY_EMAIL,
    email_verified: verified,
  }).firestore();
}

function secondCoachDb(verified = true) {
  return testEnv.authenticatedContext(SECOND_UID, {
    email: SECOND_EMAIL,
    email_verified: verified,
  }).firestore();
}

function strangerDb() {
  return testEnv.authenticatedContext(STRANGER_UID, {
    email: STRANGER_EMAIL,
    email_verified: true,
  }).firestore();
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write coach_config", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("coach_config").doc("access").get());
  await assertFails(unauthDb.collection("coach_config").get());
  await assertFails(
    unauthDb.collection("coach_config").doc("access").set({
      primaryCoachEmail: PRIMARY_EMAIL,
      secondCoachEmail: "",
      maxCoaches: 2,
      updatedByUid: "anon",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Email spoofing (unverified primary email) is rejected", async () => {
  const spoofDb = primaryDb(false);
  await assertFails(spoofDb.collection("coach_config").doc("access").get());
  await assertFails(
    spoofDb.collection("coach_config").doc("access").set({
      primaryCoachEmail: PRIMARY_EMAIL,
      secondCoachEmail: "",
      maxCoaches: 2,
      updatedByUid: PRIMARY_UID,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Primary coach can bootstrap /coach_config/access and configure Coach 2", async () => {
  const db = primaryDb(true);
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    db.collection("coach_config").doc("access").set({
      primaryCoachEmail: PRIMARY_EMAIL,
      secondCoachEmail: "",
      maxCoaches: 2,
      updatedByUid: PRIMARY_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("coach_config").doc("access").update({
      secondCoachEmail: SECOND_EMAIL,
      updatedByUid: PRIMARY_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(db.collection("coach_config").doc("access").get());
});

test("Coach 2 (whitelisted email) can read /coach_config/access but cannot overwrite or delete it", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("coach_config").doc("access").set({
      primaryCoachEmail: PRIMARY_EMAIL,
      secondCoachEmail: SECOND_EMAIL,
      maxCoaches: 2,
      updatedByUid: PRIMARY_UID,
      createdAt: past,
      updatedAt: past,
    });
  });

  const db2 = secondCoachDb(true);
  await assertSucceeds(db2.collection("coach_config").doc("access").get());

  // Coach 2 cannot escalate privileges or overwrite Coach 1 / Coach 2 list
  await assertFails(
    db2.collection("coach_config").doc("access").update({
      secondCoachEmail: "someone_else@gmail.com",
      updatedByUid: SECOND_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(db2.collection("coach_config").doc("access").delete());
  await assertFails(db2.collection("coach_config").get());
});

test("Any 3rd party (parent/student/stranger) is completely blocked from coach_config", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("coach_config").doc("access").set({
      primaryCoachEmail: PRIMARY_EMAIL,
      secondCoachEmail: SECOND_EMAIL,
      maxCoaches: 2,
      updatedByUid: PRIMARY_UID,
      createdAt: past,
      updatedAt: past,
    });
  });

  const sDb = strangerDb();
  await assertFails(sDb.collection("coach_config").doc("access").get());
  await assertFails(sDb.collection("coach_config").get());
  await assertFails(
    sDb.collection("coach_config").doc("access").update({
      secondCoachEmail: STRANGER_EMAIL,
      updatedByUid: STRANGER_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    sDb.collection("coach_config").doc("access2").set({
      primaryCoachEmail: STRANGER_EMAIL,
      secondCoachEmail: "",
      maxCoaches: 2,
      updatedByUid: STRANGER_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Shadow updates, immutable mutations, future timestamps, and duplicate coach email fail", async () => {
  const db = primaryDb(true);
  const created = new Date(Date.now() - 10000);

  // Extra @DocumentId `id` field rejected on create
  await assertFails(
    db.collection("coach_config").doc("access").set({
      id: "access",
      primaryCoachEmail: PRIMARY_EMAIL,
      secondCoachEmail: "",
      maxCoaches: 2,
      updatedByUid: PRIMARY_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    db.collection("coach_config").doc("access").set({
      primaryCoachEmail: PRIMARY_EMAIL,
      secondCoachEmail: "",
      maxCoaches: 2,
      updatedByUid: PRIMARY_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Shadow update with ghost field rejected
  await assertFails(
    db.collection("coach_config").doc("access").update({
      secondCoachEmail: SECOND_EMAIL,
      updatedByUid: PRIMARY_UID,
      updatedAt: new Date(Date.now() - 500),
      extraField: true,
    })
  );

  // Changing primaryCoachEmail or maxCoaches or createdAt rejected
  await assertFails(
    db.collection("coach_config").doc("access").update({
      primaryCoachEmail: "other@gmail.com",
      updatedByUid: PRIMARY_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    db.collection("coach_config").doc("access").update({
      maxCoaches: 3,
      updatedByUid: PRIMARY_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    db.collection("coach_config").doc("access").update({
      createdAt: new Date(Date.now() - 500),
      updatedByUid: PRIMARY_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    db.collection("coach_config").doc("access").update({
      secondCoachEmail: SECOND_EMAIL,
      updatedByUid: PRIMARY_UID,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Duplicate primary email in secondCoachEmail rejected
  await assertFails(
    db.collection("coach_config").doc("access").update({
      secondCoachEmail: PRIMARY_EMAIL,
      updatedByUid: PRIMARY_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
