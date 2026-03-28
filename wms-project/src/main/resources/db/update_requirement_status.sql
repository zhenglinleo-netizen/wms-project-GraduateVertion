-- 更新采购需求单表结构

-- 1. 更新status字段的注释，改为只有待锁单和已锁单两种状态
ALTER TABLE `requirement` MODIFY COLUMN `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待锁单，locked-已锁单';

-- 2. 将confirmed_time和confirmed_by字段改为locked_time和locked_by
ALTER TABLE `requirement` CHANGE COLUMN `confirmed_time` `locked_time` DATETIME DEFAULT NULL COMMENT '锁单时间';
ALTER TABLE `requirement` CHANGE COLUMN `confirmed_by` `locked_by` BIGINT DEFAULT NULL COMMENT '锁单人ID';

-- 3. 移除与审核相关的字段
ALTER TABLE `requirement` DROP COLUMN `auditor_id`;
ALTER TABLE `requirement` DROP COLUMN `audit_time`;
ALTER TABLE `requirement` DROP COLUMN `audit_remark`;

-- 4. 确保表使用UTF-8编码
ALTER TABLE `requirement` DEFAULT CHARSET=utf8mb4 COMMENT='采购需求单表';

-- 5. 更新现有数据的状态，将旧状态映射到新状态
-- 待审核、待确定 -> 待锁单
-- 已通过、已确定 -> 已锁单
-- 已驳回、已取消 -> 待锁单（或根据业务需求处理）
UPDATE `requirement` SET `status` = 'pending' WHERE `status` IN ('pending', 'confirming', 'rejected', 'cancelled');
UPDATE `requirement` SET `status` = 'locked' WHERE `status` IN ('approved', 'confirmed');
