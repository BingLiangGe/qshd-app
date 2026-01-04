package com.gizwits.lease.warning.dto;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 预警信息记录
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@Data
public class WarningEarlyInfoLevelDto {

    /**
     * 预警级别，内置：1.紧急、2.常规
     */
    private Integer level;

    private Integer levelNum;

}
