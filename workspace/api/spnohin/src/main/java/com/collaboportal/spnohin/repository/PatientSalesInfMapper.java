package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import com.collaboportal.spnohin.entity.PatientSalesInf;
//import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

//import com.collaboportal.spnohin.entity.PatientSalesInf;
import com.collaboportal.spnohin.model.PatientSalesInfRequestParameter;
import com.collaboportal.common.utils.CList;

@Mapper
public interface PatientSalesInfMapper {

     /**
      * 患者ID入力画面にて販売実績を初期表示
      * 
      * @param param パラメータ
      *
      * @return CList<PatientSalesInf> マッピング用レスポンスボディ
      */
     CList<PatientSalesInf> getPatientSalesInf(@Param("param") PatientSalesInfRequestParameter param,
               @Param("shozokulist") String shozokucdlist);

}
