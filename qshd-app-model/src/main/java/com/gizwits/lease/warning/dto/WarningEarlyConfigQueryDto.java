package com.gizwits.lease.warning.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 预警信息的配置
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@Data
public class WarningEarlyConfigQueryDto implements Serializable {

    /**
     * 预警名称
     */
    private String warningName;
    /**
     * 预警类型，内置：1.硬件故障、2.软件故障
     */
    private Integer type;
    /**
     * 预警级别，内置：1.紧急、2.常规
     */
    private Integer level;

    @JsonIgnore
    /**分页大小*/
    private Integer pagesize;

    @JsonIgnore
    /**分页开始页*/
    private Integer start;


}
