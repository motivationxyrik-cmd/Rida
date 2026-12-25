const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_tefl_123";
const BOB_UID = "bob_tefl_456";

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

test("Unauthenticated users cannot access profiles, certifications, applications, or matchedJobs", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("certifications").get()
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("applications").get()
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("matchedJobs").get()
  );
});

test("Owner can create, read, and update UserProfile with AI Job Manager toggles", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Elena Vance",
      email: "elena@example.com",
      currentLocation: "Lisbon, Portugal",
      passportCountry: "United Kingdom",
      preferredRegions: ["East Asia", "Remote"],
      preferredMode: "REMOTE",
      teflLevel: "LEVEL_5_168",
      hasDegree: true,
      yearsExperience: 3,
      cvSummaryText: "3 years teaching ESL online and in Valencia.",
      cvFileName: "Elena_Vance_CV.pdf",
      alertsEnabled: true,
      aiJobManagerEnabled: true,
      autoReviewEnabled: true,
      autoFetchHours: 6,
      minMatchScore: 60,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      aiJobManagerEnabled: false,
      autoReviewEnabled: false,
      autoFetchHours: 12,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject out-of-range autoFetchHours
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      autoFetchHours: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user isolation blocks Bob from Alice's records", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Elena Vance",
      preferredRegions: ["Europe"],
      preferredMode: "ABROAD",
      teflLevel: "TEFL_120",
      hasDegree: true,
      yearsExperience: 2,
      alertsEnabled: true,
      aiJobManagerEnabled: true,
      autoReviewEnabled: true,
      autoFetchHours: 6,
      minMatchScore: 55,
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("matchedJobs").get()
  );
});

test("MatchedJob AI review updates enforce verdict enum & bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("matchedJobs")
      .doc("job_123")
      .set({
        userId: ALICE_UID,
        externalKey: "remotive_123",
        title: "English Language Tutor",
        company: "GlobalWords Academy",
        location: "Remote",
        workMode: "REMOTE",
        salaryText: "$20/hr",
        description: "Teach conversational English online.",
        applyUrl: "https://example.com/job/123",
        source: "Remotive",
        requiredCert: "TEFL 120h",
        matchScore: 88,
        matchReasons: ["Matches Level 5 TEFL", "Remote preference"],
        seen: false,
        applied: false,
        aiReviewed: false,
        aiVerdict: "",
        aiReviewSummary: "",
        aiPriorityRank: 0,
        publishedLabel: "Today",
        createdAt: past,
        updatedAt: past,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("matchedJobs")
      .doc("job_123")
      .update({
        aiReviewed: true,
        aiVerdict: "STRONG_FIT",
        aiReviewSummary: "Excellent match for Level 5 TEFL and remote experience.",
        aiPriorityRank: 94,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject invalid aiVerdict
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("matchedJobs")
      .doc("job_123")
      .update({
        aiVerdict: "UNKNOWN_FIT",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});
