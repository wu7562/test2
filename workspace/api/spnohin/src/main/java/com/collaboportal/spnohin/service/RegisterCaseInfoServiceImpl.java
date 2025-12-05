package com.collaboportal.spnohin.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;
import com.collaboportal.spnohin.repository.CommonUpdateCaseMapper;

import org.springframework.transaction.annotation.Transactional;

@Primary
@Service
@Transactional
public class RegisterCaseInfoServiceImpl implements RegisterCaseInfoService {

	/** 症例情報新規登録・更新共通マッパー */
	private final CommonUpdateCaseMapper commonUpdateCaseMapper;

	/** 症例情報新規登録・更新共通サービス */
	private final CommonUpdateCaseService commonUpdateCaseService;

	/** コンストラクタ */
	public RegisterCaseInfoServiceImpl(CommonUpdateCaseMapper commonUpdateCaseMapper,CommonUpdateCaseService commonUpdateCaseService) {
		this.commonUpdateCaseMapper = commonUpdateCaseMapper;
		this.commonUpdateCaseService = commonUpdateCaseService;
	}

	/**
	 * 症例情報新規登録
	 * 
	 * @param param 症例情報新規登録パラメータ
	 */
	@Override
	public void registerCaseInfo(CommonUpdateCaseRequestParameter param) {

		// 入力された内容のチェックをする
		commonUpdateCaseService.checkInput(param);

		// 不明区分の設定
		commonUpdateCaseService.setFumeiKbn(param);

		// SP品販売実績更新
		commonUpdateCaseService.updateSales(param);

		// 症例情報登録
		executeRegister(param);
	}

	/**
	 * 症例情報登録
	 * 
	 * @param param 症例情報新規登録パラメータ
	 */
	private void executeRegister(CommonUpdateCaseRequestParameter param) {
		// 症例情報に登録
		int registerCount = commonUpdateCaseMapper.registerCaseInfo(param);

		// 登録件数が0件の場合、エラーを返す
		if (registerCount == 0) {
			throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
		}
	}
}
