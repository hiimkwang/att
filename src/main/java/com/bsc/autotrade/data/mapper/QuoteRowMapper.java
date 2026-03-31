//package com.bsc.autotrade.data.mapper;
//
//import com.fss.engine.model.Quote;
//import org.springframework.jdbc.core.RowMapper;
//
//import java.sql.ResultSet;
//import java.sql.SQLException;
//
//public class QuoteRowMapper implements RowMapper<Quote>{
//    @Override
//    public Quote mapRow(final ResultSet rs, final int rowNum) throws SQLException {
//        final Quote quote = new Quote();
//        quote.setQuoteId(rs.getString("QUOTEID"));
//        quote.setAcctno(rs.getString("ACCTNO"));
//        quote.setSymbol(rs.getString("SYMBOL"));
//        quote.setSide(rs.getString("SIDE"));
//        quote.setUserId(rs.getString("USERID"));
//        // quote.setActivetype(rs.getString("ACTIVE_TYPE"));
//        // quote.setReduceonly(rs.getInt("REDUCE_ONLY"));
//        quote.setExecQtty(rs.getLong("EXEC_QTTY"));
//        quote.setClasscd(rs.getString("CLASSCD"));
//        quote.setStatus(rs.getString("STATUS"));
//
//        return quote;
//    }
//}
