package com.collaboportal.spnohin.service;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientSalesInf;
import com.collaboportal.spnohin.model.PatientSalesInfRequestParameter;
import lombok.Getter;

public interface PatientSalesInfService {

    /**
     * nabu_idが設定されていることを通知するための専用例外
     */
    @Getter
    class NabuIdFoundException extends RuntimeException {
        private final String nabuId;

        public NabuIdFoundException(String nabuId) {
            this.nabuId = nabuId;
        }
    }

    /**
     * 患者ID入力画面にて販売実績を初期表示
     * 
     */
    CList<PatientSalesInf> getPatientSalesInf(PatientSalesInfRequestParameter param);
}
