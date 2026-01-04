package com.gizwits.lease.util;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.enums.UserMessageType;
import com.gizwits.lease.integral.RecordService;
import com.gizwits.lease.integral.StrategyService;
import com.gizwits.lease.integral.TitleService;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.integral.entity.Strategy;
import com.gizwits.lease.integral.entity.Title;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserMessage;
import com.gizwits.lease.user.service.UserMessageService;
import com.gizwits.lease.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Objects;


@Component
public class IntegralUtil {
    private static Logger logger = LoggerFactory.getLogger(IntegralUtil.class);

    private static UserService userService;

    private static StrategyService strategyService;

    private static RecordService recordService;

    private static TitleService titleService;

    private static UserMessageService userMessageService;

//    private static WebSocketService webSocketService;
//
//    @Autowired
//    public void setWebSocketService(WebSocketService webSocketService) {
//        IntegralUtil.webSocketService = webSocketService;
//    }

    @Autowired
    public void setUserMessageService(UserMessageService userMessageService) {
        IntegralUtil.userMessageService = userMessageService;
    }

    @Autowired
    public void setUserService(UserService userService) {
        IntegralUtil.userService = userService;
    }

    @Autowired
    public void setStrategyService(StrategyService strategyService) {
        IntegralUtil.strategyService = strategyService;
    }

    @Autowired
    public void setRecordService(RecordService recordService) {
        IntegralUtil.recordService = recordService;
    }

    @Autowired
    public void setTitleService(TitleService titleService) {
        IntegralUtil.titleService = titleService;
    }

    /**
     * 根据积分策略 生成 积分记录
     * @param key 策略枚举键值
     * @param userId    用户id
     */
    public static void createIntegralRecords(Integer key,Integer userId,Integer score) throws IOException {
        User user = userService.selectById(userId);
        if(Objects.nonNull(user)){   // 修复定时任务执行报空错误

            Strategy strategy = strategyService.selectOne(new EntityWrapper<Strategy>().eq("strategy_key",key));
            if(strategy==null){
                logger.error("###createIntegralRecords  根据积分策略 生成 积分记录  积分策略不存在  key = "+key);
                return;
            }

            Record record = null;
            if(Objects.nonNull(score)){
                strategy.setScore(score);
            }
            switch(strategy.getCycle()){
                case 1:
                    record = recordService.selectOne(new EntityWrapper<Record>().eq("user_id",userId).eq("strategy_key",key));
                    if(Objects.isNull(record)){
                        createRecord(user,strategy,key);
                    }
                    break;
                case 2:
                    LocalDateTime min = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
                    LocalDateTime max = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
                    Date minDate = Date.from(min.atZone(ZoneId.systemDefault()).toInstant());   //当天最小时间
                    Date maxDate = Date.from(max.atZone(ZoneId.systemDefault()).toInstant());   //当天最大时间
                    record = recordService.selectOne(new EntityWrapper<Record>()
                            .eq("user_id",userId)
                            .eq("strategy_key",key)
                            .between("ctime",minDate,maxDate));
                    if(Objects.isNull(record)){
                        createRecord(user,strategy,key);
                    }
                    break;
                case 3:
                    createRecord(user,strategy,key);
                    break;
                default:
                    createRecord(user,strategy,key);
                    break;
            }

        }

    }

    /**
     * 创建积分记录
     * @param user
     * @param strategy
     * @param key
     */
    public static void createRecord(User user,Strategy strategy ,Integer key) throws IOException {
        Integer historyIntegra = user.getHistoryIntegra();
        BigDecimal score = new BigDecimal(strategy.getScore());
        logger.info("用户:{}积分{}进行{}变动:{}",user.getId(),user.getAvailableIntegral(),StrategyKey.getDesc(key),score);
        if(StrategyKey.LOSE.getCode().equals(key) || StrategyKey.BLACKLIST.getCode().equals(key)){
            score = score.negate();
            strategy.setScore(score.intValue());
//            logger.info("========================================黑名单积分:{}",score);
//            logger.info("========================================实体积分值:{}",strategy.getScore());
        }
        if(strategy.getScore() > 0){
            historyIntegra = historyIntegra + strategy.getScore();
        }

        Record record = new Record();
        record.setStrategyKey(key);


        record.setChange(score);
        record.setCtime(new Date());
        record.setPush(0);
        record.setStatus(0);
        record.setUserId(user.getId());
        record.setUserName(user.getNickname());
        // 验证用户是否升级
        if(record.getChange().doubleValue() <= 0){
            record.setTrue(false);
        }else{
            Title title = verificationIntegralLevel(user.getHistoryIntegra());
            Integer lv = title.getLevel();
            Title tt = verificationIntegralLevel(historyIntegra);
            Integer lvv = tt.getLevel();
            if(lvv > lv ){
                record.setTrue(true);
                UserMessage userMessage = new UserMessage();
                userMessage.setCtime(new Date());
                userMessage.setMessage("恭喜升级了");
                userMessage.setStatus(0);
                userMessage.setType(UserMessageType.UPGRADE.getCode());
                userMessage.setUserId(user.getId());
                userMessageService.insert(userMessage);
            }
        }


        // 用户积分等级升级
//        if(strategy.getScore() > 0){
//            user.setAvailableIntegral(user.getAvailableIntegral()+strategy.getScore());
//        }else {
//            if(user.getAvailableIntegral() > strategy.getScore()){
//                user.setAvailableIntegral(user.getAvailableIntegral()-strategy.getScore());
//            }else {
//                user.setAvailableIntegral(0);
//            }
//        }
        user.setAvailableIntegral(user.getAvailableIntegral()+score.intValue());

        user.setHistoryIntegra(historyIntegra);
        userService.updateById(user);
        // 保存当前用户总积分
        record.setTotal(user.getAvailableIntegral());
        recordService.insert(record);

        // 添加消息推送记录
        String message ="用户:"+user.getNickname()+ "操作"+ StrategyKey.getDesc(strategy.getKey())+" 积分" + record.getChange();

        //推送消息
        UserMessage userMessage = new UserMessage();
        userMessage.setCtime(new Date());
        userMessage.setMessage(message);
        userMessage.setStatus(0);
        userMessage.setType(UserMessageType.COUPON.getCode());
        userMessage.setUserId(user.getId());

        userMessageService.insert(userMessage);

//        String message = "操作 "+ StrategyKey.getDesc(strategy.getKey())+" 积分" + record.getChange();
//        try {
//            webSocketService.sendMessageTo(message,user.getId());
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }


    }

    /**
     * 获取
     * @param historyIntegra
     * @return
     */
    public static Title verificationIntegralLevel(Integer historyIntegra){
        Title title = titleService.selectOne(new EntityWrapper<Title>()
                .le("minimum_integral",historyIntegra)
                .ge("maximum_integral",historyIntegra));
        return title;
    }

    public static void main(String args[]) throws ParseException, IOException {
        String message = "测试";
//        webSocketService.sendMessage(message);
        Integer key = 12;
        Integer a = -1;
        Integer b = 0;

        if(key.equals(StrategyKey.OVER_RENT.getCode()) ||
                key.equals(StrategyKey.LOSE.getCode()) ||
                key.equals(StrategyKey.RENT_WITHDRAWAL.getCode()) ||
                key.equals(StrategyKey.OVERDUE_INTEGRAL.getCode()) ||
                key.equals(StrategyKey.RENT_BREAK.getCode()) ){
            b = 100-a;
            System.out.println(b);

        }
    }





}
