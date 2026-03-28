-- 采购购物车表
CREATE TABLE IF NOT EXISTS `purchase_cart` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `status` VARCHAR(20) DEFAULT 'active' COMMENT '状态：active-活跃，completed-已完成',
  `total_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '购物车总金额',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购购物车表';

-- 采购购物车项表
CREATE TABLE IF NOT EXISTS `purchase_cart_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
  `cart_id` BIGINT NOT NULL COMMENT '购物车ID',
  `material_id` BIGINT NOT NULL COMMENT '辅料ID',
  `quantity` DECIMAL(10,2) NOT NULL COMMENT '数量',
  `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
  `unit_price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cart_material` (`cart_id`, `material_id`),
  KEY `idx_cart_id` (`cart_id`),
  KEY `idx_material_id` (`material_id`),
  CONSTRAINT `fk_cart_item_cart` FOREIGN KEY (`cart_id`) REFERENCES `purchase_cart` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cart_item_material` FOREIGN KEY (`material_id`) REFERENCES `material` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购购物车项表';