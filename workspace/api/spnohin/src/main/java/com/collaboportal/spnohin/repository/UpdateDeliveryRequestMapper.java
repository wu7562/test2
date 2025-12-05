package com.collaboportal.spnohin.repository;

import com.collaboportal.spnohin.model.UpdateDeliveryRequestRequestParameter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * updateDeliveryRequest 用 Mapper
 */
@Mapper
public interface UpdateDeliveryRequestMapper {

    /* VALUES 方式で登録する
      * 第1引数 param：リクエストDTO
      * 第2引数 tok_ryk_mei_kj：Service 側で合成済みの正式名文字列（上段 + CRLF + 下段）
     */
    int  update(@Param("param") UpdateDeliveryRequestRequestParameter param,
               @Param("tok_ryk_mei_kj") String tok_ryk_mei_kj);

}
