package com.gizwits.lease.dingding.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.dingding.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-31 18:03
 * @Description: 推送给到钉钉预警群得markdown 信息
 */


public class DingDingPushMsgDto {

    public static  final String msgtype_text="text";
    public static  final String msgtype_markdown="markdown";

    private String msgtype;
    private Markdown markdown;
    private At at;
    public void setMsgtype(String msgtype) {
        this.msgtype = msgtype;
    }
    public String getMsgtype() {
        return msgtype;
    }

    public void setMarkdown(Markdown markdown) {
        this.markdown = markdown;
    }
    public Markdown getMarkdown() {
        return markdown;
    }

    public void setAt(At at) {
        this.at = at;
    }
    public At getAt() {
        return at;
    }

}