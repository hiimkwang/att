package com.bsc.autotrade.listener.kafka.model;

//CD : Khớp lệnh
//CC : Hủy (Lệnh con)
//CA : Sửa (Lệnh con)
//SS : Chuyển phiên
//CWD : Chuyển ngày làm việc
//COC : Hủy (lệnh cha)

public enum SignalType {
	CC,
	CD,
	CA,
	SS,
	CWD,
	CLD,//Close day
	COC,
	AB,//ACTIVE BANK,
	SAB,//Force disable active bank
	SE,//Force disable active order
	UPR,//Update price: reload price cache
	CAE,
	NONE
}