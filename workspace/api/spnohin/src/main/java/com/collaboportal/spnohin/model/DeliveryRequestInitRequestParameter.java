package com.collaboportal.spnohin.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;

/**
 * deliveryRequestInit APIのリクエストパラメータを格納するクラス
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryRequestInitRequestParameter implements Serializable {

    /** 納品可否判断情報内部ID */
    @NotBlank
    private String nohinkahi_joho_id;

}