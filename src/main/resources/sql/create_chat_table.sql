-- 创建chat表
-- 用于存储用户对话的基本信息

CREATE TABLE IF NOT EXISTS `chat` (
    `id` bigint AUTO_INCREMENT COMMENT 'id' PRIMARY KEY,
    `title` varchar(256) NULL COMMENT '对话标题',
    `userId` bigint NOT NULL COMMENT '创建用户id',
    `editTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '编辑时间',
    `createTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    `updateTime` datetime DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `isDelete` tinyint DEFAULT 0 NOT NULL COMMENT '是否删除',
    INDEX `idx_userId` (`userId`),
    INDEX `idx_editTime` (`editTime`)
) COMMENT '用户对话' COLLATE = utf8mb4_unicode_ci;

-- 修改chat_history表，添加chatId字段
-- 如果chatId字段不存在，则添加
ALTER TABLE `chat_history` 
ADD COLUMN IF NOT EXISTS `chatId` bigint NULL COMMENT '对话id' AFTER `messageType`;

-- 添加索引
CREATE INDEX IF NOT EXISTS `idx_chatId` ON `chat_history` (`chatId`);
CREATE INDEX IF NOT EXISTS `idx_chatId_createTime` ON `chat_history` (`chatId`, `createTime`);


