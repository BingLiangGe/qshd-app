package com.gizwits.lease.util;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.activity.entity.ActivityLotteryRecord;
import com.gizwits.lease.activity.service.ActivityLotteryRecordService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.enums.PrizeEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Component
public class AwardUtils {
    protected static Logger logger = LoggerFactory.getLogger(AwardUtils.class);

    private static ActivityLotteryRecordService activityLotteryRecordService;

    @Autowired
    public void setActivityLotteryRecordService(ActivityLotteryRecordService activityLotteryRecordService) {
        AwardUtils.activityLotteryRecordService = activityLotteryRecordService;
    }

    @Transactional
    public static synchronized ActivityLotteryRecord Luckdraw(Integer userId,String userNmae) throws ParseException {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 三个时间段
        // 上午时间段
        Date sDate1 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getAwardTimeBegins());
        Date edate1 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getAwardTimeEnd());

        // 中午时间段
        Date sDate2 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getAwardTimeBegins2());
        Date edate2 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getAwardTimeEnd2());

        // 晚上时间段
        Date sDate3 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getAwardTimeBegins3());
        Date edate3 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getAwardTimeEnd3());
        Date nowDate = new Date();  //当前时间

        List<PrizeEnum> prizeEnums = new ArrayList<>();
        ActivityLotteryRecord al1 = null;
        ActivityLotteryRecord al2 = null;
        ActivityLotteryRecord al3 = null;

        //如果在大奖时刻  分别添加大奖进入奖池
        if(nowDate.getTime() > sDate1.getTime() && nowDate.getTime() < edate1.getTime()){
            // 验证这个时间段有没有发出对应的大奖
            al1 = activityLotteryRecordService.selectOne(new EntityWrapper<ActivityLotteryRecord>()
                    .eq("lv",2).between("ctime",sDate1,edate1));
            if(Objects.isNull(al1)){
                prizeEnums.add(PrizeEnum.TWO);
            }
        }else if(nowDate.getTime() > sDate2.getTime() && nowDate.getTime() < edate2.getTime()){
            al2 = activityLotteryRecordService.selectOne(new EntityWrapper<ActivityLotteryRecord>()
                    .eq("lv",2).between("ctime",sDate2,edate2));
            if(Objects.isNull(al2)){
                prizeEnums.add(PrizeEnum.TWO);
            }
        }else if(nowDate.getTime() > sDate3.getTime() && nowDate.getTime() < edate3.getTime()){
            al3 = activityLotteryRecordService.selectOne(new EntityWrapper<ActivityLotteryRecord>()
                    .eq("lv",1).between("ctime",sDate3,edate3));
            if(Objects.isNull(al3)){
                prizeEnums.add(PrizeEnum.ONE);
            }
        }

        //添加固定奖品
        prizeEnums.add(PrizeEnum.THREE);
        prizeEnums.add(PrizeEnum.FOUR);
        prizeEnums.add(PrizeEnum.FIVE);
        prizeEnums.add(PrizeEnum.SIX);
        RandomPower rp = new RandomPower(prizeEnums);
        // 从奖池中抽出所中奖品名称
        String awardName = rp.doSelect();
        // 默认奖品等级
        Integer lv = 0;

        // 抽奖记录实体赋值
        ActivityLotteryRecord activityLotteryRecord = new ActivityLotteryRecord();
        activityLotteryRecord.setCtime(new Date());
        activityLotteryRecord.setIsDeleted(0);
        activityLotteryRecord.setLckyDrawTime(new Date());
        activityLotteryRecord.setUserId(userId);
        activityLotteryRecord.setUserName(userNmae);

        // 如果抽中了大奖
        if(awardName.equals("ONE") || awardName.equals("TWO")){
            // 验证是否在大奖发放时间段
            if(nowDate.getTime() > sDate1.getTime() && nowDate.getTime() < edate1.getTime()){
                // 如果在大奖时间段已抽出大奖 替换抽出奖品
                if(Objects.nonNull(al1)){
                    activityLotteryRecord.setWinPrizes("充电宝");
                    lv = 6;
                }else {
                    // 验证并发是否真的可以发奖
                    Integer count = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                            .eq("lv",2).between("ctime",sDate1,edate1));
                    if(count > 0){
                        activityLotteryRecord.setWinPrizes("充电宝");
                        lv = 6;
                    }else {
                        activityLotteryRecord.setWinPrizes("电动车");
                        lv = 2;
                    }
                }
            }else if(nowDate.getTime() > sDate2.getTime() && nowDate.getTime() < edate2.getTime()){
                if(Objects.nonNull(al2)){
                    activityLotteryRecord.setWinPrizes("充电宝");
                    lv = 6;
                }else {
                    Integer count = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                            .eq("lv",2).between("ctime",sDate2,edate2));
                    if(count > 0){
                        activityLotteryRecord.setWinPrizes("充电宝");
                        lv = 6;
                    }else {
                        activityLotteryRecord.setWinPrizes("电动车");
                        lv = 2;
                    }
                }
            }else if(nowDate.getTime() > sDate3.getTime() && nowDate.getTime() < edate3.getTime()){
                if(Objects.nonNull(al3)){
                    activityLotteryRecord.setWinPrizes("充电宝");
                    lv = 6;
                }else {
                    Integer count = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                            .eq("lv",1).between("ctime",sDate3,edate3));
                    if(count > 0){
                        activityLotteryRecord.setWinPrizes("充电宝");
                        lv = 6;
                    }else {
                        activityLotteryRecord.setWinPrizes("手机");
                        lv = 1;
                    }
                }
            }else {
                activityLotteryRecord.setWinPrizes("充电宝");
                lv = 6;
            }
        //如果抽中了三等奖
        }else if(awardName.equals("THREE")){
            // 验证三等奖发放个数是否已经超出了配置
            // 得到三等奖配置数目
            Integer blCount = SysConfigUtils.get(CommonSystemConfig.class).getBluetoothHeadsetConfiguration();
            // 得到三等奖发放数
            Integer count = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                            .eq("lv",3));
            // 如果配置数 等于 发放数 替换奖品
            if(blCount <= count){
                activityLotteryRecord.setWinPrizes("充电宝");
                lv = 6;
            }else {
                activityLotteryRecord.setWinPrizes("蓝牙耳机");
                lv = 3;
            }
        // 如果抽中了5等奖
        }else if(awardName.equals("FIVE")){
            Integer pbCount = SysConfigUtils.get(CommonSystemConfig.class).getPowerBankConfiguration();
            Integer count = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                    .eq("lv",5));
            if(pbCount <= count){
                activityLotteryRecord.setWinPrizes("充电宝");
                lv = 6;
            }else {
                activityLotteryRecord.setWinPrizes("骑手专用雨衣");
                lv = 5;
            }
        // 如果抽中了4等奖
        }else if(awardName.equals("FOUR")){
            Integer pbCount = SysConfigUtils.get(CommonSystemConfig.class).getBigChargingTreasure();
            Integer count = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                    .eq("lv",4));
            if(pbCount <= count){
                activityLotteryRecord.setWinPrizes("充电宝");
                lv = 6;
            }else {
                activityLotteryRecord.setWinPrizes("大容量充电宝");
                lv = 4;
            }
        // 如果抽中了6等奖
        }else if(awardName.equals("SIX")){
            // 如果在第一个活动时间没有人中奖  第二个活动时间随机送出一个大奖
            Integer count = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                    .eq("lv",2));
            if(nowDate.getTime() > sDate2.getTime() && nowDate.getTime() < edate2.getTime() && count == 0){
                activityLotteryRecord.setWinPrizes("电动车");
                lv = 2;
            }else {
                activityLotteryRecord.setWinPrizes("充电宝");
                lv = 6;
            }

        }
        // 最终标记抽中奖品等级
        activityLotteryRecord.setLv(lv);

        // 保存抽奖记录
        boolean isTrue = activityLotteryRecordService.insert(activityLotteryRecord);

        // 保存成功
        if(isTrue){
            logger.info(activityLotteryRecord.getWinPrizes());
            return activityLotteryRecord;
        }
        return null;
    }

}
