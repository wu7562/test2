package com.collaboportal.spnohin.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotEmpty;

/**
 * 納品可否削除API (deleteDeliveryRequest) のリクエストボディに対応するクラス。
 * 
 * 
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DeleteDeliveryRequestParameter {

    /** 納品可否判断情報内部ID */
    @NotEmpty
    private String nohinkahi_joho_id;
}
