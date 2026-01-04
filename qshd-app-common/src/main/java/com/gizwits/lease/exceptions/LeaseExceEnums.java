package com.gizwits.lease.exceptions;

/**
 * Created by rongmc on 2017/7/15.
 */
public enum LeaseExceEnums {

    //1XXXXXX user message
    USER_DONT_EXISTS("1000000", "用户不存在"),
    OPERATOR_DONT_EXISTS("1000001", "运营商不存在"),
    PRODUCT_DONT_EXISTS("1000002", "该产品不存在"),
    USERNAME_EXISTS("1000003", "用户名已存在"),
    FROZEN_OPERATION("1000004", "冻结运营状态"),
    OPERATOR_IS_NOT_CHILDREN("1000005", "运营商非直接子用户"),
    AGENT_IS_NOT_CHILDREN("1000006", "代理商非直接子用户"),
    USER_IS_BINDING("1000007", "用户已经绑定微信用户"),
    WEIXXIN_USER_DONT_EXISTS("1000008", "微信用户不存在"),
    WEIXIN_OPENID_IS_NULL("1000009", "微信Openid为空"),
    USER_IN_BLACK("1000010", "用户在黑名单"),
    USER_PHONE_EXISTS("1000011", "手机号已存在"),
    USER_IS_NOT_OPERATOR("1000012","用户不是运营商"),
    UNSUPPORTED_OPERATION("1000013","不支持当前操作"),

    UNSUPPORT_OPERATOIN("1000014","不支持的操作"),
    SESSION_KEY_NOT_FOUND("1000015", "session_key不存在，请登录"),
    SESSION_KEY_ERROR("1000016", "session_key错误，请登录"),
    DECRYPTION_FAILURE("1000017", "解密失败"),
    USER_REAL_NAME_ERROR("1000018", "公安库中无此身份证号"),
    USER_CAED_ERROR("1000019", "请输入正确的身份证号"),
    REAL_NAME_COUNT_ERROR("1000020", "实名认证次数已经用完，请联系客服"),
    REAL_NAME_ERROR("1000021", "一个身份信息只能认证一个骑士换电账号"),
    REAL_NAME_INTERFACE_ERROR("1000022", "第三方校验异常，请稍后重试"),
    ERROR_BAIDU_API_KEY("1000023", "百度API KEY错误"),
    ERROR_BAIDU_SECRET_KEY("1000024", "百度SECRET KEY不正确"),
    ERROR_NAME_OR_ID("1000025", "身份证号码与名字不匹配,请检查后重新输入"),
    ERROR_LINK_FAILURE("1000026", "公安服务连接失败"),
    NO_REAL_NAME_AUTHENTICATION("1000027", "未实名认证，请实名认证后再进行换电操作"),
    BAIDU_ERROR_CARD_OR_NAME_ERROR("1000028","输入身份证号码或姓名错误"),
    USER_REAL_NAME_ISNOT_ID_ERROR("1000029","实名认证信息已被其他账号认证使用,请更换认证信息"),
    BAIDU_SERVER_ERROR("1000030","实名认证服务异常"),

    USER_EXIST("1000011","用户已存在"),
    OPERATION_FAIL("1000012","操作失败"),


    VERSION_WRONG("1000013","API版本号错误"),

    PICTURE_FAIL("1000017", "图形验证码生成失败"),
    PICTURE_CODE_ERROR("1000018", "图形验证码错误"),

    MOBILE_BINDED("1000019"," 手机号已绑定"),
    MOBILE_NOT_EXIT("1000020","账号不存在"),
    MOBILE_ILLEGAL("1000021","手机号不合法"),
    CANT_BIND("1000022","此第三方账号已被绑定"),
    REDIS_WITHOUT_DEVICE_INFO("1000023","请检查redis缓存是否存在设备数据点信息"),

    PASSWORD("1000019","用户密码不匹配"),
    NO_TOKEN("1000020","请求头未传入Authorization"),
    ERROE_MOBILE("1000021","手机号与用户不匹配"),
    IMAGE_SUFFIX_NOT_SUPPORT("1000024", "图片格式不支持"),
    UPLOAD_IMAGE_FAIL("1000025", "图片上传失败"),
    USER_NOT_BIND_WEIXIN("1000026", "用户未绑定微信"),
    FILE_UPLOAD_FAILED("1000027","文件上传失败"),

    MOBILE_CODE_ERROR_OR_EXPIRE("1000024", "手机验证码错误或已失效"),
    MOBILE_NOT_NULL("1000025", "手机号不能为空"),
    MOBILE_NOT_ADD("1000026", "手机号未被添加到管理平台中"),

    //2XXXXXX device message
    DEVICE_OFFLINE("2000000","设备离线"),
    DEVICE_DONT_EXISTS("2000001","设备不存在"),
    DEVICE_EXISTS("2000002","设备已存在"),
    UNBIND_DEVICE("2000003","用户未绑定设备"),
    DEVICE_CONTROL_FAIL("2000004","设备操作失败"),
    DEVICE_INUSING_FAIL("2000005","设备占用中"),
    DEVICE_INFAULT("2000006","设备故障中"),
    DEVICE_SAVE_ERROR("2000007","设备保存出错"),
    DEVICE_NOT_IN_OPERATOR("2000008","设备未投入运营中"),
    DEVICE_SERVICE_MODEL_FREE("2000009","设备免费"),
    DEVICE_HAS_ORDER_NOT_SHARE_BENEFIT("2000010","设备有订单未分润"),
    DEVICE_SERVICE_MODEL_DETAIL_NOT_EXIST("2000011","收费价格详情不存在"),
    DEVICE_WITHOUT_LAUNCH_AREA("2000012","设备投放点不存在"),
    DEVICE_CANNOT_ACCESS("2000013", "不能跨级操作设备"),
    DEVICE_CANNOT_ASSIGN("2000014", "无法分配设备"),
    DEVICE_CANNOT_ACCESS_GROUP("2000015", "设备组不存在"),
    DEVICE_LAUNCH_AREA_NOT_EXIST("2000016", "投放点不存在"),
    CANNOT_UNBIND_DEVICE("2000017", "设备无法解绑"),
    DEVICE_ASSIGN_OPERATOR_NOT_EXIST("2000018", "分配的运营商不存在"),
    DEVICE_ASSIGN_AGENT_NOT_EXIST("2000019", "分配的代理商不存在"),
    DEVICE_DEVICEEXTCABINET_SNO_NOT_EXIST("2000020", "设备sno不存在"),
    NO_EXCLUSIVE("2000021", "设备无专属配置"),

    DEVICE_NOT_IN_LAUNCH_AREA("2000022", "投放点下无设备"),
    DEVICE_LAUNCH_AREA_CANT_ASSIGN("2000023", "投放点不允许分配"),
    DEVICE_LAUNCH_AREA_CANT_UNBIND("2000024", "投放点不允许解绑"),
    DEVICE_LAUNCH_AREA_ALREADY_BELONG_SELF("2000025", "该操作无意义"),

    DEVICE_PARENT_SERVICE_MODE_SETTING_LIMIT("2000026","设备分配时设置为付费模式,不允许修改为免费"),

    DEVICE_UNRENT("2000027","设备不能被租赁，可能设备被使用中，或者离线"),
    DEVICE_CONFIG_ERROR("2000028","设备支付信息配置异常"),
    DEVICE_NOT_SUPPORT_ALIPAY("2000029","设备暂时未支持支付宝"),
    DEVICE_START_FAIL("2000030","您好，设备启动失败,\n" +
            "您的支付款将原路返回到账号，\n" +
            "请重新扫码使用，或联系客服"),


    DEVICE_WITHOUT_BENEFIT_RULE("2000031","未分配分润规则"),
    DEVICE_MAC_EXISTS("2000032","设备MAC已存在"),
    DEVICE_NOT_BELONG_DIRECT_USER("2000033","设备不是在子用户下"),

    DEVICE_NOT_MATCH_DEVICE_LAUNCH_AREA("2000034", "设备与投放点不匹配"),
    DEVICE_NOT_MATCH_AGENT("2000035", "设备与运营商不匹配"),
    DEVICE_IS_SET_TIMING_RULE("2000036", "设备已关联定时规则"),

    DEVICE_QRCODE_ERROR("2000037","二维码生成失败"),
    DEVICE_BIND_USER("2000038","您已绑定该设备，无需再次绑定"),
    DEVICE_NOT_IN_GROUP("2000039","设备组下无设备"),
    NO_BATTERY("2100001","没有可租用的电池"),
    SEND_CMD_FAIL("2100002","网络异常,下单失败!"),
    SEND_CMD_TIMEOUT("2100003","发送指令超时"),
    SEND_CMD_NO_ACK("2100004","当前网络不好，请重试!"),
    SEND_ORDER_CMD_FAIL("2100005","网络异常,下单失败!"),
    TOO_MUCH_REQUEST("2100006","操作太频繁，请稍后在试!"),

    EQUIPMENT_NOT_ONLINE("2000040","设备不在线"),

    WARNING_CONFIG_NOT_EXISTS("210000", "配置项不存在"),
    //3XXXXXX order message
    REPEAT_ORDER("3000000", "重复下单"),
    ORDER_DONT_EXISTS("3000001", "订单不存在"),
    ORDER_HAS_REFUND("3000002", "订单已退款"),
    ORDER_NOT_CURRENT_USER("3000003", "非法操作订单"),
    ORDER_IS_FREE("3000004", "免费订单"),
    CREATE_ORDER_ERROR("3000005", "创建订单失败"),
    HAS_UNFINISH_ORDER("3000006", "有未完成订单"),
    RENT_RULE_CONFIG_ERROR("3000007", "租金规则配置错误"),
    UNFREE_ORDER_BUT_GET_ZERO_MONEY("3000008", "非免费订单,计算金额小于0.01"),
    ORDER_UNLIMITED_DONT_EXISTS("3000009", "不定时规则订单不存在"),
    WEIXIN_PREPAYID_ERROR("3000010", "微信统一下单失败"),
    SERVICE_MODE_CONFIG_ERROR("3000011", "收费模式配置出错"),
    ORDER_STATUS_ERROR("3000012", "订单状态不正确"),
    ORDER_STATUS_RESTORE_ERROR("3000025", "非手动结束订单无法恢复"),
    ORDER_STATUS_RESTORE_INUSING_ERROR("3000026", "该用户有使用中订单无法恢复"),
    ORDER_STATUS_RESTORE_TIME_ERROR("3000027", "该订单已超过30分钟无法恢复"),
    ORDER_REFUND_FAIL("3000013", "订单退款失败"),
    SHARE_ORDER_STATUS_WRONG("3000014", "分润单的状态不正确"),
    SHARE_ACTION_FAIL("3000015", "分润操作失败"),
    SHARE_ACTION_SUCCESS("3000016", "分润操作成功"),
    SHARE_FAIL_BUT_NOT_CHANGE("3000017", "上次分润失败,但不允许修改分润内容,请直接执行分润"),
    SHARE_PAY_TYPE_NOT_SUPPORT("3000018", "分润单支付类型不支持"),
    GENERATE_SHARE_ORDER_FAIL("3000019", "为设备生成分润单失败"),
    ORDER_CHANGE_STATUS_FAIL("3000020", "订单状态修改失败"),
    ORDER_EXT_QUANTITY_NOT_EXIST("3000021", "订单数量获取失败"),
    ORDER_IN_USING_REPEAT("3000022", "一个公众号对应的用户不能有多个使用中的订单"),
    ORDER_IN_USING_REPEAT_FOR_APP("3000022", "已有使用中的订单"),
    ORDER_IN_USING_MULTIPLE_REPEAT_FOR_APP("3000022", "已有多个使用中的订单"),
    BATTERY_FREE_RECORDING("3000023","无电池记录"),
    BATTERIES_ALREADY_IN_POSSESSION("3000024","已拥有电池"),
    RETURNED_GOODS("3000025","该电池退货中"),
    RETURNS("3000026","该电池已退货或已回收"),
    BATTERY_SUPPLIER_MISMATCH("3000027","电池供应商不匹配"),
    EXCEEDING_PURCHASE_LIMIT("3000028","当地月卡每人限购{x}张，您已超出限额。谢谢使用！"),
    BATTERY_NOT_MATCH("3000029","手动归还电池与订单不匹配"),
    CITY_NOT_MATCH("3000030","操作失败，电池归属城市为"),

    //PIN码换电使用异常
    EXCEED_USE_COUNT("3000023","超出使用次数"),
    NO_CODE("3000024","没有可用的pin码,请联系管理员!"),
    NO_CABINET_PASSWORD("3000025","没有可用的密码,请联系管理员!"),

    SHARE_PERCENTAGE_RANG_ERROR("3000023", "分润比例范围不正确"),
    SHARE_RULE_SET_ERROR("3000024", "分润规则设置失败"),
    SHARE_PARENT_RULE_SET_ERROR("3000026", "父级分润单设置异常"),
    SHARE_PARENT_NOT_SET_RULE_FOR_DEVICE("3000027", "父级分润规则中未对当前设备设置分润比例,即父级不参与该设备分润"),
    SHARE_DEVICE_PERCENTAGE_BIG_THAN_PARENT("3000028", "当前设备设置的分润比例大于父级设置的比例"),
    SHARE_DEVICE_PERCENTAGE_LITTLE_THAN_CHILDREN("3000029", "当前设备设置的分润比例小于子级设置的比例"),
    SHARE_ADD_ERROR("3000040","该分配对象没有设备，无法创建分润规则"),
    USER_WITHOUT_DEVICE("3000041"," 修改失败，该分配对象没有设备无法修改分润比例"),

    WX_ORDER_QUERY_FAIL("3000030", "微信订单查询失败"),
    ORDER_TYPE_NOT_EXIST("3000031", "订单类型不存在"),
    HAS_NO_DEVICE_CANT_SET_SHARE_RULE("3000032","当前对象没有设备,无法设置分润规则"),
	SERVICE_MODE_CANT_MODIFY("3000033","只能修改自己的收费模式"),
    SHARE_RULE_MODIFY_LIMIT("3000033", "分润规则修改受到限制"),
    MANUFACTURER_NOT_EXIST("3000034", "厂商不存在"),

    CARD_CODE_NOT_AVAILABLE("3000033", "卡券不可用"),
    CARD_CONSUME_FAIL("3000034", "卡券使用失败"),
    ORDER_USED_CARD("3000035", "订单已使用卡券"),
    CARD_RECEIVED("3000036", "卡券已领取"),
    CARD_EXCEEDED("3000037", "卡券使用次数超出限制"),
    CARD_EXPIRED("3000038", "卡券已过期"),
    CARD_OUT_OF_STOCK("3000039", "卡券已领完"),
    NON_PACKET_TIME_CARD("3000040","该用户没有正在使用包时卡"),
    USER_NOT_ORDER("3000041","用户没有正在使用订单"),



    //4XXXXXX config message
    WEIXIN_GET_JSTICKET_ERROR("4000001", "获取微信JSTicket失败"),
    PARAMS_ERROR("4000002", "参数错误"),
    WEIXIN_GET_TOKEN_ERROR("4000003", "获取微信token失败"),
    WEIXIN_GET_QR_TICKET_ERROR("4000004", "获取qrcode的ticket接口失败"),
    UPLOAD_TOO_MANY_PICTURES("4000005", "上传太多图片"),
    PICTURE_SUFFIX_ERROR("4000006", "图片格式有误,只可以用jpg"),
    WX_UNBIND_FAIL("4000007", "微信解绑失败"),
    WEIXIN_SYS_USER_EXT_NOT_EXIST("4000008", "微信公众号不存在"),
    WEIXIN_PRODUCT_ID("4000009", "微信硬件产品id不存在"),
    WEIXIN_DEVICE_ID_GET_ERROR("40000010", "微信did获取失败"),
    WEIXIN_ID_IS_NULL("4000011", "微信ID不存在"),
    PHONE_OR_PASSWORD_ERROR("4000012", "手机号或密码错误"),
    PHONE_ERROR("4000014", "手机号错误"),
    PHONE_NOT_REGISTER("4000013", "手机号未注册"),
    PHONE_BIND_USER_ERROR("4000015", "手机号与用户绑定的手机号不符\n"),
    PHONE_REGISTERED("4000016", "手机号已被注册"),
    UPLOAD_ERROR("4000017", "图片上传失败"),
    FILE_SUFFIX_ERROT("4000018","文件格式错误"),
    WEIXIN_GETPHONENUMBER_ERROT("4000019","账户异常,请联系客服"),
    PHONE_OR_PASSWORD_ERROR1("4000020", "账号或密码错误，请重新输入"),
    PHONE_OR_PASSWORD_ERROR1_PASS("4000021", "密码错误，是否使用验证码登录"),
    INVITER_NOT_EXISTS("4000022", "推荐人ID/手机号码不存在！"),
    ENTITY_NOT_EXISTS("300", "实体不存在"),
    ENTITY_EXISTS("301", "实体已存在"),
    DEVICE_NOT_FREE("303", "设备非空闲"),
    EXISTS_UNFINISH_ORDER("304", "存在未完成订单"),
    DEVICE_LOCKED("305", "设备已被锁定，请联系管理员"),
    PARAM_ILLAGEL("306","参数不合法，请输入不小于0的数字"),
    ILLEGAL_PARAMETERS("307", "参数不合法"),
    DEVICE_NOT_SET_DOOR_CODING("308", "设备未设置仓门编码,请联系管理员!"),
    VERSION_ALREADY_EXIST("309", "版本号重复,请重新输入!"),

    //5,数据分析数据错误
    STAT_ORDER_WIDGET("501", "订单看板统计出现重复记录或者没有记录"),

    //5xxxxxx product message
    DATA_POINT_ILLEGAL_PARAM("5000001", "获取数据点参数错误"),

    //6.用户钱包，用户余额订单错误
    BALANCE_NOT_ENOUGH("601", "钱包余额不足以支付"),
    WALLET_NOT_EXIST("602", "钱包不存在"),
    CHARGE_ORDER_NOT_EXIST("603", "充值单不存在"),
    CHARGE_ORDER_CHANGE_STATUS_FAIL("604", "充值单修改失败"),
    WALLET_OPERATE_FAIL("605", "钱包操作失败"),
    INPUT_FEE("606", "请输入充值金额"),
    PAY_FAILUR("607", "支付失败，请勿重复支付"),

    // 有其它城市使用中订单，弹提示
    EXIST_USE_ORDER("608", "尊敬的骑士，您在"),

    CHARGE_CARD_WAS_BOUND("6001001", "该充值卡已经绑定过"),
    CHARGE_CARD_DONT_EXISTS("6001002", "充值卡不存在"),

    //7.交易单错误
    TRADE_NOT_EXIST("701", "交易单不存在"),
    TRADE_WEIXIN_NOT_EXIST("702", "微信交易单不存在"),
    PAYTYPE_NULL("703", "支付方式为空"),
    NON_POSITIVE_INTEGER("704","支付金额不能小于等于0"),
    NOT_COUPON_USE("705","未达到使用该优惠券条件！"),


    //6xxxxxx operator message
    ALREADY_BINDED_OPERATOR("6000001", "该账号已绑定运营商"),
    OPERATOR_NAME_DUP("6000002", "运营商名称重复"),

    //7xxxxxx alipay message
    ALIPAY_PAY_FAILUR("7000001", "支付宝支付失败"),
    ALIPAY_NOTIFY_FAILUR("7000002", "支付宝回调失败"),
    USER_NOT_MATCH_ORDER("7000003","用户与订单不匹配"),
    TRADE_BASE_NOT_EXIST("7000004","交易单不存在"),
    TRADEALIPAY_NOT_EXIST("7000005","支付宝交易单不存在"),
    ALIPAY_ORDER_QUERY_FAIL("7000006", "支付宝订单查询失败"),
    ALIPAY_PARAM_IS_NULL("7000007", "所属运营商的支付宝配置为空"),

    //8xxxxx device group
    DEVICE_GROUP_NAME_DUP("8000001", "设备组名称重复"),
    DEVICE_OPEN_DOOR_TIME_ERROR("8000002","当前柜子开启操作间隔不能超过60S"),
    //充值卡
    CARD_NOT_EXIST("8000002","充值卡不存在"),
    SEND_MESSAGE_FAIL("8000003", "发送消息失败"),




    //9xxxxxx import excel message
    EXCEL_FILE_FORMAT_ERROR("9000001", "文件格式错误"),
    EXCEL_PARSE_ERROR("9000002", "解析失败"),
    EXCEL_NO_DATA("9000003", "模板没有数据"),
    CHARGE_SETTING_EXIST("9000004", "该值已经存在"),
    CHARGE_SETTING_OVERFLOW("9000005", "设定超过限定条数"),
    SERVICE_MODE_NOT_EXIST("3000033","收费模式不存在"),
    SERVICE_MODE_DETAIL_NOT_EXIST("3000034","收费模式详情不存在"),

    COMMAND_NOT_EXISTS("930000", "指令不存在"),

    // 54xxx 退款
    REFUND_METHOD_NOT_SUPPORT("54000001", "不支持退款"),
    REFUND_FAIL("54000002", "退款失败"),
    REFUND_LONGTIME_FAIL("54000007", "订单支付超过1年,请联系客服"),
    REFUND_MONEY_EXCEED("54000003", "退款金额错误"),
    REFUND_ORDER_STATUS("54000004", "订单当前状态不能申请退款"),
    REFUND_EXIST("54000005", "这张订单已经申请过退款"),
    REFUND_UNSUPPORT("54000006","有使用中订单不支持退款"),
    REFUND_NAME_NOT_PATCH("54000007","为资金安全，户名需要与平台实名认证一致！"),

    //55xxx 丢失找回
    LOSS_APPLY_NOT_ID("55000001","缺少参数ID"),
    LOSS_APPLY_NOT_SN("55000001","缺少参数bar_code"),
    LOSS_APPLY_NOT_DATA("55000002","丢失申请数据查询结果为空"),
    LOSS_APPLY_AUDIT_ERROR("55000003","丢失电池审核操作失败"),
    LOSS_BATTERY_NOT_DATA("55000004","未找到对应丢失操作记录"),
    LOSS_APPLY_WAIT("55000005","丢失找回申请中，请等待财务审批"),
    LOSS_APPLY_REFUNDED("55000006","该申请已退款成功，无需再申请"),
    LOSS_APPLY_DATA_ERROR("55000007","审核状态一致，请刷新页面数据"),
    LOSS_AUDIT_NOT_USER_CHARGEORDER_ERROR("55000008","审核失败，未找到该用户对于押金订单"),
    LOSS_AUDIT_CHARGEORDER_NOT_STATUS_ERROR("55000009","审核失败，押金订单状态不匹配"),
    LOSS_AUDIT_NOT_COMPANY_CHARGEORDER_ERROR("55000008","审核失败，未找到该企业丢失扣款流水订单"),
    LOSS_AUDIT_CHARGEORDER_NOT_COMPANY_ERROR("55000009","审核失败，丢失扣款流水订单结果与用户不匹配"),
    LOSS_AUDIT_UPDATE_DEPOSIT_STATUS_ERROR("55000010","审核失败,更新用户押金订单丢失状态失败"),
    LOSS_AUDIT_UPDATE_WALLET_STATUS_ERROR("55000010","审核失败,更新用户钱包金额失败"),
    LOSS_AUDIT_FINALREFUNDFEE_EXCEED_ERROR("55000010","审核失败,实际退回金额超过订单金额"),
    LOSS_AUDIT_COMPANYFEE_EXCEED_ERROR("55000010","审核失败,实际退回租金超过申请金额"),
    LOSS_AUDIT_CARDDAY_EXCEED_ERROR("55000010","审核失败,实际补偿天数超过申请天数"),
    //11xxxxx 工单
    WORK_ORDER_CANT_EDIT("1100001", "只有待受理的工单才能编辑"),
    WORK_ORDER_HAS_MAINTAINER("1100002", "工单已有维护人员"),
    WORK_ORDER_CANT_ACCEPT("1100003", "工单非待受理状态"),
    WORK_ORDER_MAINTAINER_NOT_MATCH("1100004", "您不是该工单的维护人员"),
    WORK_ORDER_NOT_ACCEPTED("1100005", "工单未受理或已经结束"),
    WORK_ORDER_END("1100005", "工单已经结束"),
    WORK_ORDER_DEVICE_NOT_IN_LAUNCH_AREA("1100006", "当前设备不在此工单的投放点内"),
    MAINTAINER_NOT_EXIT("1100007","维护人员不存在"),
    WORK_ORDER_CANT_ALLOT("1100008", "工单非受理中状态"),
    WORK_ORDER_CANT_PROCESS("1100009", "工单非待处理状态"),
    WORK_ORDER_NOT_PROCESSING("1100010", "工单非处理中状态"),
    WORK_ORDER_MAC_BLANK("1100011", "设备MAC必填"),
    WORK_ORDER_OWNER_DIFF("1100012", "所有设备必须是同一个拥有者"),
    WORK_ORDER_LAUNCH_DIFF("1100013", "所有设备必须是同一个投放点"),
    WORK_ORDER_CANT_CHANGE_STATUS("1100014", "工单状态修复失败"),
    WORK_ORDER_CANT_CLOSE("1100015", "工单非待受理状态"),
    WORK_ORDER_STATUS_WRONG("1100016", "工单状态有误"),

    //12xxxxx 初装费
    INSTALL_FEE_NO_RULE("1100001", "此设备不需要支付初装费"),
    INSTALL_FEE_NEED("1100002", "请先支付初装费"),
    INSTALL_FEE_RULE_LINK_FAIL("1100003", "关联失败"),

    GOVERNMENT_AREA_ERROR("1200001", "行政区错误"),

    // 13xxxxx 博力威
    BOLIWEI_NO_STATUS("1300000", "无法获取柜门状态"),
    BOLIWEI_NO_BATTERY("1300001", "暂无满电电池可借，请耐心等待！"),
    BOLIWEI_NO_DOOR("1300002", "当前电池柜空仓不足1仓,暂时不能换电池!"),
    BOLIWEI_NO_TOW_DOOR("1300003", "还电池需要2个空柜门"),
    BOLIWEI_REPEAT_OPEN_DOOR("1300004", "请不要重复开门"),
    BOLIWEI_NO_CITY("1300005", "请绑定城市"),
    BOLIWEI_WRONG_CITY("1300006", "此充电站超出了您的城市范围"),
    BOLIWEI_FEE_STANDARD_CITY_EXIST("1300007", "此城市已经有对应的收费规则"),
    BOLIWEI_NO_DEPOSIT("1300008", "您的押金不足额，请缴纳押金继续使用："),
    BOLIWEI_NO_PACKAGE("1300009", "请先购买月卡："),
    BOLIWEI_PROMOTION_SAME_FEE("1300010", "促销价格不能相同"),
    BOLIWEI_PROMOTION_SAME_NUM("1300011", "促销数量不能相同"),
    BOLIWEI_GIVE_SAME_FULL_NUM("1300012", "满赠时的所需购买的数量不能相同"),
    BOLIWEI_BARCODE_EXIST("1300013", "电池条码已存在"),
    QSHD_CABINET_USING("1300014", "柜子被占用中，请稍后..."),
    BOLIWEI_PLEASE_THAW("1300015", "您有一张冻结中的月卡,请解冻之后操作"),
    BOLIWEI_NO_DEPOSIT1("1300016", "您的押金不足额，请补足押金后继续使用。若有疑问请联系客服咨询。"),
    BOLIWEI_OVERDUE("1300017", ""),
    EXCLUSIVE_DEVICE("1300018", ""),

    //TODO 优惠券错误
    COUPONKEY_SELECT_NULL_ERROR("1400001","兑换码无效，请重试"),
    COUPONKEY_STATUS_RECEIVE_ERROR("1400002","优惠券已被领取"),
    COUPONDATA_STATUS_RECEIVE_ERROR("1400003","优惠券已被使用"),
    COUPONDATA_SELECT_NULL_ERROR("1400004","你没有该优惠券哦"),
    COUPONDATA_INSERT_ERROR("1400005","优惠券操作失败"),
    COUPONDATA_VALIDTIME_ERROR("1400006","已过期"),
    COUPONKEY_VALIDTIME_ERROR("1400007","已过期"),
//    COUPON_MAX_NUMBER_ERROR("1400008","该优惠券已经超过最大发放数量！"),
//    USER_RECEIVE_MAX_NUMBER_ERROR("1400009","该用户已经超过优惠券最大领取数量！"),
    PACKAGE_IS_NULL_ERROR("1400010","没有有效月卡，不能领取该优惠券！"),
    COUPON_IS_NULL_ERROR("1400011","抱歉，您所在的地区该时间段内无领取优惠券活动"),
    COUPON_CREATE_ERROR("1400012","同一时间段，同一地区，用户领取优惠券活动只能创建一个！"),
    COMPANY_NO_USER("1400013","该企业无可发放优惠券用户"),
    UNUSE_COUPON("1400014","不满足优惠券使用条件"),
    UNUSE_COUPON2("1400014","不满足优惠券领取条件"),
    NEW_USER_COUPON("1400015","此优惠券仅新用户可用"),
    NEW_USER_COUPON2("1400015","此优惠券仅新用户领取"),
    NEW_USER_COUPON3("1400015","此优惠券仅新用户和回流用户领取"),
    BACKFLOW_USER_COUPON("1400016","此优惠券仅回流用户可用"),
    COUPON_IS_NULL("1400017","红包不存在"),
    COUPON_NOT_GIVE("1400018","该红包已被领取"),
    COUPON_IS_INVALID("1400019","该红包已过期"),
    SAME_GIVE_COUPON("1400020","不能领取自己分享的红包"),
    COUPON_IS_USED("1400021","该红包已被使用"),
    COUPON_IS_ERROR("1400022","系统正在处理中，请稍后再试"),
    COUPON_IS_NULL_OPEN_CITY("1400023","优惠券不存在"),
    COUPON_PEOPLE_MAX_ERROR("1400024","该活动已超过个人最大领取数量，请您分享给您的朋友吧！"),



    //TODO 企业用户错误
    COMPANY_NOT_EXIST("150001","企业不存在"),
    COMPANY_NOT_BIND_SYSTEM_EXIST("1500010","该账户未绑定企业信息"),
    COMPANYUSER_AGAIN_ADD("150002","该用户已是企业员工"),
    COMPANYUSER_NOT_EXIST("150003","该企业员工不存在"),
    COMPANYUSER_NOT_COMPANY_ERROR("150004","不是本企业的员工"),
    COMPANYUSER_CTIY_ERROR("150005","企业员工城市："),
    COMPANYUSER_FEE_NOTNULL_ERROR("1500010","重复代缴员工押金"),
    COMPANYUSER_FEE_NOTCLEAN_ERROR("150006","员工押金未归还"),
    COMPANYUSER_FEE_CLEAN_ERROR("150007","非企业押金保证"),
    COMPANYUSER_ISORDER_ERROR("150008","电池未归还，请归还电池后再退租金"),
    COMPANY_BALANCE_ERROR("150009","企业不可退余额为零，请充值余额！"),

    //企业押金
    COMPANYWALLET_NO_BALANCE("150031", "企业余额不足，无法代缴"),
    COMPANYWALLET_NO_DEPOSIT("150041", "企业保证金不足，无法代缴"),
    COMPANYWALLET_NO_DEPOSIT_LOSE("150042", "企业保证金不足支付本次扣除，请提醒企业缴纳保证金"),
    COMPANYWALLET_PAYUSERWALLET_ERROR("150032","企业代缴押金失败"),
    COMPANYWALLET_PAYRENTUSERWALLET_ERROR("150033","企业代缴租金失败"),
    COMPANYWALLET_PAYRENT_NOTFULL_ERROR("150035","暂不支持满赠城市代缴租金"),
    COMPANYWALLET_DAILY_PRICE_NULL_ERROR("150036","退租金时企业日使用定价为空"),
    COMPANYWALLET_DAILY_FLAG_ERROR("150037","退租金操作中,日扣款日期阈值定义错误"),
    COMPANYWALLET_NULL_RENT_ERROR("150038","非企业代缴月租，不可退款"),
    COMPANYWALLET_NEGATIVE_RENT_ERROR("150039","退租操作中,归还企业租金异常为负数"),
    COMPANYWALLET_TIMEPACK_ERROR("150040","退月租失败，订单号："),
    CHANGE_MONEY("150041","企业金额已经发生变动，无法撤销！"),
    ORDER_BLOCKED("1910004","月卡已冻结，不能进行退款操作！"),
    COMPANY_REFUND_SUPERMARKET("1910005","月卡使用时间大于10天，不可退款！"),
    COMPANYUSER_DEPOSIT_ERROR("191006","电池未归还，请归还电池后再退押金！"),
    COMPANYUSER_ORDER_ERROR("191043","用户无进行中订单，请使用剔除企业用户功能！"),
    COMPANYUSER_IS_PREDELETED("191044","用户已经预删除，请勿重复操作！"),



    CABINET_SNO_NOT_EXIST("1500001","未绑定站点柜子，缴纳租金失败"),
    CONTACT_CUSTOMER_SERVICE("1500002","请先联系客服获取所在地区换电二维码，缴纳押金月租后即可参与活动"),
    CONTACT_CUSTOMER_SERVICE2("1500003",""),

	    //15xxxxxx agent message
    AGENT_NAME_DUP("1500001", "代理商名称重复"),
    CABINET_NOTEXISTS_ERROR("1500002", "绑定给代理商的柜子不存在"),
    AGENT_NOTEXISTS_ERROR("1500003", "代理商不存在"),
    CABINET_SNO_NOTEXISTS_ERROR("1500004", "未扫描投放点的柜子"),
    CABINET_BIND_AGENT_REPEAT("1500005", "柜子已经分配给运营商了，不能重复分配"),

    REPORT_REMAND_BATTERY_INSERT_ERROR("1600001", "归还电池打卡记录写入失败"),
    REPORT_BORROW_BATTERY_INSERT_ERROR("1600001", "归还电池打卡记录写入失败"),

    ORDER_DONT_EXISTS_OR_NOBATTERY("1700001", "订单异常，请联系客服!"),
    BATTERY_TRAJECTORY_HAS_NO_DATA("1700002","电池轨迹无数据"),
    NO_DATA_FOR_MORE_THAN_SEVEN_DAYS_OFFLINE("1700003","离线超过7天无数据"),
    QUERY_DATE_EXCEEDED("1700004","查询日期超出7天"),

    DEVICE_CABINET_TIMEOUT("1800001", "设备和服务器通讯存在时延，暂不处理该请求"),
    DEVICE_CABINET_POST_PARAM_ERROR("1800002", "电柜上报参数类型错误"),
    DEVICE_CABINET_NOT_FOUND("1800003", "电柜设备不存在"),
    DEVICE_CABINET_PIN_ORDER_NOT_FOUND("1800004", "PIN码使用记录查询不到"),
    ORDER_DONT_EXISTS_NOT_ALLOWED_PGET("1800005", "无进行中的订单，无法获取换电pin码"),
    BUSINESSMEN_ALREADY_EXIST("1800006","商户已存在"),
    ORDER_INVALID_BARSN_CODE("1800007","订单电池条码无效，请联系管理员"),
    DEVICE_CABINET_PIN_ORDER_REPORT_MANY("1800008", "PIN码结果上报存在问题，在线pin 码结果上报为多个"),
    DEVICE_CABINET_PIN_STATUS_EXCEPTION("1800009", "PIN码状态异常"),
    PREDELETE_USER_NOT_PIN("1800010", "企业预删除用户，暂定试用PIN码换电"),
    PREDELETE_USER_NOT_QRCODE("1800011", "企业预删除用户，暂定试用二维码换电"),

    EXISTENCE_USEING_ORDER("1900001", "您有使用中的订单，请归还电池后再冻结月卡！"),
    EXCEED_BLOCKED_USE("1900002", "您的冻结次数已用完！"),
    STATE_MISMATCH("1900003", "还未到活动时间哦！"),
    NOT_ACTIVITY("1900004","当前地区没有冻结月卡活动"),
    TIME_REPETITION("1900005","已有当前时段的活动，请勿交叉冻结活动"),
    BUSINESSDOESNOTEXIST("1900006","商户不存在:"),
    MORE_THAN_TOTAL_TIME("1900007", "设置冻结天数超过活动总天数"),
    TIME_PACKAGE_OVERDUE("1900008", "您的月卡已过期，不操作该功能！"),
    NOT_TIME_PACKAGE("1900009", "当前地区没有月卡,不能解冻或者冻结月卡"),
    VEHICLESALREADYEXIST("1900010","车辆已存在!   "),
    USER_BOUND("1900011","用户已绑定该车辆"),
    INVALID_VEHICLE("1900012","无效车架号码"),
    INVALID_PERSON("1900012","无效手机号码"),
    REMAINING_DAY_ERROR("1900013", "您的月卡剩余天数不足一天，不能冻结月卡!"),
    NOT_SELFPAY("1900014", "您的月卡不是自费月卡或企业代缴月卡，不能冻结月卡!"),
    //用户退租
    DONT_TIME_PACKAGE("1910000","您没有可退款月卡，不能进行退款操作！"),
    TIME_PACKAGE_TEN_DAY("1910002","您的月卡使用天数大于10天，不能进行退月卡操作！"),
    DISSATISFY("1910003","您的月卡已经冻结过，不能进行退款操作！"),
    BLOCKED("1910004","您的月卡已冻结，不能进行退款操作！"),
    DONT_TIME_PACKAGE_ORDER("1910005","月卡不存在！"),
    ENTERPRISE_TIME_PACKAGE_ORDER("1910006","企业代缴月卡不能退款！"),
    COUPON_TIME_PACKAGE_ORDER("1910006","优惠劵生成月卡不能退款！"),
    MONEY_ERR("1910003","你的退款金额小于0，不能进行退款操作！"),

    //dms app
    USER_DONT_LOGIN("100001", "用户未登陆"),
    CABINETBINDBYUSER("100002", "该站点已经被绑定"),
    CABINETUNBINDBYUSER("100003", "该站点未绑定，无需解绑"),
    CABINET_BIND_BY_USER_REPEAT("100004", "用户已经绑定，无需重复解绑"),
    SELECT_EMPTY_DOOR("100005", "请选择空仓"),
    SELECT_HAVE_BATTERY_DOOR("100006", "请选择有电池的仓"),
    INPUT_DOOR_NO_ERROR("100007", "请输入合法的仓门号!"),


    //dms设备
    SNO_EMPTY("300001","SNO为空"),
    BATTERIES_DO_NOT_EXIS("300002","电池不存在"),
    EMPTY_CODE("300003","电池条码为空"),
    ALREADY_OWNED("300004","已拥有该电池"),
    CABINET__DO_NOT_EXIS("300005","柜子不存在"),
    INVALID_BARSN_CODE("300006","电池条码无效"),
    BATTERY_ON_USING_ORDER("300007","该电池处于订单中，请先结束订单"),
    WAREHOUSING("300008","已首次入库"),
    RETURNED_FACTORY("300009","已返修入库"),
    ORDER_FORM("300010","订单中电池不能进行返厂"),
    UNFIRST_CHANCE("300010","电池未进行首次入库,请先进行首次入库"),
    NOT_IN_THE_BATCH("300011","该电池不在该批次中"),
    CONFIRMED("300011","已确认入库"),
    TOTAL_INEQUALITY("300012","总和不相等"),
    ACTUALLY_EXCEEDING_THE_PLAN("300013","实际添加电池大于计划电池数量"),
    REWORK("300014","返修中"),
    REPAIRED("300014","已返修"),
    NO_DEPOSIT_RECORD("300011","无出库记录"),
    NO_RECORD_RETURN_FROM_WAREHOUSE("300012","无出库返厂记录,不能返修入库"),
    NO_BATTERY_RECORD("300013","无记录电池,不得返修入库"),
    NO_DEPOT_OPERATION("300014","无出库运营记录"),
    THE_BATTERY_COLLECTOR_IS_NOT_YOU("300015","该电池领用人不是你"),
    STORED("300016","已入库"),
    OWNED("300017","自己不能出库电池给自己"),


    //dms后台
    USERNAME_NULL("400001", "用户名为空"),
    MOBILE_NULL("400002", "手机号码为空"),
    PASSWORD_NULL("400003", "密码为空"),
    MOBILE_REPEATE("400004", "手机号码已经被注册"),
    USERNAME_REPEATE("400005", "用户已经注册，不能重复注册"),
    REPEATE_IN_WAREHOUSE("400006", "已经入库，不需要重复入库"),
    BATTERY_NOT_FOUND("400007", "没有该电池,不能返厂"),
    STATE_NOT_ALLOWED("400008","该电池处于报修,已返厂,丢失,未知状态不能进行返厂操作"),
    WAREHOUSING_SUCCESS("400009","入库成功"),
    SUCCESSFUL_CIRCULATION("400010","流转成功"),
    SUCCESSFUL_EXPORT("400011","出库成功"),
    RETURN_TO_FACTORY_SUCCESS("400012","返厂成功"),
    WAREHOUSING_SUCCESS_TOO("400013","二次入库成功"),
    UNAUTHORIZED_OPERATION("400014","无权限操作"),
    BUNDLED_WAREHOUSE("400015","请捆绑仓库"),
    OVERRUN_OF_PLANNED_BATCHES("400016","计划批次数量超出"),

    MONEY_DONT_ZERO("1910005","请输入正确的金额！"),
    DUPLICATE_NUMBER("1910006","手机号码已经存在！"),
    NO_STORAGE_RECORD("1910007","无入库记录"),
    OUT_OF_STOCK("1910008","已出库"),
    RETURN_CONFIRMATION("1910009","已返厂"),
    DIFFERENT_PLANS("1910010","计划不同,不能同时出库"),
    INVALID_DID("1910011","did无效"),


    //2.0 柜子OTA 升级
    OTAPACKAGE_DONT_EXISTS("500001","OTA 升级包不存在"),
    OTARULE_DONT_EXISTS("500002","OTA 升级计划不存在"),
    OTARULE_EXISTS("500003","已经存在执行中的升级规则，不能同时执行两个规则"),
    OTARULE_SUPPORT_ONE_WAY("500004","OTA 只支持一种方式"),
    OTAR_FIRE_ERRO("500005","OTA 文件格式不正确"),
    OTAPACKAGE_EXISTS("500006","OTA 升级包版本重复!"),
    OTAPACKAGE_VERSION("500007","升级包版本过低!"),
    OTAPACKAGE_UNCHECK("500008","升级包未认证无法创建升级规则!"),
    OTAPACKAGE_VERIFY_FAIL("500008","升级包验证失败!"),
    PARAMS_ERRORS("500009","传参格式错误!"),
    UNKNOWNHOSTEXCEPTION("500011","访问失败，请重试"),
    RESTCLIENTEXCEPTION("500012","业务后台返回的数据格式框架无法解析"),
    OLD_CABINET_NOT_SUPPORT_OTA("500013","旧版本柜子不支持ota 升级"),
    OTAPACKAGE_CHECKSUM_ERROR("500014","OTA 升级包上传校验失败"),
    OTAPACKAGE_CHECKSUM_NULL("500015","checksum 输入为空"),
    INTERFACE_REQUST_ERRORS("500016","接口调用错误!"),
    CABINET_LOING_PASSWORD_NULL("500017","柜子登陆密码不能有空格!"),
    CABINET_LOING_PASSWORD_ERROR_LENGHT("500017","设置的密码长度只允许6位到8位"),
    CABINET_DOOR_DISABLE_OPT_FAIL("500018","禁用操作失败,请重试!"),
    CABINET_DOOR_ENABLE_OPT_FAIL("500019","启用操作失败,请重试!"),
    CABINET_OTA_PACKAGE_VER_NUM_ERROR("500020","ota 升级包的的版本号只能输入数字!"),



    // 站长纳新
    USER_ALREADY_EXISTS("1920001","用户已存在！"),
    PENDING_APPROVAL("1920002","等待审核中！"),
    REFUSE("1920003","您的审核已被拒绝，请联系管理员！"),
    ACTIVITY_CONFLICT("1920004","同一个地区，同一个时间段只能创建一个活动！"),
    APPROVAL_ERROR("1920005","该状态不能审核！"),
    IMAGE_IS_NULL("1920006","图片不能为空！"),
    APPLY_DO_NOT_EXIS("1920007","提现申请不存在！"),
    STATION_DO_NOT_EXIS("1920008","站长不存在！"),
    IS_ZERO("1920009","金额为0，不能提现！"),
    EXTRACT_ERROR("1920010","活动未结束或者活动结束后不超过10，不可提现！"),
    WEIXIN_ERROR("1920011","同一个微信号只能绑定一个站长！"),
    REPEAT_EXTRACT("1920012","已提现，不可重复提现！"),
    ACTIVITY_DO_NOT_EXIS("1920013","活动不存在！"),
    LOGIN_INVALID("1920014","登录失效！"),
    RULE_CONFLICT("1920015","规则无效,请重新输入"),
    LEVEL_DUPLICATION("1920015","级别重复"),

    //双十一活动
    DUBLEONE_ERROR("600010","双十一活动参与人数过多，请稍后参与"),
    DUBLEONE_USER_TWO_ERROR("600012","二重壕礼活动只可参与一次"),
    DUBLEONE_USER_THREE_ERROR("600013","三重壕礼活动只可参与一次"),
    //双十二活动
    DUBLETWO_ERROR("600010","双十二活动参与人数过多，请稍后参与"),
    DUBLETWO_USER_TWO_ERROR("600012","一重壕礼活动只可参与一次"),
    DUBLETWO_USER_THREE_ERROR("600013","二重壕礼活动只可参与一次"),

    //抽奖
    SYSTEM_BUSY("202001","系统繁忙"),
    ACTIVCE_BUSY("202005","您的操作太频繁，请稍后再试"),
    NO_LOTTERY_TIMES("202002","无抽奖次数"),
    INVALID_USER("202003","无效用户"),
    LOTTERY_TIME_NOT_STARTED("202004","抽奖时间未开始"),

    //美团用户校验
    MEITUAN_NOT_BIND_ID_ERROR("300001","用户未绑定美团骑手APP端"),
    MEITUAN_NOT_ID_MISMATCH_ERROR("300002","用户绑定美团骑手APP端身份信息不匹配，请核对后再重试"),
    MEITUAN_NOT_REFUNDAPPLY_ERROR("300003","查询返回异常，请重试"),
    MEITUAN_REFUND_APPLYING_ERROR("300004","您的订单已通过审核，正在退款处理中，请勿重复申请退款"),
    MEITUAN_REFUND_NOT_EXIT_ERROR("300005","请填写正确的退款订单号"),
    MEITUAN_TRADENO_NOT_EXIT_ERROR("300006","未查到该笔订单支付信息"),
    MEITUAN_PAYMENTORDERID_NOT_EXIT_ERROR("300007","未查到该笔PaymentOrderId订单支付信息"),
    MEITUAN_REFUND_DESIPOT_ERROR("300008","押金退款处理失败，请重试"),
    MEITUAN_REFUND_CARD_ERROR("300009","月卡退款处理失败，请重试"),
    MEITUAN_AUDIT_CHARGEORDER_NOT_STATUS_ERROR("300010","审核失败，参数状态不匹配"),

    //电池禁仓
    DISABLE_BATTERY_INSERT_ERROR("300130","添加新电池禁仓设置失败，该电池条码已设置"),


    //开城活动
    NOT_NEW_USER("300100","本优惠券仅限新用户，分享给您的朋友吧！"),
    ACTIVITY_CONFIG_END("300101","活动已结束或无活动配置"),
    COUPON_MAX_ERROR("300102","您已经超过该优惠券的最大领取数量，请分享给你的朋友吧！"),
    OLD_USER_ERROR("300103", "抱歉，此次活动仅限新用户参与"),


    //延缴押金
    DELAY_DEPOSIT_OVERDUE("310001", "由于您有逾期记录，无法享受延押服务，请选择全额押金"),
    DELAY_DEPOSIT_LOSS("310002", "由于您有丢失电池记录，无法享受延押服务，请选择全额押金"),
    DELAY_DEPOSIT_USER_BLACK("310003", "系统检测到您进入黑名单，建议联系客服处理"),
    DELAY_DEPOSIT_USER_LIMIT("310004", ""),
    DELAY_DEPOSIT_TOTAL_LIMIT("310005", ""),
    DELAY_DEPOSIT_REAL_NAME("310006", "请完成实名认证后继续购买"),
    DELAY_DEPOSIT_USER_TYPE("310007", "本服务仅限"),

    //二维码换电，获取二维码禁用
    GET_QRCODE_DISABLE("400001", "该功能维护中，请使用扫码换电"),

    //换订单已在进行中
    CHANGE_BATTERY_IN_USE("400002", "该订单已在换电中，若换电失败，请耐心等待80秒后重新再试"),
    //还订单已在进行中
    RETURN_BATTERY_IN_USE("400003", "该订单已在还电中，若还电失败，请耐心等待80秒后重新再试"),


    //车电租赁业务
    LEASE_CAR_BUSINESS_ERROR("20000000", "车电租赁业务异常"),


    ;
    private String code;
    private String message;

    LeaseExceEnums(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
