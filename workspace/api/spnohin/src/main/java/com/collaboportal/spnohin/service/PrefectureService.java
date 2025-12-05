package com.collaboportal.spnohin.service;

import java.util.List;

import com.collaboportal.spnohin.entity.Prefecture;

public interface PrefectureService {

	/**
     * 都道府県一覧取得メソッド
     * 
     * @return 都道府県一覧のリスト
     */
	List<Prefecture> getPrefecture();
}
