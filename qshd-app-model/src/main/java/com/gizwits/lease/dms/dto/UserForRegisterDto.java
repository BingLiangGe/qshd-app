package com.gizwits.lease.dms.dto;

import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-08 14:37
 * @Description: ${Description}
 */
@Data
public class UserForRegisterDto {
    private Integer id;
    private String userName;
    private String mobile;
    private String password;
    private Integer terminal;
    private String country;
    private String province;
    private String city;
    private Integer depotId;
    private String[] cabinetSnos;
    private Integer agentOrOperatorId;
    private Integer type;


}
