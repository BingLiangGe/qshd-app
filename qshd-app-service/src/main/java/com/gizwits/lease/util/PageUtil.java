package com.gizwits.lease.util;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class PageUtil {

    private static final Logger logger = LoggerFactory.getLogger(PageUtil.class);

    public static <T> Page<T> buildPageData(Pageable query, List<T> data, int total) {
        Page page = new Page();
//        try {
            //BeanUtils.copyProperties(query, page);
//        } catch (IllegalAccessException e) {
//            logger.error("", e);
//        } catch (InvocationTargetException e) {
//            logger.error("", e);
//        }

        page.setRecords(data);
        page.setTotal(total);
        page.setSize(query.getSize());
        return page;
    }

}
