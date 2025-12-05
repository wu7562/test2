package com.collaboportal.spnohin.service;

import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;

public interface CommonUpdateCaseService {

    /**
	 * 入力された内容のチェックをする
	 * 
	 * @param param 症例情報新規登録パラメータ
	 */
    void checkInput(CommonUpdateCaseRequestParameter param);

	/**
	 * 不明区分の設定
	 * 
	 * @param param 症例情報新規登録パラメータ
	 */
    void setFumeiKbn(CommonUpdateCaseRequestParameter param);

	/**
	 * SP品販売実績更新
	 * 
	 * @param param 症例情報新規登録パラメータ
	 */
    void updateSales(CommonUpdateCaseRequestParameter param);
}
