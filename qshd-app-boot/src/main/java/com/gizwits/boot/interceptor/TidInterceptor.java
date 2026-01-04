package com.gizwits.boot.interceptor;

import com.gizwits.boot.utils.StringKit;
import com.gizwits.boot.utils.WebUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.DecimalFormat;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-05-21 23:28:45
 */
@Component
public class TidInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(TidInterceptor.class);

    private static final DecimalFormat decimalFormat = new DecimalFormat(",###");

    private long start = 0L;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        start = System.currentTimeMillis();
        String tid = request.getParameter("tid");
        if (StringKit.isEmpty(tid)) {
            tid = StringKit.getTid();
        }

        MDC.put("tid", tid);

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {

        long end = System.currentTimeMillis();
        logger.info("uri={}|request cost {} ms", WebUtil.getRequestPath(request), decimalFormat.format(end - start));
    }
}
