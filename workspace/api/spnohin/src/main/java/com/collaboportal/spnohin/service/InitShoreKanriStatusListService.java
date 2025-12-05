package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.entity.InitShoreKanriStatusListResult;
import com.collaboportal.spnohin.model.InitShoreKanriStatusListRequestParameter;

public interface InitShoreKanriStatusListService {

    /**
     * 状況一覧画面初期表示
     *
     * @param param 状況一覧画面初期表示パラメータ
     * @return 状況一覧画面初期表示情報
     */
    InitShoreKanriStatusListResult initShoreKanriStatusList(InitShoreKanriStatusListRequestParameter param);
}
