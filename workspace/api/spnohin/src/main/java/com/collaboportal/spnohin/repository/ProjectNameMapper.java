package com.collaboportal.spnohin.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.ProjectName;

@Mapper
public interface ProjectNameMapper {

     /**
      * 企画名一覧取得メソッド
      * 
      * @return 企画名一覧のリスト
      */
     List<ProjectName> getProjectName();

}
