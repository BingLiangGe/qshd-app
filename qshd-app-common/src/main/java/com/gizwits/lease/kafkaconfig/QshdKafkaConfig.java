package com.gizwits.lease.kafkaconfig;

import com.qshd.util.kafka.QshdKafkaProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: QshdKafkaConfig
 * Author:   fuzball
 * Date:     2019/12/21 11:57
 * Description: Kafka
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
@Configuration
public class QshdKafkaConfig {

    @Value("${spring.qshd.kafka.servers}")
    private String kafkaServers;

    @Bean("dmsBatteryLogProducer")
    public QshdKafkaProducer dmsBatteryLogProducer() {

        return new QshdKafkaProducer(kafkaServers, "dmsBatteryLog-prod");
    }

    /**
     * 机智云上报，推送kafka的消息
     * @return
     */
    @Bean("batteryGizwitsLogProducer")
    public QshdKafkaProducer batteryGizwitsLogProducer() {

        return new QshdKafkaProducer(kafkaServers, "BatteryGizwitsLog");
    }


    /**
     * dms数据上报，MongoDB存储
     * @return
     */
    @Bean("dmsBatteryDeviceProducer")
    public QshdKafkaProducer dmsBatteryDeviceProducer() {

        return new QshdKafkaProducer(kafkaServers, "dmsBatteryDevice-prod");
    }

    /**
     * dms电池疑似丢失
     * @return
     */
    @Bean("dmsBatteryDeviceLossLogProducer")
    public QshdKafkaProducer dmsBatteryDeviceLossLogProducer() {
        return new QshdKafkaProducer(kafkaServers, "dmsBatteryLossLog");
    }

    /**
     * ⽤户线下退款结果推送
     */
    @Bean("meituanOfflinerefundresultsync")
    public QshdKafkaProducer meituanOfflinerefundresultsync(){
        return new QshdKafkaProducer(kafkaServers, "Mtofflinerefundresultsync");
    }

    /**
     * 美团新增收费管理地区主动推送/新增换电柜主动推送
     */
    @Bean("meituanIncrementsync")
    public QshdKafkaProducer meituanIncrementsync(){
        return new QshdKafkaProducer(kafkaServers, "MtIncrementsync");
    }

    /**
     * 柜子指令推送
     */
//    @Bean("cabinetControlProducer")
//    public QshdKafkaProducer cabinetControlProducer(){
//        return new QshdKafkaProducer(kafkaServers, "cabinetControlLog");
//    }

    @Bean("cabinetHeartProducer")
    public QshdKafkaProducer cabinetHeartProducer() {

        return new QshdKafkaProducer(kafkaServers, "cabinetHeartLog");
    }

}
