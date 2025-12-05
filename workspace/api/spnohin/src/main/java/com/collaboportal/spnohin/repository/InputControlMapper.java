package com.collaboportal.spnohin.repository;

import com.collaboportal.common.utils.CList;
import com.collaboportal.spnohin.model.InputControlDto;
import com.collaboportal.spnohin.model.InputControlParameter;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InputControlMapper {
    /**
     * 画面IDと企画IDをキーに入力制御マスタを取得する
     *
     * @param param パラメータ
     * @return 取得結果
     */
    CList<InputControlDto> findByGamenIdAndKikakuId(InputControlParameter param);
}
