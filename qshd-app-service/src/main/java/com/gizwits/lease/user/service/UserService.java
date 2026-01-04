package com.gizwits.lease.user.service;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.response.AlipayUserUserinfoShareResponse;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.JwtAuthenticationDto;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveDto;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveRegDto;
import com.gizwits.lease.enums.MoveType;
import com.gizwits.lease.meituan.dto.LeaveNotifyDto;
import com.gizwits.lease.meituan.dto.RefundableInfoDto;
import com.gizwits.lease.meituan.dto.RefundableInfoqueryDto;
import com.gizwits.lease.meituan.dto.UserSyncDto;
import com.gizwits.lease.model.WeiXinSignature;
import com.gizwits.lease.packages.dto.OpenCityConfig;
import com.gizwits.lease.user.dto.*;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.vo.CardNoAndNameVo;
import com.gizwits.lease.weixin.dto.WxUserDto;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Date;
import java.util.List;


/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 服务类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-28
 */
public interface UserService extends IService<User> {

    User getUserByUsername(String username);

    User getUserByIdOrOpenidOrMobile(String openid);

    User getUserByOpenidAndExistAndNotInBlack(String openid);

    /**
     * 获取支付宝用户信息
     * @param userinfoShareResponse
     * @return
     */
    User addUserByAlipay(AlipayUserUserinfoShareResponse userinfoShareResponse, SysUserExt sysUserExt);

    /**
     * 根据微信用户openid获取微信主体信息,返回对象的openid,为用户的unionid
     * @param wxOpenid
     * @return
     */
    User getUserNoRecoverByWxOpenid(String wxOpenid);
    /**
     * 添加微信用户
     * @param wxUserinfoJson 从微信获取的用户信息JSON字符串
     * @param sysUserExt 微信配置信息
     * @param sysUserid  设备所属的直接运营商SysUserid
     * @return
     */
    User addUserByWx(String wxUserinfoJson, SysUserExt sysUserExt, Integer sysUserid);

    /**
     * 分页列表
     */
    Page<UserForListDto> page(Pageable<UserForQueryDto> pageable);

    Page<UserForBindCabinet> bindCabinetUserListPage(Pageable<UserForBindCabinetQueryDto> pageable);


    /**
     * 详情
     */
    UserForDetailDto detail(String openid);

    /**
     * 移入/出黑名单
     */
    boolean move(UserForMoveDto dto, MoveType moveType);

    /**
     * 用户登录
     */
    TokenDto login(UserLoginDto userLoginDto);

    TokenDto login2(UserLoginDto userLoginDto);

    TokenDto mtlogin(String mtDeviceId);

    TokenDto mtAuthlogin(UserForAuthDto authDto);

    /**
     * 第三方登录
     */
    TokenDto thirdLogin(UserForThirdLoginDto dto);

    /**
     * 用户注册
     * @param userForRegisterDto
     */
    void register(UserForRegisterDto userForRegisterDto);
    /**
     * 用户注册
     * @param userForRegisterDto
     * @param browserAgentType 用户浏览器类型
     */
    TokenDto register(UserForRegisterDto userForRegisterDto,Integer browserAgentType);

    TokenDto register2(UserForRegisterDto userForRegisterDto, Integer browserAgentType);

    /**
     * 第三方注册
     * @param dto
     */
    TokenDto thirdRegister(UserForThirdRegisterDto dto);

    /**
     * 第三方绑定（登陆后）
     * @param dto
     */
    void thirdBindByToken(UserForThirdBindDto dto);

    /**
     * 第三方绑定（登陆前）
     * @param dto
     */
    JwtAuthenticationDto thirdBindByMobile(UserForThirdBindDto dto);

    /**
     * 第三方解绑
     */
    void thirdUnbind(UserForThirdUnbindDto dto);

//    @Transactional
//    JwtAuthenticationDto thirdRegister2(UserForThirdRegisterDto dto);

    /**
     * 短信验证码（注册）
     * @param mobile
     * @return
     */
    void messageCodeForRegister(String mobile);

    /**
     * 手机app 验证码登陆
     * @param userForRegisterDto
     */
    TokenDto messageCodeForLogin(UserForRegisterDto userForRegisterDto) throws IOException;

    /**
     * 短信验证码（ 忘记密码）
     * @param mobile
     * @return
     */
    void messageCode(String mobile);
    /**
     * 忘记密码
     * @param userForgetPasswordDto
     */
    void forgetPwd(UserResetPasswordDto userForgetPasswordDto);

    /**
     * 修改密码
     * @param userForUpdatePwdDto
     */
    void resetPwd(UserForUpdatePwdDto userForUpdatePwdDto);

    /**
     * 用户个人信息
     * @param mobile
     * @return
     */
    UserForInfoDto userInfo(String mobile);

    /**
     * 获取用户信息
     * @param openid
     * @return
     */
    UserForInfoDto getUserInfo(UserChargeCardOpenidDto openid);

    /**
     * 通过手机号查询用户
     * @param mobile
     * @return
     */
    User getUserByMobile(String mobile);

    /**
     * @Author fuzball
     * @Description 通过mtDeviceId 查询用户
     * @Date 2020/1/9 11:27
     * @Param
     * @return
     **/
    User getUserByMtDeviceId(String mtDeviceId);

    /**
     * 更新用户信息
     * @param userForInfoDto
     * @return
     */
    boolean update(UserForInfoDto userForInfoDto);

    void messageCodeForBind(String mobile);

    /**
     * 绑定用户手机
     * @param bindMobileDto
     */
    JwtAuthenticationDto bindMobile(UserBindMobileDto bindMobileDto);

    /**
     * 更新用户手机相关信息
     * @param data
     */
    boolean updateUserMobileVersionInfo(UserUpdateMobileInfoDto data);

    void updateUsername(UserUpdateDto data);

    UserForDetailDto detail();

    User getUserByOpenid(String openid);

    void messageCodeForForgetPassword(String mobile);

    /**
     * 修改用户手机号
     * @param mobileDto
     * @return
     */
    boolean updateUserMobile(UserForUpdateMobileDto mobileDto);

    User getCurrentUser();

    /**
     * 查询用户是否当日注册，判断是否为新注册用户
     * @param userId
     * @param timer
     * @return
     */
    int hasUserCount(String userId,String timer);

    void insertWxUser(Date ctime);

    void insertAppUser(Date ctime);

  /*  *//**
     * 获取机智云token
     *//*
    GizwitsTokenDto getGizwitsToken(User user);*/

    /**
     * 查询openid是否对应该用户
     */
    boolean isOpenidOwnedByUser(String openid, User user);

    TokenDto updateUserToken(User user);


    /**
     * 电池电量低于30% 的时候推送短信通知
     * @param mobileNum
     */
    void sendLowBatteryWarning(String mobileNum);

    
    /**
     * 修改手机号码
     * @param data
     * @return
     */
    Boolean changeUserMobile(UserForChangeMobileDto data);

	String messageCodeForChange(String data);


	User findUserByMobile(String mobile);

    /**
     * 分页列表
     */
    Page<UserForListDto> agentUserPage(Pageable<UserForQueryDto> pageable);


    User getUserByUserId(Integer userId);

    /**
     * 修改用户手机号
     * @param userMobileDto
     * @return
     */
    boolean updateMobile(UserMobileDto userMobileDto);

    /**
     * 根据姓名、身份证号验证用户信息
     * @param dto
     * @return
     */
    boolean realNameAuthentication(RealNameAuthenticationDto dto) throws IOException;

    /**
     * 返回身份证号、姓名
     * @return
     */
    CardNoAndNameVo getCardNoAndName();

    /**
     * 校验是否需要实名认值  true 需要认证  false 不需要认证
     * @param sno
     * @return
     */
    boolean checkRealName(String sno);

    /**
     * 添加黑名单记录
     * @param openid
     * @param reason
     */
    void setUserBlack(String openid,String reason);

    /**
     * 的到所有断组用户并且积分大于零
     * @return
     */
    List<User> getBrokengroupUserList();

    String changeAvatar(HttpServletRequest request, MultipartFile file);

    /**
     * @Author fuzball
     * @Description 校验美团用户
     * @Date 2019/12/26 17:41
     * @Param
     * @return
     **/
    User checkMeituanUser(User user,String mtDriverId);
    /**
     * @Author fuzball
     * @Description 查询美团用户能否退款，返回可退款金额信息以及退款单号
     * @Date 2019/12/27 9:42
     * @Param
     * @return
     **/
    RefundableInfoDto checkMeituanIsRefund(User user,RefundableInfoqueryDto dto);

    /**
     * 美团用户同步
     * @param userSyncDto
     */
    ResponseObject userSync(UserSyncDto userSyncDto);

    /**
     * 骑⼿离职通知
     * @param leaveNotifyDto
     */
    ResponseObject leaveNotify(LeaveNotifyDto leaveNotifyDto);

    /**
     * 美团根据姓名、身份证号验证用户信息
     * @param realNameAuthenticationDto
     * @return
     */
    ResponseObject mtRealNameAuthentication(RealNameAuthenticationDto realNameAuthenticationDto);

    /**
     * 通过用户ID获取手机号和微信昵称
     * @param userId
     * @return
     */
    JSONObject getMobileAndNickname(Integer userId);

    /**
     * 通过手机号查询登录方式或注册
     * @param mobile
     * @return
     */
    Integer checkUserByMobile(String mobile);

    /**
     * APP通过密码登录
     * @param userLoginDto
     * @return
     */
    TokenDto loginForPassword(UserLoginDto userLoginDto) throws IOException;

    /**
     * 用户注册，带密码和推荐人
     * @param userForRegisterDto
     * @return
     */
    TokenDto registerForPassword(UserForRegisterDto userForRegisterDto) throws IOException;

    /**
     * 通过openID登录或注册或绑定手机号
     * @param userForThirdLoginDto
     * @return
     */
    JSONObject checkUserByOpenId(UserForThirdLoginDto userForThirdLoginDto);

    /**
     * 微信注册
     * @param wxUserDto
     * @return
     * @throws IOException
     */
    TokenDto wxRegister(WxUserDto wxUserDto) throws IOException;

    /**
     * 绑定手机号码，带推荐人
     * @param userForRegisterDto
     */
    Integer bindPhone(UserForRegisterDto userForRegisterDto);

    /**
     * 短信验证码（注册）
     * @param dto
     * @return
     */
    void getOpenCityMessage(OpenCityActivityLoginDto dto);

    /**
     * 领取活动优惠券注册/登录手机验证码
     * @param mobile
     */
    void getreceiveCouponMessage(String mobile);

    /**
     * 开成活动用户注册/登陆
     * @param dto
     * @return
     */
    TokenDto OpenCityLogin(OpenCityActivityDto dto);


    /**
     * 开城活动短信模板
     * @param type
     * @param mobiles
     * @param params
     * @param source
     * @return
     */

    Boolean sendMessageBySvr(Integer type, List<String> mobiles, List<String> params, String source);

    /**
     * 校验活动配置
     * @param cityType
     * @return
     */
    OpenCityConfig checkOpenCity(String cityType);

    /**
     * 取微信签名
     * @param request
     * @return
     */
    WeiXinSignature getweiXinSignature(String urlStr, HttpServletRequest request);

}
