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
const CHARLIE_UID = "charlie_uid_003";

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

function validListingPayload(uid, overrides = {}) {
  const now = Date.now();
  const ts = new Date(now - 1000);
  const exp = new Date(now + 30 * 86400000);
  return {
    userId: uid,
    title: "Klein Windhoek Residence",
    description: "Modern 4-bedroom home with solar and double garage.",
    listingType: "sale",
    propertyType: "house",
    region: "Khomas",
    city: "Windhoek",
    suburb: "Klein Windhoek",
    priceAmount: 3450000,
    pricePeriod: "total",
    bedrooms: 4,
    bathrooms: 3,
    parkingSpaces: 2,
    floorAreaSqm: 280,
    erfAreaSqm: 720,
    furnished: false,
    providerName: "Kalahari Build & Homes",
    providerRole: "Developer",
    verificationLabel: "Business reviewed",
    badgeLabel: "Best Deal",
    latitude: -22.570,
    longitude: 17.095,
    durationDays: 30,
    expiresAt: exp,
    status: "published",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validProjectPayload(uid, overrides = {}) {
  const ts = new Date(Date.now() - 1000);
  return {
    userId: uid,
    title: "Dune Ridge Estates Phase 2",
    description: "Turnkey coastal townhouses in Swakopmund.",
    builderName: "Namib Coast Builders",
    projectType: "Residential Development",
    stage: "under_construction",
    region: "Erongo",
    city: "Swakopmund",
    suburb: "Vogelstrand",
    unitsAvailable: 12,
    startingPriceAmount: 1950000,
    estimatedCompletion: "Q4 2027",
    areaSqm: 165,
    status: "published",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("listings").where("status", "==", "published").get());
  await assertFails(unauth.collection("projects").where("status", "==", "published").get());
  await assertFails(unauth.collection("listing_likes").get());
  await assertFails(unauth.collection("listing_comments").where("listingId", "==", "l_1").get());
  await assertFails(unauth.collection("conversations").where("participantUids", "array-contains", ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("listings").doc("l_1").set(validListingPayload(ALICE_UID)));
});

test("User profile, favourites, and enquiries are strictly isolated per userId", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Shikongo",
      companyName: "Shikongo Homes",
      accountRole: "builder",
      region: "Khomas",
      city: "Windhoek",
      verificationStatus: "business_reviewed",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(bob.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("favourites").doc("fav_1").set({
      listingId: "seed_whk_1",
      title: "Klein Windhoek Villa",
      city: "Windhoek",
      region: "Khomas",
      priceAmount: 3200000,
      createdAt: ts,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("favourites").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("favourites").get());

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("enquiries").doc("enq_1").set({
      userId: ALICE_UID,
      targetId: "seed_whk_1",
      targetTitle: "Klein Windhoek Villa",
      targetType: "listing",
      providerName: "Erongo Estates",
      city: "Windhoek",
      region: "Khomas",
      contactChannel: "form",
      message: "Requesting viewing slot this week.",
      status: "new",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("enquiries").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("enquiries").get());
});

test("Listings enforce expiry duration on create, owner-only extension, and sold status", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alice.collection("listings").doc("listing_1").set(validListingPayload(ALICE_UID)));
  await assertFails(alice.collection("listings").doc("listing_2").set(validListingPayload(ALICE_UID, { id: "listing_2" })));
  await assertFails(
    alice.collection("listings").doc("listing_expired_create").set(
      validListingPayload(ALICE_UID, { expiresAt: new Date(Date.now() - 5000) })
    )
  );

  await assertSucceeds(bob.collection("listings").where("status", "==", "published").get());
  await assertSucceeds(alice.collection("listings").where("userId", "==", ALICE_UID).get());
  await assertFails(bob.collection("listings").get());

  await assertSucceeds(
    alice.collection("listings").doc("listing_1").update({
      durationDays: 60,
      expiresAt: new Date(Date.now() + 60 * 86400000),
      status: "published",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    alice.collection("listings").doc("listing_1").update({
      status: "sold",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertFails(
    bob.collection("listings").doc("listing_1").update({
      durationDays: 90,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Likes and comments allow authenticated creation and restrict deletion to author", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("listing_likes").doc(`listing_1_${ALICE_UID}`).set({
      listingId: "listing_1",
      userId: ALICE_UID,
      createdAt: ts,
    })
  );
  await assertFails(bob.collection("listing_likes").doc(`listing_1_${ALICE_UID}`).delete());
  await assertSucceeds(alice.collection("listing_likes").doc(`listing_1_${ALICE_UID}`).delete());

  await assertSucceeds(
    alice.collection("listing_comments").doc("cmt_1").set({
      listingId: "listing_1",
      userId: ALICE_UID,
      authorName: "Alice",
      text: "Is solar inverter backup included in the sale price?",
      createdAt: ts,
    })
  );
  await assertSucceeds(bob.collection("listing_comments").where("listingId", "==", "listing_1").get());
  await assertFails(bob.collection("listing_comments").doc("cmt_1").delete());
  await assertSucceeds(alice.collection("listing_comments").doc("cmt_1").delete());
});

test("Direct conversations and messages isolate participants from third parties", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = new Date(Date.now() - 1000);
  const convId = "conv_listing1_alice_bob";

  await assertSucceeds(
    bob.collection("conversations").doc(convId).set({
      listingId: "listing_1",
      listingTitle: "Klein Windhoek Residence",
      listingCity: "Windhoek",
      participantUids: [BOB_UID, ALICE_UID],
      participantNames: { [BOB_UID]: "Bob", [ALICE_UID]: "Alice" },
      lastMessage: "Hi Alice, can I view tomorrow at 10am?",
      lastSenderId: BOB_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bob.collection("conversations").doc(convId).collection("messages").doc("msg_1").set({
      conversationId: convId,
      senderId: BOB_UID,
      senderName: "Bob",
      participantUids: [BOB_UID, ALICE_UID],
      text: "Hi Alice, can I view tomorrow at 10am?",
      createdAt: ts,
    })
  );

  await assertSucceeds(alice.collection("conversations").where("participantUids", "array-contains", ALICE_UID).get());
  await assertSucceeds(
    alice.collection("conversations").doc(convId).collection("messages").where("participantUids", "array-contains", ALICE_UID).get()
  );

  await assertFails(charlie.collection("conversations").doc(convId).get());
  await assertFails(
    charlie.collection("conversations").doc(convId).collection("messages").get()
  );
  await assertFails(
    charlie.collection("conversations").doc(convId).collection("messages").doc("msg_1").get()
  );
  await assertFails(
    charlie.collection("conversations").doc(convId).update({
      lastMessage: "Spam",
      lastSenderId: CHARLIE_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Construction projects enforce ownership and stage bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alice.collection("projects").doc("proj_1").set(validProjectPayload(ALICE_UID)));
  await assertSucceeds(bob.collection("projects").where("status", "==", "published").get());
  await assertFails(
    alice.collection("projects").doc("proj_2").set(validProjectPayload(ALICE_UID, { stage: "invalid_stage" }))
  );
  await assertFails(
    bob.collection("projects").doc("proj_1").update({
      stage: "completed",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
