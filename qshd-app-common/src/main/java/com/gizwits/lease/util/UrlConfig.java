package com.gizwits.lease.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author jw
 * @date 2020/3/17 15:55
 * @description
 */
@Configuration
public class UrlConfig {

    @Value("${config.shareBenefitUrl}")
    private String shareBenefitUrl;

    public String getShareBenefitUrl() {
        return shareBenefitUrl;
    }

    public void setShareBenefitUrl(String shareBenefitUrl) {
        this.shareBenefitUrl = shareBenefitUrl;
    }
}
