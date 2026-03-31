//package com.bsc.autotrade.notification;
//
//import lombok.extern.log4j.Log4j2;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.messaging.simp.SimpMessagingTemplate;
//import org.springframework.stereotype.Controller;
//
//@Controller
//@Log4j2
//public class NotificationService {
//    @Autowired
//    private SimpMessagingTemplate messagingTemplate;
//
//    @Value("${ws.topic.notification}")
//    private String topicNoti;
//
//    public void sendMessage(String type, String content) {
//        try {
//            ContentNotification contentNotification = ContentNotification.builder().type(type).content(content).build();
//            log.info("Send Notification ======> " + contentNotification.toString());
//            messagingTemplate.convertAndSend(topicNoti, contentNotification);
//        }catch (Exception e){
//            log.error("ERROR send Notification ====> ", e);
//        }
//
//    }
//
//}
