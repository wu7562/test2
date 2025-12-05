package com.collaboportal.spnohin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.collaboportal.spnohin.model.InputControlDto;
import com.collaboportal.spnohin.model.InputControlParameter;
import com.collaboportal.spnohin.repository.InputControlMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InputControlService {

    private final InputControlMapper inputControlMapper;

    /**
     * 入力制御リストを取得する
     *
     * @param param パラメータ
     * @return 入力制御リスト
     */
    public List<InputControlDto> getInputControl(InputControlParameter param) {
        return inputControlMapper.findByGamenIdAndKikakuId(param).handleNotFound();
    }
}