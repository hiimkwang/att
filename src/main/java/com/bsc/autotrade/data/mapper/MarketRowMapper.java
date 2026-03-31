package com.bsc.autotrade.data.mapper;


import com.bsc.autotrade.data.model.MarketInfo;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MarketRowMapper implements RowMapper<MarketInfo> {
	@Override
	public MarketInfo mapRow(final ResultSet rs, final int rowNum) throws SQLException {
		final MarketInfo infor = new MarketInfo();
		infor.setExchange(rs.getString("EXCHANGE"));
		infor.setSessionex(rs.getString("SESSIONEX"));
		return infor;
	}
}
