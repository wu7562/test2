package com.collaboportal.spnohin.service;

import java.util.List;
import com.collaboportal.spnohin.entity.SalesDepartment;
import com.collaboportal.spnohin.model.SalesDepartmentRequestParameter;

/** 営業部一覧取得 Service */
public interface SalesDepartmentService {
    List<SalesDepartment> getSalesDepartments(SalesDepartmentRequestParameter param);
}

