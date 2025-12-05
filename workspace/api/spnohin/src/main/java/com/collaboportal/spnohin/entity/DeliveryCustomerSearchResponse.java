package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 納品先得意先検索APIのレスポンス情報を格納するクラス
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryCustomerSearchResponse {

    /** 納品先施設名 */
    private String tok_ryk_mei_kj;

}