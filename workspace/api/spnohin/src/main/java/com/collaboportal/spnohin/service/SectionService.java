package com.collaboportal.spnohin.service;

import java.util.List;

import com.collaboportal.spnohin.entity.Section;
import com.collaboportal.spnohin.model.SectionRequestParameter;

public interface SectionService {

    /*
	 * 課一覧取得メソッド
	 * 
	 * @param param 課一覧検索パラメータ
	 * 
	 * @return List<Section> 課情報
	 */
    List<Section> getSections(SectionRequestParameter param);
    
}
