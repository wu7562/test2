package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.model.DeliveryRequestListRequestParameter;
import com.collaboportal.spnohin.model.DeliveryRequestListResponseBody;
import com.collaboportal.spnohin.service.DeliveryRequestListService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Validated
public class DeliveryRequestListController {

    private final DeliveryRequestListService service;

    public DeliveryRequestListController(DeliveryRequestListService service) {
        this.service = service;
    }

    /**
     * 納品可否依頼一覧 取得
     * @param param 検索条件（ページング/各種フィルタ）
     * @return 納品可否依頼一覧レスポンス
     */
    @GetMapping("/deliveryRequest_search")
    public ResponseEntity<DeliveryRequestListResponseBody> getDeliveryRequestList(
            @Validated DeliveryRequestListRequestParameter param
    ) {
        
        DeliveryRequestListResponseBody body = service.getDeliveryRequestList(param);

       // 総件数
        int total = body.getAll_su();

       // ---- offset / limit の設定 ----
        int offset = param.getOffset();
        int limit = param.getLimit();

        // 開始行
        int sta_row = offset;

        // 終了行（最終件数を超えないように調整）
        int end_row = Math.min(offset + limit - 1, Math.max(total - 1, 0));

        // -------------------------------
        // 開始行・終了行を付与したレスポンスを生成
        // -------------------------------
        DeliveryRequestListResponseBody withRange =
                new DeliveryRequestListResponseBody(body.getSp_nohin(), total, sta_row, end_row);

        return ResponseEntity.ok(withRange);
    }
}
