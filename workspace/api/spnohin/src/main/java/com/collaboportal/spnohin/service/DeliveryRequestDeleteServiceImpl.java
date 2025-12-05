package com.collaboportal.spnohin.service;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.model.DeleteDeliveryRequestParameter;
import com.collaboportal.spnohin.repository.DeliveryRequestDeleteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

/**
 * DeliveryRequestDeleteServiceインターフェースの具体的な実装クラス。
 * 
 * 
 */
@Service
public class DeliveryRequestDeleteServiceImpl implements DeliveryRequestDeleteService {

    @Autowired
    private DeliveryRequestDeleteMapper deleteMapper;

    @Override
    @Transactional
    public void deleteDeliveryRequest(DeleteDeliveryRequestParameter request, String userId) {

        // SQLに渡すためのパラメータをMapにまとめる
        Map<String, Object> params = new HashMap<>();
        params.put("nohinkahi_joho_id", request.getNohinkahi_joho_id());
        params.put("user_id", userId);

        // Mapperを呼び出してDBを更新
        int updatedCount = deleteMapper.deleteDeliveryRequest(params);

        // もし更新件数が0件だった場合（= WHERE句に一致するデータが見つからなかった場合）
        if (updatedCount == 0) {
            // レビュー指摘No.7: エラーハンドリング
            // 汎用的な例外ではなく、プロジェクトで定められた共通例外(CommonException)をスローします。
            // これにより、APIの呼び出し元に、ルール化された一貫性のあるエラーを返すことができます。
            throw new CommonException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
        }
    }
}