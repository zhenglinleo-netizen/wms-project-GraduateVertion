package com.example.wms.mapper;

import com.example.wms.entity.InventoryLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface InventoryLogMapper {
    /**
     * 插入库存操作记录
     */
    void insert(InventoryLog inventoryLog);

    /**
     * 根据条件查询库存操作记录
     */
    List<InventoryLog> selectByCondition(
            @Param("productCode") String productCode,
            @Param("operationType") String operationType,
            @Param("startTime") Date startTime,
            @Param("endTime") Date endTime,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize
    );

    /**
     * 根据条件查询库存操作记录总数
     */
    int selectCountByCondition(
            @Param("productCode") String productCode,
            @Param("operationType") String operationType,
            @Param("startTime") Date startTime,
            @Param("endTime") Date endTime
    );

    /**
     * 根据辅料ID查询库存操作记录
     */
    List<InventoryLog> selectByProductId(@Param("productId") Long productId);

    /**
     * 根据辅料编码查询库存操作记录
     */
    List<InventoryLog> selectByProductCode(@Param("productCode") String productCode);
}
