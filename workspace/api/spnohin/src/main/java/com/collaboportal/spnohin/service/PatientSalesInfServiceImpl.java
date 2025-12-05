package com.collaboportal.spnohin.service;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;

import com.collaboportal.spnohin.entity.PatientSalesInf;
import com.collaboportal.common.jwt.utils.JwtClaimUtils;
import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.repository.PatientSalesInfMapper;
import com.collaboportal.spnohin.model.PatientSalesInfRequestParameter;

@Primary
@Service
public class PatientSalesInfServiceImpl implements PatientSalesInfService {

	Logger logger = LoggerFactory.getLogger(getClass());
	/** 検索マッパー */
	private final PatientSalesInfMapper patientSalesInfMapper;

	/** コンストラクタ */
	public PatientSalesInfServiceImpl(PatientSalesInfMapper patientSalesInfMapper) {
		this.patientSalesInfMapper = patientSalesInfMapper;
	}

	/**
	 * 患者ID入力画面にて販売実績を初期表示
	 * 
	 * @param param パラメータ
	 *
	 * @return CList<PatientSalesInf> マッピング用レスポンスボディ
	 */

	@Override
	public CList<PatientSalesInf> getPatientSalesInf(PatientSalesInfRequestParameter param) {

		// パラメータのオブジェクトの追加
		String shozokulist = JwtClaimUtils.getDepartCodes();

		logger.debug("所属リスト：{}", shozokulist);
		// クエリを呼び出す
		CList<PatientSalesInf> resultList = patientSalesInfMapper.getPatientSalesInf(param, shozokulist);

		resultList.handleNotFound();

		// nabu_id の存在をチェック
		for (PatientSalesInf item : resultList) {
			if (item.getNabu_id() != null) {
				// nabu_id がNotNullの場合、専用の例外を発生させて処理を中断する
				throw new NabuIdFoundException(item.getNabu_id());
			}
		}

		return resultList;
	}
}
