package com.bsc.autotrade.listener.kafka;

import com.bsc.autotrade.common.CwdProcessor;
import com.bsc.autotrade.data.CommonRepository;
import com.bsc.autotrade.listener.kafka.model.KafkaOmsMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KafkaNotificationListener {
    ObjectMapper mapper = new ObjectMapper();
    @Autowired
    CommonRepository commonRepository;

    @Autowired
    CwdProcessor cwdProcessor;


    @KafkaListener(topics = "${kafka.consumer.topic.flex}", groupId = "${kafka.consumer.group-id}")
    public void processFlexNotification(String message) {
        log.info("Received Message in group - group-id: " + message);
        try {
            KafkaOmsMessage kafkaMessage = mapper.readValue(message, KafkaOmsMessage.class);
            switch (kafkaMessage.getSignalType()) {
                case CWD:
                    log.warn("Process CHANGE WORKING DAY!");
                    cwdProcessor.processCWD();
                    break;
                case UPR:
                    log.info("Process Update Price");
                    commonRepository.initRateCache();
                    break;

                default:
                    break;
            }
        } catch (Exception e) {
            log.error("Cannot convert message from kafka FLEX notification ===> ", e);
        }
    }
}
