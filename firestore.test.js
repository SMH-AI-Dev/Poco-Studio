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

test("Unauthenticated user cannot read or write any Poco Studio collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/custom_themes`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/cloud_backups`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/launcher_state`).doc("current").get()
  );
});

test("Owner can create and partially update launcher_state; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/launcher_state`).doc("current").set({
      activeLauncherId: 1,
      activeThemeId: 2,
      activeWallpaperId: 3,
      activeIconPackId: 4,
      activeWidgetId: 5,
      activeSoundId: 6,
      activeKeyboardId: 7,
      gridCols: 4,
      gridRows: 5,
      iconSizeDp: 52,
      darkModePreference: "DARK",
      languageCode: "fa",
      autoBackupEnabled: true,
      batterySaverEnabled: false,
      showLabels: true,
      dockStyle: "شیشه‌ای شناور",
      folderStyle: "شبکه‌ای مدرن",
      transitionStyle: "لغزش ابریشمی",
      badgeStyle: "عددی هوشمند",
      quietHoursEnabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/launcher_state`).doc("current").update({
      activeThemeId: 42,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation must fail
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/launcher_state`).doc("current").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write must fail
  await assertFails(bobDb.collection(`users/${ALICE_UID}/launcher_state`).doc("current").get());
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/launcher_state`).doc("current").update({
      activeThemeId: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create custom_themes with valid hex; rejects extra keys and invalid hex", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/custom_themes`).doc("ct_1").set({
      name: "تم طلایی",
      primaryHex: "#FFD600",
      secondaryHex: "#00E5FF",
      surfaceHex: "#111827",
      backgroundHex: "#0A0E17",
      cornerRadius: 20,
      blurStrength: 55,
      darkVariant: true,
      authorNote: "طراحی اختصاصی",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/custom_themes`).doc("ct_bad_hex").set({
      name: "Bad Hex",
      primaryHex: "not-a-hex",
      secondaryHex: "#00E5FF",
      surfaceHex: "#111827",
      backgroundHex: "#0A0E17",
      cornerRadius: 20,
      blurStrength: 55,
      darkVariant: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/custom_themes`).doc("ct_ghost").set({
      name: "Ghost",
      primaryHex: "#FFD600",
      secondaryHex: "#00E5FF",
      surfaceHex: "#111827",
      backgroundHex: "#0A0E17",
      cornerRadius: 20,
      blurStrength: 55,
      darkVariant: true,
      isAdmin: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can create and list immutable cloud_backups; updates denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/cloud_backups`).doc("bk_100").set({
      label: "پشتیبان ابری",
      launcherId: 1,
      themeId: 12,
      keyboardId: 5,
      customThemeCount: 2,
      favoriteCount: 8,
      backupFormat: "CLOUD_JSON",
      createdAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/cloud_backups`).get());
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/cloud_backups`).doc("bk_100").update({
      label: "Tampered",
    })
  );
});
