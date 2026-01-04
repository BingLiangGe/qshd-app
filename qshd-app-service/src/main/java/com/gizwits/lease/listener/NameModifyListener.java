package com.gizwits.lease.listener;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.benefit.entity.ShareBenefitRule;
import com.gizwits.lease.benefit.entity.ShareBenefitRuleDetail;
import com.gizwits.lease.benefit.service.ShareBenefitRuleService;
import com.gizwits.lease.benefit.service.ShareBenefitSheetService;
import com.gizwits.lease.company.dao.CompanyUserDao;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.device.entity.*;
import com.gizwits.lease.device.service.*;
import com.gizwits.lease.event.NameModifyEvent;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.message.entity.*;
import com.gizwits.lease.message.service.AdvertisementDisplayService;
import com.gizwits.lease.message.service.FeedbackUserService;
import com.gizwits.lease.message.service.MessageTemplateService;
import com.gizwits.lease.message.service.SysMessageToUserService;
import com.gizwits.lease.product.entity.*;
import com.gizwits.lease.product.service.ProductPropertiesService;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.product.service.ProductToPropertiesService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCard;
import com.gizwits.lease.user.entity.UserChargeCardOrder;
import com.gizwits.lease.user.service.UserChargeCardOrderService;
import com.gizwits.lease.user.service.UserChargeCardService;
import com.gizwits.lease.version.entity.AppVersion;
import com.gizwits.lease.version.service.AppVersionService;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.gizwits.lease.work.entity.WorkOrder;
import com.gizwits.lease.work.service.WorkOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class NameModifyListener implements ApplicationListener<NameModifyEvent> {

    private static final Logger log = LoggerFactory.getLogger(NameModifyListener.class);

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductToPropertiesService productToPropertiesService;

    @Autowired
    private ProductPropertiesService productPropertiesService;

    @Autowired
    private DeviceGroupService deviceGroupService;

    @Autowired
    private ShareBenefitRuleService shareBenefitRuleService;

    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    private DeviceLaunchAreaAssignRecordService deviceLaunchAreaAssignRecordService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private UserChargeCardService userChargeCardService;

    @Autowired
    private SysMessageToUserService sysMessageToUserService;

    @Autowired
    private UserChargeCardOrderService userChargeCardOrderService;

    @Autowired
    private FeedbackUserService feedbackUserService;

    @Autowired
    private CompanyUserDao companyUserDao;

    @Override
    @Async
    public void onApplicationEvent(NameModifyEvent nameModifyEvent) {
        log.info("实体id={}的名称从{}变为{}", nameModifyEvent.getId(),
                nameModifyEvent.getOldName(), nameModifyEvent.getNewName());
        Object entity = nameModifyEvent.getSource();
       /* if (entity instanceof Device) {
            doAfterDeviceName(nameModifyEvent);
        } else */
       if (entity instanceof DeviceLaunchArea) {
            doAfterLaunchAreaName(nameModifyEvent);
        } else if (entity instanceof ProductServiceMode) {
            doAfterServiceModeName(nameModifyEvent);
        } else if (entity instanceof User) {
            doAfterUserName(nameModifyEvent);
        } else if (entity instanceof Operator) {
            doAfterOperatorName(nameModifyEvent);
        } else if (entity instanceof Agent) {
            doAfterAgentName(nameModifyEvent);
        } else if (entity instanceof Product) {
            doAfterProductName(nameModifyEvent);
        } else if (entity instanceof ProductCategory) {
            doAfterProductCategorylName(nameModifyEvent);
        }
    }


    private void doAfterLaunchAreaName(NameModifyEvent<Integer> nameModifyEvent) {
        log.info("投放点名称修改 id="+nameModifyEvent.getId());
        EntityWrapper<Device> entityWrapper = null;
        try {
            //更新设备列表信息
            entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).eq("launch_area_id", nameModifyEvent.getId());
            Device device = new Device();
            device.setUtime(new Date());
            device.setLaunchAreaName(nameModifyEvent.getNewName());
            deviceService.update(device, entityWrapper);
        } catch (Exception e) {
            log.error("###doAfterLaunchAreaName   投放点名称修改  更新设备列表信息 异常", e);
        }
        try {
            //更新投放点的分配记录
            DeviceLaunchAreaAssignRecord areaAssignRecord = new DeviceLaunchAreaAssignRecord();
            areaAssignRecord.setDeviceLaunchAreaName(nameModifyEvent.getNewName());
            EntityWrapper<DeviceLaunchAreaAssignRecord> entityWrapper2 = new EntityWrapper<>();
            entityWrapper2.eq("device_launch_area_id",nameModifyEvent.getId());
            deviceLaunchAreaAssignRecordService.update(areaAssignRecord,entityWrapper2);
        } catch (Exception e) {
            log.error("###doAfterLaunchAreaName   投放点名称修改  更新投放点的分配记录 异常", e);
        }
        try {
            //更新工单信息
            EntityWrapper<WorkOrder> entityWrapper1 = new EntityWrapper<>();
            entityWrapper.eq("launch_area_id", nameModifyEvent.getId());
            WorkOrder workOrder = new WorkOrder();
            workOrder.setUtime(new Date());
            workOrder.setLaunchAreaName(nameModifyEvent.getNewName());
            workOrderService.update(workOrder, entityWrapper1);
        } catch (Exception e) {
            log.error("###doAfterLaunchAreaName   投放点名称修改  更新工单信息 异常", e);
        }
    }

    private void doAfterServiceModeName(NameModifyEvent<Integer> nameModifyEvent) {
        log.info("收费模式名称修改 id="+nameModifyEvent.getId());
        try {
            //更新设备列表信息
            EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).eq("service_id", nameModifyEvent.getId());
            Device device = new Device();
            device.setUtime(new Date());
            device.setLaunchAreaName(nameModifyEvent.getNewName());
            deviceService.update(device, entityWrapper);
        } catch (Exception e) {
            log.error("###doAfterServiceModeName   收费模式名称修改  更新设备列表信息 异常", e);
        }
        //更新消息模版
//        EntityWrapper<MessageTemplate> entityWrapper1 = new EntityWrapper<>();
//        entityWrapper1.eq("service_id",nameModifyEvent.getId());
//        MessageTemplate messageTemplate = new MessageTemplate();
//        messageTemplate.setUtime(new Date());
//        messageTemplate.setServiceName(nameModifyEvent.getNewName());
//        messageTemplateService.update(messageTemplate,entityWrapper1);
    }



    private void doAfterUserName(NameModifyEvent<Integer> nameModifyEvent) {
        log.info("用户名称修改 id="+nameModifyEvent.getId());
        try {
            //用户充值卡
            EntityWrapper<UserChargeCard> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("user_id",nameModifyEvent.getId());
            UserChargeCard userChargeCard = new UserChargeCard();
            userChargeCard.setUtime(new Date());
            userChargeCard.setUserName(nameModifyEvent.getNewName());
            userChargeCardService.update(userChargeCard,entityWrapper);
        } catch (Exception e) {
            log.error("###doAfterUserName   用户名称修改  用户充值卡 异常", e);
        }
        try {
            //系统消息
            SysMessageToUser sysMessageToUser = new SysMessageToUser();
            sysMessageToUser.setUtime(new Date());
            sysMessageToUser.setUsername(nameModifyEvent.getNewName());
            EntityWrapper<SysMessageToUser> entityWrapper1 = new EntityWrapper<>();
            entityWrapper1.eq("user_id",nameModifyEvent.getId());
            sysMessageToUserService.update(sysMessageToUser,entityWrapper1);
        } catch (Exception e) {
            log.error("###doAfterUserName   用户名称修改  系统消息 异常", e);
        }
        try {
            //用户充值卡订单
            UserChargeCardOrder userChargeCardOrder = new UserChargeCardOrder();
            userChargeCardOrder.setUtime(new Date());
            userChargeCardOrder.setUsername(nameModifyEvent.getNewName());
            EntityWrapper<UserChargeCardOrder> entityWrapper2 = new EntityWrapper<>();
            entityWrapper2.eq("user_id",nameModifyEvent.getId());
            userChargeCardOrderService.update(userChargeCardOrder,entityWrapper2);
        } catch (Exception e) {
            log.error("###doAfterUserName   用户名称修改  用户充值卡订单 异常", e);
        }
        try {
            //用户钱包充值单
            UserWalletChargeOrder userChargeCardOrder = new UserWalletChargeOrder();
            userChargeCardOrder.setUtime(new Date());
            userChargeCardOrder.setUsername(nameModifyEvent.getNewName());
            EntityWrapper<UserWalletChargeOrder> entityWrapper2 = new EntityWrapper<>();
            entityWrapper2.eq("user_id",nameModifyEvent.getId());
            userWalletChargeOrderService.update(userChargeCardOrder, entityWrapper2);
        } catch (Exception e) {
            log.error("###doAfterUserName   用户名称修改  用户钱包充值单 异常", e);
        }
        try {
            //意见反馈
            EntityWrapper<FeedbackUser> entityWrapper3 = new EntityWrapper<>();
            entityWrapper3.eq("user_id",nameModifyEvent.getId());
            FeedbackUser feedbackUser = new FeedbackUser();
            feedbackUser.setUtime(new Date());
            feedbackUser.setNickName(nameModifyEvent.getNewName());
            feedbackUserService.update(feedbackUser,entityWrapper3);
        } catch (Exception e) {
            log.error("###doAfterUserName   用户名称修改  意见反馈 异常", e);
        }
        try {
            //修改企业用户昵称
            EntityWrapper<CompanyUser> entityWrapper4 = new EntityWrapper<>();
            entityWrapper4.eq("user_id",nameModifyEvent.getId());
            CompanyUser companyUser = new CompanyUser();
            companyUser.setNickname(nameModifyEvent.getNewName());
            companyUserDao.update(companyUser,entityWrapper4);
        } catch (Exception e) {
            log.error("###doAfterUserName   用户名称修改  修改企业用户昵称 异常", e);
        }
        try {
            //修改企业用户昵称
            EntityWrapper<UserWallet> entityWrapper4 = new EntityWrapper<>();
            entityWrapper4.eq("user_id",nameModifyEvent.getId());
            UserWallet userWallet = new UserWallet();
            userWallet.setUtime(new Date());
            userWallet.setUsername(nameModifyEvent.getNewName());
            userWalletService.update(userWallet,entityWrapper4);
        } catch (Exception e) {
            log.error("###doAfterUserName   用户名称修改  修改企业用户昵称 异常", e);
        }
    }

    private void doAfterOperatorName(NameModifyEvent<Integer> nameModifyEvent) {
        log.info("运营商名称修改 id="+nameModifyEvent.getId());
        try {
            //更新设备分组
            EntityWrapper<DeviceGroup> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("assigned_account_id", nameModifyEvent.getId());
            DeviceGroup deviceGroup = new DeviceGroup();
            deviceGroup.setUtime(new Date());
            deviceGroup.setAssignedName(nameModifyEvent.getNewName());
            deviceGroupService.update(deviceGroup, entityWrapper);
        } catch (Exception e) {
            log.error("###doAfterOperatorName   运营商名称修改  更新设备分组 异常", e);
        }
        try {
            //投放点修改
            DeviceLaunchArea deviceLaunchArea = new DeviceLaunchArea();
            deviceLaunchArea.setOperatorName(nameModifyEvent.getNewName());
            deviceLaunchArea.setUtime(new Date());
            EntityWrapper<DeviceLaunchArea> entityWrapper2 = new EntityWrapper<>();
            entityWrapper2.eq("operator_id",nameModifyEvent.getId());
            deviceLaunchAreaService.update(deviceLaunchArea,entityWrapper2);
        } catch (Exception e) {
            log.error("###doAfterOperatorName   运营商名称修改  投放点修改 异常", e);
        }
        try {
            //分润规则修改
            EntityWrapper<ShareBenefitRule> entityWrapper1 = new EntityWrapper<>();
            entityWrapper1.eq("sys_account_id", nameModifyEvent.getId());
            ShareBenefitRule shareBenefitRule = new ShareBenefitRule();
            shareBenefitRule.setUtime(new Date());
            shareBenefitRule.setOperatorName(nameModifyEvent.getNewName());
            shareBenefitRuleService.update(shareBenefitRule,entityWrapper1);
        } catch (Exception e) {
            log.error("###doAfterOperatorName   运营商名称修改  分润规则修改 异常", e);
        }
        try {
            //押金钱包修改
            UserWallet userWallet = new UserWallet();
            userWallet.setUsername(nameModifyEvent.getNewName());
            userWallet.setUtime(new Date());
            EntityWrapper<UserWallet> entityWrapper3 = new EntityWrapper<>();
            entityWrapper3.eq("sys_user_id",nameModifyEvent.getId());
            userWalletService.update(userWallet,entityWrapper3);
        } catch (Exception e) {
            log.error("###doAfterOperatorName   运营商名称修改  押金钱包修改 异常", e);
        }
    }

    private void doAfterAgentName(NameModifyEvent<Integer> nameModifyEvent) {
        log.info(" 代理商名称修改 id="+nameModifyEvent.getId());
        try {
            //更新设备分组
            EntityWrapper<DeviceGroup> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("assigned_account_id", nameModifyEvent.getId());
            DeviceGroup deviceGroup = new DeviceGroup();
            deviceGroup.setUtime(new Date());
            deviceGroup.setAssignedName(nameModifyEvent.getNewName());
            deviceGroupService.update(deviceGroup, entityWrapper);
        } catch (Exception e) {
            log.error("###doAfterAgentName   代理商名称修改  更新设备分组 异常", e);
        }
        try {
            //分润规则修改
            EntityWrapper<ShareBenefitRule> entityWrapper1 = new EntityWrapper<>();
            entityWrapper1.eq("sys_account_id", nameModifyEvent.getId());
            ShareBenefitRule shareBenefitRule = new ShareBenefitRule();
            shareBenefitRule.setUtime(new Date());
            shareBenefitRule.setOperatorName(nameModifyEvent.getNewName());
            shareBenefitRuleService.update(shareBenefitRule,entityWrapper1);
        } catch (Exception e) {
            log.error("###doAfterAgentName   代理商名称修改  分润规则修改 异常", e);
        }
    }

    private void doAfterProductName(NameModifyEvent<Integer> nameModifyEvent) {
        log.info("产品名称修改 id ="+nameModifyEvent.getId());
        try {
            //更新设备列表
            EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("product_id", nameModifyEvent.getId());
            Device device = new Device();
            device.setUtime(new Date());
            device.setProductName(nameModifyEvent.getNewName());
            deviceService.update(device, entityWrapper);
        } catch (Exception e) {
            log.error("###doAfterProductName   产品名称修改  更新设备列表 异常", e);
        }
        try {
            //更新产品属性对应表
            EntityWrapper<ProductToProperties> entityWrapper1 = new EntityWrapper<>();
            entityWrapper1.eq("product_id", nameModifyEvent.getId());
            ProductToProperties productToProperties = new ProductToProperties();
            productToProperties.setUtime(new Date());
            productToProperties.setProductName(nameModifyEvent.getNewName());
            productToPropertiesService.update(productToProperties, entityWrapper1);
        } catch (Exception e) {
            log.error("###doAfterProductName   产品名称修改  更新产品属性对应表 异常", e);
        }
    }

    private void doAfterProductCategorylName(NameModifyEvent<Integer> nameModifyEvent) {
        log.info("产品种类名称修改 id="+nameModifyEvent.getId());
        try {
            //更新产品列表
            EntityWrapper<Product> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("category_id", nameModifyEvent.getId());
            Product product = new Product();
            product.setUtime(new Date());
            product.setCategoryName(nameModifyEvent.getNewName());
            productService.update(product, entityWrapper);
        } catch (Exception e) {
            log.error("###doAfterProductName   产品种类名称修改  更新产品列表 异常", e);
        }
        try {
            //更新产品属性表
            EntityWrapper<ProductProperties> entityWrapper1 = new EntityWrapper<>();
            entityWrapper1.eq("category_id", nameModifyEvent.getId());
            ProductProperties productProperties = new ProductProperties();
            productProperties.setUtime(new Date());
            productProperties.setCategoryName(nameModifyEvent.getNewName());
            productPropertiesService.update(productProperties, entityWrapper1);
        } catch (Exception e) {
            log.error("###doAfterProductName   产品种类名称修改  更新产品属性表 异常", e);
        }
    }
}
