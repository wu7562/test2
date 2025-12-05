package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.common.jwt.config.resolver.KikakuID;
import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.spnohin.model.UpdatePatientRequestParameter;
import com.collaboportal.spnohin.service.UpdatePatientService;

import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

import com.collaboportal.common.model.BaseResponseBody;

@RestController
@RequestMapping("/api")
public class UpdatePatientController {

    private final UpdatePatientService updatePatientService;

    public UpdatePatientController(@Valid UpdatePatientService updatePatientService) {
        this.updatePatientService = updatePatientService;
    }

    /** 
     * 患者ID情報更新メソッド
     * 
     * @param param 患者ID情報更新パラメータ
     * 
     * @return BasePatientResponseBody レスポンスボディ
     */
    @PostMapping("/patientID_update")
    public BaseResponseBody registPatient(@Valid @RequestBody UpdatePatientRequestParameter param,
        @KikakuID String kkkid, @UserId String userid) {

		/** JWTを利用し企画IDとユーザIDを取得する */
        param.setKkk_id(kkkid);
        param.setUser_id(userid);

        /** サービスを呼び出す */
        updatePatientService.updatePatient(param);
        
        return new BaseResponseBody();
    }
}
