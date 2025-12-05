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
public class UpdateCaseInfoServiceImpl implements UpdateCaseInfoService {

	/** 症例情報新規登録・更新共通マッパー */
	private final CommonUpdateCaseMapper commonUpdateCaseMapper;

	/** 症例情報新規登録・更新共通サービス */
	private final CommonUpdateCaseService commonUpdateCaseService;

	/** コンストラクタ */
	public UpdateCaseInfoServiceImpl(CommonUpdateCaseMapper commonUpdateCaseMapper,CommonUpdateCaseService commonUpdateCaseService) {
		this.commonUpdateCaseMapper = commonUpdateCaseMapper;
		this.commonUpdateCaseService = commonUpdateCaseService;
	}

	/**
	 * 症例情報更新
	 * 
	 * @param param 症例情報更新パラメータ
	 */
	@Override
	public void updateCaseInfo(CommonUpdateCaseRequestParameter param) {

		// 入力された内容のチェックをする
		commonUpdateCaseService.checkInput(param);

		// 不明区分の設定
		commonUpdateCaseService.setFumeiKbn(param);

		// SP品販売実績更新
		commonUpdateCaseService.updateSales(param);

		// 症例情報更新
		executeUpdate(param);
	}

	/**
	 * 症例情報更新
	 * 
	 * @param param 症例情報更新パラメータ
	 */
	private void executeUpdate(CommonUpdateCaseRequestParameter param) {
		// 症例情報を更新
		int updateCount = commonUpdateCaseMapper.updateCaseInfo(param);

		// 更新件数が0件の場合、エラーを返す
		if (updateCount == 0) {
			throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
		}
	}
}
