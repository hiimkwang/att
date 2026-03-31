package com.bsc.autotrade.data.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;

@Configuration
@Slf4j
public class DataSourceConfig {



	@Bean(name = "getSymbolPriceSimpleJdbcCall")
	public SimpleJdbcCall getSymbolPriceSimpleJdbcCall(@Autowired JdbcTemplate jdbcTemplate) {
		// jdbcTemplate.setResultsMapCaseInsensitive(true);
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withCatalogName("CSPKS_CONDITION_ORDER")
				.withProcedureName("sp_get_symbol_price");
		return simpleJdbcCall;
	}
	
//	@Bean(name = "getTickSizeSimpleJdbcCall")
//	public SimpleJdbcCall getTickSizeSimpleJdbcCall(@Autowired JdbcTemplate jdbcTemplate) {
//		// jdbcTemplate.setResultsMapCaseInsensitive(true);
//		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withCatalogName("CSPKS_CONDITION_ORDER")
//				.withProcedureName("sp_get_ticksize");
//		return simpleJdbcCall;
//	}

}
