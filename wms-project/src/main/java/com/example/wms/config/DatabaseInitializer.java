package com.example.wms.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseInitializer {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Bean
    public ApplicationRunner initDatabase() {
        return args -> {
            // 创建user_notice表
            String createTableSql = "CREATE TABLE IF NOT EXISTS user_notice " +
                    "(id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID', " +
                    "user_id bigint(20) NOT NULL COMMENT '用户ID', " +
                    "title varchar(200) NOT NULL COMMENT '通知标题', " +
                    "content text NOT NULL COMMENT '通知内容', " +
                    "type varchar(50) NOT NULL COMMENT '通知类型：logistics-物流更新, activity-活动推送, expiry-过期提醒, system-系统通知', " +
                    "is_read tinyint(1) DEFAULT 0 COMMENT '是否已读：0-未读，1-已读', " +
                    "related_id bigint(20) DEFAULT NULL COMMENT '关联ID（如订单ID、活动ID等）', " +
                    "related_type varchar(50) DEFAULT NULL COMMENT '关联类型（如order、activity等）', " +
                    "priority tinyint(1) DEFAULT 0 COMMENT '优先级：0-普通，1-重要，2-紧急', " +
                    "create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', " +
                    "update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间', " +
                    "PRIMARY KEY (id), " +
                    "KEY idx_user_id (user_id), " +
                    "KEY idx_is_read (is_read), " +
                    "KEY idx_create_time (create_time), " +
                    "KEY idx_type (type)) " +
                    "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户通知表';";

            try {
                jdbcTemplate.execute(createTableSql);
                System.out.println("user_notice表创建成功");
            } catch (Exception e) {
                System.err.println("创建user_notice表时出错：" + e.getMessage());
            }

            // 创建user_behavior表（用户行为记录表）
            String createUserBehaviorSql = "CREATE TABLE IF NOT EXISTS user_behavior " +
                    "(id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '行为ID', " +
                    "user_id bigint(20) NOT NULL COMMENT '用户ID', " +
                    "material_id bigint(20) NOT NULL COMMENT '辅料ID（对应product表）', " +
                    "behavior_type varchar(20) NOT NULL COMMENT '行为类型：browse-浏览，favorite-收藏，add_to_scheme-添加到方案，purchase-采购', " +
                    "weight decimal(3,2) DEFAULT 1.00 COMMENT '行为权重：浏览1.0，收藏2.0，添加到方案3.0，采购5.0', " +
                    "create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT '行为发生时间', " +
                    "PRIMARY KEY (id), " +
                    "KEY idx_user_id (user_id), " +
                    "KEY idx_material_id (material_id), " +
                    "KEY idx_behavior_type (behavior_type), " +
                    "KEY idx_create_time (create_time), " +
                    "KEY idx_user_material (user_id, material_id)) " +
                    "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为记录表';";

            try {
                jdbcTemplate.execute(createUserBehaviorSql);
                System.out.println("user_behavior表创建成功");
            } catch (Exception e) {
                System.err.println("创建user_behavior表时出错：" + e.getMessage());
            }

            // 创建payment_record表（支付记录表）
            String createPaymentRecordSql = "CREATE TABLE IF NOT EXISTS payment_record " +
                    "(id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID', " +
                    "order_id bigint(20) NOT NULL COMMENT '订单ID', " +
                    "order_code varchar(50) NOT NULL COMMENT '订单编号', " +
                    "amount decimal(10,2) NOT NULL COMMENT '支付金额', " +
                    "payment_method varchar(20) NOT NULL COMMENT '支付方式', " +
                    "payment_status varchar(20) NOT NULL COMMENT '支付状态', " +
                    "transaction_id varchar(100) DEFAULT NULL COMMENT '交易号', " +
                    "payment_time datetime DEFAULT NULL COMMENT '支付时间', " +
                    "remark varchar(255) DEFAULT NULL COMMENT '备注', " +
                    "create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', " +
                    "PRIMARY KEY (id), " +
                    "KEY idx_order_id (order_id), " +
                    "KEY idx_transaction_id (transaction_id), " +
                    "KEY idx_create_time (create_time), " +
                    "CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES purchase_order(id) ON DELETE CASCADE) " +
                    "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';";

            try {
                jdbcTemplate.execute(createPaymentRecordSql);
                System.out.println("payment_record表创建成功");
            } catch (Exception e) {
                System.err.println("创建payment_record表时出错：" + e.getMessage());
            }

            // 创建logistics_record表（物流记录表）
            String createLogisticsRecordSql = "CREATE TABLE IF NOT EXISTS logistics_record " +
                    "(id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID', " +
                    "order_id bigint(20) NOT NULL COMMENT '订单ID', " +
                    "order_code varchar(50) NOT NULL COMMENT '订单编号', " +
                    "logistics_company varchar(100) DEFAULT NULL COMMENT '物流公司', " +
                    "tracking_number varchar(100) DEFAULT NULL COMMENT '物流单号', " +
                    "status varchar(20) NOT NULL COMMENT '物流状态', " +
                    "description varchar(255) DEFAULT NULL COMMENT '描述', " +
                    "create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', " +
                    "PRIMARY KEY (id), " +
                    "KEY idx_order_id (order_id), " +
                    "KEY idx_tracking_number (tracking_number), " +
                    "KEY idx_create_time (create_time), " +
                    "CONSTRAINT fk_logistics_order FOREIGN KEY (order_id) REFERENCES purchase_order(id) ON DELETE CASCADE) " +
                    "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流记录表';";

            try {
                jdbcTemplate.execute(createLogisticsRecordSql);
                System.out.println("logistics_record表创建成功");
            } catch (Exception e) {
                System.err.println("创建logistics_record表时出错：" + e.getMessage());
            }

            // 修改purchase_order表，添加支付相关字段
            String[] alterColumns = {
                "payment_status varchar(20) DEFAULT 'unpaid' COMMENT '支付状态'",
                "payment_method varchar(20) DEFAULT NULL COMMENT '支付方式'",
                "payment_time datetime DEFAULT NULL COMMENT '支付时间'",
                "transaction_id varchar(100) DEFAULT NULL COMMENT '交易号'",
                "shipping_time datetime DEFAULT NULL COMMENT '发货时间'",
                "delivery_time datetime DEFAULT NULL COMMENT '送达时间'"
            };

            for (String column : alterColumns) {
                String[] parts = column.split(" ", 2);
                String columnName = parts[0];
                
                // 检查列是否存在
                String checkColumnSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'purchase_order' AND column_name = ?";
                Integer count = jdbcTemplate.queryForObject(checkColumnSql, new Object[]{columnName}, Integer.class);
                
                if (count == 0) {
                    String alterSql = "ALTER TABLE purchase_order ADD COLUMN " + column;
                    try {
                        jdbcTemplate.execute(alterSql);
                        System.out.println("添加列 " + columnName + " 成功");
                    } catch (Exception e) {
                        System.err.println("添加列 " + columnName + " 时出错：" + e.getMessage());
                    }
                }
            }
            System.out.println("修改purchase_order表成功");





            // 创建收货地址表
            try {
                String createShippingAddressTableSql = "CREATE TABLE IF NOT EXISTS shipping_address " +
                        "(id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID', " +
                        "user_id bigint(20) NOT NULL COMMENT '用户ID', " +
                        "consignee varchar(50) NOT NULL COMMENT '收货人', " +
                        "phone varchar(20) NOT NULL COMMENT '联系电话', " +
                        "province varchar(50) NOT NULL COMMENT '省份', " +
                        "city varchar(50) NOT NULL COMMENT '城市', " +
                        "district varchar(50) NOT NULL COMMENT '区县', " +
                        "detail_address varchar(255) NOT NULL COMMENT '详细地址', " +
                        "is_default tinyint(1) DEFAULT 0 COMMENT '是否默认：0-否，1-是', " +
                        "create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', " +
                        "update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间', " +
                        "PRIMARY KEY (id), " +
                        "KEY idx_user_id (user_id), " +
                        "KEY idx_is_default (is_default), " +
                        "KEY idx_create_time (create_time)) " +
                        "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';";
                jdbcTemplate.execute(createShippingAddressTableSql);
                System.out.println("创建shipping_address表成功");
            } catch (Exception e) {
                System.err.println("创建shipping_address表时出错：" + e.getMessage());
            }

            // 修改采购订单表，添加收货地址相关字段
            try {
                // 检查并添加shipping_address_id字段
                String checkShippingAddressIdSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'purchase_order' AND column_name = 'shipping_address_id'";
                Integer shippingAddressIdCount = jdbcTemplate.queryForObject(checkShippingAddressIdSql, Integer.class);
                if (shippingAddressIdCount == 0) {
                    String addShippingAddressIdSql = "ALTER TABLE purchase_order ADD COLUMN shipping_address_id bigint(20) DEFAULT NULL COMMENT '收货地址ID'";
                    jdbcTemplate.execute(addShippingAddressIdSql);
                    System.out.println("添加shipping_address_id列到purchase_order表成功");
                }

                // 检查并添加consignee字段
                String checkConsigneeSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'purchase_order' AND column_name = 'consignee'";
                Integer consigneeCount = jdbcTemplate.queryForObject(checkConsigneeSql, Integer.class);
                if (consigneeCount == 0) {
                    String addConsigneeSql = "ALTER TABLE purchase_order ADD COLUMN consignee varchar(50) DEFAULT NULL COMMENT '收货人'";
                    jdbcTemplate.execute(addConsigneeSql);
                    System.out.println("添加consignee列到purchase_order表成功");
                }

                // 检查并添加phone字段
                String checkPhoneSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'purchase_order' AND column_name = 'phone'";
                Integer phoneCount = jdbcTemplate.queryForObject(checkPhoneSql, Integer.class);
                if (phoneCount == 0) {
                    String addPhoneSql = "ALTER TABLE purchase_order ADD COLUMN phone varchar(20) DEFAULT NULL COMMENT '联系电话'";
                    jdbcTemplate.execute(addPhoneSql);
                    System.out.println("添加phone列到purchase_order表成功");
                }

                // 检查并添加shipping_address字段
                String checkShippingAddressSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'purchase_order' AND column_name = 'shipping_address'";
                Integer shippingAddressCount = jdbcTemplate.queryForObject(checkShippingAddressSql, Integer.class);
                if (shippingAddressCount == 0) {
                    String addShippingAddressSql = "ALTER TABLE purchase_order ADD COLUMN shipping_address varchar(255) DEFAULT NULL COMMENT '收货地址'";
                    jdbcTemplate.execute(addShippingAddressSql);
                    System.out.println("添加shipping_address列到purchase_order表成功");
                }
            } catch (Exception e) {
                System.err.println("修改purchase_order表时出错：" + e.getMessage());
            }

            // 创建采购购物车表
            try {
                String createPurchaseCartSql = "CREATE TABLE IF NOT EXISTS purchase_cart " +
                        "(id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '购物车ID', " +
                        "user_id bigint(20) NOT NULL COMMENT '用户ID', " +
                        "status varchar(20) DEFAULT 'active' COMMENT '状态：active-活跃，completed-已完成', " +
                        "total_amount decimal(10,2) DEFAULT 0.00 COMMENT '购物车总金额', " +
                        "create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', " +
                        "update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间', " +
                        "PRIMARY KEY (id), " +
                        "KEY idx_user_id (user_id), " +
                        "KEY idx_status (status), " +
                        "CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES sys_user(id)) " +
                        "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购购物车表';";
                jdbcTemplate.execute(createPurchaseCartSql);
                System.out.println("创建purchase_cart表成功");
            } catch (Exception e) {
                System.err.println("创建purchase_cart表时出错：" + e.getMessage());
            }

            // 创建采购购物车项表
            try {
                String createPurchaseCartItemSql = "CREATE TABLE IF NOT EXISTS purchase_cart_item " +
                        "(id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '购物车项ID', " +
                        "cart_id bigint(20) NOT NULL COMMENT '购物车ID', " +
                        "material_id bigint(20) NOT NULL COMMENT '辅料ID', " +
                        "quantity decimal(10,2) NOT NULL COMMENT '数量', " +
                        "unit varchar(20) DEFAULT NULL COMMENT '单位', " +
                        "unit_price decimal(10,2) NOT NULL COMMENT '单价', " +
                        "total_price decimal(10,2) NOT NULL COMMENT '总价', " +
                        "create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', " +
                        "update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间', " +
                        "PRIMARY KEY (id), " +
                        "UNIQUE KEY uk_cart_material (cart_id, material_id), " +
                        "KEY idx_cart_id (cart_id), " +
                        "KEY idx_material_id (material_id), " +
                        "CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES purchase_cart(id) ON DELETE CASCADE, " +
                        "CONSTRAINT fk_cart_item_material FOREIGN KEY (material_id) REFERENCES material(id)) " +
                        "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购购物车项表';";
                jdbcTemplate.execute(createPurchaseCartItemSql);
                System.out.println("创建purchase_cart_item表成功");
            } catch (Exception e) {
                System.err.println("创建purchase_cart_item表时出错：" + e.getMessage());
            }
        };
    }
}
