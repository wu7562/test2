package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.InitCaseInfo;
import com.collaboportal.spnohin.model.InitCaseInfoRequestParameter;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InitCaseInfoMapper {

	/**
	 * 症例情報詳細表示
	 * 
	 * @param param 症例情報詳細表示パラメータ
	 * @return　症例情報詳細表示エンティティ
	 */
	CList<InitCaseInfo> initCaseInfo(
       @Param("param") InitCaseInfoRequestParameter param, 
       @Param("notChangeable") String notChangeable
   );
}
