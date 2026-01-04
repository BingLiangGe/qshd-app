package com.gizwits.boot.event;

import org.springframework.context.ApplicationEvent;

/**
 * Description:
 * User: yinhui
 * Date: 2018-03-15
 */
public class SysUserNameModifyEvent<E> extends ApplicationEvent {
    private static final long serialVersionUID = 3886029444529356205L;

    private E id;
    private String oldName;
    private String newName;
    private String newOpenId;

    public SysUserNameModifyEvent(Object source) {
        super(source);
    }

    public SysUserNameModifyEvent(Object source, E id, String oldName, String newName, String newOpenId) {
        super(source);
        this.id = id;
        this.oldName = oldName;
        this.newName = newName;
        this.newOpenId = newOpenId;
    }

    public SysUserNameModifyEvent(Object source, E id, String oldName, String newName) {
        super(source);
        this.id = id;
        this.oldName = oldName;
        this.newName = newName;
    }

    public E getId() {
        return id;
    }

    public void setId(E id) {
        this.id = id;
    }

    public String getOldName() {
        return oldName;
    }

    public void setOldName(String oldName) {
        this.oldName = oldName;
    }

    public String getNewName() {
        return newName;
    }

    public void setNewName(String newName) {
        this.newName = newName;
    }

    public String getNewOpenId() {
        return newOpenId;
    }

    public void setNewOpenId(String newOpenId) {
        this.newOpenId = newOpenId;
    }
}

