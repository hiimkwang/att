package com.bsc.autotrade.utility;

import org.springframework.jms.support.converter.MessageConversionException;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.jms.BytesMessage;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.ObjectMessage;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import lombok.extern.slf4j.Slf4j;

@Component("jmsTextMessageConverter")
@Slf4j
public class JMSTextMessageConverter implements MessageConverter {
    public JMSTextMessageConverter() {
    }

    //@Override
    public Object fromMessage(Message message) throws JMSException, MessageConversionException {
        if (log.isDebugEnabled())
            log.debug("fromMessage().:" + message);
        if (message instanceof TextMessage) {
            try {
                return ((TextMessage) message).getText();
            } catch (JMSException e) {
                throw new MessageConversionException("fromMessage.JMSException", e);
            }
        } else if (message instanceof BytesMessage) {
            log.error("fromMessage.JMSException.:Not supported.:" + message.toString());
            throw new MessageConversionException("fromMessage.JMSException.:Not supported BytesMessage!");
        } else if (message instanceof ObjectMessage) {
            return ((ObjectMessage) message).getObject().toString();
        } else {
            log.error("fromMessage.JMSException.:Not supported.:" + message.toString());
            throw new MessageConversionException("fromMessage.JMSException.:Not supported.:" + message.toString());
        }
    }

    //@Override
    public Message toMessage(Object message, Session session) throws JMSException, MessageConversionException {
        jakarta.jms.Message jmsMessage;
        if (message instanceof String) {
            jmsMessage = session.createTextMessage((String) message);
        }/* else if (message instanceof com.fss.engine.model.Message) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Include.NON_NULL);
            try {
                String body = mapper.writeValueAsString(message);
                jmsMessage = session.createTextMessage(body);
            } catch (JsonProcessingException e) {
                log.error(e.getMessage(), e);
                throw new MessageConversionException("toMessage.JMSException.:JsonProcessingException");
            }
        } */else {
            if (log.isDebugEnabled())
                log.debug("toMessage.JMSException.:Not supported.:" + message.toString());
            throw new MessageConversionException("toMessage.JMSException.:Not supported.:" + message.toString());
        }
        if (log.isDebugEnabled())
            log.debug("toMessage().:" + jmsMessage);
        return jmsMessage;
    }
}
