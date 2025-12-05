package com.collaboportal.spnohin.entity;

import lombok.Data;

/**
 * 納品可否依頼一覧 検索結果エンティティ
 */
@Data
public class DeliveryRequestListSearchResult {
    
    /** 総件数（フィルタ適用後の全体件数） */
    private Integer all_su;
    
    /** 検索条件に一致する総件数（ページング前の全体件数） */
    private Integer total_count;

    /** 内部エラーコード */
    private String nb_err_cod;

    /** エラーメッセージ */
    private String err_msg;

    /** エラーメッセージレベル */
    private String err_level;

    /** 納品可否判断情報内部ID */
    private String nohinkahi_joho_id;

    /** 患者ID */
    private String knjjh_id;

    /** 企画名 */
    private String kikaku_mei;

    /**納品可否判断結果コード (0:依頼, 1:納品可, 2:差し戻し,3:削除)*/
    private Integer nohin_kahi_cd;

    /** 納品可否判断結果 (0:依頼, 1:納品可, 2:差し戻し,3:削除) */
    private  String nohin_kahi;

    /** 依頼日 */
    private String trk_ymd;

    /** 処方元医療機関名 */
    private String shoho_moto_iryokikan_name;

    /** 診療科名 */
    private String shinryoka_mei;

    /** 医師名 */
    private String ishi_mei;

    /** 製品名 */
    private String seihin_mei;

    /** 規格／容量 */
    private String kikaku_yoryo;

    /** 注文数 */
    private Integer toyo_vial_count;

    /** 納品予定日(希望納期) */
    private String kibo_shoho_yotei_ymd;

    /** 納品先施設名 */
    private String tok_ryk_mei_kj;

    /** スズケン支店・担当者名 */
    private String shiten_tanto_mei;

    /** 電話番号 */
    private String tok_tel_no;

    /** FAX番号 */
    private String tok_fax_no;
}
