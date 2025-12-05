
package com.collaboportal.spnohin.controller;

import com.collaboportal.spnohin.model.InputControlResponse;
import com.collaboportal.spnohin.model.InputControlParameter;
import com.collaboportal.spnohin.service.InputControlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class InputControlController {

    private final InputControlService inputControlService;

    /**
     * 画面入力制御取得
     *
     * @param param リクエストパラメータ
     * @return 画面入力制御リスト
     */
    @GetMapping("/input_control")
    public InputControlResponse getInputControl(@Valid InputControlParameter param) {
        return new InputControlResponse(inputControlService.getInputControl(param));
    }
}
