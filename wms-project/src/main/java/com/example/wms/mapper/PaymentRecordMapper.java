package com.example.wms.mapper;

import com.example.wms.entity.PaymentRecord;
import java.util.List;

public interface PaymentRecordMapper {
    PaymentRecord selectById(Long id);
    List<PaymentRecord> selectByOrderId(Long orderId);
    int insert(PaymentRecord paymentRecord);
    int updateById(PaymentRecord paymentRecord);
    int deleteById(Long id);
}