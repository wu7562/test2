package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientIDResult;
import com.collaboportal.spnohin.model.PatientIDListRequestParameter;

@Mapper
public interface PatientIDListMapper {

	/*
	 * 患者ID情報一覧検索メソッド
	 * 
	 * @param param 患者ID情報一覧検索パラメータ 
	 * @return CList<PatientIDResult> 患者ID情報一覧+総件数、のリスト（1件のみ取得する）
	 * 
	 */
	CList<PatientIDResult> getPatientIDList(PatientIDListRequestParameter param);	
}
