package com.collaboportal.spnohin.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientConnectionCandidatesInit implements Serializable {

    /** 得意先コード */
    private String tok_cod;

    /** 内部商品コード */
    private String nb_syhcd;

    /** 納品可否判断情報内部ID */
    private String uu_id;

    /** 処方元医療機関名 */
    private String kikan_nm;

    /** 診療科名 */
    private String shinryo_nm;

    /** 医師名 */
    private String ishi_nm;

    /** 注文実数 */
    private String chumon_jitsu_suryo;

    /** 販売実数 */
    private String hanbai_jitsu_suryo;

    /** 納品予定日（希望納期） */
    private String nohin_yotei_day;

    /** SP品販売実績紐づけ済みステータス (未結合 or 結合済) */
    private String himozuke_kekka;

    /** SP品販売実績紐づけ済みステータス */
    // private String himozuke_status;
}