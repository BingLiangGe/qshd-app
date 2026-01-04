package com.gizwits.lease.dingding.dto;



import java.util.List;
/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.dingding.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-31 18:07
 * @Description: 推送到钉钉群得预警markdown 信息
 */
public class At {

    private List<String> atMobiles;
    private boolean isAtAll;
    public void setAtMobiles(List<String> atMobiles) {
        this.atMobiles = atMobiles;
    }
    public List<String> getAtMobiles() {
        return atMobiles;
    }

    public void setIsAtAll(boolean isAtAll) {
        this.isAtAll = isAtAll;
    }
    public boolean getIsAtAll() {
        return isAtAll;
    }

}
