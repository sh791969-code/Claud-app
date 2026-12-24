const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_shakib_001";
const ADMIN_EMAIL = "sh791969@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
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

test("Unauthenticated user cannot read or write app_config or device_keys", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("app_config").doc("global").get());
  await assertFails(unauthDb.collection("device_keys").get());
  await assertFails(
    unauthDb.collection("device_keys").doc("SKB-AAAA-BBBB-CCCC").set({
      keyCode: "SKB-AAAA-BBBB-CCCC",
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice",
      deviceModel: "Infinix GT 20",
      status: "PENDING",
      approvedBy: "",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin can create and toggle app_config global between ACTIVE, OFF, and MAINTENANCE", async () => {
  const db = adminDb();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    db.collection("app_config").doc("global").set({
      mode: "ACTIVE",
      statusMessage: "All systems operational",
      telegramUsername: "shakib_Ahmed_007",
      minVersion: "1.0",
      updatedByUid: ADMIN_UID,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("app_config").doc("global").update({
      mode: "MAINTENANCE",
      statusMessage: "অ্যাপ আপডেটের কাজ চলছে",
      updatedByUid: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    db.collection("app_config").doc("global").update({
      mode: "OFF",
      statusMessage: "App disabled by Admin",
      updatedByUid: ADMIN_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Non-admin user cannot modify app_config or spoof unverified admin email", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();

  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  const payload = {
    mode: "OFF",
    statusMessage: "Hijacked",
    telegramUsername: "hacker",
    minVersion: "1.0",
    updatedByUid: ALICE_UID,
    updatedAt: new Date(Date.now() - 1000),
  };

  await assertFails(aliceDb.collection("app_config").doc("global").set(payload));
  await assertFails(
    spoofAdminDb.collection("app_config").doc("global").set({
      ...payload,
      updatedByUid: "spoof_uid",
    })
  );
});

test("User registers PENDING device key, cannot self-approve, and Admin can approve or revoke", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, {
      email: "bob@example.com",
      email_verified: true,
    })
    .firestore();
  const admin = adminDb();
  const keyId = "SKB-7X9K-2M4P-8Q1Z";
  const created = new Date(Date.now() - 5000);

  // User cannot register a pre-approved key
  await assertFails(
    aliceDb.collection("device_keys").doc("SKB-HACK-1111-2222").set({
      keyCode: "SKB-HACK-1111-2222",
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice",
      deviceModel: "Infinix Note 40",
      status: "APPROVED",
      approvedBy: "self",
      createdAt: created,
      updatedAt: created,
    })
  );

  // User registers PENDING key cleanly
  await assertSucceeds(
    aliceDb.collection("device_keys").doc(keyId).set({
      keyCode: keyId,
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice",
      deviceModel: "Infinix Note 40",
      status: "PENDING",
      approvedBy: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // User can query own device key
  await assertSucceeds(
    aliceDb
      .collection("device_keys")
      .where("userId", "==", ALICE_UID)
      .where("keyCode", "==", keyId)
      .get()
  );

  // Unfiltered list or another user's key is rejected
  await assertFails(aliceDb.collection("device_keys").get());
  await assertFails(bobDb.collection("device_keys").doc(keyId).get());

  // User CANNOT self-approve via update
  await assertFails(
    aliceDb.collection("device_keys").doc(keyId).update({
      status: "APPROVED",
      approvedBy: "alice",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // User CAN refresh own deviceModel without touching status
  await assertSucceeds(
    aliceDb.collection("device_keys").doc(keyId).update({
      userName: "Alice Pro",
      deviceModel: "Infinix Note 40 Pro",
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Admin can list all keys and approve Alice's key
  await assertSucceeds(admin.collection("device_keys").get());
  await assertSucceeds(
    admin.collection("device_keys").doc(keyId).update({
      status: "APPROVED",
      approvedBy: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can revoke Alice's key
  await assertSucceeds(
    admin.collection("device_keys").doc(keyId).update({
      status: "REVOKED",
      approvedBy: ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Shadow updates and future timestamps are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const future = new Date(Date.now() + 120000);

  await assertFails(
    aliceDb.collection("device_keys").doc("SKB-GHOST-1234-5678").set({
      keyCode: "SKB-GHOST-1234-5678",
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice",
      deviceModel: "Realme 12",
      status: "PENDING",
      approvedBy: "",
      isVerified: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("device_keys").doc("SKB-FUTR-1234-5678").set({
      keyCode: "SKB-FUTR-1234-5678",
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice",
      deviceModel: "Realme 12",
      status: "PENDING",
      approvedBy: "",
      createdAt: future,
      updatedAt: future,
    })
  );
});
