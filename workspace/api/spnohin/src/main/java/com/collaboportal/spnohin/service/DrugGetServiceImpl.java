package com.collaboportal.spnohin.service;

import com.collaboportal.common.utils.CList;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

import com.collaboportal.spnohin.model.DrugGetRequestParameter;
import com.collaboportal.spnohin.entity.DrugGet;
import com.collaboportal.spnohin.repository.DrugGetMapper;

@Primary
@Service
public class DrugGetServiceImpl implements DrugGetService {

	private final DrugGetMapper mapper;

	public DrugGetServiceImpl(DrugGetMapper mapper) {
		this.mapper = mapper;
	}

	/**
	 * 薬剤名・規格/容量取得
	 * 
	 * @param param 薬剤・規格容量一覧パラメータ
	 *
	 * @return List<DrugGet> 薬剤・規格容量情報
	 */
	@Override
	public CList<DrugGet> getDrugGets(DrugGetRequestParameter param) {
		CList<DrugGet> drugGets = mapper.getDrugGets(param);
		// クエリの取得件数が０件の場合
		// if (drugGets == null || drugGets.isEmpty()) {
		// throw new CustomException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
		// }

		drugGets.handleNotFound();

		return drugGets;
	}

}