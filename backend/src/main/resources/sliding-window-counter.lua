-- KEYS[1]: Previous window key (e.g., ratelimit:guest_123:17180000)
-- KEYS[2]: Current window key  (e.g., ratelimit:guest_123:17180060)
-- ARGV[1]: Maximum allowed requests (e.g., 5)
-- ARGV[2]: Weight of previous window (e.g., 0.65 - meaning we are 35% into the current window)
-- ARGV[3]: Expiration time in milliseconds (to auto-delete old counters)

local prev_count = tonumber(redis.call('GET', KEYS[1]) or "0")
local curr_count = tonumber(redis.call('GET', KEYS[2]) or "0")
local limit = tonumber(ARGV[1])
local prev_weight = tonumber(ARGV[2])

-- Calculate the rolling estimate
local estimated_count = (prev_count * prev_weight) + curr_count + 1

if estimated_count > limit then
    return 0 -- 0 means Rejected (429 Too Many Requests)
end

-- Allowed! Increment the current window counter
redis.call('INCR', KEYS[2])
-- Set expiration so Redis cleans up automatically (window size * 2)
redis.call('PEXPIRE', KEYS[2], ARGV[3]) 

return 1 -- 1 means Accepted