package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.common.jwt.config.resolver.KikakuID;
import com.collaboportal.spnohin.entity.PatientIDDetail;
import com.collaboportal.spnohin.model.PatientIDDetailResponseBody;
import com.collaboportal.spnohin.model.PatientIDDetailRequestParameter;
import com.collaboportal.spnohin.service.PatientIDDetailService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class PatientIDDetailController {

    private final PatientIDDetailService patientIDDetailService;

    public PatientIDDetailController(PatientIDDetailService patientIDDetailService) {
        this.patientIDDetailService = patientIDDetailService;
    }

    /**
     * 患者ID情報詳細表示メソッド
     * @param param 患者ID情報詳細検索パラメータ
     * @param kkkId @KikakuIDアノテーションによりJWTから自動的に注入される企画ID
     * @return PatientIDDetailResponseBody レスポンスボディ
     */
	@GetMapping("/patientID_init")
    public PatientIDDetailResponseBody getPatientIDDetail(@Valid PatientIDDetailRequestParameter param, @KikakuID String kkkId) {

        param.setKkk_id(kkkId);

        /** サービスを呼び出す */
        PatientIDDetail result = patientIDDetailService.getPatientIDDetail(param);

        return new PatientIDDetailResponseBody(result);

    }
}
