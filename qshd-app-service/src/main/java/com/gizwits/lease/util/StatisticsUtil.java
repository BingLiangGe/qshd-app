package com.gizwits.lease.util;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.utils.ParamUtil;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

public class StatisticsUtil {

	public static double calcIncreasePercent(Number pre, Number next) {
		return ParamUtil.isNullOrZero(pre) || next == null ? 0 :
				BigDecimal.valueOf(next.doubleValue() - pre.doubleValue())
						.divide(BigDecimal.valueOf(pre.doubleValue()), 2, BigDecimal.ROUND_HALF_UP)
						.doubleValue();
	}

	public static boolean statRecordExist(BaseMapper baseMapper, Date ctime) {
		Integer count = baseMapper.selectCount(new EntityWrapper().where("date(ctime)='" +
				DateFormatUtils.format(ctime, "yyyy-MM-dd") + "'"));
		return count > 0;
	}
}
