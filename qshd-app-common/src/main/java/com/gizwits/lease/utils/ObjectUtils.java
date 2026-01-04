package com.gizwits.lease.utils;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;

public class ObjectUtils {

	public static <V> V ifNull(V v1, V v2) {
		return v1 == null ? v2 : v1;
	}

	/**
	 * 判断t是否为null或者空的数组，集合，映射
	 * @param t
	 * @param <T>
	 * @return
	 */
	public static <T> boolean isNullOrEmpty(T t) {
		if (t == null) {
			return true;
		}
		if (t instanceof Collection && isEmptyCollection((Collection)t)) {
			return true;
		}
		if (t instanceof Map && isEmptyMap((Map)t)) {
			return true;
		}
		if (t.getClass().isArray() && isEmptyArray(t)) {
			return true;
		}
		return false;
	}

	public static boolean isEmptyCollection(Collection collection) {
		return collection.size() == 0;
	}

	public static boolean isEmptyMap(Map map) {
		return map.size() == 0;
	}

	public static <T> boolean isEmptyArray(T t) {
		if (t == null || !t.getClass().isArray()) {
			throw new IllegalArgumentException("argument is null or not array type.");
		}

		return Array.getLength(t) == 0;
	}
}
