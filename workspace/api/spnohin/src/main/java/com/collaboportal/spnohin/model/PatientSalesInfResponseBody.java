package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.PatientSalesInf;
import com.collaboportal.common.utils.Message;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.NoArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
public class PatientSalesInfResponseBody extends BaseResponseBody {

	/** 納品情報 */
	@JsonInclude(JsonInclude.Include.NON_NULL)
	private List<PatientSalesInf> lst_shoki_inf;

    /** 納品可否判断情報内部ID */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String nabu_id;

    /**
     * 正常系(200)用のコンストラクタ
     * @param lst_shoki_inf 販売実績リスト
     */
    public PatientSalesInfResponseBody(List<PatientSalesInf> lst_shoki_inf) {
        this.lst_shoki_inf = lst_shoki_inf;
    }

    /**
     * エラーコード指定用のコンストラクタ (nabu_idなし)
     * @param nb_err_cod 設定したい内部エラーコード
     */
    public PatientSalesInfResponseBody(String nb_err_cod) {
        super(nb_err_cod, null, Message.ERROR_LEVEL_SUCCESS);
        this.lst_shoki_inf = null;
    }

    /**
     * エラーコードとnabu_id指定用のコンストラクタ
     * @param nb_err_cod 設定したい内部エラーコード
     * @param nabu_id 納品可否判断情報内部ID
     */
    public PatientSalesInfResponseBody(String nb_err_cod, String nabu_id) {
        super(nb_err_cod, null, Message.ERROR_LEVEL_SUCCESS);
        this.lst_shoki_inf = null;
        this.nabu_id = nabu_id;
    }
}
