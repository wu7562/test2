package com.collaboportal.spnohin.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.spnohin.entity.Prefecture;

@Mapper
public interface PrefectureMapper {

	/**
     * 都道府県一覧取得メソッド
     * 
     * @return 都道府県一覧のリスト
     */
	List<Prefecture> getPrefecture();
	
}
