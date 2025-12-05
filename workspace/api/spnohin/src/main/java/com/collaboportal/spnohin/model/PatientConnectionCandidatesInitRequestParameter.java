package com.collaboportal.spnohin.model;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class PatientConnectionCandidatesInitRequestParameter {

    /** 患者ID */
    @NotNull
    @NotBlank
    private String knjjh_id;

    /** 伝票部No. */
    @NotNull
    @NotBlank
    private String dpy_bno;

    /** 伝票課No.(外部) */
    @NotNull
    @NotBlank
    private String dpy_kno_gb;

    /** 伝票No. */
    @NotNull
    @NotBlank
    private String dpy_no;

    /** 伝票行No. */
    @NotNull
    @NotBlank
    private String dpy_lno;

    /** 伝票年月日 */
    @NotNull
    @NotBlank
    private String dpy_ymd;

    /** 売上計上月日 */
    @NotNull
    @NotBlank
    private String dpy_uriage_ymd;

    /** 得意先コード */
    private String tok_cod;

    /** 内部商品コード */
    private String nb_syhcd;
}