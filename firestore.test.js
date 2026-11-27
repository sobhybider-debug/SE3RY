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
const ADMIN_UID = "admin_sobhy";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("catalog_products").where("publishState", "==", "published").get());
  await assertFails(unauthDb.collection("telecom_offers").where("publishState", "==", "published").get());
  await assertFails(unauthDb.collection("reviews").where("moderationState", "==", "approved").get());
  await assertFails(unauthDb.collection("community_reports").where("userId", "==", ALICE_UID).get());
});

test("User profile isolation and privilege escalation prevention", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  const now = pastDate();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      language: "ar",
      themeMode: "system",
      role: "user",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-assigning admin role on create must fail
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      language: "ar",
      themeMode: "dark",
      role: "admin",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner can update language/themeMode
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "en",
      themeMode: "dark",
      updatedAt: pastDate(1000),
    })
  );

  // Owner cannot escalate role on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(500),
    })
  );

  // Cross-user PII read must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("User subcollections (favorites, watchlist, comparisons, search_history) enforce ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("iphone_16").set({
      productId: "iphone_16",
      productName: "iPhone 16",
      categoryId: "phones",
      lowestPriceEgp: 54000,
      imageKey: "cat_tech",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").doc("iphone_16").set({
      productId: "iphone_16",
      productName: "iPhone 16",
      currentPriceEgp: 54000,
      targetPriceEgp: 50000,
      notifyOnDrop: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("comparisons").doc("cmp_1").set({
      title: "مقارنة هواتف",
      categoryId: "phones",
      productIds: ["iphone_16", "galaxy_s24"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Comparison with < 2 products must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("comparisons").doc("cmp_bad").set({
      title: "Invalid",
      categoryId: "phones",
      productIds: ["iphone_16"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot access Alice's subcollections
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("watchlist").get());
});

test("Admin bootstrapping, email spoofing guard, and catalog writes", async () => {
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: "sobhybider@gmail.com",
    email_verified: false,
  }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "sobhybider@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate();

  const productPayload = {
    nameAr: "سامسونج جالاكسي A55",
    nameEn: "Samsung Galaxy A55",
    brand: "Samsung",
    categoryId: "phones",
    condition: "new",
    currentPriceEgp: 18500,
    priceStatus: "updated",
    priceSource: "متجر سامسونج مصر الرسمي",
    publishState: "published",
    featuredDeal: true,
    worthBuying: true,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Spoofed unverified admin email must fail
  await assertFails(
    spoofedAdminDb.collection("catalog_products").doc("a55").set({
      ...productPayload,
      createdBy: "spoof_1",
    })
  );

  // Regular user cannot write catalog_products
  await assertFails(
    aliceDb.collection("catalog_products").doc("a55").set({
      ...productPayload,
      createdBy: ALICE_UID,
    })
  );

  // Verified bootstrapped admin can create and update catalog_products
  await assertSucceeds(realAdminDb.collection("catalog_products").doc("a55").set(productPayload));

  // Signed-in user can query published products (aligned query)
  await assertSucceeds(
    aliceDb.collection("catalog_products").where("publishState", "==", "published").get()
  );

  // Unfiltered query without publishState fails for regular user
  await assertFails(aliceDb.collection("catalog_products").get());
});

test("Reviews and community reports enforce owner create and admin moderation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "sobhybider@gmail.com",
    email_verified: true,
  }).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_1").set({
      productId: "a55",
      userId: ALICE_UID,
      authorName: "Alice",
      rating: 5,
      comment: "بطارية ممتازة وسعر مناسب جداً في مصر",
      prosText: "الشاشة والبطارية",
      consText: "الشاحن غير مرفق",
      verifiedPurchase: false,
      moderationState: "approved",
      createdAt: now,
      updatedAt: now,
    })
  );

  // User cannot self-verify purchase
  await assertFails(
    aliceDb.collection("reviews").doc("rev_bad").set({
      productId: "a55",
      userId: ALICE_UID,
      authorName: "Alice",
      rating: 5,
      comment: "تقييم مزيف",
      verifiedPurchase: true,
      moderationState: "approved",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Aligned review query succeeds
  await assertSucceeds(
    bobDb.collection("reviews")
      .where("productId", "==", "a55")
      .where("moderationState", "==", "approved")
      .get()
  );

  // Bob cannot edit Alice's review
  await assertFails(
    bobDb.collection("reviews").doc("rev_1").update({
      comment: "تم التعديل",
      updatedAt: pastDate(1000),
    })
  );

  // Community report creation and admin resolution
  await assertSucceeds(
    bobDb.collection("community_reports").doc("rep_1").set({
      userId: BOB_UID,
      reportType: "wrong_price",
      targetId: "a55",
      targetName: "Samsung Galaxy A55",
      suggestedPriceEgp: 17999,
      details: "السعر انخفض في بى تك",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("community_reports").where("userId", "==", BOB_UID).get()
  );

  await assertFails(
    aliceDb.collection("community_reports").where("userId", "==", BOB_UID).get()
  );

  await assertSucceeds(
    adminDb.collection("community_reports").doc("rep_1").update({
      status: "resolved",
      updatedAt: pastDate(500),
    })
  );
});
