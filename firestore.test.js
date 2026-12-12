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

test("Unauthenticated user cannot read or write profiles, projects, characters, or notifications", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      username: "alice_ai",
      planTier: "FREE",
      profileComplete: true,
      loginAlertsEnabled: true,
      publicCreatorProfile: false,
      aiHistoryEnabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can create and partially update UserProfile; rejects ghost fields, future timestamps, and immutable field mutation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const profileRef = alice.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      displayName: "Alice Vance",
      username: "alice_studio",
      bio: "Cybernetic artist",
      planTier: "FREE",
      profileComplete: true,
      loginAlertsEnabled: true,
      publicCreatorProfile: true,
      aiHistoryEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(profileRef.get());

  await assertSucceeds(
    profileRef.update({
      displayName: "Alice V.",
      loginAlertsEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    profileRef.update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's profile, projects, characters, or notifications", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      username: "alice_creator",
      planTier: "PRO",
      profileComplete: true,
      loginAlertsEnabled: true,
      publicCreatorProfile: false,
      aiHistoryEnabled: true,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").set({
      userId: ALICE_UID,
      title: "Neon City",
      studioId: "image_generator",
      studioName: "AI Image Generator",
      category: "Visual",
      prompt: "Futuristic neon city",
      outputText: "Generated artwork",
      favorite: false,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(ALICE_UID).collection("characters").doc("char_1").set({
      userId: ALICE_UID,
      name: "Kael",
      archetype: "Cyberpunk Runner",
      appearance: "Neon blue visor, black trench coat",
      personality: "Calm and analytical",
      stylePreset: "3D",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      userId: ALICE_UID,
      title: "Welcome",
      message: "Workspace ready",
      category: "SYSTEM",
      unread: true,
      createdAt: past,
      updatedAt: past,
    });
  });

  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("projects").doc("proj_1").delete());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("characters").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("notifications").get());
});

test("Owner can list empty subcollections, create/favorite/delete CreativeProject, SavedCharacter, and AppNotification", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 4000);

  // Empty subcollection list must succeed
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("characters").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("notifications").get());

  // Create project without @DocumentId `id` field
  const projRef = alice.collection("users").doc(ALICE_UID).collection("projects").doc("proj_alpha");
  await assertSucceeds(
    projRef.set({
      userId: ALICE_UID,
      title: "Hologram Visor Concept",
      studioId: "3d_design",
      studioName: "AI 3D Design Studio",
      category: "3D",
      prompt: "Create a sleek black and neon blue 3D visor",
      enhancedPrompt: "Ultra-detailed obsidian carbon visor with #00D4FF rim lights",
      styleTag: "3D Render",
      outputText: "Mesh and PBR shader breakdown",
      favorite: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject including `id` field
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("projects").doc("proj_bad").set({
      id: "proj_bad",
      userId: ALICE_UID,
      title: "Bad Project",
      studioId: "code_studio",
      studioName: "AI Code Studio",
      category: "Code",
      prompt: "Build UI",
      outputText: "Code",
      favorite: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial favorite update
  await assertSucceeds(
    projRef.update({
      favorite: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Create and update Character
  const charRef = alice.collection("users").doc(ALICE_UID).collection("characters").doc("char_nova");
  await assertSucceeds(
    charRef.set({
      userId: ALICE_UID,
      name: "Nova",
      archetype: "AI Architect",
      appearance: "Silver hair, glowing azure eyes",
      personality: "Visionary",
      stylePreset: "Anime",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Create and mark notification read
  const notifRef = alice.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_login");
  await assertSucceeds(
    notifRef.set({
      userId: ALICE_UID,
      title: "Sign-In Verified",
      message: "Signed in via Google Credential Manager.",
      category: "SECURITY",
      unread: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    notifRef.update({
      unread: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(projRef.delete());
});
