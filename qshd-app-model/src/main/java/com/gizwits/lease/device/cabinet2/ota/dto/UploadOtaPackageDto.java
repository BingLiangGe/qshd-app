package com.gizwits.lease.device.cabinet2.ota.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-29 16:57
 * @Description: 运营管理后台创建柜子升级包
 */
@Data
public class UploadOtaPackageDto {
   private String name;
   private String version;
   private String hwVersion;
   private String comment;
   private Integer type;  //type 0.柜子apk  1.单元仓固件2.消防固件3.系统固件
   private String checksum;
}
