package com.gizwits.lease.websocket.service;


import com.gizwits.lease.user.entity.UserChargeCard;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.text.ParseException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@ServerEndpoint(value = "/websocket/{userId}")
@Component
public class WebSocketService{

    //存放websocket 的线程安全的无序的集合
    private  static CopyOnWriteArraySet<WebSocketService> websocket = new CopyOnWriteArraySet<WebSocketService>();

    private static Map<String, WebSocketService> clients = new ConcurrentHashMap<String, WebSocketService>();

    private Session session;

    //当前发消息的人员编号
    private String userId;

    public static CopyOnWriteArraySet<WebSocketService> getWebsocket() {
        return websocket;
    }

    public static void setWebsocket(CopyOnWriteArraySet<WebSocketService> websocket) {
        WebSocketService.websocket = websocket;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

//    protected static Logger logger = LoggerFactory.getLogger(WebSocketService.class);

    /**
     * 连接建立成功调用的方法
     * */
    @OnOpen
    public void onOpen(Session session,@PathParam("userId") String userId) {
        this.session = session;
        this.userId = userId;
        websocket.add(this);     //加入set中
        // addOnlineCount();           //在线数加1
//        logger.info("进入onOpen方法");
        try {
//            logger.info("用户"+userId+" 连接已建立成功.");
            clients.put(userId, this);
        } catch (Exception e) {
//            logger.info("IO异常");
        }
    }
    /**
     * 关闭通信连接
     * @param session
     */
    @OnClose
    public void onClose(Session session){
        //关闭连接后将此socket删除
        websocket.remove(this);
        clients.remove(userId);
//        logger.info("进入onClose方法");
    }
    /**
     * 获取客户端发来的信息
     */
    @OnMessage
    public void onMessage(String message) throws IOException {
//        logger.info("进入onMessage方法; message = " + message);
//        Map<String,String> map = new HashMap<>();
//        map.put("1",message);
//        map.put("2",message);
//        JSONArray jArray = new JSONArray();
//        jArray.add(map);
//        sendMessageTo(jArray.toString(),268);
    }
    /**
     * 给客户端推送信息
     */
    public void sendMessage(String message) throws IOException {
//        logger.info("向客户端发送消息"+message);
        this.session.getBasicRemote().sendText(message);
    }
    /**
     * 异常方法
     */
    @OnError
    public void onError(Session session, Throwable error){
//        logger.error("进入error方法");
//        error.printStackTrace();
    }


    /**
     * 给指定客户端推送消息
     * @param message
     * @param to
     * @return
     * @throws IOException
     */
    public Integer sendMessageTo(String message, Integer to) throws IOException, InterruptedException {
//        logger.info("在线数"+clients.size());
        for (WebSocketService item : clients.values()) {
            Integer id = Integer.valueOf(item.userId);
            System.out.println(id);
            if(Objects.isNull(id)){
//                logger.error("连接异常:未建立与id"+userId+"的连接");
                return 0;
            }
            if (id.equals(to)){
                item.session.getAsyncRemote().sendText(message);
//                logger.info("向客户端"+to+"发送消息"+message);
                Thread.sleep(200);
                return 1;
            }
        }
        return 0;
    }

}
