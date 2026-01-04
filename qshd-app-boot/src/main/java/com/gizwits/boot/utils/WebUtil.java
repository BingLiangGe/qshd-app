package com.gizwits.boot.utils;

import javax.servlet.http.HttpServletRequest;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-05-21 23:33:04
 */
public final class WebUtil {

    /**
     * 获取接口请求路径（不带ContextPath）
     */
    public static String getRequestPath(HttpServletRequest request) {

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        if (StringKit.isNotEmpty(contextPath) && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }

        return uri;
    }

}
