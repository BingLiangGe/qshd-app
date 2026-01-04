package com.gizwits.lease.integral;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.integral.dto.TitleQueryDto;
import com.gizwits.lease.integral.entity.Title;

public interface TitleService extends IService<Title> {

    Page<Title> pageList(Pageable<TitleQueryDto> pageable);

    boolean edit(Title title);

    boolean add(Title title);

}
