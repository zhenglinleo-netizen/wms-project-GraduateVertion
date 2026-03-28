-- 支付记录表
CREATE TABLE IF NOT EXISTS payment_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    order_code VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    transaction_id VARCHAR(100),
    payment_time DATETIME,
    remark VARCHAR(255),
    create_time DATETIME NOT NULL,
    FOREIGN KEY (order_id) REFERENCES purchase_order(id) ON DELETE CASCADE
);

-- 物流记录表
CREATE TABLE IF NOT EXISTS logistics_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    order_code VARCHAR(50) NOT NULL,
    logistics_company VARCHAR(100),
    tracking_number VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    description VARCHAR(255),
    create_time DATETIME NOT NULL,
    FOREIGN KEY (order_id) REFERENCES purchase_order(id) ON DELETE CASCADE
);

-- 修改采购订单表，添加支付和物流相关字段
ALTER TABLE purchase_order ADD COLUMN payment_status VARCHAR(20) DEFAULT 'unpaid';
ALTER TABLE purchase_order ADD COLUMN payment_method VARCHAR(20);
ALTER TABLE purchase_order ADD COLUMN payment_time DATETIME;
ALTER TABLE purchase_order ADD COLUMN transaction_id VARCHAR(100);
ALTER TABLE purchase_order ADD COLUMN logistics_status VARCHAR(20) DEFAULT 'pending';
ALTER TABLE purchase_order ADD COLUMN logistics_company VARCHAR(100);
ALTER TABLE purchase_order ADD COLUMN tracking_number VARCHAR(100);
ALTER TABLE purchase_order ADD COLUMN shipping_time DATETIME;
ALTER TABLE purchase_order ADD COLUMN delivery_time DATETIME;