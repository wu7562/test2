package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.model.DeletePatientRequestParameter;
import com.collaboportal.spnohin.repository.DeletePatientMapper;

@Transactional
@Service
public class DeletePatientServiceImpl implements DeletePatientService {

    public final DeletePatientMapper deletePatientMapper;

    public DeletePatientServiceImpl(DeletePatientMapper deletePatientMapper) {
        this.deletePatientMapper = deletePatientMapper;
    }
    /** 
     * 患者ID情報削除メソッド
     * 
     * @param param 患者ID情報削除パラメータ
     */
    @Override
    public void deletePatient(DeletePatientRequestParameter param) {

        /** クエリを実行し患者ＩＤ情報を削除(論理削除)、戻り値を受け取る */
        int deletecnt = deletePatientMapper.deletePatient(param);
        
        /** updatecnt == 0、すなわち更新できなかった場合にシステムエラーコードを投げる */
        if(deletecnt == 0) {
            throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
        }
    }
}
