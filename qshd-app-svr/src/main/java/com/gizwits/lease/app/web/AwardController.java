package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.activity.dto.AwardDto;
import com.gizwits.lease.activity.entity.ActivityLotteryRecord;
import com.gizwits.lease.activity.service.ActivityLotteryRecordService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.station.dto.UserDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.AwardUtils;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@EnableSwagger2
@Api(description = "抽奖奖品接口")
@RequestMapping("/app/award")
public class AwardController extends BaseController {

    @Autowired
    private ActivityLotteryRecordService activityLotteryRecordService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    private static Integer count = 0;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "抽奖",notes = "抽奖",consumes = "application/json")
    @RequestMapping(value = "/draw",method = RequestMethod.POST)
    @Transactional
    public ResponseObject<AwardDto> draw(@RequestBody @Valid RequestObject<UserDto> requestObject) throws ParseException {
        //验证用户是否已授权
        User user = userService.selectById(requestObject.getData().getUserId());
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.INVALID_USER);
        }
        // 格式化时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 得到当前时间
        Date nowDate = new Date();

        // 的到配置抽奖开始结束时间
        Date DrawStartTime = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getDrawStartTime());
        Date DrawEndTime = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getDrawEndTime());
        // 验证是否抽奖时间
        if(nowDate.getTime() <= DrawStartTime.getTime() || nowDate.getTime() >= DrawEndTime.getTime()){
            LeaseException.throwSystemException(LeaseExceEnums.LOTTERY_TIME_NOT_STARTED);
        }
        // 简单验证并发
        count++;
        if(count < 200){
            // 的到配置双十一计算次数时间配置
            Date sDate1 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getRaffleBegins());
            Date edate1 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getRaffleEnd());
            //的到抽奖次数
//            Integer timeCount = 0;
            Integer timeNum = 0;

            // 的到99优惠卷个数
            Integer nineCount = userWalletChargeOrderService.selectCount(new EntityWrapper<UserWalletChargeOrder>()
                    .eq("is_refund",0)
                    .lt("fee",300)
                    .eq("status",5)
                    .eq("wallet_type", WalletEnum.COUPON.getCode())
                    .eq("user_id",user.getId())
            );

            // 得到在计算次数配置时间段内购买的不可退月卡
            timeNum = timePackageOrderService.selectCount(new EntityWrapper<TimePackageOrder>()
                    .between("pay_time",sDate1,edate1)
                    .eq("user_id",user.getId())
                    .eq("is_refund",0)
                    .eq("status", OrderStatus.PAYED.getCode())
                    .gt("fee",0)
                    .ne("num",93));

            // 根据天数计算 抽奖次数 (这里修改了规则 占时注释)
//            for(TimePackageOrder timePackageOrder : list){
//                timeNum = timeNum + timePackageOrder.getNum();
//            }
//            timeCount = timeNum / 31;

            // 得到当前用户的抽奖次数
            Integer recdCount = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                    .eq("user_id",requestObject.getData().getUserId()));
            //验证 是否无抽奖次数
            if(nineCount+timeNum-recdCount <= 0){
                LeaseException.throwSystemException(LeaseExceEnums.NO_LOTTERY_TIMES);
            }
            AwardDto awardDto = new AwardDto();
            //抽奖
            ActivityLotteryRecord activityLotteryRecord = AwardUtils.Luckdraw(requestObject.getData().getUserId(),user.getNickname());
            if(Objects.nonNull(activityLotteryRecord)){
                awardDto.setPrize(activityLotteryRecord.getWinPrizes());
                awardDto.setLv(activityLotteryRecord.getLv());
                awardDto.setFrequency(nineCount + timeNum - recdCount - 1);
            }
            return success(awardDto);
        }else {
            LeaseException.throwSystemException(LeaseExceEnums.SYSTEM_BUSY);
            return success();
        }
    }

    @Scheduled(cron = "*/1 * * * * ?") //每1秒执行一次
    public void drawJob(){
//        System.out.println("================================清空次数=========================================");
        count = 0;
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "抽奖记录",notes = "抽奖记录",consumes = "application/json")
    @RequestMapping(value = "/list",method = RequestMethod.POST)
    public ResponseObject list(@RequestBody @Valid RequestObject<UserDto> requestObject) throws ParseException {
        EntityWrapper<ActivityLotteryRecord> entityWrapper = new EntityWrapper<>();
        if(Objects.nonNull(requestObject.getData().getUserId())){
            entityWrapper.eq("user_id",requestObject.getData().getUserId());
        }
        entityWrapper.orderBy("ctime",false);
        entityWrapper.last("limit 50");
         List<ActivityLotteryRecord> list = activityLotteryRecordService.selectList(entityWrapper);
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "大奖记录",notes = "大奖记录",consumes = "application/json")
    @RequestMapping(value = "/bigaward",method = RequestMethod.POST)
    public ResponseObject bigaward() throws ParseException {
        Integer[] lv = {1,2};
        List<ActivityLotteryRecord> list = activityLotteryRecordService.selectList(new EntityWrapper<ActivityLotteryRecord>()
                .in("lv",lv));
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "抽奖次数",notes = "抽奖次数",consumes = "application/json")
    @RequestMapping(value = "/frequency",method = RequestMethod.POST)
    public ResponseObject frequency(@RequestBody @Valid RequestObject<UserDto> requestObject) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date sDate1 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getRaffleBegins());
        Date edate1 = sdf.parse(SysConfigUtils.get(CommonSystemConfig.class).getRaffleEnd());
        Integer timeCount = 0;
        timeCount = timePackageOrderService.selectCount(new EntityWrapper<TimePackageOrder>()
                .between("pay_time",sDate1,edate1)
                .eq("user_id",requestObject.getData().getUserId())
                .eq("is_refund",0)
                .eq("status", OrderStatus.PAYED.getCode())
                .gt("fee",0)
                .ne("num",93));
        Integer recdCount = activityLotteryRecordService.selectCount(new EntityWrapper<ActivityLotteryRecord>()
                .eq("user_id",requestObject.getData().getUserId()));
        // 的到99优惠卷个数
        Integer nineCount = userWalletChargeOrderService.selectCount(new EntityWrapper<UserWalletChargeOrder>()
                .eq("is_refund",0)
                .lt("fee",300)
                .eq("status",5)
                .eq("wallet_type", WalletEnum.COUPON.getCode())
                .eq("user_id",requestObject.getData().getUserId())
        );

        return success(nineCount + timeCount - recdCount);
    }

}
