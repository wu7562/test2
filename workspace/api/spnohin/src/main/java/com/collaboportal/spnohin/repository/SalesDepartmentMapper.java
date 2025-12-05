package com.collaboportal.spnohin.repository;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import com.collaboportal.spnohin.entity.SalesDepartment;
import com.collaboportal.spnohin.model.SalesDepartmentRequestParameter;

@Mapper
public interface SalesDepartmentMapper {

    // 営業部一覧取得
	// CList<SalesDepartment> getSalesDepartments(SalesDepartmentRequestParameter param);
	List<SalesDepartment> getSalesDepartments(SalesDepartmentRequestParameter param);
}
