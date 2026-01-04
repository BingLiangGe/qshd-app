package com.gizwits.lease.warning.dto;

import java.util.Date;

/**
 * <p>
 * 预警信息记录
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
public class WarningEarlyInfoDmsEditDto {

    private Integer id;

    /**
     * 确认接受时间
     */
    private Date confirmCtime;
    /**
     * 确认完成时间
     */
    private Date confirmEndtime;
    /**
     * 故障原因
     */
    private String causes;
    /**
     * 处理结果
     */
    private String result;
    /**
     * 建议
     */
    private String proposal;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }


    public Date getConfirmCtime() {
        return confirmCtime;
    }

    public void setConfirmCtime(Date confirmCtime) {
        this.confirmCtime = confirmCtime;
    }

    public Date getConfirmEndtime() {
        return confirmEndtime;
    }

    public void setConfirmEndtime(Date confirmEndtime) {
        this.confirmEndtime = confirmEndtime;
    }

    public String getCauses() {
        return causes;
    }

    public void setCauses(String causes) {
        this.causes = causes;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getProposal() {
        return proposal;
    }

    public void setProposal(String proposal) {
        this.proposal = proposal;
    }

}
