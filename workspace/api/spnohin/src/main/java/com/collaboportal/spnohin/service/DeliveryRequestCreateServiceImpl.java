package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.DeliveryRequestCreateRequestParameter;
import com.collaboportal.spnohin.repository.DeliveryRequestCreateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DeliveryRequestCreateServiceImpl implements DeliveryRequestCreateService {

    private final DeliveryRequestCreateMapper mapper;

    /**
     * 納品可否依頼の登録処理
     *
     * @param param 登録入力パラメータ
     * @return BaseResponseBody 処理結果（正常時はエラーコードなし）
     * @throws CommonException 入力不備・存在しない関連情報・システム異常時
     */
    @Override
    @Transactional
    public void createDeliveryRequest(DeliveryRequestCreateRequestParameter param) {

        // ===== 1. 患者存在チェック =====
        int patientCount = mapper.countPatientExists(param.getKikaku_id(), param.getKnjjh_id());
        if (patientCount == 0) {
            throw new CommonException(InternalErrorCode.PATIENT_ID_NOT_FOUND_FOR_PATIENT_ERROR);
        }

        // ===== 1.5. 企画IDの有効期限チェック =====
        Map<String, Object> yukokikan = mapper.selectKikakuYukokikan(param.getKikaku_id());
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

        // ===== 2. 投与バイアル数チェック =====
        if (param.getToyo_vial_count() != null && param.getToyo_vial_count() < 1) {
            throw new CommonException(InternalErrorCode.VALIDATION_ERROR);
        }

        // ===== 3. 得意先チェック =====
        /* 3.1 得意先マスタから正式名〈上段／下段〉を取得 */
        Map<String, String> tok = mapper.selectTokuiSakiNames(param.getTok_cod());
        if (tok == null) {
            /* 0件の場合はエラーコードを返す */
            throw new CommonException(InternalErrorCode.TOK_COD_NOT_FOUND_ERROR);
        }
        /* 3.2 Service 側で得意先略名（漢字）を取得 */
        String tok_ryk_mei_kj = tok.get("I_TOK_RYK_MEI_KJ");

        // ===== 4. 納品可否判定結果の設定 =====
        int kekka = 0; // デフォルト: 未判断(0)

        /* 4.1 SP企画マスタから「納品可否判定自動フラグ（2回目）」を取得 */
        String autoFlag = mapper.selectNohinkahiAutoFlag(param.getKikaku_id());

        /* 4.2 判定ロジック */
        if ("1".equals(autoFlag)) { /* 自動判定あり */
            if ("2".equals(param.getShokai_or_nikaime_kbn())) {
                kekka = 1; /* 2回目以降 → 納品可 */
            } else {
                kekka = 0; /* 初回 → 未判断 */
            }
        } else {
            kekka = 0; /* 自動判定なし → 未判断 */
        }
        param.setNohin_kahi_handan_kekka(kekka);

        // ===== INSERT（VALUESで登録） =====
        // 登録が0件の場合、システムエラーとして処理する
        int insertedCount = mapper.insert(param, tok_ryk_mei_kj);
        if (insertedCount == 0) {
            throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
        }
    }
}