package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
// 患者ID入力画面初期表示(患者ID入力画面)
public class PatientSalesInf implements Serializable {

    /** 得意先略名(漢字) */
    private String tokuisaki_nm;

    /** 得意先コード */
    private String tokuisaki_cod;

    /** 商品名(カナ漢字) */
    private String syohin_nm;

    /** 商品規格容量名(カナ漢字) */
    private String syohin_ryo;

    /** 販売数 */
    private String hanbai_nm;

    /** 伝票部No. */
    private String dpy_bno;

    /** 伝票課No.(外部) */
    private String dpy_kno_gb;

    /** 伝票No. */
    private String dpy_no;

    /** 伝票行No. */
    private String dpy_lno;

    /** 売上計上年月日 */
    private String uriage_day;

    /** 納品可否判断情報内部ID */
    private String nabu_id;

    /** 結果コード */
    private String resultCode;
}