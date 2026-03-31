package com.bsc.autotrade.modules.pip.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestructurePlanEntity {
    private String investCycle;
    private String investDay;
    private String orderTime;
}