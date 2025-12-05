package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.collaboportal.spnohin.model.CancelReturnOrderRequestParameter;

@Mapper
public interface CancelReturnOrderMapper {

    /**
     * 受注取消・SP販売実績確認メソッド
     * 
     * @param param パラメータ
     */
    int cancel_checkID(CancelReturnOrderRequestParameter param); 
    
    /**
     * 受注取消・注文数確認メソッド
     * 
     * @param nohinkahi_joho_id 納品可否判断情報内部ID
     */
    int cancel_checkCount(@Param("nohinkahi_joho_id") String nohinkahi_joho_id); 
    
    /**
     * 受注取消・実行メソッド
     * 
     * @param param パラメータ
     */
    int cancelOrder(CancelReturnOrderRequestParameter param); 
    
    /**
     * 返品・納品可否判断結果確認メソッド
     * 
     * @param nohinkahi_joho_id 納品可否判断情報内部ID
     */
    int return_checkKekka(@Param("nohinkahi_joho_id") String nohinkahi_joho_id); 
    
    /**
     * 返品・販売数確認メソッド
     * 
     * @param param パラメータ
     */
    int return_checkNum(CancelReturnOrderRequestParameter param); 
    
    /**
     * 返品・実行メソッド
     * 
     * @param param パラメータ
     */
    int returnOrder(CancelReturnOrderRequestParameter param); 
    
}
