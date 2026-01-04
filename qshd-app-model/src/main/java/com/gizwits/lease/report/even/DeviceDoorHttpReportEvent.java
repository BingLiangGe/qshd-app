package com.gizwits.lease.report.even;

import com.gizwits.lease.boliwei.BoliweiCtrlDoorStateRParam;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.report.entity.DeviceDoorHttpReport;
import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * @Author fuzball
 * @Description
 * @Date 2019/8/29 15:18
 * @Param
 * @return
 **/
public class DeviceDoorHttpReportEvent extends ApplicationEvent {

    private DeviceDoorHttpReport report;

    public DeviceDoorHttpReportEvent(Object source, DeviceDoorHttpReport httpReport) {
        super(source);
        this.report = httpReport;
    }

    public DeviceDoorHttpReport getReport() {
        return report;
    }

    public void setReport(DeviceDoorHttpReport report) {
        this.report = report;
    }
}
