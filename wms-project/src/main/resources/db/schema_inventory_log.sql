-- 库存操作记录表
CREATE TABLE IF NOT EXISTS `inventory_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `product_id` BIGINT NOT NULL COMMENT '辅料ID',
  `product_code` VARCHAR(50) NOT NULL COMMENT '辅料编码',
  `product_name` VARCHAR(100) NOT NULL COMMENT '辅料名称',
  `quantity` DECIMAL(10,2) NOT NULL COMMENT '操作数量',
  `operation_type` VARCHAR(20) NOT NULL COMMENT '操作类型：increase-增加，decrease-减少',
  `before_stock` DECIMAL(10,2) NOT NULL COMMENT '操作前库存',
  `after_stock` DECIMAL(10,2) NOT NULL COMMENT '操作后库存',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `operator` VARCHAR(50) NOT NULL COMMENT '操作人姓名',
  `reason` VARCHAR(200) DEFAULT NULL COMMENT '操作原因',
  `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_product_code` (`product_code`),
  KEY `idx_operation_time` (`operation_time`),
  KEY `idx_operation_type` (`operation_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存操作记录表';
