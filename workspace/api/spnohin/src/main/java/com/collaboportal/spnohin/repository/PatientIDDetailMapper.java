package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientIDDetail;
import com.collaboportal.spnohin.model.PatientIDDetailRequestParameter;

@Mapper
public interface PatientIDDetailMapper {

    /*
	 * 患者ID情報詳細表示メソッド
	 * 
	 * @param param 患者ID情報詳細検索パラメータ 
	 * @return CList<PatientIDDetail> 患者ID情報詳細
	 */
    CList<PatientIDDetail> getPatientIDDetail(PatientIDDetailRequestParameter param);
}
