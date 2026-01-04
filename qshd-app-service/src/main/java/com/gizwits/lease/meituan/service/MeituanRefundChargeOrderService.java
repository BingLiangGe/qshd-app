package com.gizwits.lease.meituan.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.meituan.dto.*;
import com.gizwits.lease.meituan.dto.offline.RefundLossRecordDto;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineApplyDto;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineResultFindDto;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineResultsyncDto;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrderLog;
import com.gizwits.lease.meituan.vo.MeituanRefundChargeOrderVo;
import com.gizwits.lease.refund.dto.RefundDepositListDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-12-26
 */
public interface MeituanRefundChargeOrderService extends IService<MeituanRefundChargeOrder> {
    /**
     * 导出数据
     * @param listQueryDtoPageable
     * @return
     */
    Page<MeituanRefundChargeOrder> getPageExport(Pageable<MeituanRefundListQueryDto> listQueryDtoPageable);

    /**
     * 查询退款订单是否在存在
     * @param meituanRefundChargeOrderVo
     * @return
     */
    boolean judgeRefundOrderIsExsit(MeituanRefundChargeOrderVo meituanRefundChargeOrderVo);

    /**
     * 查询退款订单
     * @param meituanRefundChargeOrderVo
     * @return
     */
    MeituanRefundChargeOrder getRefundOrder(MeituanRefundChargeOrderVo meituanRefundChargeOrderVo);
    /**
     * @Author fuzball
     * @Description 获取美团线下退款申请列表
     * @Date 2020/1/11 13:44
     * @Param
     * @return
     **/
    Page<MeituanRefundChargeOrder> getPage(Pageable<MeituanRefundListQueryDto> listQueryDtoPageable);

    /**
     * 查看个人已申请退款记录
     * @param userId
     * @return
     */
    List<RefundDepositListDto> getApplyOrderList(Integer userId);
    /**
     * @Author fuzball
     * @Description 财务线下审核美团退款结果
     * @Date 2020/1/11 15:01
     * @Param
     * @return
     **/
    MeituanRefundChargeOrder ApprovalRefundChargeOrder(MeituanbackendRefundApplyDto refundApplyDto, SysUser sysUser);

    /**
     * @Author fuzball
     * @Description 美团侧申请供应商侧退款
     * @Date 2019/12/30 15:33
     * @Param user    用户身份信息
     * @Param infoDto 查询退款结果
     * @Param refundapplyqueryDto 美团提交退款金额数据
     * @return 返回退款处理结果
     **/
    RefundapplyResultDto refundapply(User user, RefundableInfoDto infoDto, RefundapplyqueryDto refundapplyqueryDto);

    /**
     * @Author fuzball
     * @Description 美团线下申请退款申请
     * @Date 2020/1/6 10:18
     * @Param
     * @return
     **/
    RefundOfflineResultsyncDto offlinerefundApply(User user, RefundOfflineApplyDto offlineApplyDto);
    /**
     * @Author fuzball
     * @Description 美团线下退款申请结果查询
     * @Date 2020/1/6 10:19
     * @Param
     * @return
     **/
    RefundOfflineResultsyncDto findofflinerefundApplyResult(User user, RefundOfflineResultFindDto resultFindDto);

    /**
     * @Author fuzball
     * @Description 查询供应商申请退款结果
     * @Date 2020/1/14 16:02
     * @Param
     * @return
     **/
    RefundFindResultDto refundapplyresultquery(User user,RefundapplyResultQueryDto queryDto);
    /**
     * 处理美团用户丢失扣款插入退款申请记录 不带备注
     * @param user
     * @param mtListResult
     * @param isMtUser
     */
    void insertMtLossRecordrefundResult(User user, List<RefundLossRecordDto> mtListResult,boolean isMtUser);

    /**
     * 处理美团用户丢失扣款插入退款申请记录 带备注
     * @param user
     * @param mtListResult
     * @param isMtUser
     * @param remake
     */
    void insertMtLossRecordrefundResult(User user, List<RefundLossRecordDto> mtListResult,boolean isMtUser,String remake);

    /**
     * 插入线下退款日志
     * @param log
     * @return
     */
    boolean insertOfflineRefundDatalog(MeituanRefundChargeOrderLog log);

    /**
     * 定时任务 自动审核并提交退款
     */
    void automaticAuditRefundOrder();

    /**
     * 定时任务 订单退款处理结果，查询昨日提交订单退款结果，并更正订单状态
     */
    void automaticQueryRefundOrderResult();

    /**
     * 定时任务 历史订单退款处理结果，查询 历史提交订单退款结果，并更正订单状态
     */
    void automaticQueryRefundOrderToCtimeResult();
}
