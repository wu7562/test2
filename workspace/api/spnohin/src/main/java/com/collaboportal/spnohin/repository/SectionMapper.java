package com.collaboportal.spnohin.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.Section;
import com.collaboportal.spnohin.model.SectionRequestParameter;

@Mapper
public interface SectionMapper {

	/*
	 * 課一覧取得メソッド
	 * 
	 * @param param 課一覧検索パラメータ 
	 * @return List<Section> 課情報
	 */
	List<Section> getSections(SectionRequestParameter param);
	
}
