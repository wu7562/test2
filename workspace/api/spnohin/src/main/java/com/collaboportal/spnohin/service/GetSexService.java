package com.collaboportal.spnohin.service;

import com.collaboportal.common.utils.CList;

import com.collaboportal.spnohin.entity.GetSex;

public interface GetSexService {
    /**
     * 性別取得
     *
     * @return 性別一覧
     */
    CList<GetSex> getGetSex();
}
