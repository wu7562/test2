package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.collaboportal.spnohin.model.SectionRequestParameter;
import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.entity.Section;
import com.collaboportal.spnohin.repository.SectionMapper;

@Primary
@Service
public class SectionServiceImpl implements SectionService {

	private final SectionMapper sectionMapper;

	public SectionServiceImpl(SectionMapper sectionMapper) {
		this.sectionMapper = sectionMapper;
	}

	/*
	 * 課一覧取得メソッド
	 * 
	 * @param param 課一覧検索パラメータ
	 * @return List<Section> 課情報
	 */
	@Override
	public List<Section> getSections(SectionRequestParameter param) {
		List<Section> sections = sectionMapper.getSections(param);
		// クエリの取得件数が0件の場合
        if(sections == null || sections.isEmpty()){
            throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
        }
		
		return sections;
	}
}
