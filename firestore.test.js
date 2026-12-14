const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const READER_UID = "reader_101";
const REPORTER_UID = "reporter_202";
const OTHER_UID = "other_303";
const ADMIN_UID = "admin_404";
const ADMIN_EMAIL = "mdshohagmia53200@gmail.com";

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("articles").where("status", "==", "published").get());
  await assertFails(unauthDb.collection("categories").where("active", "==", true).get());
  await assertFails(unauthDb.collection("upazilas").where("active", "==", true).get());
  await assertFails(
    unauthDb.collection("users").doc(READER_UID).set({
      userId: READER_UID,
      displayName: "Guest",
      email: "guest@example.com",
      role: "reader",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profile isolation: owner can create/update displayName; cannot escalate role or read other users", async () => {
  const readerDb = testEnv.authenticatedContext(READER_UID, { email: "reader@example.com", email_verified: true }).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID, { email: "other@example.com", email_verified: true }).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    readerDb.collection("users").doc(READER_UID).set({
      userId: READER_UID,
      displayName: "রহিম উদ্দিন",
      email: "reader@example.com",
      role: "reader",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update of displayName
  await assertSucceeds(
    readerDb.collection("users").doc(READER_UID).update({
      displayName: "করিম উদ্দিন",
      updatedAt: pastDate(1000),
    })
  );

  // Role escalation denied
  await assertFails(
    readerDb.collection("users").doc(READER_UID).update({
      role: "admin",
      updatedAt: pastDate(500),
    })
  );

  // Self-creation as admin denied
  await assertFails(
    otherDb.collection("users").doc(OTHER_UID).set({
      userId: OTHER_UID,
      displayName: "Hacker",
      email: "other@example.com",
      role: "admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user PII read denied
  await assertFails(otherDb.collection("users").doc(READER_UID).get());
});

test("Bookmarks subcollection is strictly scoped to owner", async () => {
  const readerDb = testEnv.authenticatedContext(READER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(
    readerDb.collection("users").doc(READER_UID).collection("bookmarks").doc("art_1").set({
      articleId: "art_1",
      title: "জামালপুর সদরে নতুন সেতু উদ্বোধন",
      categoryId: "jamalpur",
      upazilaId: "jamalpur_sadar",
      createdAt: pastDate(),
    })
  );

  await assertSucceeds(readerDb.collection("users").doc(READER_UID).collection("bookmarks").get());
  await assertFails(otherDb.collection("users").doc(READER_UID).collection("bookmarks").get());
  await assertFails(otherDb.collection("users").doc(READER_UID).collection("bookmarks").doc("art_1").delete());
});

test("Reporter registration and PII isolation", async () => {
  const reporterDb = testEnv.authenticatedContext(REPORTER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const created = pastDate(10000);

  // Reporter registers with status pending
  await assertSucceeds(
    reporterDb.collection("reporters").doc(REPORTER_UID).set({
      userId: REPORTER_UID,
      name: "তানভীর আহমেদ",
      email: "tanvir@example.com",
      phone: "01711000000",
      upazilaId: "melandaha",
      bio: "মেলান্দহ উপজেলা প্রতিনিধি",
      status: "pending",
      articleCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reporter cannot self-approve
  await assertFails(
    reporterDb.collection("reporters").doc(REPORTER_UID).update({
      status: "approved",
      updatedAt: pastDate(1000),
    })
  );

  // Another user cannot read reporter PII
  await assertFails(otherDb.collection("reporters").doc(REPORTER_UID).get());
  await assertFails(otherDb.collection("reporters").get());
});

test("Article lifecycle: approved reporter submits pending, admin publishes, reader queries published only", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const reporterDb = testEnv.authenticatedContext(REPORTER_UID).firestore();
  const readerDb = testEnv.authenticatedContext(READER_UID).firestore();
  const created = pastDate(15000);

  // Seed reporter and approve by verified admin
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("reporters").doc(REPORTER_UID).set({
      userId: REPORTER_UID,
      name: "সাদিয়া ইসলাম",
      email: "sadia@example.com",
      phone: "01712345678",
      upazilaId: "islampur",
      bio: "ইসলামপুর সংবাদদাতা",
      status: "pending",
      articleCount: 0,
      createdAt: created,
      updatedAt: created,
    });
  });

  // Spoofed unverified email admin denied
  await assertFails(
    spoofedAdminDb.collection("reporters").doc(REPORTER_UID).update({
      status: "approved",
      updatedAt: pastDate(5000),
    })
  );

  // Unapproved reporter cannot submit article
  await assertFails(
    reporterDb.collection("articles").doc("art_pending_1").set({
      authorId: REPORTER_UID,
      reporterName: "সাদিয়া ইসলাম",
      source: "জামালপুর নিউজ ২৪",
      title: "ইসলামপুরে কৃষি মেলার আয়োজন",
      summary: "ইসলামপুর উপজেলায় তিন দিনব্যাপী কৃষি মেলা শুরু হয়েছে।",
      content: "জামালপুরের ইসলামপুর উপজেলা পরিষদ চত্বরে আজ সকালে কৃষি মেলার উদ্বোধন করা হয়েছে।",
      categoryId: "agriculture",
      upazilaId: "islampur",
      status: "pending",
      breaking: false,
      featured: false,
      sample: false,
      viewsCount: 0,
      createdAt: pastDate(4000),
      updatedAt: pastDate(4000),
    })
  );

  // Verified admin approves reporter
  await assertSucceeds(
    adminDb.collection("reporters").doc(REPORTER_UID).update({
      status: "approved",
      updatedAt: pastDate(3000),
    })
  );

  // Approved reporter submits pending article
  const artCreated = pastDate(2500);
  await assertSucceeds(
    reporterDb.collection("articles").doc("art_pending_1").set({
      authorId: REPORTER_UID,
      reporterName: "সাদিয়া ইসলাম",
      source: "জামালপুর নিউজ ২৪",
      title: "ইসলামপুরে কৃষি মেলার আয়োজন",
      summary: "ইসলামপুর উপজেলায় তিন দিনব্যাপী কৃষি মেলা শুরু হয়েছে।",
      content: "জামালপুরের ইসলামপুর উপজেলা পরিষদ চত্বরে আজ সকালে কৃষি মেলার উদ্বোধন করা হয়েছে।",
      categoryId: "agriculture",
      upazilaId: "islampur",
      status: "pending",
      breaking: false,
      featured: false,
      sample: false,
      viewsCount: 0,
      createdAt: artCreated,
      updatedAt: artCreated,
    })
  );

  // Reporter cannot self-publish or set breaking=true
  await assertFails(
    reporterDb.collection("articles").doc("art_pending_1").update({
      status: "published",
      updatedAt: pastDate(1000),
    })
  );

  // Reader cannot read pending article or list unfiltered articles
  await assertFails(readerDb.collection("articles").doc("art_pending_1").get());
  await assertFails(readerDb.collection("articles").get());

  // Reporter can list own submissions
  await assertSucceeds(
    reporterDb.collection("articles").where("authorId", "==", REPORTER_UID).get()
  );

  // Admin publishes article & marks breaking
  await assertSucceeds(
    adminDb.collection("articles").doc("art_pending_1").update({
      status: "published",
      breaking: true,
      featured: true,
      publishedAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Reader filtered published query succeeds
  await assertSucceeds(
    readerDb.collection("articles").where("status", "==", "published").get()
  );

  // Reader can increment viewsCount by +1 only
  await assertSucceeds(
    readerDb.collection("articles").doc("art_pending_1").update({
      viewsCount: 1,
    })
  );

  // Reader cannot tamper viewsCount by +10 or edit title
  await assertFails(
    readerDb.collection("articles").doc("art_pending_1").update({
      viewsCount: 11,
    })
  );
  await assertFails(
    readerDb.collection("articles").doc("art_pending_1").update({
      title: "বিকৃত শিরোনাম",
      updatedAt: pastDate(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    adminDb.collection("articles").doc("art_future").set({
      authorId: ADMIN_UID,
      reporterName: "বার্তা ডেস্ক",
      source: "জামালপুর নিউজ ২৪",
      title: "ভবিষ্যতের সংবাদ পরীক্ষা",
      summary: "ভবিষ্যতের টাইমস্ট্যাম্প পরীক্ষা করা হচ্ছে।",
      content: "এটি একটি নিরাপত্তা নিয়ম পরীক্ষার অংশ যেখানে ভবিষ্যতের সময় প্রত্যাখ্যান করা হবে।",
      categoryId: "jamalpur",
      upazilaId: "jamalpur_sadar",
      status: "published",
      breaking: false,
      featured: false,
      sample: false,
      viewsCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // @DocumentId `id` field in payload rejected
  await assertFails(
    adminDb.collection("articles").doc("art_with_id").set({
      id: "art_with_id",
      authorId: ADMIN_UID,
      reporterName: "বার্তা ডেস্ক",
      source: "জামালপুর নিউজ ২৪",
      title: "আইডি ফিল্ডসহ পে-লোড পরীক্ষা",
      summary: "আইডি ফিল্ড থাকলে নিয়ম অনুযায়ী ব্যর্থ হবে।",
      content: "ফায়ারস্টোর @DocumentId নিয়ম অনুযায়ী ডকুমেন্ট বডিতে id থাকা নিষিদ্ধ।",
      categoryId: "jamalpur",
      upazilaId: "jamalpur_sadar",
      status: "published",
      breaking: false,
      featured: false,
      sample: false,
      viewsCount: 0,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );
});

test("Categories and Upazilas: admin writes, reader queries active only", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const readerDb = testEnv.authenticatedContext(READER_UID).firestore();
  const now = pastDate(2000);

  await assertSucceeds(
    adminDb.collection("categories").doc("jamalpur").set({
      nameBn: "জামালপুর",
      slug: "jamalpur",
      orderIndex: 1,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("upazilas").doc("jamalpur_sadar").set({
      nameBn: "জামালপুর সদর",
      slug: "jamalpur_sadar",
      description: "জামালপুর জেলার প্রশাসনিক কেন্দ্র।",
      orderIndex: 1,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(readerDb.collection("categories").where("active", "==", true).get());
  await assertSucceeds(readerDb.collection("upazilas").where("active", "==", true).get());
  await assertFails(readerDb.collection("categories").get());
  await assertFails(
    readerDb.collection("categories").doc("fake").set({
      nameBn: "ভুয়া",
      slug: "fake",
      orderIndex: 99,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});
