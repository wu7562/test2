package com.collaboportal.spnohin.entity;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class SearchShoreKanriStatusListResult{

    /** 総件数 */
    private String all_su;

    /** 状況一覧検索結果 */
    private List<SearchShoreKanriStatusList> status_list;
}
