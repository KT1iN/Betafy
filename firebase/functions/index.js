const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getDatabase } = require("firebase-admin/database");
const { defineString } = require("firebase-functions/params");
const { onRequest } = require("firebase-functions/v2/https");
const { signInByUsername } = require("./username-login");

const app = initializeApp();
const apiKey = defineString("BETAFY_AUTH_API_KEY");
const databaseUrl = defineString("BETAFY_DATABASE_URL");

exports.signInWithUsername = onRequest(
  { region: "europe-west1", cors: false, maxInstances: 5, timeoutSeconds: 20 },
  async (req, res) => {
    res.set("Cache-Control", "no-store");
    if (req.method !== "POST") return res.status(405).end();
    if (!req.is("application/json")) return res.status(400).json({ error: "INVALID_INPUT" });
    const auth = getAuth(app);
    const database = getDatabase(app, databaseUrl.value());
    try {
      const result = await signInByUsername(req.body, {
        async resolve(username) {
          const snapshot = await database.ref("usernames").child(username).get();
          return snapshot.val();
        },
        async getUser(uid) {
          try {
            return await auth.getUser(uid);
          } catch (error) {
            if (error.code === "auth/user-not-found") return null;
            throw error;
          }
        },
        async verifyPassword(email, password) {
          const endpoint = new URL("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword");
          endpoint.searchParams.set("key", apiKey.value());
          const response = await fetch(endpoint, {
            method: "POST",
            headers: { "content-type": "application/json" },
            body: JSON.stringify({ email, password, returnSecureToken: true }),
            signal: AbortSignal.timeout(8000)
          });
          const body = await response.json();
          if (response.status === 429 || body.error?.message === "TOO_MANY_ATTEMPTS_TRY_LATER") {
            return { limited: true };
          }
          if (response.status >= 500 || response.status === 403) throw Error("Identity service unavailable");
          if (!response.ok || !body.idToken || body.mfaPendingCredential) return null;
          const identity = await auth.verifyIdToken(body.idToken);
          return identity.firebase.sign_in_provider === "password" ? identity.uid : null;
        },
        mintToken: uid => auth.createCustomToken(uid)
      });
      return res.status(result.status).json(result.body);
    } catch {
      return res.status(503).json({ error: "UNAVAILABLE" });
    }
  }
);
