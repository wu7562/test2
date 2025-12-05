package com.collaboportal.spnohin.entity;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * 納品先得意先検索APIのレスポンス情報を格納するクラス(DTO)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryCustomerSearchRequest implements Serializable{
/** 納品先施設名 */
    private String tok_cod;
    
   

}
