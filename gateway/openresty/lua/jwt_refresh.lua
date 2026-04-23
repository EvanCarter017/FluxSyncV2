local cjson = require "cjson.safe"
local jwt = require "resty.jwt"

local function unauthorized(message)
  ngx.status = 401
  ngx.say(cjson.encode({ error = message }))
  return ngx.exit(401)
end

ngx.req.read_body()
local body = ngx.req.get_body_data() or "{}"
local payload = cjson.decode(body)
if not payload or not payload.refresh_token then
  return unauthorized("refresh_token_required")
end

local refresh_secret = os.getenv("JWT_REFRESH_SECRET") or "dev-refresh-secret"
local refresh_obj = jwt:verify(refresh_secret, payload.refresh_token)
if not refresh_obj.verified or refresh_obj.payload.typ ~= "refresh" then
  return unauthorized("invalid_refresh_token")
end

local access_secret = os.getenv("JWT_ACCESS_SECRET") or "dev-access-secret"
local access_ttl = tonumber(os.getenv("JWT_ACCESS_TTL_SECONDS") or "7200")

local now = ngx.time()
local claims = {
  sub = refresh_obj.payload.sub,
  mfa = payload.mfa or "optional",
  iat = now,
  exp = now + access_ttl
}

local access_token = jwt:sign(access_secret, { header = { typ = "JWT", alg = "HS256" }, payload = claims })

ngx.say(cjson.encode({
  token_type = "Bearer",
  access_token = access_token,
  expires_in = access_ttl
}))
