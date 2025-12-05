package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.ReturnCancel_Init;
import com.collaboportal.spnohin.model.ReturnCancel_InitRequestParameter;

@Mapper
public interface ReturnCancel_InitMapper {

     /**
      * 共通・依頼情報を取得
      * 
      * @param param パラメータ
      *
      * @return ReturnCancel_InitResult マッピング用レスポンスボディ
      */

     CList<ReturnCancel_Init> irai_inf(@Param("param") ReturnCancel_InitRequestParameter param,
               @Param("shozokulist") String shozokucdlist);

     /**
      * 共通・販売実績を取得
      * 
      * @param param パラメータ
      *
      * @return ReturnCancel_InitResult マッピング用レスポンスボディ
      */

     CList<ReturnCancel_Init> hanbai_inf(@Param("param") ReturnCancel_InitRequestParameter param,
               @Param("shozokulist") String shozokucdlist);

}
