package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.PatientIdSearch;
import com.collaboportal.common.utils.CList;
//import com.collaboportal.spnohin.entity.PatientIdSearchdResult;
import com.collaboportal.spnohin.model.PatientIdSearchRequestParameter;

@Mapper
public interface PatientIdSearchMapper {

     /**
      * 患者ID検索
      * 
      * @param param 患者ID検索パラメータ
      *
      * @return PatientIdSearchdResult マッピング用レスポンスボディ
      */
     CList<PatientIdSearch> getPatientIdSearch(PatientIdSearchRequestParameter param);
}
