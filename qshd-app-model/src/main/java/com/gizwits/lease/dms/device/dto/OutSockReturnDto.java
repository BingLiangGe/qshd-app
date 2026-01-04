package com.gizwits.lease.dms.device.dto;

import com.gizwits.lease.dms.device.entity.DmsPlanImg;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OutSockReturnDto {

    private Integer id;

    /**
     * 出库批次
     */
    private String batch;

    /**
     * 出库时间
     */
    private Date ctime;

    /**
     * 出库类型
     */
    private Integer type;

    /**
     * 创建人id
     */
    private Integer userId;

    /**
     * 创建人名称
     */
    private String userName;

    /**
     * 出库数量
     */
    private Integer number;

    /**
     * 接收方
     */
    private String collect;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 确认时间
     */
    private Date confirmDate;

    /**
     * 图片集合
     */
    private List<DmsPlanImg> imgList;

    /**
     * 仓库Id
     */
    private Integer depotId;

}
