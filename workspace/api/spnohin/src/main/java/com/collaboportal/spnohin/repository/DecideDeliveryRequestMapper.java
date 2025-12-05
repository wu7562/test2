package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * decideDeliveryRequest 用 Mapper（更新）
 * 物理名を小文字にしたパラメータ
 */
@Mapper
public interface DecideDeliveryRequestMapper {

    /**
     * 納品可否判定の更新
     *  WHERE: nohinkahi_joho_id
     *  SET  : nohin_kahi_handan_kekka, iraisakiheno_renraku, ksn_ymd(DB時刻), ksn_id
     * @return 更新件数（1想定）
     */
    int updateDecision(
        @Param("nohinkahi_joho_id") String nohinkahi_joho_id,
        @Param("nohin_kahi_handan_kekka") Integer nohin_kahi_handan_kekka,
        @Param("iraisakiheno_renraku") String iraisakiheno_renraku,
        @Param("ksn_id") String ksn_id
    );
}

