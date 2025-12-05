package com.collaboportal.spnohin.entity;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

@Getter
@Setter
@NoArgsConstructor
public class InitCaseInfo {

    /** 企画ID */
    private String kikaku_id;

    /** 企画名 */
    private String kikaku_mei;

    /** 患者ID */
    private String knjjh_id;

    /** 処方元医療機関コード */
    private String shoho_moto_iryokikan_code;

    /** 処方元医療機関名 */
    private String shoho_moto_iryokikan_name;

    /** 診療科名 */
    private String shinryoka_mei;

    /** 医師名 */
    private String ishi_mei;

    /** 製品名 */
    private String seihin_mei;

    /** 注文数 */
    private String toyo_vial_count;

    /** 納品日 */
    private String nohin_ymd;

    /** 納品可否判断情報内部ID */
    private String nohinkahi_joho_id;

    /** 投与日 */
    private String toyo_ymd;

    /** 投与日不明フラグ */
    private String toyo_ymd_flg;

    /** 処方日 */
    private String shoho_ymd;

    /** 処方日不明フラグ */
    private String shoho_ymd_flg;

    /** 投与(処方)回数 */
    private String toyo_cnt;

    /** 投与(処方)回数不明フラグ */
    private String toyo_cnt_flg;

    /** 投与(処方)量 */
    private String toyo_amt;

    /** 処方日数 */
    private String shoho_days;

    /** 次回投与(処方)予定日 */
    private String next_toyo_ymd;

    /** 次回投与(処方)予定日不明フラグ */
    private String next_toyo_ymd_flg;

    /** 納品先施設コード */
    private String tok_ryk_mei_kj_code;

    /** 納品先施設名 */
    private String tok_ryk_mei_kj;

    /** MRへの連絡 */
    private String mr_rnrk_zku;

    /** 備考1 */
    private String biko_1;

    /** 備考2 */
    private String biko_2;

    /** 備考3 */
    private String biko_3;

    /** 備考4 */
    private String biko_4;

    /** 備考5 */
    private String biko_5;
}
