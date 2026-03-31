package com.bsc.autotrade.data.mapper;



import com.bsc.autotrade.data.model.MaxQtty;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MaxQttyRowMapper implements RowMapper<MaxQtty> {
	@Override
	public MaxQtty mapRow(final ResultSet rs, final int rowNum) throws SQLException {
		final MaxQtty qtty = new MaxQtty();
		qtty.setREFCODE(rs.getString("REFCODE"));
		qtty.setREFNVAL(rs.getLong("REFNVAL"));

		return qtty;
	}
}
