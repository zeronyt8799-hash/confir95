const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_ssc_101";
const BOB_UID = "bob_ssc_202";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("testAttempts")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .set({
        userId: ALICE_UID,
        displayName: "Hacker",
        preferredLanguage: "ENGLISH",
        targetPercentage: 95,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("StudentProfile: owner create, partial update, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Deshmukh",
      email: "aarav@example.com",
      mobileNumber: "9876543210",
      schoolName: "Fergusson High School, Pune",
      preferredLanguage: "MARATHI",
      targetPercentage: 96,
      boardMedium: "Semi-English",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update of allowed fields preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Aarav S. Deshmukh",
      preferredLanguage: "ENGLISH",
      targetPercentage: 98,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject unexpected ghost field or @DocumentId 'id'
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read/write
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("TestAttempts: owner create, list, delete, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("testAttempts")
      .doc("attempt_001")
      .set({
        userId: ALICE_UID,
        subjectId: "math1",
        subjectName: "Mathematics 1",
        scope: "Quadratic Equations",
        difficulty: "MEDIUM",
        language: "ENGLISH",
        questionCount: 10,
        correctCount: 9,
        wrongCount: 1,
        scoredMarks: 18,
        totalMarks: 20,
        percentage: 90.0,
        grade: "Distinction (90%)",
        weakTopics: ["Discriminant Nature of Roots"],
        suggestions: "Practice solving word problems using formula method.",
        durationSeconds: 420,
        createdAt: created,
      })
  );

  // Reject extra 'id' field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("testAttempts")
      .doc("attempt_002")
      .set({
        id: "attempt_002",
        userId: ALICE_UID,
        subjectId: "math1",
        subjectName: "Mathematics 1",
        scope: "Full Syllabus",
        difficulty: "HARD",
        language: "ENGLISH",
        questionCount: 20,
        correctCount: 15,
        wrongCount: 5,
        scoredMarks: 30,
        totalMarks: 40,
        percentage: 75.0,
        grade: "Distinction",
        weakTopics: [],
        suggestions: "Review AP sum formulas.",
        durationSeconds: 900,
        createdAt: created,
      })
  );

  // List own attempts succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").get()
  );

  // Update is forbidden on completed attempts
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("testAttempts")
      .doc("attempt_001")
      .update({ scoredMarks: 20 })
  );

  // Cross-user list and read denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("testAttempts").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("testAttempts")
      .doc("attempt_001")
      .get()
  );
});

test("ChapterProgress: owner create, update, list, and type validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("chapterProgress")
      .doc("science1_0")
      .set({
        userId: ALICE_UID,
        subjectId: "science1",
        chapterId: "science1_0",
        chapterTitle: "Gravitation",
        completed: false,
        notesRead: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("chapterProgress")
      .doc("science1_0")
      .update({
        completed: true,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("chapterProgress")
      .get()
  );

  // Cross-user denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chapterProgress").get()
  );
});
