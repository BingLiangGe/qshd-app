package com.gizwits.lease.device.cabinet2.ota.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-01 17:19
 * @Description: ${Description}
 */
@Data
public class OtaPackageInfoDto {
    private Integer id;

    private String version;

    /**
     * type //0：柜子apk  1单元仓固件2.消防系统固件 3.柜子的固件
     */
    private Integer type;

    /**
     * 0:未验证1:已验证
     */
    private Integer status;

    private String name;

    private String downLoadUrl;
    /**
     * 软件存放路径
     */
    private String path;
    /**
     * 修改版本记录
     */
    private String content;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date ctime;
    /**
     * 0:未删除1：删除
     */
    private Integer isDeleted;

    private String checkSum;

    private Integer cabinetCount; //柜子总数
    private Integer updateSuccessCabinetCount;  //完成升级数量
    private Integer failCabinetCount;  //升级失败数量
//    private List<String> failUpdateCabinetMacList;
}
