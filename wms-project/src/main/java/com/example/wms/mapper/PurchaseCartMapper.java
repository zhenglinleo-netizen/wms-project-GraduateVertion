package com.example.wms.mapper;

import com.example.wms.entity.PurchaseCart;
import com.example.wms.entity.PurchaseCartItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PurchaseCartMapper {
    @Insert("INSERT INTO purchase_cart (user_id, status, create_time, update_time) VALUES (#{userId}, #{status}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PurchaseCart purchaseCart);

    @Update("UPDATE purchase_cart SET status = #{status}, update_time = #{updatedAt} WHERE id = #{id}")
    int update(PurchaseCart purchaseCart);

    @Delete("DELETE FROM purchase_cart WHERE id = #{id}")
    int deleteById(Integer id);

    @Select("SELECT id, user_id as userId, status, create_time as createdAt, update_time as updatedAt FROM purchase_cart WHERE id = #{id}")
    PurchaseCart selectById(Integer id);

    @Select("SELECT id, user_id as userId, status, create_time as createdAt, update_time as updatedAt FROM purchase_cart WHERE user_id = #{userId} AND status = 'active'")
    PurchaseCart selectActiveByUserId(Integer userId);

    @Select("SELECT id, user_id as userId, status, create_time as createdAt, update_time as updatedAt FROM purchase_cart WHERE user_id = #{userId}")
    List<PurchaseCart> selectByUserId(Integer userId);
}
