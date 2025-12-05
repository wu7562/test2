package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.DecideDeliveryRequestParameter;
import com.collaboportal.spnohin.repository.DecideDeliveryRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.common.model.BaseResponseBody;

@Service
@RequiredArgsConstructor
public class DecideDeliveryRequestServiceImpl implements DecideDeliveryRequestService {

    private final DecideDeliveryRequestMapper mapper;

    /**
     * 納品可否判断決定メソッド（納品可／差し戻し）
   
     * @param param 納品可否判断入力パラメータ（内部情報ID、判定結果、連絡内容、ユーザーID）
     * @return  処理結果
     * @throws CommonException システム異常時
     */
    @Override
    @Transactional
    public BaseResponseBody decideDeliveryRequest(DecideDeliveryRequestParameter param) {

        // ===== 1. UPDATE 実行 =====
        int updated = mapper.updateDecision(
                param.getNohinkahi_joho_id(),
                param.getNohin_kahi_handan_kekka(),
                param.getIraisakiheno_renraku(),
                param.getUser_id()
        );
        // ===== 2. 結果判定 =====
        if (updated == 0) {
            // 対象レコードなし
            throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
        }
        // ===== 3. 正常応答 =====
        return new BaseResponseBody();
    }
}
