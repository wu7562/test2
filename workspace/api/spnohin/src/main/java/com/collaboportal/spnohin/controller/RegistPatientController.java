package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.common.jwt.config.resolver.KikakuID;
import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.spnohin.model.RegistPatientRequestParameter;
import com.collaboportal.spnohin.service.RegistPatientService;

import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

import com.collaboportal.common.model.BaseResponseBody;

@RestController
@RequestMapping("/api")
public class RegistPatientController {

    private final RegistPatientService registPatientService;

    public RegistPatientController(@Valid RegistPatientService registPatientService) {
        this.registPatientService = registPatientService;
    }

    /** 
     * 患者ID情報登録メソッド
     * 
     * @param param 患者ID情報登録パラメータ
     * 
     * @return BaseResponseBody レスポンスボディ
     */
    @PostMapping("/patientID_register")
    public BaseResponseBody registPatient(@RequestBody @Valid RegistPatientRequestParameter param,
        @KikakuID String kkkid, @UserId String userid) {

		/** JWTを利用し企画IDとユーザIDを取得する */
        param.setKkk_id(kkkid);
        param.setUser_id(userid);

        /** サービスを呼び出す */
        registPatientService.registPatient(param);

        return new BaseResponseBody();
    }
}
