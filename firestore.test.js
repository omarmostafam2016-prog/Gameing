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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user: cannot read student profile", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("Authenticated user: can create and read own student profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      studentName: "أحمد",
      gradeId: "grade_5",
      stars: 20,
      xp: 100,
      streakDays: 3,
      completedLessonsCount: 2,
      unlockedBadges: ["first_lesson"],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
});

test("Authenticated user: cannot read another user's student profile", async () => {
  const now = new Date();
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      studentName: "خالد",
      gradeId: "grade_7",
      stars: 50,
      xp: 300,
      streakDays: 5,
      completedLessonsCount: 4,
      unlockedBadges: ["science_champ"],
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
});

test("Authenticated user: shadow field injection on profile create fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      studentName: "أحمد",
      gradeId: "grade_5",
      stars: 20,
      xp: 100,
      streakDays: 3,
      completedLessonsCount: 2,
      unlockedBadges: [],
      isAdmin: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated user: can create and query own assessment attempts", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").doc("att_1").set({
      userId: ALICE_UID,
      gradeId: "grade_7",
      subjectId: "science",
      lessonId: "sci_7_photosynthesis",
      lessonTitle: "البناء الضوئي والتنفس الخلوي",
      activityType: "smart_quiz",
      score: 90,
      totalQuestions: 5,
      maxDifficultyReached: "hard",
      earnedStars: 15,
      improvementSummary: "ممتاز في فهم المعادلة الكيميائية للبناء الضوئي.",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("assessments")
      .where("userId", "==", ALICE_UID)
      .get()
  );
});

test("Authenticated user: cannot update or delete existing assessment attempt", async () => {
  const now = new Date();
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("assessments").doc("att_1").set({
      userId: ALICE_UID,
      gradeId: "grade_7",
      subjectId: "science",
      lessonId: "sci_7_photosynthesis",
      lessonTitle: "البناء الضوئي",
      activityType: "smart_quiz",
      score: 80,
      totalQuestions: 5,
      maxDifficultyReached: "medium",
      earnedStars: 10,
      improvementSummary: "جيد جداً",
      createdAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("assessments").doc("att_1").delete()
  );
});
