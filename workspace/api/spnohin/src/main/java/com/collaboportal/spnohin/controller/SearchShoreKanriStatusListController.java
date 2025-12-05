package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.SearchShoreKanriStatusListService;

import com.collaboportal.spnohin.entity.SearchShoreKanriStatusListResult;
import com.collaboportal.spnohin.model.SearchShoreKanriStatusListRequestParameter;
import com.collaboportal.spnohin.model.SearchShoreKanriStatusListResponseBody;
import org.springframework.web.bind.annotation.GetMapping;
import javax.validation.Valid;
import com.collaboportal.common.jwt.utils.JwtClaimUtils;
import com.collaboportal.common.utils.WebContextUtil;

@RestController
@RequestMapping("/api")
public class SearchShoreKanriStatusListController {

	/** 状況一覧検索サービス */
	private final SearchShoreKanriStatusListService service;

	/** コンストラクタ */
	public SearchShoreKanriStatusListController(SearchShoreKanriStatusListService service) {
		this.service = service;
	}

	/**
	 * 状況一覧検索
	 * 
	 * @param param 状況一覧検索パラメータ
	 * @return 状況一覧検索レスポンスボディ
	 */
	@GetMapping("/shoreKanriStatusList_search")
	public SearchShoreKanriStatusListResponseBody searchShoreKanriStatusList(@Valid SearchShoreKanriStatusListRequestParameter param) {

		// JWTからロールを取得する
        String authtoken = WebContextUtil.getCookieValue("AuthToken");
        int role = JwtClaimUtils.getRoleAsInt(authtoken).orElse(0);
        
        // ロールのビット値を利用して「本部ユーザー」かどうかを判定
        param.setHead_quarters_Flag((role & 1) == 1 ? 1 : 0);

		// サービスを呼び出して返す
		SearchShoreKanriStatusListResult result = service.searchShoreKanriStatusList(param);

		// 開始行と終了行
		Integer sta_row = param.getOffset();
		Integer end_row = (param.getOffset() + param.getLimit() - 1 >= Integer.parseInt(result.getAll_su()))
						? Integer.parseInt(result.getAll_su())
						: param.getOffset() + param.getLimit() - 1;

		// 総件数
		Integer all_su = Integer.parseInt(result.getAll_su());

		return new SearchShoreKanriStatusListResponseBody(all_su, sta_row, end_row, result.getStatus_list());
	}
}
