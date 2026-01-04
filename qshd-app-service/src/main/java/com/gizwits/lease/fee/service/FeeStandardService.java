package com.gizwits.lease.fee.service;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.fee.dto.FeeStandardAddDto;
import com.gizwits.lease.fee.dto.FeeStandardDto;
import com.gizwits.lease.fee.dto.FeeStandardEditDto;
import com.gizwits.lease.fee.dto.FeeStandardQueryDto;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.wallet.dto.DepositOrderQuery;

import java.util.List;

/**
 * <p>
 * 收费模式 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-07-04
 */
public interface FeeStandardService extends IService<FeeStandard> {
	Page<FeeStandardDto> list(Pageable<FeeStandardQueryDto> pageable);
	FeeStandardDto detail(Integer id);
	FeeStandardDto detail(String province, String city);
	void add(FeeStandardAddDto dto, Integer sysUserId);
	void edit(FeeStandardEditDto dto);
	void delete(List<Integer> ids);
	List<String> gitCity();

	/**
	 * 返回id
	 * @param city
	 * @return
	 */

	FeeStandard getFeeStandard(String city);

	JSONArray byFeeStandardId(DepositOrderQuery depositOrderQuery);

}
