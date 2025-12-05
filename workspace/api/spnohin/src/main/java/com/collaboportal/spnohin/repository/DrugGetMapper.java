package com.collaboportal.spnohin.repository;

import com.collaboportal.common.utils.CList;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.DrugGet;
import com.collaboportal.spnohin.model.DrugGetRequestParameter;

@Mapper
public interface DrugGetMapper {

     /**
      * 薬剤名・規格/容量取得
      * 
      * @param param 薬剤・規格容量一覧パラメータ
      *
      * @return List<DrugGet> 薬剤・規格容量情報
      */
     CList<DrugGet> getDrugGets(DrugGetRequestParameter param);
}
