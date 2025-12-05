package com.collaboportal.spnohin.model;

import lombok.Getter;

@Getter
public class ReturnCancel_InitRequestParameter {

    /** 納品可否判断情報内部ID */

    private final String nohinkahi_id;

    /** 伝票部No. */

    private final String dpy_bno;

    /** 伝票課No.(外部) */

    private final String dpy_kno_gb;

    /** 伝票No. */

    private final String dpy_no;

    /** 伝票行No. */

    private final String dpy_lno;

    /** 伝票年月日 */

    private final String dpy_ymd;

    /** 売上計上年月日 */

    private final String dpy_uriage_ymd;

    /** コンストラクタ */
    public ReturnCancel_InitRequestParameter(String nohinkahi_id, String dpy_bno, String dpy_kno_gb, String dpy_no,
            String dpy_lno, String dpy_ymd, String dpy_uriage_ymd) {
        this.nohinkahi_id = nohinkahi_id;
        this.dpy_bno = dpy_bno;
        this.dpy_kno_gb = dpy_kno_gb;
        this.dpy_no = dpy_no;
        this.dpy_lno = dpy_lno;
        this.dpy_ymd = dpy_ymd;
        this.dpy_uriage_ymd = dpy_uriage_ymd;
    }
}