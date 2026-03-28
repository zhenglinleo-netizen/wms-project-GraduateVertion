package com.example.wms.mapper;

import com.example.wms.entity.PurchaseCartItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PurchaseCartItemMapper {
    @Insert("INSERT INTO purchase_cart_item (cart_id, material_id, quantity, unit_price, total_price) VALUES (#{cartId}, #{productId}, #{quantity}, #{unitPrice}, #{totalPrice})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PurchaseCartItem item);

    @Update("UPDATE purchase_cart_item SET quantity = #{quantity}, unit_price = #{unitPrice}, total_price = #{totalPrice} WHERE id = #{id}")
    int update(PurchaseCartItem item);

    @Delete("DELETE FROM purchase_cart_item WHERE id = #{id}")
    int deleteById(Integer id);

    @Delete("DELETE FROM purchase_cart_item WHERE cart_id = #{cartId}")
    int deleteByCartId(Integer cartId);

    @Select("SELECT id, cart_id as cartId, material_id as productId, quantity, unit_price as unitPrice, total_price as totalPrice FROM purchase_cart_item WHERE id = #{id}")
    PurchaseCartItem selectById(Integer id);

    @Select("SELECT id, cart_id as cartId, material_id as productId, quantity, unit_price as unitPrice, total_price as totalPrice FROM purchase_cart_item WHERE cart_id = #{cartId}")
    List<PurchaseCartItem> selectByCartId(Integer cartId);

    @Select("SELECT id, cart_id as cartId, material_id as productId, quantity, unit_price as unitPrice, total_price as totalPrice FROM purchase_cart_item WHERE cart_id = #{cartId} AND material_id = #{productId}")
    PurchaseCartItem selectByCartIdAndProductId(@Param("cartId") Integer cartId, @Param("productId") Integer productId);
}
