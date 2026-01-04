package com.gizwits.lease.meituan.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.RefundMeituanStatus;
import com.gizwits.lease.constant.RefundStatus;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetUploadDto;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineResultFindDto;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.gizwits.lease.meituan.service.MeituanImportRefundService;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import com.gizwits.lease.meituan.vo.MeituanRefundChargeOrderVo;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.util.MeituanPushLogUtil;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.xls.SimpleDataImport;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import com.sun.org.apache.bcel.internal.generic.SWITCH;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.Objects;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : MeituanImportRefundServiceImpl
 * @date :     2020/3/23 10:48
 * @description :
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
@Service
public class MeituanImportRefundServiceImpl implements MeituanImportRefundService {
    @Autowired
    private MeituanRefundChargeOrderService refundChargeOrderService;
    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;
    @Autowired
    private TimePackageOrderService timePackageOrderService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private MeituanPushLogUtil meituanPushLogUtil;
    /**
     * 导入批量退款处理结果
     *
     * @param file
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public DataImportResult importMeituanRefund(File file) throws IOException, InvalidFormatException {
        RefundDataImport refundDataImport = new RefundDataImport(file);
        refundDataImport.imports();
        return refundDataImport.getResults();
    }

    /**
     * 导入批量退款处理结果
     *
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    @Override
    public DataImportResult importMeituanRefund(InputStream is) throws IOException, InvalidFormatException {
        RefundDataImport refundDataImport = new RefundDataImport(is);
        refundDataImport.imports();
        return refundDataImport.getResults();
    }


    /**
     * 导入文件
     */
    private class RefundDataImport extends SimpleDataImport{
        public RefundDataImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("refund_list", xlsFile, MeituanRefundChargeOrderVo.class);
        }
        public RefundDataImport(File xlsFile) throws IOException, InvalidFormatException {
            super("refund_list", xlsFile, MeituanRefundChargeOrderVo.class);
        }
        public RefundDataImport(String xlsFile) throws IOException, InvalidFormatException {
            super("refund_list", xlsFile, MeituanRefundChargeOrderVo.class);
        }

        public void imports() {
            this.read();
        }

        /**
         * 不处理返回null
         *
         * @param item
         * @param type
         * @param content
         * @param secValue
         * @return
         */
        @Override
        protected Object getValue(DataImportTemplateItem item, Class type, Object content, MutableObject secValue) {
            if (item == null || type == null) {
                return null;
            }
            Object val = super.getValue(item, type, content, secValue);
            if (val != null) {
                return val;
            }
            return content;
        }

        @Override
        protected void doImport(Object bean, int rowIdx) {
            MeituanRefundChargeOrderVo refundChargeOrderVo = (MeituanRefundChargeOrderVo) bean;
            MeituanRefundChargeOrder refundChargeOrder = refundChargeOrderService.getRefundOrder(refundChargeOrderVo);
            if (Objects.isNull(refundChargeOrder)) {
                addError(refundChargeOrderVo, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("chargeOrderNo"), DataImportErrorWithTemplateItem.NULL_VALUE_ERROR), rowIdx);
                return;
            }
            SysUser sysUser = MeituanImportRefundServiceImpl.this.sysUserService.getCurrentUser();
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(refundChargeOrder.getChargeOrderNo());
            if(Objects.isNull(userWalletChargeOrder)){
                addError(refundChargeOrderVo, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("chargeOrderNo"),
                        DataImportErrorWithTemplateItem.CUSTOM_ERROR,
                        "系统订单数据异常为空:"+refundChargeOrder.getChargeOrderNo()), rowIdx);
                System.out.println("=====批量导入退款系统订单数据异常为空===="+refundChargeOrder.getChargeOrderNo());
                return;
            }
            //更新审批时间和审批人
            refundChargeOrder.setApplyTime(new Date());
            refundChargeOrder.setSysUserId(sysUser.getId());
            refundChargeOrder.setSysUserName(sysUser.getUsername());
            System.out.println("=====批量导入退款流程stat处理====");

            Integer applystatus = 1;
            switch (refundChargeOrderVo.getApplyStatus()) {
                case "待审核":
                    applystatus = 1;
                    break;
                case "已通过":
                    applystatus = 2;
                    break;
                case "不通过":
                    applystatus = 3;
                    break;
                case "已退款":
                    applystatus = 4;
                    break;
                default:
                    addError(refundChargeOrderVo, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("chargeOrderNo"),
                            DataImportErrorWithTemplateItem.CUSTOM_ERROR,
                            "审批流程不匹配,请确认导入文档审批状态文字,分别为[待审核][已通过][不通过][已退款]"), rowIdx);
                    return;
            }
            System.out.println("操作人:"+sysUser.getUsername()+
                    "|状态 "+refundChargeOrder.getApplyStatus()+"->"+applystatus+
                    "|订单："+refundChargeOrder.getChargeOrderNo()+
                    "|原状态："+refundChargeOrder.getApplyStatusDesc()+
                    "|处理结果："+refundChargeOrderVo.getApplyStatus()+
                    "|退款结果："+refundChargeOrderVo.getReason());
            if(applystatus.compareTo(refundChargeOrder.getApplyStatus())>=0){
                //更新审批状态
                refundChargeOrder.setApplyStatus(applystatus);
                refundChargeOrder.setApplyStatusDesc(RefundStatus.get(applystatus).getMsg());
                int mtRefundstatus = RefundStatus.getMtrefundStatus(applystatus);
                String mtRefundstatusDesc = RefundMeituanStatus.get(mtRefundstatus).getMsg();
                refundChargeOrder.setRefundStatus(mtRefundstatus);
                refundChargeOrder.setRefundStatusDesc(mtRefundstatusDesc);
            }else{
                System.out.println("审批流程不匹配,不能从["+refundChargeOrder.getApplyStatusDesc()+"]更新到["+refundChargeOrderVo.getApplyStatus()+"]");
                addError(refundChargeOrderVo, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("chargeOrderNo"),
                        DataImportErrorWithTemplateItem.CUSTOM_ERROR,
                        "审批流程不匹配,不能从["+refundChargeOrder.getApplyStatusDesc()+"]更新到["+refundChargeOrderVo.getApplyStatus()+"]"), rowIdx);
                return;
            }
            //更新退款结果或原因
            refundChargeOrder.setReason(refundChargeOrderVo.getReason());
            refundChargeOrder.updateById();
            //判断渠道是否为美团
            if(refundChargeOrder.getChannel().contains("美团")){
                System.out.println("美团渠道批量处理推送开始="+refundChargeOrder.getMtRefundNo());
                if(applystatus.compareTo(RefundStatus.REFUNDED.getCode())==0) {
                    //发送请求到美团推送
                    RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
                    findDto.setMtDriverId(refundChargeOrder.getMtDriverId());
                    findDto.setRefundNo(refundChargeOrder.getMtRefundNo());
                    findDto.setTradeNo(refundChargeOrder.getTradeNo());
                    meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);
                }else{
                    System.out.println("美团渠道批量处理非退款成功，不作推送处理="+refundChargeOrder.getMtRefundNo());
                }
                System.out.println("美团渠道批量处理推送结束="+refundChargeOrder.getMtRefundNo());
            }else{
                //非美团渠道，退款需更改user_wallet_charge_order
                if(applystatus.compareTo(RefundStatus.REFUNDED.getCode())==0) {
                    System.out.println("批量处理" + refundChargeOrder.getRefundTypeDesc() + "开始=" + refundChargeOrder.getChargeOrderNo());
                    //押金，月卡均处理
                    userWalletChargeOrder.setRefundTime(new Date());
                    String remake = "线下财务退款," + refundChargeOrderVo.getReason() + "," + userWalletChargeOrder.getRemake();
                    if(remake.length()>64){
                        remake = remake.substring(0,64);
                    }
                    userWalletChargeOrder.setRemake(remake);
                    userWalletChargeOrder.setStatus(OrderStatus.REFUNDED.getCode());
                    userWalletChargeOrder.updateById();
                    System.out.println("批量处理" + refundChargeOrder.getRefundTypeDesc() + "结束=" + refundChargeOrder.getChargeOrderNo());

                    if (refundChargeOrder.getRefundType().equals(2)) {
                        System.out.println("月卡补充批量处理" + refundChargeOrder.getRefundTypeDesc() + "开始=" + refundChargeOrder.getChargeOrderNo());
                        //月卡补充处理
                        TimePackageOrder timePackageOrder = timePackageOrderService.getTimePackageOrder(refundChargeOrder.getChargeOrderNo());
                        if (Objects.nonNull(timePackageOrder)) {
                            timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                            timePackageOrder.setRefundTime(new Date());
                            timePackageOrder.setRefundFee(refundChargeOrder.getRefundValue());
                            timePackageOrder.setPreOrderNo(remake);
                            timePackageOrder.updateById();
                        } else {
                            System.out.println("批量退款，月卡补充处理查询为空=" + refundChargeOrder.getChargeOrderNo());
                        }
                        System.out.println("月卡补充批量处理" + refundChargeOrder.getRefundTypeDesc() + "结束=" + refundChargeOrder.getChargeOrderNo());
                    }
                }
            }
            System.out.println("=====批量导入退款流程end处理====");
        }
        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }
    }
}
