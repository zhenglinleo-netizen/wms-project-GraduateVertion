-- Add recycle bin fields for purchase order

-- Add is_deleted field to mark if order is deleted to recycle bin
ALTER TABLE `purchase_order` ADD COLUMN `is_deleted` TINYINT(1) DEFAULT 0 COMMENT 'Whether deleted to recycle bin: 0-normal, 1-deleted';

-- Add deleted_time field to record deletion time
ALTER TABLE `purchase_order` ADD COLUMN `deleted_time` DATETIME DEFAULT NULL COMMENT 'Deletion time';

-- Add permanent_delete_time field to record expected permanent deletion time
ALTER TABLE `purchase_order` ADD COLUMN `permanent_delete_time` DATETIME DEFAULT NULL COMMENT 'Expected permanent deletion time';

-- Ensure table uses UTF-8 encoding
ALTER TABLE `purchase_order` DEFAULT CHARSET=utf8mb4 COMMENT='Purchase order table';
