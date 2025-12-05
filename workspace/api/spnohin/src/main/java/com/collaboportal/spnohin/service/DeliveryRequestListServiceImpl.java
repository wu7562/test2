package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.collaboportal.spnohin.entity.DeliveryRequestListSearchResult;
import com.collaboportal.spnohin.model.DeliveryRequestListRequestParameter;
import com.collaboportal.spnohin.model.DeliveryRequestListResponseBody;

import com.collaboportal.spnohin.repository.DeliveryRequestListMapper; 

import lombok.RequiredArgsConstructor;

/**
 * 納品可否依頼一覧 サービス実装クラス.
 *
 * 仕様:
 * - JWT の requestParameter 等は受け取らない（Security 側で検証済み）
 * - 検索結果 0 件のときは CList#handleNotFound() により 404 を共通でスロー
 * - 正常時は BaseResponseBody デフォルト（nb_err_cod=200）で返却
 */
@Primary
@Service
@RequiredArgsConstructor
public class DeliveryRequestListServiceImpl implements DeliveryRequestListService {

    /** Mapper（DBアクセス） */
    private final DeliveryRequestListMapper mapper;

    /**
     * 検索処理.
     *
     * @param param 検索条件
     * @return レスポンス（ヘッダ＋明細）
     */
    @Override
    @Transactional(readOnly = true)
    public DeliveryRequestListResponseBody getDeliveryRequestList(DeliveryRequestListRequestParameter param) {

        // 0件なら CList#handleNotFound() が 404(NotFound) をスローする
        List<DeliveryRequestListSearchResult> entities = mapper.getDeliveryRequestList(param).handleNotFound();

        // COUNT(*) OVER() の結果は全行同じなので、先頭行から取得
        int total = entities.get(0).getAll_su();
        // Entity → Row 変換
        List<DeliveryRequestListResponseBody.Row> rows = entities.stream()
            .map(DeliveryRequestListResponseBody.Row::of)
            .toList();

        // ---- 開始行・終了行を算出 ----
        int sta_row = param.getOffset();
        int limit = param.getLimit();
        int end_row = Math.min(sta_row + limit - 1, Math.max(total - 1, 0));
        
        // 正常（BaseResponseBody デフォルト：200）
        return new DeliveryRequestListResponseBody(rows, total, sta_row, end_row);
    }
}
