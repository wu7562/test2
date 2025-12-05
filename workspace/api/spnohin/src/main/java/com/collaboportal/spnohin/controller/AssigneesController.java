package com.collaboportal.spnohin.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.service.AssigneesService;

import com.collaboportal.spnohin.entity.Assignees;
import com.collaboportal.spnohin.model.AssigneesRequestParameter;
import com.collaboportal.spnohin.model.AssigneesResponseBody;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AssigneesController {

	private final AssigneesService service;

	public AssigneesController(AssigneesService service) {
		this.service = service;
	}

	/**
	 * 担当者一覧取得
	 * 
	 * @param param 担当者一覧検索パラメータ
	 * 
	 * @return AssigneesResponseBody<List<Assignees>> レスポンスボディ
	 */
	@GetMapping("/assignees")
	public AssigneesResponseBody<List<Assignees>> getAssigneeses(@Valid AssigneesRequestParameter param) {
		return new AssigneesResponseBody<List<Assignees>>(service.getAssignees(param));
	}
}
