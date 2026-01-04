package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.DmsReceiveQueryDto;
import com.gizwits.lease.dms.device.dto.DmsReceiveReturnDto;
import com.gizwits.lease.dms.device.entity.DmsReceive;

public interface IDmsReceiveService extends IService<DmsReceive> {

    Page<DmsReceiveReturnDto> pageList(Pageable<DmsReceiveQueryDto> pageable);

}
