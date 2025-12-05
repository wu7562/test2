package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryRequestInit implements Serializable {

    /** 企画ID */
    private String kikaku_id;

    /** 企画名 */
    private String kikaku_mei;

    /** 患者ID */
    private String knjjh_id;

    /** 納品可否判断結果コード */
    private String nouhin_kahi_cd;

    /** 納品可否判断結果 */
    private String nouhin_kahi;

    /** 処方元医療機関名 */
    private String shoho_moto_iryokikan_name;

    /** 処方元医療機関DCFコード */
    private String shoho_moto_dcf_cod;

    /** 診療科名 */
    private String shinryoka_mei;

    /** 医師名 */
    private String ishi_mei;

    /** 内部商品コード */
    private String nb_syhcd_new;

    /** JANコード */
    private String jan_cod;

    /** 製品名 */
    private String seihin_mei;

    /** 規格/容量 */
    private String kikaku_yoryo;

    /** 注文数 */
    private String toyo_vial_count;

    /** 受発注日 */
    private String juhachu_ymd;

    /** 納品予定日(希望納期) */
    private String kibo_shoho_yotei_ymd;

    /** 投与(処方)予定日 */
    private String toyo_yotei_ymd;

    /** 依頼先への連絡 */
    private String iraisakiheno_renraku;

    /** 納品先得意先コード */
    private String tok_cod;

    /** 納品先施設名 */
    private String tok_ryk_mei_kj;

    /** スズケン支店名・担当者名 */
    private String shiten_tanto_mei;

    /** 電話番号 */
    private String tok_tel_no;

    /** FAX番号 */
    private String tok_fax_no;

    /** エンドユーザー施設名 */
    private String endoyuza_shisetsu_mei;

    /** 可否判断における補足 */
    private String nohin_kahi_handan_kekka_hosoku;

    /** 備考1 */
    private String biko1;

    /** 備考2 */
    private String biko2;

    /** 備考3 */
    private String biko3;

    /** 備考4 */
    private String biko4;

    /** 備考5 */
    private String biko5;

    /** 患者ID（患者情報） */
    private String knjjh_id_knjjh;

    /** 処方元医療機関名（患者情報） */
    private String shoho_moto_iryokikan_name_knjjh;

    /** 処方元医療機関DCFコード（患者情報） */
    private String shoho_moto_dcf_cod_knjjh;

    /** 診療科名（患者情報） */
    private String shinryoka_mei_knjjh;

    /** 医師名（患者情報） */
    private String ishi_mei_knjjh;

}