package com.collaboportal.spnohin.model;

import com.collaboportal.common.model.BaseResponseBody;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class InputControlResponse extends BaseResponseBody {

    private final List<InputControlDto> inputControlList;

}
