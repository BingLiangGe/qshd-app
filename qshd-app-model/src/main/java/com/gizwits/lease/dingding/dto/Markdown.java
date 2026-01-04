package com.gizwits.lease.dingding.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.dingding.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-31 18:05
 * @Description: 推送到钉钉群得markdown 信息
 */
public class Markdown {
        private String title;
        private String text;
        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setText(String text) {
            this.text = text;
        }
        public String getText() {
            return text;
        }


}
