package com.collaboportal.spnohin.service;

import java.util.List;

import com.collaboportal.spnohin.entity.ProjectName;

public interface ProjectNameService {

     /**
      * 企画名一覧取得メソッド
      * 
      * @return 企画名一覧のリスト
      */
     List<ProjectName> getProjectName();
}
