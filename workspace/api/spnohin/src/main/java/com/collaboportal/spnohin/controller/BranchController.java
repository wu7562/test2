package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.BranchService;

import com.collaboportal.spnohin.entity.Branch;
import com.collaboportal.spnohin.model.BranchRequestParameter;
import com.collaboportal.spnohin.model.BranchResponseBody;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BranchController {

	private final BranchService service;

    public BranchController(BranchService service) {
        this.service = service;
    }

	/**
	 * 支店一覧取得
	 * 
	 * @param param 支店一覧検索パラメータ
	 * 
	 * @return BranchResponseBody<List<Branch>> レスポンスボディ
	 */
	@GetMapping("/branches")
	public BranchResponseBody<List<Branch>> getBranches(@Valid BranchRequestParameter param) {
		return new BranchResponseBody<List<Branch>>(service.getBranches(param));
	}
}
