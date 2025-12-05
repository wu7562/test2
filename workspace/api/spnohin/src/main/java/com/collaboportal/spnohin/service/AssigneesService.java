package com.collaboportal.spnohin.service;

import java.util.List;

import com.collaboportal.spnohin.entity.Assignees;
import com.collaboportal.spnohin.model.AssigneesRequestParameter;

public interface AssigneesService {

    /*
	 * 担当者一覧検索
	 * 
	 * @param param 担当者一覧検索パラメータ
	 * 
	 * @return List<Assignees> 担当者情報
	 */
    List<Assignees> getAssignees(AssigneesRequestParameter param);
    
}
