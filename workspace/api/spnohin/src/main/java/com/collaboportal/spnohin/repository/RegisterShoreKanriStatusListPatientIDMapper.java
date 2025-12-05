package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.TokCodNbSyhCd;
import com.collaboportal.spnohin.model.RegisterShoreKanriStatusListPatientIDRequestParameter;

@Mapper
public interface RegisterShoreKanriStatusListPatientIDMapper {

	/**
	 * 販売実績更新
	 * 
	 * @param param 患者ID登録パラメータ
	 * @return 更新件数
	 */
	int updateSales(RegisterShoreKanriStatusListPatientIDRequestParameter param);

	/**
	 * 得意先コード・内部商品コード取得
	 * 
	 * @param param 患者ID登録パラメータ
	 * @return 得意先コード・内部商品コード
	 */
	CList<TokCodNbSyhCd> searchTokCodNbSyhCd(RegisterShoreKanriStatusListPatientIDRequestParameter param);

	/**
	 * 納品可否判断情報更新
	 * 
	 * @param user_id           ユーザID
	 * @param nohinkahi_joho_id 納品可否判断情報内部ID
	 * @return 更新件数
	 */
	int updateNohinkahi(@Param("user_id") String user_id, @Param("nohinkahi_joho_id") String nohinkahi_joho_id,
			@Param("tok_cod") String tok_cod, @Param("nb_syhcd") String nb_syhcd);
}
