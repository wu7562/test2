package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;

import com.collaboportal.common.jwt.utils.JwtClaimUtils;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.ReturnCancel_Init;
import com.collaboportal.spnohin.model.ReturnCancel_InitRequestParameter;
import com.collaboportal.spnohin.repository.ReturnCancel_InitMapper;

@Primary
@Service
public class ReturnCancel_InitServiceImpl implements ReturnCancel_InitService {

	Logger logger = LoggerFactory.getLogger(getClass());
	/** 検索マッパー */
	private final ReturnCancel_InitMapper returnCancel_InitMapper;

	/** コンストラクタ */
	public ReturnCancel_InitServiceImpl(ReturnCancel_InitMapper returnCancel_InitMapper) {
		this.returnCancel_InitMapper = returnCancel_InitMapper;
	}

	/**
	 * 受注取消・返品画面にて情報を初期表示
	 * 
	 * @param param パラメータ
	 *
	 * @return ReturnCancel_InitResult マッピング用レスポンスボディ
	 */

	@Override
	public CList<ReturnCancel_Init> getReturnCancel_Init(ReturnCancel_InitRequestParameter param) {

		// パラメータのオブジェクトの追加
		String shozokulist = JwtClaimUtils.getDepartCodes();

		logger.debug("所属リスト：{}", shozokulist);

		CList<ReturnCancel_Init> resultList = new CList<>();

		// nohinkahi_id があれば、依頼情報を取得
		if (param.getNohinkahi_id() != null && !param.getNohinkahi_id().isEmpty()) {
			resultList = returnCancel_InitMapper.irai_inf(param, shozokulist);
		}
		// そうでなければ、販売実績を取得
		else {
			resultList = returnCancel_InitMapper.hanbai_inf(param, shozokulist);
		}

		resultList.handleNotFound();

		return resultList;
	}
}
