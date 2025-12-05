package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.common.jwt.config.resolver.KikakuID;
import com.collaboportal.common.jwt.config.resolver.UserId;
import com.collaboportal.spnohin.model.DeletePatientRequestParameter;
import com.collaboportal.spnohin.service.DeletePatientService;

import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

import com.collaboportal.common.model.BaseResponseBody;

@RestController
@RequestMapping("/api")
public class DeletePatientController {

    private final DeletePatientService deletePatientService;

    public DeletePatientController(@Valid DeletePatientService deletePatientService) {
        this.deletePatientService = deletePatientService;
    }

    /** 
     * 患者ID情報削除メソッド
     * 
     * @param param 患者ID情報削除パラメータ
     * 
     * @return BasePatientResponseBody レスポンスボディ
     */
    @PostMapping("/patientID_delete")
    public BaseResponseBody deletePatient(@Valid @RequestBody DeletePatientRequestParameter param,
        @KikakuID String kkkid, @UserId String userid) {

        /** JWTを利用し企画IDとユーザIDを取得する */
        param.setKkk_id(kkkid);
        param.setUser_id(userid);

        /** サービスを呼び出す */
        deletePatientService.deletePatient(param);

        return new BaseResponseBody();
     }
}
