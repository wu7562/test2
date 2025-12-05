package com.collaboportal.spnohin.model;

import com.collaboportal.spnohin.entity.InitCaseInfo;
import com.collaboportal.common.model.BaseResponseBody;

import lombok.Getter;

@Getter
public class InitCaseInfoResponseBody extends BaseResponseBody {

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

    /** コンストラクタ */
    public InitCaseInfoResponseBody(InitCaseInfo initCaseInfo) {
        this.kikaku_id = initCaseInfo.getKikaku_id();
        this.kikaku_mei = initCaseInfo.getKikaku_mei();
        this.knjjh_id = initCaseInfo.getKnjjh_id();
        this.shoho_moto_iryokikan_code = initCaseInfo.getShoho_moto_iryokikan_code();
        this.shoho_moto_iryokikan_name = initCaseInfo.getShoho_moto_iryokikan_name();
        this.shinryoka_mei = initCaseInfo.getShinryoka_mei();
        this.ishi_mei = initCaseInfo.getIshi_mei();
        this.seihin_mei = initCaseInfo.getSeihin_mei();
        this.toyo_vial_count = initCaseInfo.getToyo_vial_count();
        this.nohin_ymd = initCaseInfo.getNohin_ymd();
        this.nohinkahi_joho_id = initCaseInfo.getNohinkahi_joho_id();
        this.toyo_ymd = initCaseInfo.getToyo_ymd();
        this.toyo_ymd_flg = initCaseInfo.getToyo_ymd_flg();
        this.shoho_ymd = initCaseInfo.getShoho_ymd();
        this.shoho_ymd_flg = initCaseInfo.getShoho_ymd_flg();
        this.toyo_cnt = initCaseInfo.getToyo_cnt();
        this.toyo_cnt_flg = initCaseInfo.getToyo_cnt_flg();
        this.toyo_amt = initCaseInfo.getToyo_amt();
        this.shoho_days = initCaseInfo.getShoho_days();
        this.next_toyo_ymd = initCaseInfo.getNext_toyo_ymd();
        this.next_toyo_ymd_flg = initCaseInfo.getNext_toyo_ymd_flg();
        this.tok_ryk_mei_kj_code = initCaseInfo.getTok_ryk_mei_kj_code();
        this.tok_ryk_mei_kj = initCaseInfo.getTok_ryk_mei_kj();
        this.mr_rnrk_zku = initCaseInfo.getMr_rnrk_zku();
        this.biko_1 = initCaseInfo.getBiko_1();
        this.biko_2 = initCaseInfo.getBiko_2();
        this.biko_3 = initCaseInfo.getBiko_3();
        this.biko_4 = initCaseInfo.getBiko_4();
        this.biko_5 = initCaseInfo.getBiko_5();
    }
}