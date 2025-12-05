package com.collaboportal.spnohin.model;

import com.collaboportal.common.utils.Message;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CancelReturnOrderRequestParameter {

    /** コンストラクタ */
    public CancelReturnOrderRequestParameter(String dpy_bno, String dpy_kno_gb, String dpy_no, String dpy_lno,
        String dpy_ymd, String dpy_uriage_ymd, String nohinkahi_joho_id, Integer sousa_kbn, String torikeshi_su,
        Integer torikeshi_flg, String henpin_suryo, Integer henpin_flg, String user_id){
            
            this.dpy_bno = dpy_bno;
            this.dpy_kno_gb = dpy_kno_gb;
            this.dpy_no = dpy_no;
            this.dpy_lno = dpy_lno;
            this.dpy_ymd = dpy_ymd;
            this.dpy_uriage_ymd = dpy_uriage_ymd;
            this.nohinkahi_joho_id = nohinkahi_joho_id;
            this.sousa_kbn = sousa_kbn;
            this.torikeshi_su = torikeshi_su;
            this.torikeshi_flg = torikeshi_flg;
            this.henpin_suryo = henpin_suryo;
            this.henpin_flg = henpin_flg;
    }

	/** 伝票部No. */
	private String dpy_bno;

	/** 伝票課No.*/
	private String dpy_kno_gb;

	/** 伝票No. */
	private String dpy_no;

	/** 伝票行No. */
	private String dpy_lno;

    /** 伝票年月日 */
    private String dpy_ymd;

	/** 売上計上年月日 */
	private String dpy_uriage_ymd;

    /** 納品可否判断情報内部ID */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_STRING)
    private String nohinkahi_joho_id;

    /** 操作区分 */
    @NotNull
    private Integer sousa_kbn;

    /** 受注取消数量 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String torikeshi_su;

    /** 受注全取消フラグ */
    @NotNull
    private Integer torikeshi_flg;

    /** 返品数量 */
    @Pattern(regexp = Message.VALIDATION_ONLY_HALF_NUMERIC)
    private String henpin_suryo;

    /** 全返品フラグ */
    @NotNull
    private Integer henpin_flg;

    /** ユーザID (JWT) */
	private String user_id;
}
