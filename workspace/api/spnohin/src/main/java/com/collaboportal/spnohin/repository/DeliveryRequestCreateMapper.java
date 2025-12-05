package com.collaboportal.spnohin.repository;

import com.collaboportal.spnohin.model.DeliveryRequestCreateRequestParameter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * createDeliveryRequest 用 Mapper
 * - 納品可否判断情報の登録
 * - 患者存在チェック
 * - 納品先得意先コード存在チェック
 */
@Mapper
public interface DeliveryRequestCreateMapper {
    
    /**
     * 患者存在チェック
     */
    int countPatientExists(@Param("kikaku_id") String kikaku_id,
                           @Param("knjjh_id") String knjjh_id);

    /**  得意先マスタから正式名〈上段／下段〉を取得する
      *  引数：tok_cod（得意先コード）
      *  戻り：Map { "upper": 上段, "lower": 下段 }
     */
    Map<String, String> selectTokuiSakiNames(@Param("tok_cod") String tok_cod);

    /* VALUES 方式で登録する
      * 第1引数 param：リクエストDTO
      * 第2引数 tok_ryk_mei_kj：Service 側で合成済みの正式名文字列（上段 + CRLF + 下段）
     */
    int insert(@Param("param") DeliveryRequestCreateRequestParameter param,
               @Param("tok_ryk_mei_kj") String tok_ryk_mei_kj);

    /**
     * SP企画マスタから「納品可否判定自動フラグ（2回目）」を取得
     * @param kikaku_id 企画ID
     * @return フラグ値（"0" または "1"）
     */
    String selectNohinkahiAutoFlag(@Param("kikaku_id") String kikaku_id);

    /**
     * SP企画マスタから有効期間を取得
     * @param kikaku_id 企画ID
     * @return 有効期間（開始日、終了日）のMap
     */
    Map<String, Object> selectKikakuYukokikan(@Param("kikaku_id") String kikaku_id);

}
