package com.gizwits.lease.util;

import com.gizwits.lease.product.dao.ProductDao;
import com.gizwits.lease.product.entity.Product;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 有些项目有特殊的需求，但还是要接入我们租赁Saas平台，所以只能针对特殊的pk做特殊的处理
 */
@Component
public class SpecialProduct implements InitializingBean {

	Logger logger = LoggerFactory.getLogger (SpecialProduct.class);

	private static ProductDao productDao;

	private static Integer BOLIWEI_BATTERY_PID;


	@Value("${config.productType}")
	@Getter
	private  String productType;

	public static final String BOLIWEI_BATTERY_PK = "7245c275e5f445d8beb4d51175828561";
	public static final String BOLIWEI_CABINET_PK_PRODUCT = "181a2eb9c8964764ad87525897ec2c27";
	public static final String BOLIWEI_CABINET_PK_TEST = "a1f8f8b8b1dc4880861bd94da2f48c8e";
//	public static  String BOLIWEI_CABINET_PK ="cabinet_test".equals (productType)?BOLIWEI_CABINET_PK_TEST:BOLIWEI_CABINET_PK_PRODUCT;
	public static  String BOLIWEI_CABINET_PK =BOLIWEI_CABINET_PK_PRODUCT;

	public static Integer getBoliweiBatteryPid() {
		if (BOLIWEI_BATTERY_PID == null) {
			Product product = new Product();
			product.setGizwitsProductKey(SpecialProduct.BOLIWEI_BATTERY_PK);
			product.setIsDeleted(0);
			product = productDao.selectOne(product);
			if(product == null) return null;
			BOLIWEI_BATTERY_PID = product.getId();
		}
		return BOLIWEI_BATTERY_PID;
	}

	@Autowired
	public void setProductDao(ProductDao productDao) {
		SpecialProduct.productDao = productDao;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		 SpecialProduct.BOLIWEI_CABINET_PK ="cabinet_test".equals (productType)?BOLIWEI_CABINET_PK_TEST:BOLIWEI_CABINET_PK_PRODUCT;
		logger.info ("afterPropertiesSet====productType={}====BOLIWEI_CABINET_PK={}",productType,SpecialProduct.BOLIWEI_CABINET_PK);
	}
}
