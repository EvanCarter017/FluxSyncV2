local cjson = require "cjson.safe"
local jwt = require "resty.jwt"

local function bad_request(message)
  ngx.status = 400
  ngx.say(cjson.encode({ error = message }))
  return ngx.exit(400)
end

ngx.req.read_body()
local body = ngx.req.get_body_data() or "{}"
local payload = cjson.decode(body)
if not payload then
  return bad_request("invalid_json")
end

if not payload.userId or not payload.password then
  return bad_request("userId_and_password_required")
end

local auth_response = ngx.location.capture("/_internal/auth/login", {
  method = ngx.HTTP_POST,
  body = cjson.encode(payload)
})

if not auth_response or auth_response.status ~= 200 then
  ngx.status = 401
  ngx.say(auth_response and auth_response.body or cjson.encode({ error = "login_failed" }))
  return ngx.exit(401)
end

local backend_login = cjson.decode(auth_response.body)
if not backend_login or not backend_login.authenticated then
  ngx.status = 401
  ngx.say(cjson.encode({ error = "login_failed" }))
  return ngx.exit(401)
end

local access_secret = os.getenv("JWT_ACCESS_SECRET") or "dev-access-secret"
local refresh_secret = os.getenv("JWT_REFRESH_SECRET") or "dev-refresh-secret"
local access_ttl = tonumber(os.getenv("JWT_ACCESS_TTL_SECONDS") or "7200")
local refresh_ttl = tonumber(os.getenv("JWT_REFRESH_TTL_SECONDS") or tostring(7 * 24 * 3600))

local now = ngx.time()
local claims = {
  sub = backend_login.userId,
  mfa = backend_login.mfa or "optional",
  iat = now,
  exp = now + access_ttl
}

local refresh_claims = {
  sub = backend_login.userId,
  typ = "refresh",
  iat = now,
  exp = now + refresh_ttl
}

local access_token = jwt:sign(access_secret, { header = { typ = "JWT", alg = "HS256" }, payload = claims })
local refresh_token = jwt:sign(refresh_secret, { header = { typ = "JWT", alg = "HS256" }, payload = refresh_claims })

ngx.say(cjson.encode({
  token_type = "Bearer",
  access_token = access_token,
  expires_in = access_ttl,
  refresh_token = refresh_token,
  refresh_expires_in = refresh_ttl,
  user_id = backend_login.userId,
  mfa = backend_login.mfa
}))
