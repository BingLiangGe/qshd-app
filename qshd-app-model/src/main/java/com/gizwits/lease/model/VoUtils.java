package com.gizwits.lease.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;

public class VoUtils {
	public static <T, V> void toVo(V dto, T vo) {
		if (null != dto) {
			BeanUtils.copyProperties(dto, vo);
		}
	}

	public static <T, V> List<T> toVo(List<V> list, Class<T> clazz) {
		List<T> result = new ArrayList<T>();
		if (CollectionUtils.isEmpty(list)) {
			return result;
		}
		for (Iterator<V> iterator = list.iterator(); iterator.hasNext();) {
			V source = iterator.next();
			try {
				T target = clazz.newInstance();
				toVo(source, target);
				result.add(target);
			} catch (BeansException | InstantiationException | IllegalAccessException e) {
				e.printStackTrace();
			}
		}
		return result;
	}
}
