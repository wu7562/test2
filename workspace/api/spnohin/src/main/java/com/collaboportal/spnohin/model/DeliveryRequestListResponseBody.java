package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.DeliveryRequestListSearchResult;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 納品可否依頼一覧 レスポンスModelクラスです.
 */
@Getter
@NoArgsConstructor
public class DeliveryRequestListResponseBody extends BaseResponseBody {

    /** 納品可否判断情報（一覧明細のリスト） */
    private List<Row> sp_nohin;

    /** 総件数 */
    private int all_su;

    /** 開始行 */
    private Integer sta_row;

    /** 終了行 */
    private Integer end_row;

    /** 成功時 */
    public DeliveryRequestListResponseBody(List<Row> sp_nohin, int all_su, int sta_row, int end_row) {
    this.sp_nohin = sp_nohin;
    this.all_su = all_su;
    this.sta_row = sta_row;
    this.end_row = end_row;
    }
    /**
     * 成功時（開始行・終了行なし）
     */
    public DeliveryRequestListResponseBody(List<Row> sp_nohin, int all_su) {
        this.sp_nohin = sp_nohin;
        this.all_su = all_su;
        this.sta_row = null;
        this.end_row = null;
    }
    /**
     * エラー時用コンストラクタ
     *
     * @param nbErrCod エラーコード
     * @param errMsg   エラーメッセージ
     * @param errLevel エラーレベル
     * @param sp_nohin 明細リスト
     */
    public DeliveryRequestListResponseBody(String nbErrCod, String errMsg, String errLevel, List<Row> sp_nohin) {
        super(nbErrCod, errMsg, errLevel); 
        this.sp_nohin = sp_nohin;
    }

    /**
     * レスポンス明細
     */
    @Getter
    @AllArgsConstructor
    public static class Row {

        /** 納品可否判断情報内部ID */
        private final String nohinkahi_joho_id;
        /** 患者ID */
        private final String knjjh_id;
        /** 企画名 */
        private final String kikaku_mei;
        /**納品可否判断結果コード (0:依頼, 1:納品可, 2:差し戻し, 3:削除)*/
        private final Integer nohin_kahi_cd;
        /** 納品可否判断結果 (0:依頼,1:納品可,2:差し戻し, 3:削除) */
        private final String nohin_kahi;
        /** 登録日時（yyyy/MM/dd） */
        private final String trk_ymd;
        /** 処方元医療機関名 */
        private final String shoho_moto_iryokikan_mei;
        /** 診療科名 */
        private final String shinryoka_mei;
        /** 医師名 */
        private final String ishi_mei;
        /** 製品名 */
        private final String seihin_mei;
        /** 規格／容量 */
        private final String kikaku_yoryo;
        /** 注文数 */
        private final Integer toyo_vial_count;
        /** 納品予定日(希望納期)（yyyy/MM/dd） */
        private final String kibo_shoho_yotei_ymd;
        /** 納品先施設名 */
        private final String tok_ryk_mei_kj;
        /** スズケン支店・担当者名 */
        private final String shiten_tanto_mei;
        /** 電話番号 */
        private final String tok_tel_no;
        /** FAX番号 */
        private final String tok_fax_no;

        /**
         * エンティティからレスポンス明細を生成します.
         *
         * @param e エンティティ（DB検索結果）
         * @return {@link Row}
         */
        public static Row of(DeliveryRequestListSearchResult e) {
            return new Row(
                e.getNohinkahi_joho_id(),                 // 納品可否判断情報内部ID
                e.getKnjjh_id(),                          // 患者ID
                e.getKikaku_mei(),                        // 企画名
                e.getNohin_kahi_cd(),                     // 納品可否判断結果コード
                e.getNohin_kahi(),                        // 納品可否判断結果
                e.getTrk_ymd(),                           // 依頼日
                e.getShoho_moto_iryokikan_name(),         // 処方元医療機関名
                e.getShinryoka_mei(),                     // 診療科名
                e.getIshi_mei(),                          // 医師名
                e.getSeihin_mei(),                        // 製品名
                e.getKikaku_yoryo(),                      // 規格／容量
                e.getToyo_vial_count(),                   // 注文数
                e.getKibo_shoho_yotei_ymd(),              // 納品予定日
                e.getTok_ryk_mei_kj(),                    // 納品先施設名
                e.getShiten_tanto_mei(),                  // スズケン支店・担当者名
                e.getTok_tel_no(),                        // 電話番号
                e.getTok_fax_no()                         // FAX番号
            );
        }
    }
}
