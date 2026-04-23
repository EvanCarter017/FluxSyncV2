local cjson = require "cjson.safe"
local jwt = require "resty.jwt"
local redis = require "resty.redis"

local auth = ngx.req.get_headers()["Authorization"]
if not auth then
  ngx.status = 400
  ngx.say(cjson.encode({ error = "missing_authorization" }))
  return ngx.exit(400)
end

local _, _, token = string.find(auth, "Bearer%s+(.+)")
if not token then
  ngx.status = 400
  ngx.say(cjson.encode({ error = "invalid_authorization_header" }))
  return ngx.exit(400)
end

local access_secret = os.getenv("JWT_ACCESS_SECRET") or "dev-access-secret"
local verified = jwt:verify(access_secret, token)
if not verified.verified then
  ngx.status = 401
  ngx.say(cjson.encode({ error = "invalid_token" }))
  return ngx.exit(401)
end

local ttl = (verified.payload.exp or ngx.time()) - ngx.time()
if ttl < 1 then ttl = 1 end

local red = redis:new()
red:set_timeout(100)
local ok = red:connect(os.getenv("REDIS_HOST") or "redis", tonumber(os.getenv("REDIS_PORT") or "6379"))
if ok then
  red:setex("jwt:blacklist:" .. token, ttl, 1)
end

ngx.say(cjson.encode({ result = "logged_out" }))
