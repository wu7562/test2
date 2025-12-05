package com.collaboportal.spnohin.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DcfSearchResult implements Serializable {

    /** 総件数 */
    private String all_su;

    /** 処方元医療機関情報 */
    private List<DcfSearch> lst_pre_inf;
}
