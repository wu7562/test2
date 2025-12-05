package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;

import com.collaboportal.common.jwt.utils.JwtClaimUtils;
import com.collaboportal.spnohin.entity.InitCaseInfo;
import com.collaboportal.spnohin.model.InitCaseInfoRequestParameter;
import com.collaboportal.spnohin.repository.InitCaseInfoMapper;

import java.util.List;

@Service
public class InitCaseInfoServiceImpl implements InitCaseInfoService {

	/** 症例情報詳細表示マッパー */
	private final InitCaseInfoMapper initCaseInfoMapper;

	/** コンストラクタ */
	public InitCaseInfoServiceImpl(InitCaseInfoMapper initCaseInfoMapper) {
		this.initCaseInfoMapper = initCaseInfoMapper;
	}

	/**
	 * 症例情報詳細表示
	 * 
	 * @param param 症例情報詳細表示パラメータ
	 * @return 症例情報詳細表示エンティティ
	 */
	@Override
	public InitCaseInfo initCaseInfo(InitCaseInfoRequestParameter param) {

		// JWTからユーザの所属情報を取得
		String notChangeable = JwtClaimUtils.getDepartCodes();

		// 症例情報詳細取得クエリを呼び出す
        List<InitCaseInfo> initCaseInfoResultList = initCaseInfoMapper.initCaseInfo(param, notChangeable).handleNotFound();

		// CListから最初の要素を取得して返す
        return initCaseInfoResultList.get(0);

	}
}
