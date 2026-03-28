-- 更新项目表和方案表的注释

-- 更新项目表状态字段注释
ALTER TABLE project MODIFY COLUMN status VARCHAR(20) DEFAULT '未开始' COMMENT '状态：未开始，进行中，已完成';

-- 更新方案表状态字段注释
ALTER TABLE scheme MODIFY COLUMN status VARCHAR(20) DEFAULT '待确定' COMMENT '状态：待确定，已提交';
