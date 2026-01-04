package com.gizwits.lease.order.dto;

import com.gizwits.lease.user.entity.User;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 订单使用中列表dto
 */
public class AppOrderListDto implements Serializable{

    private User user;

    public AppOrderListDto(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
