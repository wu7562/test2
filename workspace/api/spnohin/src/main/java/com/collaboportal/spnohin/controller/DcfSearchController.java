package com.collaboportal.spnohin.controller;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.DcfSearchService;

import com.collaboportal.spnohin.model.DcfSearchRequestParameter;
import com.collaboportal.spnohin.model.DcfSearchResponseBody;
import com.collaboportal.spnohin.entity.DcfSearchResult;

import org.springframework.web.bind.annotation.GetMapping;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class DcfSearchController {

    /** サービス */
    private final DcfSearchService dcfSearchService;

    /** コンストラクタ */
    public DcfSearchController(@Qualifier("dcfSearchServiceImpl") DcfSearchService dcfSearchService) {
        this.dcfSearchService = dcfSearchService;
    }

    /**
     * DCF検索
     * 
     * @param param DCF検索パラメータ
     * 
     * @return DcfSearchResponseBody レスポンスボディ
     */
    @GetMapping("/dcf_search")
    public DcfSearchResponseBody getDcfSearch(@Valid DcfSearchRequestParameter param) {

        // サービスを呼び出す
        DcfSearchResult result = dcfSearchService.getDcfSearchList(param);

        // 開始行と終了行
        Integer sta_row = param.getOffset();
        Integer end_row = (param.getOffset() + param.getLimit() - 1 >= Integer.parseInt(result.getAll_su()))
                ? Integer.parseInt(result.getAll_su())
                : param.getOffset() + param.getLimit() - 1;

        // 総件数
        Integer all_su = Integer.parseInt(result.getAll_su());

        return new DcfSearchResponseBody(all_su, sta_row, end_row, result.getLst_pre_inf());
    }
}