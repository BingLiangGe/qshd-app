package com.gizwits.lease.protocol.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.common.MessageCodeConfig;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.enums.UserProtocolType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.protocol.entity.UserProtDto;
import com.gizwits.lease.protocol.entity.UserProtocol;
import com.gizwits.lease.protocol.dao.UserProtocolDao;
import com.gizwits.lease.protocol.entity.UserProtocolDto;
import com.gizwits.lease.protocol.entity.addOrUpdateUserProtocolDto;
import com.gizwits.lease.protocol.entity.*;
import com.gizwits.lease.protocol.service.UserProtocolRecordService;
import com.gizwits.lease.protocol.service.UserProtocolService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-03-26
 */
@Service
public class UserProtocolServiceImpl extends ServiceImpl<UserProtocolDao, UserProtocol> implements UserProtocolService {

    private static final Logger logger = LoggerFactory.getLogger(UserProtocolServiceImpl.class);

    private static final Integer LIST_NUMBER = 0;  //返回小程序协议列表
    private static final Integer MASTER_NUMBER = -1; //返回小程序主用户协议


    @Autowired
    private UserService userService;

    @Autowired
    private UserProtocolRecordService uprService;

    @Override
    public boolean addUserProtocol(addOrUpdateUserProtocolDto dto) {
        Integer protocolType = dto.getProtocolType();
        UserProtocol userProtocol = selectOne(new EntityWrapper<UserProtocol>().eq("protocol_type",protocolType));
        if(Objects.nonNull(userProtocol)){  //只能创建一条用户主协议
            if(UserProtocolType.MASTER_AGREEMENT.getCode().equals(protocolType)){
                LeaseException.throwSystemException("0","主用户协议已存在，不能重复创建！");
            } else if(UserProtocolType.TIME_PACKAGE.getCode().equals(protocolType)){
                LeaseException.throwSystemException("0","租金协议已存在，不能重复创建！");
            } else if(UserProtocolType.DEPOSIT.getCode().equals(protocolType)){
                LeaseException.throwSystemException("0","押金协议已存在，不能重复创建！");
            }
        }
        UserProtocol protocol = new UserProtocol();
        protocol.setProtocolName(dto.getProtocolName());
        protocol.setProtocolNumber(dto.getProtocolNumber());
        protocol.setProtocolType(protocolType);
        checkLength(dto.getProtocolInfo());
        protocol.setProtocolInfo(dto.getProtocolInfo());
        Date nowDate = new Date();
        protocol.setUtime(nowDate);
        return insert(protocol);
    }

    @Override
    public boolean updateUserProtocol(addOrUpdateUserProtocolDto dto) {
        if(UserProtocolType.MASTER_AGREEMENT.getCode().equals(dto.getProtocolType())){
            UserProtocol userProtocol = selectOne(new EntityWrapper<UserProtocol>().eq("protocol_type",UserProtocolType.MASTER_AGREEMENT.getCode()));
            if(Objects.nonNull(userProtocol) && !Objects.equals(dto.getId(),userProtocol.getId())){  //只能创建一条用户主协议
                LeaseException.throwSystemException("1","主用户协议已存在，不能重复创建！");
            }
        }
        UserProtocol protocol = new UserProtocol();
        protocol.setId(dto.getId());
        protocol.setProtocolName(dto.getProtocolName());
        protocol.setProtocolNumber(dto.getProtocolNumber());
        protocol.setProtocolType(dto.getProtocolType());
        checkLength(dto.getProtocolInfo());
        protocol.setProtocolInfo(dto.getProtocolInfo());
        Date nowDate = new Date();
        protocol.setUtime(nowDate);
        return updateById(protocol);
    }

    @Override
    public List<UserProtDto> list() {
        List<UserProtocol> userProtocols = selectList(new EntityWrapper<UserProtocol>().orderBy("utime", false));
        List<UserProtDto> list = new ArrayList<>();
        for(UserProtocol up: userProtocols){
            UserProtDto userProtDto = new UserProtDto();
            userProtDto.setId(up.getId());
            userProtDto.setUtime(up.getUtime());
            userProtDto.setProtocolInfo(up.getProtocolInfo());
            userProtDto.setProtocolName(up.getProtocolName());
            userProtDto.setProtocolNumber(up.getProtocolNumber());
            if(UserProtocolType.ORDIBARY.getCode().equals(up.getProtocolType())){
                userProtDto.setProtocolType(UserProtocolType.ORDIBARY.getMessage());
            } else if (UserProtocolType.MASTER_AGREEMENT.getCode().equals(up.getProtocolType())){
                userProtDto.setProtocolType(UserProtocolType.MASTER_AGREEMENT.getMessage());
            } else if (UserProtocolType.TIME_PACKAGE.getCode().equals(up.getProtocolType())){
                userProtDto.setProtocolType(UserProtocolType.TIME_PACKAGE.getMessage());
            } else if (UserProtocolType.DEPOSIT.getCode().equals(up.getProtocolType())){
                userProtDto.setProtocolType(UserProtocolType.DEPOSIT.getMessage());
            }
            list.add(userProtDto);
        }
        return list;
    }

    @Override
    public List<UserProtocolDto> getUserProtocolDto(Integer id) {
        List<UserProtocolDto> userProtocolDtos = new ArrayList<>();
        if(LIST_NUMBER.equals(id)){  //返回协议列表
            List<UserProtocol> userProtocols = selectList(new EntityWrapper<UserProtocol>().orderBy("utime",false));
            for (UserProtocol up : userProtocols){
                UserProtocolDto userProtocolDto = new UserProtocolDto();
                userProtocolDto.setProtocolName(up.getProtocolName());
                userProtocolDto.setId(up.getId());
                userProtocolDtos.add(userProtocolDto);
            }
        } else if (MASTER_NUMBER.equals(id)) { //返回用户主协议协议
            UserProtocol userProtocol = selectOne(new EntityWrapper<UserProtocol>().eq("protocol_type",UserProtocolType.MASTER_AGREEMENT.getCode()));
            if(Objects.nonNull(userProtocol)){
                UserProtocolDto userProtocolDto = new UserProtocolDto();
                userProtocolDto.setProtocolInfo(userProtocol.getProtocolInfo());
                userProtocolDtos.add(userProtocolDto);
            }
        } else if (Objects.nonNull(id)){  //返回普通协议内容
            UserProtocol userProtocol = selectOne(new EntityWrapper<UserProtocol>().eq("id",id));
            if(Objects.nonNull(userProtocol)){
                UserProtocolDto userProtocolDto = new UserProtocolDto();
                userProtocolDto.setProtocolInfo(userProtocol.getProtocolInfo());
                userProtocolDtos.add(userProtocolDto);
            }
        }
        return userProtocolDtos;
    }

    /** 校验文件大小 */
    private void checkLength(String info){
        int length = info.getBytes().length;
        double rom = length / 1024 / 1024;
        int m = 10;  //最大长度
        if(rom >= 10){
            LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_IMAGE_FAIL,"文件不能大于10M！");
        }

    }

    /**
     *  根据流存储文件，返回文件名
     * @param
     * @return
     */
    public String uploadCover(List<MultipartFile> fileList) {
        List<String> urlList = new ArrayList<>();
        for(MultipartFile file : fileList){
            String originalFilename = file.getOriginalFilename();
            logger.info("upload file name {}", originalFilename);
            int index = originalFilename.lastIndexOf(".");
            if (index < 0) {
                LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_IMAGE_FAIL,"格式不正确！");
            }
            String suffixList = SysConfigUtils.get(MessageCodeConfig.class).getPictureType();
            String suffix = originalFilename.substring(index + 1);
            if (!suffixList.contains(suffix.trim().toLowerCase())) {
                LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_IMAGE_FAIL,"格式不正确！");
            }
            //文件路径
            String protocolPath = SysConfigUtils.get(CommonSystemConfig.class).getProtocolPath();
            if (StringUtils.isBlank(protocolPath)) {
                logger.error("protocolPath config {}", protocolPath);
                LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_IMAGE_FAIL);
            }

            try {
                String newFilename = UUID.randomUUID() + "." + suffix;
                if (!StringUtils.endsWith(protocolPath, "/")) {
                    protocolPath += "/";
                }

                String savePath = protocolPath + newFilename;
                file.transferTo(new File(savePath));
                logger.info("protocolSave file {}", savePath);
                //服务器路径
                String protocolhost = SysConfigUtils.get(CommonSystemConfig.class).getProtocolHostContext();
                logger.info("protocolhost1:" + protocolhost);
                if(!StringUtils.endsWith(protocolhost, "/")){
                    protocolhost += "/";
                }

                String protocolUrl = protocolhost + newFilename;
                logger.info("protocolUrl:" + protocolhost);
                urlList.add(protocolUrl);
            } catch (IOException e) {
                logger.error("upload UserProtocol fail", e);
                LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_IMAGE_FAIL);
                return null;
            }
        }
        return StringUtils.join(urlList, ";");
    }

    @Override
    public boolean protocolStatus() {
        //查询用户协议记录，为空，返回true，不为空，与最新协议编号对比，如果不一致，返回true，反之false
        User user = userService.getCurrentUser();
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        UserProtocolRecord userProtocolRecord = uprService.getUserProtocolRecordByUserId(user.getId());
        if(Objects.isNull(userProtocolRecord)){
            return true;
        }


        UserProtocol protocol = selectOne(new EntityWrapper<UserProtocol>()
                .eq("protocol_type", UserProtocolType.MASTER_AGREEMENT.getCode()));
        if(Objects.nonNull(protocol)){
            String protocolNumber = protocol.getProtocolNumber();
            if( !protocolNumber.equals(userProtocolRecord.getProtocolNumber())){
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean updateProtocolRecord() {
        User user = userService.getCurrentUser();
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        UserProtocol protocol = selectOne(new EntityWrapper<UserProtocol>()
                .eq("protocol_type", UserProtocolType.MASTER_AGREEMENT.getCode()));
        if(Objects.isNull(protocol)){
            LeaseException.throwSystemException("2","主用户协议不存在!");
        }

        UserProtocolRecord userProtocolRecord = uprService.getUserProtocolRecordByUserId(user.getId());
        Date nowDate = new Date();
        if(Objects.isNull(userProtocolRecord)){
           userProtocolRecord = new UserProtocolRecord();
           userProtocolRecord.setCtime(nowDate);
        }
        userProtocolRecord.setProtocolNumber(protocol.getProtocolNumber());
        userProtocolRecord.setUserId(user.getId());
        userProtocolRecord.setUtime(nowDate);

        if(Objects.isNull(userProtocolRecord.getId())){
            return uprService.insert(userProtocolRecord);
        } else {
            return uprService.updateById(userProtocolRecord);
        }
    }

    @Override
    public UserProtocol getUserProtocolByType(Integer protocolId) {
        if(Objects.isNull(protocolId)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        UserProtocol protocol;
        if(protocolId < 0){
            if(protocolId.intValue() == -1){
                protocolId = UserProtocolType.TIME_PACKAGE.getCode();
            } else if (protocolId.intValue() == -2){
                protocolId = UserProtocolType.DEPOSIT.getCode();
            } else if (protocolId.intValue() == -3) {
                protocolId = UserProtocolType.MASTER_AGREEMENT.getCode();
            }
            protocol = selectOne(new EntityWrapper<UserProtocol>()
                    .eq("protocol_type", protocolId)
                    .orderBy("id", false)
                    .last("limit 1"));
        } else {
            protocol = selectOne(new EntityWrapper<UserProtocol>()
                    .eq("id", protocolId));
        }
        return protocol;
    }
}
