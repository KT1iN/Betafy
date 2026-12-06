const AUTH_FAILURE = { status: 401, body: { error: "INVALID_CREDENTIALS" } };
const THROTTLED = { status: 429, body: { error: "TOO_MANY_ATTEMPTS" } };
const USERNAME = /^[\p{L}\p{N}_-]{3,20}$/u;

async function signInByUsername(input, deps) {
  const username = input?.username;
  const password = input?.password;
  if (typeof username !== "string" || !USERNAME.test(username) ||
      typeof password !== "string" || password.length < 1 || password.length > 4096) {
    return { status: 400, body: { error: "INVALID_INPUT" } };
  }
  const uid = await deps.resolve(username.toLowerCase());
  if (typeof uid !== "string" || uid.length === 0) return AUTH_FAILURE;

  const user = await deps.getUser(uid);
  if (!user?.email || user.disabled || user.multiFactor?.enrolledFactors?.length) return AUTH_FAILURE;

  const verifiedUid = await deps.verifyPassword(user.email, password);
  if (verifiedUid?.limited === true) return THROTTLED;
  if (verifiedUid !== uid) return AUTH_FAILURE;

  return { status: 200, body: { token: await deps.mintToken(uid) } };
}

module.exports = { signInByUsername };
