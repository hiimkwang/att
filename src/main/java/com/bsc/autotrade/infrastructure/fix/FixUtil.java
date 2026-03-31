package com.bsc.autotrade.infrastructure.fix;

import java.util.concurrent.CountDownLatch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import quickfix.Initiator;
import quickfix.Session;
import quickfix.SessionID;

@Service
@Slf4j
public class FixUtil implements InitializingBean {
	private static final CountDownLatch shutdownLatch = new CountDownLatch(1);

	@Autowired
	FixApplication fixApplication;

	@Autowired
	Initiator initiator;

	private boolean initiatorStarted = false;

	@Value("${engine.fix.configPath}")
	private String fixConfigPath;

	private void startFixInitiator() {
		if (!initiatorStarted) {
			try {
				initiator.start();
				log.info("--------- SocketInitiator started ---------");
				initiatorStarted = true;
			} catch (Exception e) {
				log.error("--------- SocketInitiator error ---------", e);
			}
		} else {
			logon();
		}
	}

	public synchronized void logon() {
		if (initiator.getSessions() != null && initiator.getSessions().size() > 0) {
			for (SessionID sessionID : initiator.getSessions()) {
				Session.lookupSession(sessionID).logon();
			}
			log.info("--------- ThreadedSocketInitiator logged on to sessions. Size: " + initiator.getSessions().size()
					+ " ---------");
		}
	}

	public void logout() {
		for (SessionID sessionId : initiator.getSessions()) {
			Session.lookupSession(sessionId).logout("user requested");
		}
	}

	public void stop() {
		shutdownLatch.countDown();
	}

	/*
	 * @Scheduled(fixedRate = 5000) public void clientStatus() {
	 * log.info("Client Status | Logged on: {}. Current Time: {}",
	 * initiator.isLoggedOn(), LocalDateTime.now().format(DateTimeFormatter.
	 * ofPattern("yyyy-MM-dd HH:mm:ss.SSS"))); }
	 */
	@Override
	public void afterPropertiesSet() throws Exception {
		startFixInitiator();
	}
}
