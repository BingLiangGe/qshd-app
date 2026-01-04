package com.gizwits.lease.dms.dto;



import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class DmsUserDto {
    /**
     * 主键,
     */
    private Integer id;
    /**
     * 用户名
     */
    private String username;
    /**
     * 添加时间
     */
    private Date ctime;
    /**
     * 更新时间
     */
    private Date utime;

    /**
     * 密码
     */
    private String password;
    /**
     * 手机,绑定时程序上控制唯一
     */
    private String mobile;


    /**
     * 国家
     */
    private String country;

    /**
     * 省
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 备注
     */
    private String remark;
    /**
     * 验证码
     */
    private String code;
    /**
     * 最后一次登录时间
     */
    private Date lastLoginTime;
    /**
     * 是否删除：0未删除 1已删除
     */
    private Integer isDeleted;

    /**
     * 0:通用
     * 1:微信小程序
     * 2.分仓管理员
     * 3.总仓管理员
     */
    private Integer terminal;

    /**
     * 仓库id
     */
    private Integer depotId;

    /**
     * 绑定柜子集合
     */
    private List<DmsUserBindCabinet> dmsUserBindCabinets;

    /** 代理商/运营商id */
    private Integer agentOrOperatorId;

    /** 所属商家类型 */
    private Integer type;

}
