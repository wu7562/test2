package com.collaboportal.spnohin.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.entity.ProjectName;
import com.collaboportal.spnohin.model.ProjectNameResponseBody;
import com.collaboportal.spnohin.service.ProjectNameService;

@RestController
@RequestMapping("/api")
public class ProjectNameController {

	private final ProjectNameService project_nameService;

	public ProjectNameController(ProjectNameService project_nameService) {
		this.project_nameService = project_nameService;
	}

	/**
     * 企画名一覧取得メソッド
     * 
     * @return レスポンスボディ
     */
	@GetMapping("/project_name")
	public ProjectNameResponseBody<List<ProjectName>> getAllProjectName() {
		return new ProjectNameResponseBody<List<ProjectName>>(project_nameService.getProjectName());
	}
}
