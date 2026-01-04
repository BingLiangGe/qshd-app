package com.gizwits.lease.protocol.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.lease.protocol.entity.UserProtDto;
import com.gizwits.lease.protocol.entity.UserProtocol;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.protocol.entity.UserProtocolDto;
import com.gizwits.lease.protocol.entity.addOrUpdateUserProtocolDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2019-03-26
 */
public interface UserProtocolService extends IService<UserProtocol> {

    /**
     * 添加用户协议
     * @param
     * @return
     */
    boolean addUserProtocol(addOrUpdateUserProtocolDto dto);

    /**
     * 更新用户协议
     * @param
     * @return
     */
    boolean updateUserProtocol(addOrUpdateUserProtocolDto dto);

    /**
     * 协议列表
     * @return
     */
    List<UserProtDto> list();

    /**
     * 小程序协议列表 id 为0 请求所有协议名； id 不为0 ,请求一条协议内容 ; id 为-1 ，返回用户主协议
     */
    List<UserProtocolDto> getUserProtocolDto(Integer id);

    /**
     * 图片上传
     * @param fileList
     * @return
     */

    String uploadCover(List<MultipartFile> fileList);


    /**
     * 返回用户协议状态 true 没有同意协议/协议有更新 false 用户协议已同意
     * @return
     */
    boolean protocolStatus();

    /**
     * 更新用户协议记录
     * @return
     */
    boolean updateProtocolRecord();

    /**
     * protocolId -1 租金协议  -2 押金协议   大于0  为协议id
     * @param protocolId
     * @return
     */
    UserProtocol getUserProtocolByType(Integer protocolId);

}
