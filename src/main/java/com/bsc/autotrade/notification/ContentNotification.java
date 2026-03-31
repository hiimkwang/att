package com.bsc.autotrade.notification;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
@Builder
public class ContentNotification {
    private String type;
    private String content;
}
