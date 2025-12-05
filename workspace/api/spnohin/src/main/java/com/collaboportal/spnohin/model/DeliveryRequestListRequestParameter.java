package com.collaboportal.spnohin.model;

import com.collaboportal.common.utils.BaseRequestParameter;
import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * 納品可否依頼一覧 検索リクエスト
 */
@Getter
@Setter
@lombok.NoArgsConstructor   
public class DeliveryRequestListRequestParameter extends BaseRequestParameter {

    /** 患者ID（半角英数_- のみ） */
    private String knjjh_id;

    /** 納品可否判断結果_依頼（0/1）※未判定チェック=1、それ以外=0/未指定 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String nohin_kahi_handan_kekka_irai;

    /** 納品可否判断結果_納品可（0/1）※納品可チェック=1、それ以外=0/未指定 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String nohin_kahi_handan_kekka_nouhinka;

    /** 納品可否判断結果_差し戻し（0/1）※差し戻しチェック=1、それ以外=0/未指定 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String nohin_kahi_handan_kekka_sashimodoshi;

    /** 納品可否判断結果_削除（0/1）※差し戻しチェック=1、それ以外=0/未指定 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String nohin_kahi_handan_kekka_sakujo;

    /** 企画ID（完全一致、全半角英数_- のみ） */
    private String kikaku_id;

    /** 依頼開始日（yyyy/MM/dd） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String irai_kaishi_ymd;

    /** 依頼終了日（yyyy/MM/dd） */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String irai_shuryo_ymd;

    /**
     * 全フィールドを初期化するコンストラクタ
     */
    public DeliveryRequestListRequestParameter(
            Integer limit,
            Integer offset,
            String knjh_id,
            String nouhin_kahi_handan_kekka_irai,
            String nouhin_kahi_handan_kekka_nouhinka,
            String nouhin_kahi_handan_kekka_sashimodoshi,
            String nouhin_kahi_handan_kekka_sakujo,
            String kikaku_id,
            String irai_kaishi_ymd,
            String irai_shuryo_ymd) {
        this.limit = limit;
        this.offset = offset;
        this.knjjh_id = knjh_id;
        this.nohin_kahi_handan_kekka_irai = nouhin_kahi_handan_kekka_irai;
        this.nohin_kahi_handan_kekka_nouhinka = nouhin_kahi_handan_kekka_nouhinka;
        this.nohin_kahi_handan_kekka_sashimodoshi = nouhin_kahi_handan_kekka_sashimodoshi;
        this.nohin_kahi_handan_kekka_sakujo = nouhin_kahi_handan_kekka_sakujo;
        this.kikaku_id = kikaku_id;
        this.irai_kaishi_ymd = irai_kaishi_ymd;
        this.irai_shuryo_ymd = irai_shuryo_ymd;
    }
}
