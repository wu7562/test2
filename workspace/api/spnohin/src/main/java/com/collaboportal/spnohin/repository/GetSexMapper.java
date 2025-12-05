package com.collaboportal.spnohin.repository;

import com.collaboportal.common.utils.CList;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.GetSex;

@Mapper
public interface GetSexMapper {

     /**
      * 性別取得
      *
      * @return 性別一覧
      */
     CList<GetSex> getGetSex();
}
