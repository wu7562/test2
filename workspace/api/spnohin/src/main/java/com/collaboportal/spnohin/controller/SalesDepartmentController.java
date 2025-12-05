package com.collaboportal.spnohin.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.collaboportal.spnohin.model.SalesDepartmentRequestParameter;
import com.collaboportal.spnohin.model.SalesDepartmentResponseBody;
import com.collaboportal.spnohin.entity.SalesDepartment;
import com.collaboportal.spnohin.service.SalesDepartmentService;

@RestController
@RequestMapping({"/api"})
public class SalesDepartmentController {

	private final SalesDepartmentService salesDepartmentService;

	public SalesDepartmentController(SalesDepartmentService salesDepartmentService) {
		this.salesDepartmentService = salesDepartmentService;
	}

    /**
     * 営業部一覧取得
     * 
     * @param param リクエストパラメータ
     * 
     * @return SalesDepartmentResponseBody レスポンスボディ
     */
	@GetMapping("/sales_departments")
	public SalesDepartmentResponseBody<List<SalesDepartment>> getSalesDepartments(@Valid SalesDepartmentRequestParameter param) {
		return new SalesDepartmentResponseBody<List<SalesDepartment>>(salesDepartmentService.getSalesDepartments(param));
	}
}
