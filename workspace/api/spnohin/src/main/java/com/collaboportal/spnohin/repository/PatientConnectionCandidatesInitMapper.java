package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.entity.PatientConnectionCandidatesInit;
import com.collaboportal.spnohin.model.PatientConnectionCandidatesInitRequestParameter;

@Mapper
public interface PatientConnectionCandidatesInitMapper {

     /**
      * 得意先コード・内部商品コード取得
      * 
      * @param param 患者ID登録パラメータ
      * @return 得意先コード・内部商品コード
      */
     CList<PatientConnectionCandidatesInit> searchTokCodNbSyhCd(PatientConnectionCandidatesInitRequestParameter param);

     /**
      * 患者IDが「納品可」の中に存在するかチェック
      * 
      * @param knjjh_id 患者ID
      * @return 該当件数（0の場合は存在しない）
      */
     int checkPatientId(@Param("knjjh_id") String knjjh_id);

     /**
      * 患者ID＋得意先コードが「納品可」に存在するかチェック
      * 
      * @param knjjh_id 患者ID
      * @param tok_cod  得意先コード
      * @return 該当件数（0の場合は存在しない）
      */
     int checkPatientIdTokCod(@Param("knjjh_id") String knjjh_id, @Param("tok_cod") String tok_cod);

     /**
      * 未結合のデータを複数取得
      * 
      * @param knjjh_id 患者ID
      * @param tok_cod  得意先コード
      * @param nb_syhcd 内部商品コード
      * @return 取得件数
      */
     CList<PatientConnectionCandidatesInit> searchUnconnectedPatients(@Param("knjjh_id") String knjjh_id,
               @Param("tok_cod") String tok_cod,
               @Param("nb_syhcd") String nb_syhcd);

     /**
      * 未結合が一件もないデータの取得
      * 
      * @param knjjh_id 患者ID
      * @param tok_cod  得意先コード
      * @param nb_syhcd 内部商品コード
      * @return 取得件数
      */
     CList<PatientConnectionCandidatesInit> searchCompletedConnections(@Param("knjjh_id") String knjjh_id,
               @Param("tok_cod") String tok_cod,
               @Param("nb_syhcd") String nb_syhcd);
}
