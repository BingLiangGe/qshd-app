package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 企业用户支付类型
 */
public enum CompanyUserPayType {
        DEPOSIT_NO(0,"无押金"),
        DEPOSIT_SELF(1,"自费"),
        DEPOSIT_COMPANY(2,"押金代缴"),
        DEPOSIT_REFUND(3,"押金退还"),
        RENT_COMPANY(4,"租金代缴"),
        BALANCE_COMPANY(5,"账户充值"),
        RENT_COMPANY_REFUND(6,"租金归还"),
        DEDUCT_THE_DEPOSIT(7, "电池丢失"),
        FINANCIAL_RENT(8, "余额充值"),
        FINANCIAL_MARGIN(9, "保证金充值"),
        FINANCIAL_REVOCATION_RENT(10, "余额充值撤销"),
        FINANCIAL_REVOCATION_DEPOSIT(11, "保证金充值撤销"),
        DEDUCT_THE_DEPOSIT_RETURN(12, "电池找回保证金退回"),
        DEDUCT_THE_BALENCE_RETURN(13, "电池找回租金退回"),


        ;
        CompanyUserPayType(Integer code, String name){
            this.code = code;
            this.name = name;
        }
        Integer code;
        String name;

        private static Map<Integer, String> codeToName;

        static {
            codeToName = Arrays.stream(CompanyUserPayType.values()).collect(Collectors.toMap(item -> item.code, item -> item.name));
        }
        public static String getName(Integer code) {
            return codeToName.get(code);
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

        public static CompanyUserPayType getPayType(int code) {
            for (CompanyUserPayType type : CompanyUserPayType.values()) {
                if (type.getCode() == code)
                    return type;
            }
            return null;
        }

        public static Map enumToMap() {
            CompanyUserPayType[] payTypes = CompanyUserPayType.class.getEnumConstants();
            Map payMap = new HashedMap();
            for (CompanyUserPayType payType: payTypes){
                payMap.put(payType.getCode(),payType.getName());
            }
            return payMap;
        }

    }