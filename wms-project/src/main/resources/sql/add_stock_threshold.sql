-- 添加库存阈值字段
ALTER TABLE material ADD COLUMN min_stock INT DEFAULT 0 COMMENT '库存最小值';
ALTER TABLE material ADD COLUMN max_stock DECIMAL(10,2) DEFAULT 1000.00 COMMENT '库存最大值';
