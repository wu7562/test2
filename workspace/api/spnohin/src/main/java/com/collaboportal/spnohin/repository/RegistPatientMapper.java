package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.model.CheckPatientRequestParameter;
import com.collaboportal.spnohin.model.RegistPatientRequestParameter;

import java.util.Map;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RegistPatientMapper {

    /**
     * 患者ID重複確認メソッド
     * 
     * @param param 患者ID重複確認パラメータ
     */
    int checkPatient(CheckPatientRequestParameter param); 

    /**
     * 患者ID情報登録メソッド
     * 
     * @param param 患者ID情報登録パラメータ
     */
    int registPatient(RegistPatientRequestParameter param);

    /**
     * SP企画マスタから有効期間を取得
     * @param kikaku_id 企画ID
     * @return 有効期間（開始日、終了日）のMap
     */
    Map<String, Object> selectKikakuYukokikan(@Param("kikaku_id") String kikaku_id);
} 