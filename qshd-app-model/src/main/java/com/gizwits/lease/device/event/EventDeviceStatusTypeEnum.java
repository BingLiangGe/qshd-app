




package com.gizwits.lease.device.event;

import com.gizwits.boot.exceptions.SystemException;

public enum EventDeviceStatusTypeEnum {
	MACHINE_REPORT(0, "机器上报"),
	USER_OPERATION(1, "用户操作");
 
    private Integer code;
    private String msg;
    EventDeviceStatusTypeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
    public Integer code() {
        return code;
    }
    public String msg() {
        return msg;
    }
    public static EventDeviceStatusTypeEnum getCodeEnum(Integer sourceCode) throws SystemException {
    	EventDeviceStatusTypeEnum result = null;
        if (null == sourceCode)
            throw new SystemException("1000", "参数sourceCode不能为NULL!");
        for (EventDeviceStatusTypeEnum enumObj : EventDeviceStatusTypeEnum.values()) {
            if (enumObj.code().equals(sourceCode))
                result = enumObj;
        }
        if (null == result) {
            throw new SystemException("1000", "无法匹配到合法的枚举值!");
        }
        return result;
    }
}
