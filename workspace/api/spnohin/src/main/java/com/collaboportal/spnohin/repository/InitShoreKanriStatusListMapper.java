package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.InitShoreKanriStatusListResult;

@Mapper
public interface InitShoreKanriStatusListMapper {

    /**
     * 状況一覧画面初期表示
     *
     * @param param 状況一覧画面初期表示パラメータ
     * @return 状況一覧画面初期表示情報
     */
    CList<InitShoreKanriStatusListResult> initShoreKanriStatusList(String userId);
}
