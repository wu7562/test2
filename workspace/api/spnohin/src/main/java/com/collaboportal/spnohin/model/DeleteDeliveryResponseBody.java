package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.AllArgsConstructor;

/**
 * 納品可否削除API (deleteDeliveryRequest) のレスポンス形式を表すクラス。
 * 
 * 
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeleteDeliveryResponseBody extends BaseResponseBody {

    private static final long serialVersionUID = 1L;

    /** 内部エラーコード (nb_err_cod) */
    private String nb_err_cod;

    /** エラーメッセージ (err_msg) */
    private String err_msg;

    /** エラーレベル (err_level) */
    private String err_level;
}