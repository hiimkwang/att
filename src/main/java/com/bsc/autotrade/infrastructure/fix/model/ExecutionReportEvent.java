package com.bsc.autotrade.infrastructure.fix.model;

import lombok.Value;
import quickfix.SessionID;
import quickfix.fix44.ExecutionReport;

@Value
public class ExecutionReportEvent {
    ExecutionReport report;
    SessionID sessionID;
}
