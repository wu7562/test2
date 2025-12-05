package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.model.UpdatePatientRequestParameter;
import com.collaboportal.spnohin.repository.UpdatePatientMapper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Transactional
@Service
public class UpdatePatientServiceImpl implements UpdatePatientService {

    public final UpdatePatientMapper updatePatientMapper;

    public UpdatePatientServiceImpl(UpdatePatientMapper updatePatientMapper) {
        this.updatePatientMapper = updatePatientMapper;
    }

    /** 
     * 患者ID情報更新メソッド
     * 
     * @param param 患者ID情報更新パラメータ
     */
    @Override
    public void updatePatient(UpdatePatientRequestParameter param) {

        // ===== 規格有効期限チェック =====
        Map<String, Object> yukokikan = updatePatientMapper.selectKikakuYukokikan(param.getKkk_id());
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

        /** クエリを実行し患者ID情報を更新、戻り値を受け取る */
        int updatecnt = updatePatientMapper.updatePatient(param);

        /** updatecnt == 0、すなわち更新できなかった場合にサーバーエラーを投げる */
        if(updatecnt == 0) {
            throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
        }
        
    }
}
