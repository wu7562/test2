package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.entity.ProjectName;
import com.collaboportal.spnohin.repository.ProjectNameMapper;

@Primary
@Service
public class ProjectNameServiceImpl implements ProjectNameService {

	private final ProjectNameMapper projectNameMapper;

	public ProjectNameServiceImpl(ProjectNameMapper projectNameMapper) {
		this.projectNameMapper = projectNameMapper;
	}

	/**
	 * 企画名一覧取得メソッド
	 * 
	 * @return 企画名一覧のリスト
	 */
	@Override
	public List<ProjectName> getProjectName() {
		List<ProjectName> projectName = projectNameMapper.getProjectName();
		// クエリの取得件数が0件の場合
		if (projectName == null || projectName.size() == 0) {
			throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
		}

		return projectName;
	}
}
