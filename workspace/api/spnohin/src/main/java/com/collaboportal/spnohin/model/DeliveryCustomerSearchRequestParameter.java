package com.collaboportal.spnohin.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 納品先得意先取得APIのリクエストパラメーター
 */
@Getter
@Setter // 2. Springが値をセットするためにSetterを追加
@NoArgsConstructor // 2. Springがインスタンスを作るために引数なしコンストラクタを追加
public class DeliveryCustomerSearchRequestParameter {

    /** 納品先得意先コード */
    @NotBlank() 
    @Size(min = 7, max = 7) // 1. 桁数ルールを追加
    @Pattern(regexp = "[0-9]+") // 1. 文字種ルールを追加
    private String tok_cod; 

}