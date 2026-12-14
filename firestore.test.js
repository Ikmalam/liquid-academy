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

test("Unauthenticated user: cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chapterProgress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("subtestStats").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("chapterProgress").doc("mat_1").set({
      userId: ALICE_UID,
      chapterId: "mat_1",
      kubuId: "MATEMATIS",
      unlocked: true,
      completed: false,
      bestGateCorrect: 0,
      bestGateTotal: 3,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: chapterProgress create, partial update, and immutable field guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("chapterProgress").doc("mat_1");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      chapterId: "mat_1",
      kubuId: "MATEMATIS",
      unlocked: true,
      completed: false,
      bestGateCorrect: 0,
      bestGateTotal: 3,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List query on empty/populated subcollection succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapterProgress").get()
  );

  // Partial update succeeds
  await assertSucceeds(
    ref.update({
      unlocked: true,
      completed: true,
      bestGateCorrect: 3,
      bestGateTotal: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapterProgress").doc("mat_2").set({
      id: "mat_2",
      userId: ALICE_UID,
      chapterId: "mat_2",
      kubuId: "MATEMATIS",
      unlocked: true,
      completed: false,
      bestGateCorrect: 0,
      bestGateTotal: 2,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Authenticated owner: subtestStats, questionMastery, tryoutHistory, activityLogs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const statRef = aliceDb.collection("users").doc(ALICE_UID).collection("subtestStats").doc("PK");
  await assertSucceeds(
    statRef.set({
      userId: ALICE_UID,
      subtestCode: "PK",
      masteryPct: 54.2,
      lastDelta: -3.2,
      totalAnswered: 40,
      totalCorrect: 23,
      wrongPendingCount: 5,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    statRef.update({
      masteryPct: 59.8,
      lastDelta: 5.6,
      totalAnswered: 41,
      totalCorrect: 24,
      wrongPendingCount: 4,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-range masteryPct
  await assertFails(
    statRef.update({
      masteryPct: 120.0,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // questionMastery
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("questionMastery").doc("pk_q1").set({
      userId: ALICE_UID,
      questionId: "pk_q1",
      subtestCode: "PK",
      status: "WRONG",
      wrongCount: 1,
      correctStreak: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // tryoutHistory
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tryoutHistory").doc("to_1").set({
      userId: ALICE_UID,
      mode: "MINI",
      title: "Tryout Mini #1",
      irtScore: 645,
      correctCount: 10,
      totalQuestions: 14,
      durationSec: 420,
      createdAt: now,
    })
  );

  // activityLogs
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activityLogs").doc("log_1").set({
      userId: ALICE_UID,
      subtestCode: "PK",
      delta: 5.6,
      summary: "PK: +5.6% — Perbaikan soal salah (Recovery Boost!)",
      positive: true,
      createdAt: now,
    })
  );

  // Future timestamp must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("activityLogs").doc("log_future").set({
      userId: ALICE_UID,
      subtestCode: "PK",
      delta: 5.0,
      summary: "Tampered future",
      positive: true,
      createdAt: new Date(Date.now() + 120000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or modify Alice's data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subtestStats").doc("PU").set({
      userId: ALICE_UID,
      subtestCode: "PU",
      masteryPct: 72.4,
      lastDelta: 3.5,
      totalAnswered: 10,
      totalCorrect: 8,
      wrongPendingCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subtestStats").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("subtestStats").doc("PU").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("subtestStats").doc("PU").update({
      masteryPct: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Medsos socialPosts & comments: auth required, like toggle only for self, author-only delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("socialPosts").get());

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const postRef = aliceDb.collection("socialPosts").doc("post_1");
  await assertSucceeds(
    postRef.set({
      authorId: ALICE_UID,
      authorName: "Alice",
      category: "LOGIKA",
      content: "Tips cepat silogisme: selalu ubah ke kontraposisi dulu!",
      likedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Spoofing authorId fails
  await assertFails(
    bobDb.collection("socialPosts").doc("post_spoof").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      category: "LOGIKA",
      content: "Spoofed",
      likedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can read posts & toggle ONLY his own UID in likedBy
  await assertSucceeds(bobDb.collection("socialPosts").get());
  await assertSucceeds(
    bobDb.collection("socialPosts").doc("post_1").update({
      likedBy: [BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot add Alice's UID or edit Alice's content
  await assertFails(
    bobDb.collection("socialPosts").doc("post_1").update({
      likedBy: [BOB_UID, ALICE_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("socialPosts").doc("post_1").update({
      content: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot delete Alice's post
  await assertFails(bobDb.collection("socialPosts").doc("post_1").delete());

  // Bob can comment with his own authorId
  await assertSucceeds(
    bobDb.collection("socialPosts").doc("post_1").collection("comments").doc("c1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Bob",
      content: "Setuju banget, ngebantu pas Tryout Mini!",
      createdAt: new Date(Date.now() - 400),
    })
  );

  // Alice can delete her own post
  await assertSucceeds(postRef.delete());
});
