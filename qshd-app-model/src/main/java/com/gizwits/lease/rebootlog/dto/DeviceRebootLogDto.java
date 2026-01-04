package com.gizwits.lease.rebootlog.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-02
 */
@Data
public class DeviceRebootLogDto  {



    /**
     * 创建时间
     */
    private Date ctime;
    /**
     * 柜子设备序列号
     */
    private String cabinetSno;
    /**
     * 柜子mac地址
     */
    private String cabinetMac;


}
