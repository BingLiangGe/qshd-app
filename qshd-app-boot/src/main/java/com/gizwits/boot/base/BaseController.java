package com.gizwits.boot.base;


import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by rongmc on 16/3/22.
 */
@Controller
@ControllerAdvice
public class BaseController {

    Logger logger = LoggerFactory.getLogger (BaseController.class);

    protected <T> ResponseObject<T> success(T dataObject) {
        return new ResponseObject<>(dataObject);
    }

    protected  ResponseObject success(){
        return  new ResponseObject();
    }

    @Value("${spring.profiles}")
    private   String runEnv ;

    @Value ("${micro.service.name}")
    private String appName;

    private String getRunEnvDesc(String runEnv){
        String env="";
        if ("dev".equals (runEnv)){
            env="开发环境---->";
        }else if ("uat".equals (runEnv)){
            env="[测试环境]---->";
        }else if ("prod".equals (runEnv)){
            env="【生产环境】=====>";
        }else if ("prod-bat".equals (runEnv)){
            env="电池生产环境";
        }

        return env;
    }
    private String getPushRunEnvDesc(String runEnv){
        String pushType="test";
        if ("prod".equals (runEnv)){
            pushType="prod";
        }else if ("prod-bat".equals (runEnv)){
            pushType="prod";
        }

        return pushType;
    }

    @ExceptionHandler
    public @ResponseBody
    ResponseObject exceptionHandler(HttpServletRequest request, HttpServletResponse httpResponse, Exception ex) {
        logger.error(ex.getMessage(), ex);
        ResponseObject responseObject = new ResponseObject() ;
        ex.printStackTrace();
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter (sw, true));
        String exceptionStr = sw.toString();
        try {

            if(ex instanceof SystemException) {//自定义异常提示
                SystemException  systemException = (SystemException) ex;
                responseObject.setMessage(systemException.getMessage());
                responseObject.setCode(systemException.getCode());
                return responseObject;
            }else if(ex instanceof MethodArgumentNotValidException){//数据验证错误提示
                responseObject.setCode(SysExceptionEnum.ILLEGAL_PARAM.getCode());
                String message = ex.getMessage() ;
                int start = message.lastIndexOf("default message");
                message = message.substring(start,message.length())//截取部分中文提示信息
                        .replace("default message","").replace("]]","]");//结尾处理

                MethodParameter methodParameter=((MethodArgumentNotValidException) ex).getParameter();
//                String className ="," +methodParameter.getParameterType().getTypeName()+",";
                responseObject.setMessage(SysExceptionEnum.ILLEGAL_PARAM.getMessage()
                        +message);

                pushExceptionMsgToWx (request,SysExceptionEnum.ILLEGAL_PARAM.getMessage(),exceptionStr);
                return responseObject;
            }else if( ex instanceof DataAccessException){//数据库操作异常
                responseObject.setMessage(SysExceptionEnum.SQL_ERROR.getMessage());
                responseObject.setCode(SysExceptionEnum.SQL_ERROR.getCode());

                pushExceptionMsgToWx (request,SysExceptionEnum.SQL_ERROR.getMessage(),exceptionStr);

                return responseObject;
            }else if (ex instanceof com.fasterxml.jackson.databind.JsonMappingException){
                responseObject.setMessage(SysExceptionEnum.ENTITY_CLASS_MAPPING_ERROR.getMessage());
                String url =  request.getRequestURI ();

                if (StringUtils.isNotEmpty(url)){
                    if (url.contains("resport/doorLog") || url.contains("app/order/cabinet/list")){//兼容柜子异常上报，这个接口异常情况下需要返回200 的状态码
                        responseObject.setCode("200");
                    }else{
                        responseObject.setCode(SysExceptionEnum.ENTITY_CLASS_MAPPING_ERROR.getCode());
                    }
                }

                pushExceptionMsgToWx (request,SysExceptionEnum.ENTITY_CLASS_MAPPING_ERROR.getMessage(),exceptionStr);
                return responseObject;
            }else{
                responseObject.setMessage(SysExceptionEnum.INTERNAL_ERROR.getMessage());
                responseObject.setCode(SysExceptionEnum.INTERNAL_ERROR.getCode());

                pushExceptionMsgToWx (request,SysExceptionEnum.INTERNAL_ERROR.getMessage(),exceptionStr);
                return responseObject;
            }
        } catch (Exception e) {//其他异常
            responseObject.setMessage(SysExceptionEnum.INTERNAL_ERROR.getCode());
            responseObject.setCode(SysExceptionEnum.INTERNAL_ERROR.getMessage());

            pushExceptionMsgToWx (request,SysExceptionEnum.INTERNAL_ERROR.getMessage(),exceptionStr);

            return responseObject;
        }

    }

    private void   pushExceptionMsgToWx(HttpServletRequest request,String exceptionReason,String exceptionDetail){

        String url =  request.getRequestURI ();

        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String currentTime = simpleFormat.format (new Date ());

        String environmentDesc="";
        String pushType = getPushRunEnvDesc(runEnv);
        environmentDesc=getRunEnvDesc (runEnv)+"\n"
                +"模块:"+appName+"\n"
                +"时间:"+currentTime+"\n"
                +"url:"+url+"\n"
                +"method:"+request.getMethod ()+"\n"
                +"query:"+request.getQueryString ()+"\n"
                +"body:"+getRequestBody (request)
                ;
        String otherException = exceptionReason+"====>"+exceptionDetail;
        otherException=environmentDesc.trim ().replace (" ","")+"\n"+otherException;

        System.out.println("异常日志打印=========start========\r\n"+otherException+"\r\n异常日志打印========end========");
//        SendWxMsgService.sendSysExceptionToWx (otherException);
        //SendDingTalkMsgService.sendSysExceptionToDingTalk(otherException,pushType);
    }


    /**
     * 获取请求内容
     * @param request
     * @return
     */
    public static String getRequestBody(HttpServletRequest request)
    {

        BufferedReader br = null;
        StringBuilder sb = new StringBuilder("");
        try
        {
            br = request.getReader();
            String str;
            while ((str = br.readLine()) != null)
            {
                sb.append(str);
            }
            br.close();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        finally
        {
            if (null != br)
            {
                try
                {
                    br.close();
                }
                catch (IOException e)
                {
                    e.printStackTrace();
                }
            }
        }
        return sb.toString();
    }



}
