package com.gizwits.lease.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.config
 * @Author: Micheal.chen
 * @CreateTime: 2019-08-14 19:08
 * @Description: 过滤器创建
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean someFilterRegistration1() {
        //新建过滤器注册类
        FilterRegistrationBean registration = new FilterRegistrationBean ();
        // 添加我们写好的过滤器
        registration.setFilter( new ServerFilter());
        // 设置过滤器的URL模式
        registration.addUrlPatterns("/*");
        // 设置过滤器配置参数
        registration.addInitParameter("encoding", "UTF-8");
        // 设置过滤器名称
        registration.setName("requestFilter");
        //设置过滤顺序，从小到大依次执行
        registration.setOrder(1);
        return registration;
    }
}
