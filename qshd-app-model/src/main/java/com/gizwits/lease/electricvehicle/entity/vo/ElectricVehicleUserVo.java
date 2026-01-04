package com.gizwits.lease.electricvehicle.entity.vo;

import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.user.entity.User;
import lombok.Data;

import java.util.Date;

@Data
public class ElectricVehicleUserVo {
    /**
     * id
     */
   private Integer id;

    /**
     * 车辆id
     */
    private ElectricVehicle electricVehicle;

    /**
     * 用户id
     */
    private User userId;

    /**
     * 状态
     * 0:正常,1:删除
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 返点状态
     */
    private Integer pointStatus;

    /**
     * 返点时间
     */
    private Date pointTime;
}
