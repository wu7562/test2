package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.collaboportal.spnohin.model.AssigneesRequestParameter;
import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.entity.Assignees;
import com.collaboportal.spnohin.repository.AssigneesMapper;

@Primary
@Service
public class AssigneesServiceImpl implements AssigneesService {

	private final AssigneesMapper mapper;

	public AssigneesServiceImpl(AssigneesMapper mapper) {
		this.mapper = mapper;
	}

	/*
	 * 担当者一覧取得
	 * 
	 * @param param 担当者一覧検索パラメータ
	 * 
	 * @return List<Assignees> 担当者情報
	 */
	@Override
	public List<Assignees> getAssignees(AssigneesRequestParameter param) {
		List<Assignees> Assignees = mapper.getAssignees(param);
		// クエリの取得件数が0件の場合
        if(Assignees == null || Assignees.isEmpty()){
            throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
        }
		return Assignees;
	}
}
