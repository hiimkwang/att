package com.bsc.autotrade.data.config;

import com.bsc.autotrade.utility.JMSTextMessageConverter;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;

@Configuration
@EnableJms
public class JmsAdapterConfig {
    @Value("${spring.activemq.broker-url}")
    public String brokerUrl;
    @Value("${spring.activemq.user}")
    public String brokerUsername;
    @Value("${spring.activemq.password}")
    public String brokerPassword;
    @Value("${spring.activemq.istopic}")
    public boolean isTopic;
    @Value("${spring.activemq.concurrency}")
    public String concurrency;
    @Value("${spring.activemq.client-id}")
    public String clientId;

    @Autowired
    JMSTextMessageConverter jmsTextMessageConverter;

    @Bean
    @Qualifier("connectionFactory")
    public ActiveMQConnectionFactory connectionFactory() {
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory();
        connectionFactory.setBrokerURL(brokerUrl);
        connectionFactory.setUserName(brokerUsername);
        connectionFactory.setPassword(brokerPassword);
        return connectionFactory;
    }

    @Bean
    public JmsTemplate jmsTemplate() {
        JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(connectionFactory());

        return template;
    }

    @Bean
    public DefaultJmsListenerContainerFactory jmsListenerContainerFactory() {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory());
        factory.setConcurrency(concurrency);
        factory.setClientId(clientId);
        factory.setMessageConverter(jmsTextMessageConverter);
        // true: using jms topic, false: using jms queue
        factory.setPubSubDomain(isTopic);

        return factory;
    }
}
