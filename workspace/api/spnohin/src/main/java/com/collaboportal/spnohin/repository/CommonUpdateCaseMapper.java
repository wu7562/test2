package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.collaboportal.spnohin.model.CommonUpdateCaseRequestParameter;

@Mapper
public interface CommonUpdateCaseMapper {

	/**
	 * 症例情報新規登録
	 * 
	 * @param param 症例情報新規登録パラメータ
	 * @return 登録件数
	 */
	int registerCaseInfo(CommonUpdateCaseRequestParameter param);

	/**
	 * 症例情報更新
	 * 
	 * @param param 症例情報更新パラメータ
	 * @return 更新件数
	 */
	int updateCaseInfo(CommonUpdateCaseRequestParameter param);
	
	/**
	 * 投与(処方)回数チェック
	 * 
	 * @param knjjh_id 患者ID
	 * @param kkk_id 企画ID
	 * @param toyo_cnt 投与(処方)回数
	 * @return チェック結果 (0:OK, 1:NG)
	 */
	int checkToyoCnt(@Param("knjjh_id") String knjjh_id, 
					 @Param("kkk_id") String kkk_id, 
					 @Param("toyo_cnt") String toyo_cnt);

	/**
	 * SP品販売実績更新
	 * 
	 * @param user_id ユーザID
	 * @param nohinkahi_joho_id 納品可否判断情報内部ID
	 * @return 更新件数
	 */
	int updateSales(@Param("user_id") String user_id,
                	@Param("nohinkahi_joho_id") String nohinkahi_joho_id);
}
