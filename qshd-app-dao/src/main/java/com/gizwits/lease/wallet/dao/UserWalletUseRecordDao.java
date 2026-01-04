package com.gizwits.lease.wallet.dao;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.wallet.dto.UserWalletUseRecordDto;
import com.gizwits.lease.wallet.entity.UserWalletUseRecord;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户钱包操作记录表 Mapper 接口
 * </p>
 *
 * @author yinhui
 * @since 2017-07-28
 */
public interface UserWalletUseRecordDao extends BaseMapper<UserWalletUseRecord> {

    List<UserWalletUseRecordDto> listUserWalletUseRecord(Pageable pageable, @Param("userId") Integer userId, @Param("operation_type") Integer operationType);

    List<UserWalletUseRecordDto> refundList(UserWalletUseRecordDto userWalletUseRecordDto);

}