-- Ensure composite index on chat_history(appId, createTime) exists
-- Safe to run multiple times; uses conditional creation patterns per common MySQL versions

-- For MySQL 8.0+, IF NOT EXISTS is supported
CREATE INDEX IF NOT EXISTS idx_appId_createTime ON chat_history (appId, createTime);

-- If your MySQL version doesn't support IF NOT EXISTS, you can run:
-- SET @idx_exists = (
--   SELECT COUNT(1)
--   FROM INFORMATION_SCHEMA.STATISTICS
--   WHERE TABLE_SCHEMA = DATABASE()
--     AND TABLE_NAME = 'chat_history'
--     AND INDEX_NAME = 'idx_appId_createTime'
-- );
-- SET @sql = IF(@idx_exists = 0,
--   'CREATE INDEX idx_appId_createTime ON chat_history (appId, createTime)',
--   'DO 0'
-- );
-- PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


