package com.gizwits.lease.electricvehicle.entity.vo;

import com.baomidou.mybatisplus.annotations.TableField;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.user.entity.User;
import lombok.Data;

import java.util.Date;

@Data
public class ElectricVehicleUserListVo {

    /**
     * 方便导出功能，封装返回
     * */

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 车牌号
     */
    private String licensePlateNumber;

    /**
     * 车架号
     */
    private String frameNumber;

    /**
     * 所属企业
     */
    @TableField("affiliated_enterprises")
    private String affiliatedEnterprises;

    /**
     * 手机,绑定时程序上控制唯一
     */
    private String mobile;

    /** 用户id */
    private Integer userId;

}
