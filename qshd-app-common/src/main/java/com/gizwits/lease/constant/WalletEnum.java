package com.gizwits.lease.constant;
import org.apache.commons.collections.map.HashedMap;

import java.util.Map;


public enum WalletEnum{
        BALENCE(1,"可用余额"),
        DEPOSIT(2,"押金"),
        DISCOUNT(3,"赠送"),
        PACKAGE(4,"月租"),
        IRREVERSIBLE(5,"不可退余额"),   // 企业充值不可退余额
        COUPON(6,"优惠券"),
        OVERDUE(7, "逾期金额"),
        DELAY_DEPOSIT_SERVICE(8, "延缴押金服务费"),
        LEASECAR_SERVICE(9, "车电租赁服务费")
        ;
        Integer code;
        String name;

        WalletEnum(Integer code, String name) {
            this.code = code;
            this.name = name;
        }
        public static Map enumToMap(){
            WalletEnum[] walletEnums = WalletEnum.class.getEnumConstants();
            Map map =new HashedMap();
            for (WalletEnum walletEnum: walletEnums){
                map.put(walletEnum.getCode(),walletEnum.getName());
            }
            return map;
        }

        public static WalletEnum getWalletEnumm(int code) {
            for (WalletEnum walletEnum : WalletEnum.values()) {
                if (walletEnum.getCode() == code)
                    return walletEnum;
            }
            return null;
        }


        public Integer getCode() {
            return code;
        }

        public void setCode(Integer code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
