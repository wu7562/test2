package com.collaboportal.spnohin.model;

import java.util.List;

import com.collaboportal.common.model.BaseResponseBody;
import com.collaboportal.spnohin.entity.ReturnCancel_Init;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ReturnCancel_InitResponseBody extends BaseResponseBody {

    /** 受注取消返品情報 */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<ReturnCancel_Init> del_re_inf;
}
