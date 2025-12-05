package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;
import java.util.Map;

/**
 * 納品可否削除機能のデータベース操作を行うMyBatis Mapperインターフェース。
 * 
 * 
 */
@Mapper
@Repository
public interface DeliveryRequestDeleteMapper {

    /**
     * 納品可否情報を論理削除するSQLを呼び出す。
     * 
     * @param params SQLに渡すパラメータを格納したMap
     * @return 更新された行数
     */
    int deleteDeliveryRequest(Map<String, Object> params);
}