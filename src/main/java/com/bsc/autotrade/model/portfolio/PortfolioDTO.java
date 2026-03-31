package com.bsc.autotrade.model.portfolio;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PortfolioDTO {
    private String id;              // ID danh mục (hoặc Mã danh mục)
    private String name;            // Tên danh mục (Ví dụ: BSC10, Danh mục tự tạo 1)
    private String type;            // DEFAULT (Hệ thống) hoặc USER (Tự tạo)
    private List<PortfolioItemDTO> items; // Danh sách mã CK bên trong
}