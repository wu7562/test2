package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.entity.Prefecture;
import com.collaboportal.spnohin.repository.PrefectureMapper;

@Service
public class PrefectureServiceImpl implements PrefectureService {

	private final PrefectureMapper prefectureMapper;

	public PrefectureServiceImpl(PrefectureMapper prefectureMapper) {
		this.prefectureMapper = prefectureMapper;
	}

	/**
     * 都道府県一覧取得メソッド
     * 
     * @return 都道府県一覧のリスト
     */
	@Override
	public List<Prefecture> getPrefecture() {
		List<Prefecture> prefecture = prefectureMapper.getPrefecture();

		if(prefecture == null || prefecture.size() == 0) {
			throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
		}

		return prefecture;
	}
}
