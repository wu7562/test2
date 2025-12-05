package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;
import com.collaboportal.spnohin.model.DeletePatientRequestParameter;

@Mapper
public interface DeletePatientMapper {

    /** 
     * 患者ID情報削除メソッド
     * 
     * @param param 患者ID情報削除パラメータ
     */
    int deletePatient(DeletePatientRequestParameter param);
}
