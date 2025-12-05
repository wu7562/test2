package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;

import com.collaboportal.common.error.InternalErrorCode;
import com.collaboportal.common.exception.CommonException;
import com.collaboportal.spnohin.entity.TokCodNbSyhCd;
import com.collaboportal.spnohin.model.RegisterShoreKanriStatusListPatientIDRequestParameter;
import com.collaboportal.spnohin.repository.RegisterShoreKanriStatusListPatientIDMapper;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RegisterShoreKanriStatusListPatientIDServiceImpl
		implements RegisterShoreKanriStatusListPatientIDService {

	/** 患者ID登録マッパー */
	private final RegisterShoreKanriStatusListPatientIDMapper mapper;

	/** コンストラクタ */
	public RegisterShoreKanriStatusListPatientIDServiceImpl(
			RegisterShoreKanriStatusListPatientIDMapper mapper) {
		this.mapper = mapper;
	}

	/**
	 * 患者ID登録
	 * 
	 * @param param 患者ID登録パラメータ
	 */
	@Override
	public void registerShoreKanriStatusListPatientID(
			RegisterShoreKanriStatusListPatientIDRequestParameter param) {

		// 得意先コード・内部商品コード取得
		List<TokCodNbSyhCd> searchTokCodNbSyhCdResult = mapper.searchTokCodNbSyhCd(param).handleNotFound();
		param.setTok_cod(searchTokCodNbSyhCdResult.get(0).getTok_cod());
		param.setNb_syhcd(searchTokCodNbSyhCdResult.get(0).getNb_syhcd());

		// 納品可否判断情報更新
		updateNohinkahi(param.getUser_id(), param.getNohinkahi_joho_id(), param.getTok_cod(), param.getNb_syhcd());

		// 販売実績更新
		updateSales(param);
	}

	/**
	 * 納品可否判断情報更新
	 * 
	 * @param user_id           ユーザID
	 * @param nohinkahi_joho_id 納品可否判断情報内部ID
	 * 
	 */
	private void updateNohinkahi(String user_id, String nohinkahi_joho_id, String tok_cod, String nb_syhcd) {
		// 納品可否判断情報更新
		int updateCount = mapper.updateNohinkahi(user_id, nohinkahi_joho_id, tok_cod, nb_syhcd);

		// 更新件数が0件の場合、エラーを返す
		if (updateCount == 0) {
			throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
		}
	}

	/**
	 * 販売実績更新
	 * 
	 * @param param 患者ID登録パラメータ
	 */
	private void updateSales(RegisterShoreKanriStatusListPatientIDRequestParameter param) {
		// 販売実績更新
		int updateCount = mapper.updateSales(param);

		// 更新件数が0件の場合、エラーを返す
		if (updateCount == 0) {
			throw new CommonException(InternalErrorCode.SYSTEM_ERROR);
		}
	}
}
