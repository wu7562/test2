package com.collaboportal.spnohin.model;

import com.collaboportal.spnohin.entity.DeliveryRequestInit;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) // nullのフィールドはJSONに出力しない
public class DeliveryRequestInitResponse {

    /** 内部エラーコード (200:成功) */
    private String nb_err_cod = "200";

    /** エラーメッセージ */
    private String err_msg;

    /** エラーメッセージレベル */
    private String err_level;

    /** 取得した明細データ */
    @JsonUnwrapped
    private DeliveryRequestInit detail;

    // 成功時のレスンスを生成するstaticメソッド
    public static DeliveryRequestInitResponse success(DeliveryRequestInit detail) {
        DeliveryRequestInitResponse response = new DeliveryRequestInitResponse();
        response.setDetail(detail);
        return response;
    }

    // エラー時のレスポンスを生成するstaticメソッド
    public static DeliveryRequestInitResponse error(String code, String message, String level) {
        DeliveryRequestInitResponse response = new DeliveryRequestInitResponse();
        response.setNb_err_cod(code);
        response.setErr_msg(message);
        response.setErr_level(level);
        return response;
    }
}