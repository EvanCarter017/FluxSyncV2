local jwt = require "resty.jwt"
local redis = require "resty.redis"

local function unauthorized(message)
  ngx.status = 401
  ngx.header.content_type = "application/json"
  ngx.say('{"error":"' .. message .. '"}')
  return ngx.exit(401)
end

local auth = ngx.req.get_headers()["Authorization"]
if not auth then
  return unauthorized("missing_authorization")
end

local _, _, token = string.find(auth, "Bearer%s+(.+)")
if not token then
  return unauthorized("invalid_authorization_header")
end

local access_secret = os.getenv("JWT_ACCESS_SECRET") or "dev-access-secret"
local jwt_obj = jwt:verify(access_secret, token)
if not jwt_obj.verified then
  return unauthorized("invalid_or_expired_token")
end

local red = redis:new()
red:set_timeout(100)
local ok = red:connect(os.getenv("REDIS_HOST") or "redis", tonumber(os.getenv("REDIS_PORT") or "6379"))
if ok then
  local blacklisted = red:get("jwt:blacklist:" .. token)
  if blacklisted and blacklisted ~= ngx.null then
    return unauthorized("token_revoked")
  end
end

ngx.var.jwt_sub = jwt_obj.payload.sub or ""
ngx.var.jwt_mfa = jwt_obj.payload.mfa or "optional"
ngx.log(ngx.INFO, "auth_ok sub=", ngx.var.jwt_sub, " mfa=", ngx.var.jwt_mfa, " uri=", ngx.var.request_uri)
