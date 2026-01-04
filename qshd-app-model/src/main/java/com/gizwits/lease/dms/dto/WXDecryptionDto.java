package com.gizwits.lease.dms.dto;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-07 10:56
 * @Description: ${Description}
 */
@Data
public class WXDecryptionDto {
    @NotBlank
    String openid;

    @NotBlank
    String encryptedData;

    @NotBlank
    String iv;
}
