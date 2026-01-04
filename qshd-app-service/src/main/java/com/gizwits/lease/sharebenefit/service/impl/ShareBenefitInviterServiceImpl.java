package com.gizwits.lease.sharebenefit.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.sharebenefit.dao.ShareBenefitInviterDao;
import com.gizwits.lease.sharebenefit.entity.ShareBenefitInviter;
import com.gizwits.lease.sharebenefit.service.ShareBenefitInviterService;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.service.StationmasterActivityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author jw
 * @since 2020-03-17
 */
@Service
public class ShareBenefitInviterServiceImpl extends ServiceImpl<ShareBenefitInviterDao, ShareBenefitInviter> implements ShareBenefitInviterService {

    private static final Logger logger = LoggerFactory.getLogger(ShareBenefitInviterServiceImpl.class);

    @Autowired
    private StationmasterActivityService stationmasterActivityService;

    @Override
    public void insertShareBenefitInviter(StationUser stationUser, Integer inviteeId) {
        Integer stationUserId = stationUser.getId();
        logger.info("插入站长拉新分润邀请关系,站长ID{},拉新用户ID{}", stationUserId, inviteeId);
        if(stationUserId.equals(inviteeId)){
            logger.info("插入站长拉新分润邀请关系失败,站长不能拉新自己,站长ID{},拉新用户ID{}", stationUser.getId(), inviteeId);
            return;
        }

        Date date = new Date();
        StationmasterActivity activity = stationmasterActivityService.getActivityBy(stationUser.getCity(), date);
        if(Objects.isNull(activity)){
            logger.info("插入站长拉新分润邀请关系失败,有效活动不存在,站长ID{},拉新用户ID{}", stationUser.getId(), inviteeId);
            return;
        }

        //查询拉新用户的邀请关系
        ShareBenefitInviter shareBenefitInviter = selectOne(new EntityWrapper<ShareBenefitInviter>()
                .eq("invitee_id", inviteeId)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.nonNull(shareBenefitInviter)){
            if(stationUserId.equals(shareBenefitInviter.getStationUserId())){
                logger.info("插入站长拉新分润邀请关系失败,不能重复邀请,站长ID{},拉新用户ID{}", stationUser.getId(), inviteeId);
                return;
            }
            if(shareBenefitInviter.getStatus().equals(1)){
                logger.info("插入站长拉新分润邀请关系失败,已有邀请关系1,站长ID{},拉新用户ID{}", stationUser.getId(), inviteeId);
                return;
            }
            if(shareBenefitInviter.getIsShareBenefit().equals(1)){
                logger.info("插入站长拉新分润邀请关系失败,已有邀请关系2,站长ID{},拉新用户ID{}", stationUser.getId(), inviteeId);
                return;
            }
            //删除旧的邀请关系
            shareBenefitInviter.setIsDeleted(DeleteStatus.DELETED.getCode());
            shareBenefitInviter.setUtime(date);
            shareBenefitInviter.setRemark(shareBenefitInviter.getStationUserId()+"拉新关系已经被"+stationUserId+"替换");
            updateById(shareBenefitInviter);
            //插入新的邀请关系
            ShareBenefitInviter shareBenefitInviter1 = new ShareBenefitInviter();
            shareBenefitInviter1.setStationUserId(stationUserId);
            shareBenefitInviter1.setInviteeId(inviteeId);
            shareBenefitInviter1.setInvitationTime(date);
            shareBenefitInviter1.setUtime(date);
            shareBenefitInviter1.setActivityId(activity.getId());
            shareBenefitInviter1.setStatus(0);
            shareBenefitInviter1.setIsShareBenefit(0);
            shareBenefitInviter1.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
            insert(shareBenefitInviter1);
        }else{
            //插入新的邀请关系
            ShareBenefitInviter shareBenefitInviter1 = new ShareBenefitInviter();
            shareBenefitInviter1.setStationUserId(stationUserId);
            shareBenefitInviter1.setInviteeId(inviteeId);
            shareBenefitInviter1.setInvitationTime(date);
            shareBenefitInviter1.setUtime(date);
            shareBenefitInviter1.setActivityId(activity.getId());
            shareBenefitInviter1.setStatus(0);
            shareBenefitInviter1.setIsShareBenefit(0);
            shareBenefitInviter1.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
            insert(shareBenefitInviter1);
        }
        logger.info("插入站长拉新分润邀请关系成功,站长ID{},拉新用户ID{}", stationUser.getId(), inviteeId);
    }

    @Override
    public void deleteShareBenefitInviter(Integer inviteeId) {
        logger.info("删除站长拉新分润邀请关系,拉新用户ID{}", inviteeId);
        ShareBenefitInviter shareBenefitInviter = selectOne(new EntityWrapper<ShareBenefitInviter>()
                .eq("invitee_id", inviteeId)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.isNull(shareBenefitInviter)){
            logger.info("删除站长拉新分润邀请关系失败,有效关系不存在,拉新用户ID{}", inviteeId);
            return;
        }
        shareBenefitInviter.setUtime(new Date());
        shareBenefitInviter.setIsDeleted(DeleteStatus.DELETED.getCode());
        shareBenefitInviter.setRemark("站长"+shareBenefitInviter.getStationUserId()+"与用户"+inviteeId+"拉新关系已经被删除");
        updateById(shareBenefitInviter);
        logger.info("删除站长拉新分润邀请关系成功,站长ID{},拉新用户ID{}", shareBenefitInviter.getStationUserId(), inviteeId);
    }
}
