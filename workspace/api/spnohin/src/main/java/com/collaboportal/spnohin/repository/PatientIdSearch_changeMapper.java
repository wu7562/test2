package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.PatientIdSearch_change;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.model.PatientIdSearch_changeRequestParameter;

@Mapper
public interface PatientIdSearch_changeMapper {

     /**
      * 患者ID検索_前回判定状況
      * 
      * @param param 患者ID検索_前回判定状況パラメータ
      * 
      * @return PatientIdSearc_changehResult マッピング用レスポンスボディ
      */
     CList<PatientIdSearch_change> getPatientIdSearch_change(PatientIdSearch_changeRequestParameter param);
}