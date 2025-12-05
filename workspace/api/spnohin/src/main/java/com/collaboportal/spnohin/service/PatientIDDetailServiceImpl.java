package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.collaboportal.spnohin.entity.PatientIDDetail;
import com.collaboportal.spnohin.model.PatientIDDetailRequestParameter;
import com.collaboportal.spnohin.repository.PatientIDDetailMapper;

@Service
public class PatientIDDetailServiceImpl implements PatientIDDetailService {

    public final PatientIDDetailMapper patientIDDetailMapper;

    public PatientIDDetailServiceImpl(PatientIDDetailMapper patientIDDetailMapper) {
        this.patientIDDetailMapper = patientIDDetailMapper;
    }

    /*
	 * 患者ID情報詳細表示メソッド
	 * 
	 * @param param 患者ID情報詳細検索パラメータ 
	 * @return PatientIDDetail 患者ID情報詳細
	 */
    @Override
    public PatientIDDetail getPatientIDDetail(PatientIDDetailRequestParameter param) {

        /** クエリ実行、患者ID情報詳細を取得、0件ハンドリング */
        List<PatientIDDetail> result = patientIDDetailMapper.getPatientIDDetail(param).handleNotFound();

        /** 1件のみ返ってくるはずなので、get(0) */
        return result.get(0);
    }

}