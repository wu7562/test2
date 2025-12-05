package com.collaboportal.spnohin.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

import com.collaboportal.spnohin.entity.SalesDepartment;
import com.collaboportal.spnohin.model.SalesDepartmentRequestParameter;
import com.collaboportal.spnohin.repository.SalesDepartmentMapper;


@Primary
@Service
public class SalesDepartmentServiceImpl implements SalesDepartmentService {
	
	Logger logger = LoggerFactory.getLogger(getClass());

	private final SalesDepartmentMapper salesDepartmentMapper;

	public SalesDepartmentServiceImpl(SalesDepartmentMapper salesDepartmentMapper) {
		this.salesDepartmentMapper = salesDepartmentMapper;
	}

    /**
     * 営業部一覧取得
     * 
     * @param param リクエストパラメータ
     * 
     * @return 営業部情報リスト
     */
	@Override
	public List<SalesDepartment> getSalesDepartments(SalesDepartmentRequestParameter param) {
		List<SalesDepartment> result = salesDepartmentMapper.getSalesDepartments(param);
		return result;
		
	}
}
