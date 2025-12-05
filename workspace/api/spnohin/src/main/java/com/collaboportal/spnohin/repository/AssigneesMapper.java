package com.collaboportal.spnohin.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.Assignees;
import com.collaboportal.spnohin.model.AssigneesRequestParameter;

@Mapper
public interface AssigneesMapper {

	/*
	 * 担当者一覧検索
	 * 
	 * @param param 担当者一覧検索パラメータ
	 * 
	 * @return List<Assignees> 担当者情報
	 */
	List<Assignees> getAssignees(AssigneesRequestParameter param);
	
}
