package com.gizwits.lease.user.service.impl;

import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.user.dao.UserMessageDao;
import com.gizwits.lease.user.entity.UserMessage;
import com.gizwits.lease.user.service.UserMessageService;
import org.springframework.stereotype.Service;

@Service
public class UserMessageServiceImpl extends ServiceImpl<UserMessageDao,UserMessage> implements UserMessageService {


}
