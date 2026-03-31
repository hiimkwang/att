package  com.bsc.autotrade.test;


import java.sql.*;
import java.util.Optional;

public class PlaceOrderSmokeTest {

    // ====== SỬA CHO ĐÚNG MÔI TRƯỜNG CỦA BẠN ======
    // Ví dụ: "jdbc:oracle:thin:@//db-host:1521/ORCLPDB1"
    private static final String JDBC_URL  = System.getenv().getOrDefault("ORACLE_JDBC_URL", "jdbc:oracle:thin:@//10.21.171.141:1521/FLEXTEST");
    private static final String JDBC_USER = System.getenv().getOrDefault("ORACLE_USER", "HOSTTEST");
    private static final String JDBC_PASS = System.getenv().getOrDefault("ORACLE_PASS", "HOSTTEST");

    // Nếu thủ tục nằm trong package: "OWNER.PACKAGE_NAME.pr_PlaceOrder"
    // Nếu là procedure độc lập:    "OWNER.pr_PlaceOrder" hoặc chỉ "pr_PlaceOrder" nếu login đúng schema
    private static final String PROC_CALL = System.getenv().getOrDefault("PROC_CALL", "PCK_FO_API.pr_PlaceOrder");

    public static void main(String[] args) {
        // dữ liệu test
        String p_Account          = "0001028686";
        String p_Side             = "1";        // 1=Buy, 2=Sell
        String p_Symbol           = "CVPB2504";
        long   p_OrderQty         = 3000;
        long   p_Price            = 4740;      // VND (LO)
        String p_OrdType          = "2";        // 2=LO, 1=MKT/ATO/ATC/MAK/MOK
        String p_TimeInForc       = "0";        // 0=LO, 2=ATO, 7=ATC, 3=MAK, 4=MOK (theo hệ thống)
        String p_TransactionTime  = null;       // "yyyyMMdd-HH:mm:ss.SSS" hoặc null
        String p_ClOrdID          = "322222wAY-AUT17575001436632344";
        String p_SecurityExchange = "XSTC";     // HOSE: XSTC | HNX: HSTC | UPCOM: XHNX
        String p_SenderSubID      = "AutoTrade-local";
        String p_TargetCompID     = "BSC";
        String p_SenderCompID     = "PRD";
        String p_TargetSubID      = "";
        String p_BeginString      = "FIX.4.4";

        try (Connection cn = getConnection()) {
            // Đề xuất để autocommit ON (proc tự xử lý giao dịch bên trong)
            cn.setAutoCommit(true);

            callPlaceOrder(
                    cn,
                    p_Account, p_Side, p_Symbol, p_OrderQty, p_Price,
                    p_OrdType, p_TimeInForc, p_TransactionTime, p_ClOrdID,
                    p_SecurityExchange, p_SenderSubID, p_TargetCompID,
                    p_SenderCompID, p_TargetSubID, p_BeginString
            );

            System.out.println("[OK] pr_PlaceOrder executed, ClOrdID=" + p_ClOrdID);

            // Truy vết nhanh (nếu FO_MSGTEMP là GTT ON COMMIT DELETE ROWS, có thể không thấy ở session này)
            peekFoMsgtempByClOrdId(cn, p_ClOrdID);
            peekBlOdmastByClOrdId(cn, p_ClOrdID);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Connection getConnection() throws Exception {
        // Oracle driver mới không bắt buộc Class.forName, nhưng thêm cũng không sao
        try { Class.forName("oracle.jdbc.OracleDriver"); } catch (ClassNotFoundException ignore) {}
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
    }

    /** Gọi thủ tục: tất cả tham số đều IN; đúng thứ tự 15 tham số */
    private static void callPlaceOrder(Connection cn,
                                       String p_Account, String p_Side, String p_Symbol, long p_OrderQty, long p_Price,
                                       String p_OrdType, String p_TimeInForc, String p_TransactionTime, String p_ClOrdID,
                                       String p_SecurityExchange, String p_SenderSubID, String p_TargetCompID,
                                       String p_SenderCompID, String p_TargetSubID, String p_BeginString) throws SQLException {

        final String sql = "{ call " + PROC_CALL + " (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) }";

        try (CallableStatement cs = cn.prepareCall(sql)) {
            int i = 1;
            cs.setString(i++, p_Account);
            cs.setString(i++, p_Side);
            cs.setString(i++, p_Symbol);
            cs.setLong(i++, p_OrderQty);
            cs.setLong(i++, p_Price);
            cs.setString(i++, p_OrdType);
            cs.setString(i++, p_TimeInForc);
            if (p_TransactionTime == null || p_TransactionTime.isEmpty()) cs.setNull(i++, Types.VARCHAR);
            else cs.setString(i++, p_TransactionTime);
            cs.setString(i++, p_ClOrdID);
            cs.setString(i++, p_SecurityExchange);
            cs.setString(i++, Optional.ofNullable(p_SenderSubID).orElse(""));
            cs.setString(i++, Optional.ofNullable(p_TargetCompID).orElse(""));
            cs.setString(i++, Optional.ofNullable(p_SenderCompID).orElse(""));
            cs.setString(i++, Optional.ofNullable(p_TargetSubID).orElse(""));
            cs.setString(i++, Optional.ofNullable(p_BeginString).orElse("FIX.4.4"));

            cs.execute();
        }
    }

    private static void peekFoMsgtempByClOrdId(Connection cn, String clOrdId) throws SQLException {
        System.out.println("=== FO_MSGTEMP ===");
        final String q = """
                SELECT autoid, account, symbol, orderqty, price, status, errcode, errmsg, createtime
                  FROM fo_msgtemp
                 WHERE clordid = ?
                 ORDER BY createtime DESC
                """;
        try (PreparedStatement ps = cn.prepareStatement(q)) {
            ps.setString(1, clOrdId);
            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.printf("AUTOID=%d | ACC=%s | %s | Q=%d | P=%d | ST=%s | ERR=%s | MSG=%s | TS=%s%n",
                            rs.getLong("autoid"),
                            rs.getString("account"),
                            rs.getString("symbol"),
                            rs.getLong("orderqty"),
                            rs.getLong("price"),
                            rs.getString("status"),
                            rs.getString("errcode"),
                            rs.getString("errmsg"),
                            rs.getTimestamp("createtime"));
                }
                if (count == 0) System.out.println("(no rows) — có thể do GTT ON COMMIT DELETE ROWS / khác schema");
            }
        }
    }

    private static void peekBlOdmastByClOrdId(Connection cn, String clOrdId) throws SQLException {
        System.out.println("=== BL_ODMAST ===");
        final String q = """
                SELECT blorderid, forefid, symbol, quantity, price, status, feedbackmsg, createddt
                  FROM bl_odmast
                 WHERE forefid = ?
                 ORDER BY TO_DATE(createddt,'DD/MM/RRRR HH24:MI:SS') DESC
                """;
        try (PreparedStatement ps = cn.prepareStatement(q)) {
            ps.setString(1, clOrdId);
            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.printf("BLID=%s | CLID=%s | %s | Q=%d | P(k)=%.3f | ST=%s | FB=%s | TS=%s%n",
                            rs.getString("blorderid"),
                            rs.getString("forefid"),
                            rs.getString("symbol"),
                            rs.getLong("quantity"),
                            rs.getDouble("price"), // đơn vị nghìn trong BL_ODMAST
                            rs.getString("status"),
                            rs.getString("feedbackmsg"),
                            rs.getString("createddt"));
                }
                if (count == 0) System.out.println("(no rows)");
            }
        }
    }
}
