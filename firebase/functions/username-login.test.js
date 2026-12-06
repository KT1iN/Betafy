const test = require("node:test");
const assert = require("node:assert/strict");
const { signInByUsername } = require("./username-login");

const credentials = { username: "Test_9", password: "test password" };
const deps = {
  resolve: async nick => nick === "test_9" ? "u1" : null,
  getUser: async () => ({ email: "qa@example.com" }),
  verifyPassword: async () => "u1",
  mintToken: async () => "custom-token"
};

test("looks up the normalized nick and returns only the Firebase token", async () => {
  assert.deepEqual(await signInByUsername(credentials, deps), {
    status: 200,
    body: { token: "custom-token" }
  });
});

test("unknown nick, bad password and wrong UID all return the same error", async () => {
  const unknown = await signInByUsername({ ...credentials, username: "unknown" }, deps);
  for (const verification of [null, "other-account"]) {
    const result = await signInByUsername(credentials, {
      ...deps,
      verifyPassword: async () => verification,
      mintToken: async () => assert.fail("must not mint token")
    });
    assert.deepEqual(result, unknown);
  }
});

test("disabled and MFA accounts cannot bypass Firebase credential checks", async () => {
  for (const user of [
    { email: "qa@example.com", disabled: true },
    { email: "qa@example.com", multiFactor: { enrolledFactors: [{}] } }
  ]) {
    const result = await signInByUsername(credentials, {
      ...deps, getUser: async () => user,
      verifyPassword: async () => assert.fail("must not verify or mint")
    });
    assert.equal(result.status, 401);
  }
});

test("propagates Firebase Auth rate limiting", async () => {
  const result = await signInByUsername(credentials, {
    ...deps,
    verifyPassword: async () => ({ limited: true })
  });
  assert.equal(result.status, 429);
});
