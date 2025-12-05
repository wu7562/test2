package com.collaboportal.spnohin.service;

import com.collaboportal.common.utils.CList;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

import com.collaboportal.spnohin.entity.GetSex;
import com.collaboportal.spnohin.repository.GetSexMapper;

@Primary
@Service
public class GetSexServiceImpl implements GetSexService {

	private final GetSexMapper getSexMapper;

	public GetSexServiceImpl(GetSexMapper getSexMapper) {
		this.getSexMapper = getSexMapper;
	}

	/**
	 * 性別取得メソッド
	 * 
	 * @return 性別一覧のリスト
	 */
	@Override
	public CList<GetSex> getGetSex() {
		CList<GetSex> getSex = getSexMapper.getGetSex();

		// クエリの取得件数が0件の場合、取得件数0件の例外を投げる
		// if (getSex == null || getSex.size() == 0) {
		// throw new CustomException(InternalErrorCode.RECORD_NOT_FOUND_ERROR);
		// }

		getSex.handleNotFound();

		return getSex;
	}

}