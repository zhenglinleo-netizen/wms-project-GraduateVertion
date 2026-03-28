package com.example.wms.mapper;

import com.example.wms.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface InventoryMapper {
    Inventory selectById(Long id);
    List<Inventory> selectAll();
    List<Inventory> selectByProductId(Long productId);
    int insert(Inventory inventory);
    int update(Inventory inventory);
    int deleteById(Long id);

    /**
     * 根据产品ID删除所有库存记录
     */
    int deleteByProductId(@org.apache.ibatis.annotations.Param("productId") Long productId);
}




