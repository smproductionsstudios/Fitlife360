const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "sandilemasukuproductions@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, email = "alice@example.com") {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    fullName: "Thandi Mokoena",
    email,
    age: 28,
    heightCm: 168.0,
    weightKg: 68.5,
    experienceLevel: "Beginner",
    primaryGoal: "Strength",
    environment: "Home",
    dietaryPreferences: ["Balanced", "Budget SA"],
    allergies: ["Peanuts"],
    membershipTier: "FREE",
    onboardingComplete: true,
    dailyWaterTargetMl: 2500,
    dailyStepTarget: 8000,
    dailyCalorieTarget: 1900,
    reminderWorkouts: true,
    reminderHydration: true,
    reminderMotivation: true,
    workoutReminderTime: "06:30",
    createdAt: past,
    updatedAt: past,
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

test("Unauthenticated users cannot read or write profiles or catalogs", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("workouts").get());
  await assertFails(db.collection("meals").get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
});

test("Owner can create and update private profile; cannot self-upgrade tier or list all users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid create (no @DocumentId `id` key)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Thandi N. Mokoena",
      weightKg: 67.8,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject crash-diet calorie target < 1200
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyCalorieTarget: 800,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject self-promotion to PREMIUM
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      membershipTier: "PREMIUM",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      weightKg: 66.0,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject listing all users as ordinary user
  await assertFails(aliceDb.collection("users").get());

  // Cross-user isolation: Bob cannot read or mutate Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ fullName: "Hijack" }));
});

test("Owner can create/read/update/delete healthLogs, workoutLogs, shoppingList, and goals with terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  // Health log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("healthLogs").doc("hl_1").set({
      dateKey: "2026-12-24",
      logType: "WATER",
      value: 500,
      unit: "mL",
      sourceType: "VERIFIED",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("healthLogs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("healthLogs").get());

  // Workout log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workoutLogs").doc("wl_1").set({
      workoutId: "wk_1",
      workoutTitle: "Beginner Full-Body Ignition",
      category: "Beginner",
      durationMinutes: 25,
      estimatedCalories: 180,
      difficulty: "Beginner",
      sourceType: "ESTIMATE",
      dateKey: "2026-12-24",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Shopping list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shoppingList").doc("sh_1").set({
      name: "Sugar beans",
      quantity: "2 tins",
      category: "Lunch",
      estimatedCostZar: 32.0,
      purchased: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shoppingList").doc("sh_1").update({
      purchased: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Goal lifecycle & terminal state lock
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("g_1").set({
      title: "Walk 7,500 daily steps",
      category: "Steps",
      targetValue: 7500,
      currentValue: 4000,
      unit: "steps",
      targetDate: "2027-01-31",
      status: "ACTIVE",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("g_1").update({
      currentValue: 7500,
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Once COMPLETED, ordinary user cannot reopen or alter
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("g_1").update({
      currentValue: 1000,
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Catalogs are read-only for regular users; verified admin succeeds; spoofed unverified email fails", async () => {
  const past = new Date(Date.now() - 2000);
  const workoutDoc = {
    title: "Strength Starter",
    category: "Strength",
    environment: "Home",
    difficulty: "Beginner",
    durationMinutes: 30,
    estimatedCalories: 220,
    description: "Safe beginner bodyweight strength.",
    instructions: ["Warm up", "Squat", "Cool down"],
    equipment: "Bodyweight",
    beginnerFriendly: true,
    featured: true,
    premiumOnly: false,
    active: true,
    imageKey: "strength",
    createdAt: past,
    updatedAt: past,
  };

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Ordinary user cannot write catalog or admins marker
  await assertFails(aliceDb.collection("workouts").doc("wk_1").set(workoutDoc));
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set({ email: "alice@example.com" }));

  // Spoofed unverified admin email MUST fail
  await assertFails(spoofAdminDb.collection("workouts").doc("wk_1").set(workoutDoc));

  // Verified admin can write catalog & read user directory
  await assertSucceeds(adminDb.collection("workouts").doc("wk_1").set(workoutDoc));
  await assertSucceeds(aliceDb.collection("workouts").get());
  await assertSucceeds(adminDb.collection("users").get());
});
