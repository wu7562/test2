package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.UpdateDeliveryRequestRequestParameter;
import com.collaboportal.spnohin.repository.UpdateDeliveryRequestMapper;
import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.repository.DeliveryRequestCreateMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class UpdateDeliveryRequestServiceImpl implements UpdateDeliveryRequestService {

    private final UpdateDeliveryRequestMapper updateMapper;
    private final DeliveryRequestCreateMapper createMapper;

    /**
     * 納品可否依頼情報の更新処理を実行する
     *
     * @param param 更新入力パラメータ（患者情報、注文数、得意先コードなど）
     * @return 処理結果（BaseResponseBody）
     */
    @Override
    @Transactional
    public void updateDeliveryRequest(UpdateDeliveryRequestRequestParameter param) {

        // ===== 1. 注文数チェック =====
        if (param.getToyo_vial_count() == null || param.getToyo_vial_count() < 1) {
            throw new CommonException(InternalErrorCode.VALIDATION_ERROR);
        }

        // ===== 2. 得意先チェック =====
        /* 2.1 得意先マスタから正式名〈上段／下段〉を取得 */
        Map<String, String> tok = createMapper.selectTokuiSakiNames(param.getTok_cod());
        if (tok == null) {
            /* 0件の場合はエラーコードを返す */
            throw new CommonException(InternalErrorCode.TOK_COD_NOT_FOUND_ERROR);
        }

        /* 2.2 Service 側で得意先略名（漢字）を取得 */
        String tok_ryk_mei_kj = tok.get("I_TOK_RYK_MEI_KJ");

        // ===== 3. DB更新実行 =====
        // 更新結果が0件の場合、更新対象が見つからないためエラーとする
        int updatedCount = updateMapper.update(param, tok_ryk_mei_kj);
        if (updatedCount == 0) {
            throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
        }
    }
}