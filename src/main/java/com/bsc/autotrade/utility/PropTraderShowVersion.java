package com.bsc.autotrade.utility;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PropTraderShowVersion implements InitializingBean{
	public void process() {
		String _1 = "░█████╗░██╗░░░██╗████████╗░█████╗░████████╗██████╗░░█████╗░██████╗░███████╗";
		String _2 = "██╔══██╗██║░░░██║╚══██╔══╝██╔══██╗╚══██╔══╝██╔══██╗██╔══██╗██╔══██╗██╔════╝";
		String _3 = "███████║██║░░░██║░░░██║░░░██║░░██║░░░██║░░░██████╔╝███████║██║░░██║█████╗░░";
		String _4 = "██╔══██║██║░░░██║░░░██║░░░██║░░██║░░░██║░░░██╔══██╗██╔══██║██║░░██║██╔══╝░░";
		String _5 = "██║░░██║╚██████╔╝░░░██║░░░╚█████╔╝░░░██║░░░██║░░██║██║░░██║██████╔╝███████╗";
		String _6 = "╚═╝░░╚═╝░╚═════╝░░░░╚═╝░░░░╚════╝░░░░╚═╝░░░╚═╝░░╚═╝╚═╝░░╚═╝╚═════╝░╚══════╝";
		String _7 = "Commited - Professional - Understanding";
		
		StringBuilder sb = new StringBuilder();
		sb.append("\n");
		sb.append(_1).append("\n");
		sb.append(_2).append("\n");
		sb.append(_3).append("\n");
		sb.append(_4).append("\n");
		sb.append(_5).append("\n");
		sb.append(_6).append("\n");
		sb.append(_7).append("\n");
		sb.append(PropTraderVersion.getVersion()).append("\n");
		log.warn(sb.toString());
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					Thread.sleep(10000L);
				} catch (InterruptedException e) {
					log.error(e.getMessage());;
				}
				process();
			}
		})
		.start();
	}

}
