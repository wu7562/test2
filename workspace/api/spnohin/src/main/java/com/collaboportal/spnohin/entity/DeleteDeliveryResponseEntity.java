package com.collaboportal.spnohin.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;

/**
 * 納品可否削除APIのレスポンス形式を表すクラス (Entity)。
 *
 * 
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeleteDeliveryResponseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 内部エラーコード (nb_err_cod) */
    private String nb_err_cod;

    /** エラーメッセージ (err_msg) */
    private String err_msg;

    /** エラーレベル (err_level) */
    private String err_level;
}