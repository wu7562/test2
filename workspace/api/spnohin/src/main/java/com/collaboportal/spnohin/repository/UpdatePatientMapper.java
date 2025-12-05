package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import com.collaboportal.spnohin.model.UpdatePatientRequestParameter;

import java.util.Map;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UpdatePatientMapper {

    /** 
     * 患者ID情報更新メソッド
     * 
     * @param param 患者ID情報更新パラメータ
     */
    int updatePatient(UpdatePatientRequestParameter param);

    /**
     * SP企画マスタから有効期間を取得
     * @param kikaku_id 企画ID
     * @return 有効期間（開始日、終了日）のMap
     */
    Map<String, Object> selectKikakuYukokikan(@Param("kikaku_id") String kikaku_id);
}
