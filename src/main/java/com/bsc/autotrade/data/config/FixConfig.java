package com.bsc.autotrade.data.config;


import com.bsc.autotrade.infrastructure.fix.FixApplication;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import quickfix.*;

import java.io.FileInputStream;

@Configuration
@Log4j2
//@ConditionalOnProperty(name = "engine.notification.listener.type", havingValue = {CommonConstants.NOTIFICATION_OMS, CommonConstants.NOTIFICATION_FLEX})
//@ConditionalOnExpression("${properties.first.property.enable:true} && ${properties.second.property.startServer:false}")
public class FixConfig {
	@Autowired
	FixApplication fixApplication;
	@Value("${engine.fix.configPath}")
	private String fixConfigPath;

	@Bean
	public Initiator initiator() {
		Initiator initiator = null;

		try {
			SessionSettings settings = new SessionSettings(new FileInputStream(fixConfigPath));
			MessageStoreFactory storeFactory = new FileStoreFactory(settings);
			LogFactory logFactory = new FileLogFactory(settings);
			MessageFactory messageFactory = new DefaultMessageFactory();
			initiator = new SocketInitiator(fixApplication, storeFactory, settings, logFactory, messageFactory);
		} catch (Exception e) {
			log.error("Initiator ERROR ===>",e);
		}

		return initiator;
	}

}
