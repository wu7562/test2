package com.collaboportal.spnohin.entity;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

@Getter
@Setter
@NoArgsConstructor
public class SearchShoreKanriStatusList {

    /** 受注取消/削除リンク可否 */
    private String torikeshi_sakujo_kahi;

    /** 患者ID */
    private String knjjh_id;

    /** 患者イニシャル */
    private String knjjh_initial;

    /** 性別 */
    private String knjjh_sex;

    /** 体重 */
    private String knjjh_weight;

    /** 生年月日 */
    private String knjjh_birthday;

    /** 医療機関名 */
    private String knjjh_iryokikan_mei;

    /** 医療機関DCFコード */
    private String knjjh_iryokikan_dcf;

    /** 院内識別番号 */
    private String pt_id_for_hco;

    /** 検査名① */
    private String kensa_1_mei;

    /** 検査名①有無 */
    private String kensa_1_umu;

    /** 検査名② */
    private String kensa_2_mei;

    /** 検査名②有無 */
    private String kensa_2_umu;

    /** 接種済ワクチン */
    private String sesshuzumi_wakuchin_mei;

    /** 接種済ワクチン有無 */
    private String sesshuzumi_wakuchin_umu;

    /** 治療歴 */
    private String chiryoreki_mei;

    /** 治療歴有無 */
    private String chiryoreki_umu;

    /** 次回投与(処方)予定日 */
    private String toyo_shoho_start_ymd;

    /** 投与(処方)数 */
    private String toyo_shoho_su;

    /** 投与(処方)量 */
    private String toyo_shoho_ryo;

    /** 備考1 */
    private String biko_1_knjjh;

    /** 備考2 */
    private String biko_2_knjjh;

    /** 備考3 */
    private String biko_3_knjjh;

    /** 備考4 */
    private String biko_4_knjjh;

    /** 備考5 */
    private String biko_5_knjjh;

    /** 得意先CD */
    private String tok_cod;

    /** 得意先名 */
    private String tok_ryk_mei_kj;

    /** 得意先施設名リンク可否 */
    private String tok_mei_kahi;

    /** JANコード */
    private String jan_cod;

    /** 製品名 */
    private String seihin_mei;

    /** 規格/容量 */
    private String kikaku_yoryo;

    /** 数量 */
    private String toyo_vial_count;

    /** 伝票部No. */
    private String dpy_bno;

    /** 伝票課No.(外部) */
    private String dpy_kno_gb;

    /** 伝票No. */
    private String dpy_no;

    /** 伝票行No. */
    private String dpy_lno;

    /** 伝票年月日 */
    private String dpy_ymd;

    /** 売上計上年月日 */
    private String uriage_ymd;

    /** 売上数量 */
    private String uriage_num;

    /** 患者ID入力ステータス */
    private String knjjh_id_nyuryoku_status;

    /** 症例入力ステータス */
    private String spnohin_his_status;

    /** 納品可否入力ステータス */
    private String nohin_kahi_nyuryoku_status;

    /** 希望納品日 */
    private String kibo_nohin_ymd;

    /** 投与(処方)予定日 */
    private String toyo_yotei_ymd;

    /** 処方元医療機関DCFコード */
    private String shoho_moto_dcf_cod;

    /** 処方元医療機関名 */
    private String shoho_moto_iryokikan_mei;

    /** 診療科名 */
    private String shinryoka_mei;

    /** 医師名 */
    private String ishi_mei;

    /** エンドユーザー施設名 */
    private String endoyuza_shisetsu_mei;

    /** 可否判断における補足 */
    private String kahi_handan_kekka_hosoku;

    /** 処方回数 */
    private String shoho_cnt;

    /** 処方日 */
    private String shoho_ymd;

    /** 処方日不明 */
    private String shoho_ymd_fumei;

    /** 処方日数 */
    private String shoho_days;

    /** 投与日 */
    private String toyo_ymd;

    /** 投与日不明 */
    private String toyo_ymd_fumei;

    /** 投与(処方)量 */
    private String toyo_amt;

    /** 次回処方予定日 */
    private String next_toyo_ymd;

    /** 次回処方予定日不明 */
    private String next_toyo_ymd_fumei;

    /** MRへの連絡 */
    private String mr_rnrk_zku;

    /** 症例入力者 */
    private String his_nyuryoku_sya;

    /** 患者情報削除日 */
    private String knjjh_dlt_ymd;

    /** 納品可否依頼削除日 */
    private String nohinkahi_joho_dlt_ymd;

    /** 備考1 */
    private String biko_1_nohin;

    /** 備考2 */
    private String biko_2_nohin;

    /** 備考3 */
    private String biko_3_nohin;

    /** 備考4 */
    private String biko_4_nohin;

    /** 備考5 */
    private String biko_5_nohin;

    /** 備考1 */
    private String biko_1_his;

    /** 備考2 */
    private String biko_2_his;

    /** 備考3 */
    private String biko_3_his;

    /** 備考4 */
    private String biko_4_his;

    /** 備考5 */
    private String biko_5_his;

    /** 納品可否判断情報内部ID */
    private String nohinkahi_joho_id;
}
