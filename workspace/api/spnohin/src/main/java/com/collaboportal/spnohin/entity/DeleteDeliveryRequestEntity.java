package com.collaboportal.spnohin.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;

/**
 * 納品可否削除APIの【内部処理で使う】データ格納クラス (Entity)。
 *
 * 
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeleteDeliveryRequestEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 削除対象の納品可否判断情報内部ID */
    private String nohinkahi_joho_id;

    /** JWTから取得したユーザーID */
    private String userId;
}