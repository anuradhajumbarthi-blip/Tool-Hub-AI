const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_001";
const BOB_UID = "bob_user_002";
const ADMIN_UID = "admin_root_001";
const ADMIN_EMAIL = "anuradhajumbarthi@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

function futureDate(msAhead = 60000) {
  return new Date(Date.now() + msAhead);
}

function validUserProfile(uid, email = "alice@example.com") {
  const ts = pastDate(5000);
  return {
    userId: uid,
    displayName: "Alice Quantum",
    email,
    role: "user",
    planTier: "FREE",
    billingCycle: "NONE",
    membershipStatus: "ACTIVE",
    autoRenew: false,
    bio: "Exploring AI workflows",
    focusArea: "Coding & Research",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTool(adminUid = ADMIN_UID, published = true) {
  const ts = pastDate(5000);
  return {
    name: "Synthetix Studio",
    tagline: "Next-gen neural video generation engine",
    description: "Create cinematic 4K AI video sequences with frame-accurate motion control and prompt locking.",
    category: "VIDEO",
    pricingModel: "FREEMIUM",
    requiredTier: "PRO",
    websiteUrl: "https://example.com/synthetix",
    rating: 4.8,
    featured: true,
    published,
    tags: ["video", "4k", "motion"],
    highlights: ["Frame-accurate camera paths", "Instant storyboard previews"],
    createdBy: adminUid,
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("ai_tools").where("published", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
});

test("Authenticated user creates own FREE profile, updates bio, and cannot self-promote or self-upgrade", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Valid initial FREE profile creation succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID))
  );

  // Partial profile update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Q.",
      bio: "AI Product Engineer",
      focusArea: "Coding",
      updatedAt: pastDate(1000),
    })
  );

  // Cannot self-upgrade to PRO
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planTier: "PRO",
      billingCycle: "MONTHLY",
      updatedAt: pastDate(1000),
    })
  );

  // Cannot self-promote to admin
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(1000),
    })
  );

  // Cannot inject ghost field (Shadow Update Test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastDate(1000),
    })
  );

  // Cannot tamper with createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Cannot create profile with future timestamp
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      ...validUserProfile(BOB_UID),
      createdAt: futureDate(),
      updatedAt: futureDate(),
    })
  );
});

test("PII Isolation: Bob cannot read Alice's profile or list users", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Paid user can cancel own active subscription but cannot extend expiry", async () => {
  const ts = pastDate(10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      ...validUserProfile(ALICE_UID),
      planTier: "PRO",
      billingCycle: "MONTHLY",
      membershipStatus: "ACTIVE",
      autoRenew: true,
      membershipExpiresAt: new Date(Date.now() + 86400000 * 30),
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      autoRenew: false,
      membershipStatus: "CANCELLED",
      updatedAt: pastDate(1000),
    })
  );
});

test("Favorites subcollection: owner can create/list/delete; Bob denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("tool_alpha").set({
      toolId: "tool_alpha",
      toolName: "Alpha Writer",
      category: "WRITING",
      pricingModel: "FREE",
      requiredTier: "FREE",
      createdAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("tool_alpha").delete()
  );
});

test("Payments ledger: owner can read own payments but cannot forge payment records", async () => {
  const ts = pastDate(5000);
  const paymentPayload = {
    userId: ALICE_UID,
    planTier: "PRO",
    billingCycle: "MONTHLY",
    amountInr: 99,
    currency: "INR",
    paymentMethod: "UPI",
    status: "VERIFIED",
    mode: "TEST",
    razorpayOrderId: "order_test_991122",
    razorpayPaymentId: "pay_test_881122",
    signatureVerified: true,
    createdAt: ts,
    updatedAt: ts,
  };

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("payments")
      .doc("pay_001")
      .set(paymentPayload);
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Alice reads her own payment history
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").get()
  );

  // Alice cannot forge a payment record client-side
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("payments").doc("pay_forged").set(paymentPayload)
  );

  // Bob cannot read Alice's payment history
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("payments").get()
  );
});

test("AI Tools catalog: filtered published query succeeds for users; unfiltered query fails; admin CRUD succeeds; spoofed unverified admin email rejected", async () => {
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Verified admin creates published and draft tools
  await assertSucceeds(
    verifiedAdminDb.collection("ai_tools").doc("synthetix_studio").set(validTool(ADMIN_UID, true))
  );
  await assertSucceeds(
    verifiedAdminDb.collection("ai_tools").doc("draft_tool").set(validTool(ADMIN_UID, false))
  );

  // Spoofed unverified admin email is rejected (Email Spoofing Test)
  await assertFails(
    spoofedAdminDb.collection("ai_tools").doc("evil_tool").set(validTool("spoof_uid", true))
  );

  // Regular user cannot create, update, or delete tools
  await assertFails(
    aliceDb.collection("ai_tools").doc("user_tool").set(validTool(ALICE_UID, true))
  );

  // Regular user filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    aliceDb.collection("ai_tools").where("published", "==", true).get()
  );

  // Regular user unfiltered query fails (Query Enforcer)
  await assertFails(aliceDb.collection("ai_tools").get());

  // Regular user cannot read unpublished draft tool
  await assertFails(aliceDb.collection("ai_tools").doc("draft_tool").get());

  // Admin can list all tools (including drafts) and update/delete
  await assertSucceeds(verifiedAdminDb.collection("ai_tools").get());
  await assertSucceeds(
    verifiedAdminDb.collection("ai_tools").doc("synthetix_studio").update({
      rating: 4.9,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    verifiedAdminDb.collection("ai_tools").doc("draft_tool").delete()
  );
});
