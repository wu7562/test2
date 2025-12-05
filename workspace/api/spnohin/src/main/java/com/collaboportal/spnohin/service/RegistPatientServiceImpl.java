package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.collaboportal.common.exception.CommonException;
import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.spnohin.model.CheckPatientRequestParameter;
import com.collaboportal.spnohin.model.RegistPatientRequestParameter;
import com.collaboportal.spnohin.repository.RegistPatientMapper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Transactional
@Service
public class RegistPatientServiceImpl implements RegistPatientService {

    private final RegistPatientMapper registPatientMapper;

    public RegistPatientServiceImpl(RegistPatientMapper registPatientMapper) {
        this.registPatientMapper = registPatientMapper;
    }

    /**
     * 患者ID情報登録メソッド
     * 
     * @param param 患者ID情報登録パラメータ
     */
    @Override
    public void registPatient(RegistPatientRequestParameter param) {

        /** 入力チェック 患者IDと企画IDの重複を確認する */
        CheckPatientRequestParameter checkPatientParam = new CheckPatientRequestParameter(param.getKnjjh_id(), param.getKkk_id());
        int cnt = registPatientMapper.checkPatient(checkPatientParam);

        /** cnt >= 1、すなわち既存の患者ID、企画IDと登録する患者ID、企画IDの重複があった場合にエラーを投げる */
        if(cnt >= 1) {
            throw new CommonException(InternalErrorCode.PATIENT_ID_DUPLICATE_ERROR);
        }

        // ===== 規格有効期限チェック =====
        Map<String, Object> yukokikan = registPatientMapper.selectKikakuYukokikan(param.getKkk_id());
        if (yukokikan != null) {
            Object begYmdObj = yukokikan.get("I_BEG_YMDDATETIME");
            Object endYmdObj = yukokikan.get("I_END_YMDDATETIME");

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String currentDate = sdf.format(new Date());

            // 開始日チェック
            if (begYmdObj instanceof Date) {
                String begYmd = sdf.format(begYmdObj);
                if (currentDate.compareTo(begYmd) < 0) {
                    // 開始日が未来
                    throw new CommonException(InternalErrorCode.KIKAKU_EXPIRED_ERROR);
                }
            }

            // 終了日チェック
            if (endYmdObj instanceof Date) {
                String endYmd = sdf.format(endYmdObj);
                if (currentDate.compareTo(endYmd) > 0) {
                    // 終了日が過去
                    throw new CommonException(InternalErrorCode.KIKAKU_EXPIRED_ERROR);
                }
            }
        }

        /** 重複がないことを確認したらクエリを実行し患者ID情報を登録、戻り値を受け取る */
        int registcnt = registPatientMapper.registPatient(param);

        /** registcnt == 0、すなわち登録できなかった場合にサーバーエラーを投げる */
        if(registcnt == 0) {
            throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
        }
        
    }
}
