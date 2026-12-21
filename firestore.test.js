const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Alex Rivera",
    dailyGoalMl: 2500,
    primaryUnit: "ML",
    themePalette: "OCEAN",
    themeMode: "SYSTEM",
    remindersEnabled: true,
    reminderIntervalMinutes: 60,
    reminderStartHour: 8,
    reminderEndHour: 21,
    reminderMessage: "Time for a refreshing sip of water!",
    createdAt: now,
    updatedAt: now,
  };
}

function validWaterLog(uid, now = new Date(Date.now() - 1000)) {
  return {
    userId: uid,
    amountMl: 250,
    effectiveMl: 250,
    beverageType: "WATER",
    dateKey: "2026-12-20",
    note: "Morning glass",
    createdAt: now,
  };
}

function validWorkoutSession(uid, now = new Date(Date.now() - 1000)) {
  return {
    userId: uid,
    planId: "hiit_sweat",
    planTitle: "HIIT Sweat Express",
    category: "CARDIO",
    durationSeconds: 720,
    exercisesCompleted: 6,
    recommendedFluidMl: 500,
    dateKey: "2026-12-20",
    createdAt: now,
  };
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any HydroFit path", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("waterLogs").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("waterLogs").doc("log_1").set(validWaterLog(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workoutSessions").get()
  );
});

test("Owner can create and partially update profile; ghost fields and immutable mutations fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfile(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  // Partial update mirroring Kotlin UserProfile theme & goal update
  await assertSucceeds(
    profileRef.update({
      themePalette: "CORAL",
      themeMode: "DARK",
      primaryUnit: "OZ",
      dailyGoalMl: 3000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-range goal or invalid palette
  await assertFails(
    profileRef.update({
      dailyGoalMl: 20000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    profileRef.update({
      themePalette: "NEON_PURPLE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject list on /users
  await assertFails(aliceDb.collection("users").get());
});

test("Water logs allow owner CRUD, reject invalid payloads, future timestamps, and @DocumentId key", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const logsCol = aliceDb.collection("users").doc(ALICE_UID).collection("waterLogs");

  // List works even when empty
  await assertSucceeds(logsCol.get());

  // Valid create with optional note
  await assertSucceeds(logsCol.doc("log_1").set(validWaterLog(ALICE_UID)));

  // Valid create without optional note (Kotlin filterValues { it != null })
  const logNoNote = validWaterLog(ALICE_UID);
  delete logNoNote.note;
  await assertSucceeds(logsCol.doc("log_2").set(logNoNote));

  // Query matching Kotlin repository
  await assertSucceeds(logsCol.where("dateKey", ">=", "2026-12-01").get());

  // Reject @DocumentId "id" field
  await assertFails(
    logsCol.doc("log_3").set({
      id: "log_3",
      ...validWaterLog(ALICE_UID),
    })
  );

  // Reject future timestamp
  await assertFails(
    logsCol.doc("log_4").set(validWaterLog(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Reject excessive volume
  await assertFails(
    logsCol.doc("log_5").set({
      ...validWaterLog(ALICE_UID),
      amountMl: 9999,
      effectiveMl: 9999,
    })
  );

  // Valid delete (undo support)
  await assertSucceeds(logsCol.doc("log_1").delete());
});

test("Workout sessions allow owner create/list/delete and block update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sessionsCol = aliceDb.collection("users").doc(ALICE_UID).collection("workoutSessions");

  await assertSucceeds(sessionsCol.get());
  await assertSucceeds(sessionsCol.doc("sess_1").set(validWorkoutSession(ALICE_UID)));
  await assertFails(sessionsCol.doc("sess_1").update({ durationSeconds: 999 }));
  await assertSucceeds(sessionsCol.doc("sess_1").delete());
});

test("Cross-user access is strictly blocked across profile, water logs, and workout sessions", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("waterLogs").doc("bob_log").set(validWaterLog(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("workoutSessions").doc("bob_sess").set(validWorkoutSession(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("waterLogs").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("waterLogs").doc("bob_log").delete()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("waterLogs").doc("spoof").set(validWaterLog(ALICE_UID))
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("workoutSessions").get());
});
