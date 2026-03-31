//package com.bsc.autotrade.config;
//
//import lombok.extern.slf4j.Slf4j;
//import org.apache.kafka.clients.producer.ProducerConfig;
//import org.apache.kafka.common.serialization.StringSerializer;
//import org.springframework.kafka.core.DefaultKafkaProducerFactory;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.kafka.core.ProducerFactory;
//
//import java.time.DayOfWeek;
//import java.time.LocalDate;
//import java.time.LocalTime;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//
//@Slf4j
//public class KafkaTest {
//        public static void main(String[] args) {
//        // 1) Cấu hình các thuộc tính của Producer
//        Map<String, Object> props = new HashMap<>();
//        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "10.21.170.139:9092");
//        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
//
//        // 2) Tạo ProducerFactory và KafkaTemplate
//        ProducerFactory<String, String> producerFactory = new DefaultKafkaProducerFactory<>(props);
//        KafkaTemplate<String, String> kafkaTemplate = new KafkaTemplate<>(producerFactory);
//
//        // 3) Gửi tin nhắn vào topic "my-topic"
//        String topic = "OMS-ENGINE2";
//        String key = "myKey";
//        String message = "{\"source\":\"order\",\"TXDATE\":\"16/10/2025\",\"realtime\":\"20/10/2025 01:30:05\",\"SIGNALTYPE\":\"CWD\",\"EXCHANGE\":\"HO\"}";
//
//        kafkaTemplate.send(topic, message);
//        kafkaTemplate.flush(); // Đảm bảo message đã được gửi
//
//        log.info("Sent message=['" + message + "'] to topic=['" + topic + "']");
//
//        // 4) Đóng producer để giải phóng tài nguyên
//        producerFactory.createProducer().close();
//    }
//
//
//        private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");
//
//        public static void main(String[] args) {
//                LocalDate systemDate = (args.length >= 1) ? LocalDate.parse(args[0]) : LocalDate.of(2025, 10, 16);
//                LocalTime now = (args.length >= 2) ? LocalTime.parse(args[1], HHMM) : LocalTime.of(11,30);
//
//
//
//
//                // systemDate kế tiếp (ngày làm việc tiếp theo) để dời bù nếu hôm nay nghỉ
//                LocalDate nextWD = nextWorkingDay(systemDate);
//
//                System.out.printf("--- systemDate=%s (%s), now=%s, nextWorkingDay=%s ---%n",
//                        systemDate, systemDate.getDayOfWeek(), now, nextWD);
//
//                // ====== Test data: đủ 3 dạng lịch ======
//                List<Map<String, String>> rows = List.of(
//                        // DAILY (orderTime khác nhau để test khớp giờ)
//                        row("D1", "daily",   "",        "09:30"),
//                        row("D2", "daily",   "",        "09:31"),
//
//                        // WEEKLY: có dạng số Việt 2..8 và tên mon..sun
//                        row("W1", "weekly",  "2",       "09:30"),    // Thứ 2
//                        row("W2", "weekly",  "5",       "09:30"),    // Thứ 5
//                        row("W3", "weekly",  "friday",     "09:30"),    // Chủ nhật
//
//                        // MONTHLY: 11, 31 (test tháng thiếu)
//                        row("M1", "monthly", "11",      "09:30"),
//                        row("M2", "monthly", "31",      "09:30")
//                );
//
//                // ====== Đánh giá từng row ======
//                List<String> firesToday  = new ArrayList<>();
//                List<String> deferred    = new ArrayList<>();
//                List<String> skipped     = new ArrayList<>();
//
//                for (Map<String, String> r : rows) {
//                        Decision d = evaluate(r, systemDate, now);
//                        switch (d.action) {
//                                case FIRE:
//                                        firesToday.add(r.get("QUOTEID"));
//                                        break;
//                                case DEFER:
//                                        deferred.add(r.get("QUOTEID") + "->" + d.deferDate);
//                                        break;
//                                case SKIP:
//                                        skipped.add(r.get("QUOTEID") + "(" + d.reason + ")");
//                                        break;
//                        }
//                        System.out.printf(Locale.ROOT,
//                                "%s | cycle=%-7s | investDay=%-6s | time=%s | result=%s%s%n",
//                                r.get("QUOTEID"),
//                                r.get("CYCLE"),
//                                r.getOrDefault("INVESTDAY",""),
//                                r.get("ORDERTIME"),
//                                d.action,
//                                d.deferDate != null ? " next=" + d.deferDate : ""
//                        );
//                }
//
//                System.out.println("\n=== SUMMARY ===");
//                System.out.println("FIRE TODAY : " + firesToday);
//                System.out.println("DEFERRED   : " + deferred);
//                System.out.println("SKIPPED    : " + skipped);
//        }
//
//        // ============== Core evaluate ==============
//
//        private enum Action { FIRE, DEFER, SKIP }
//
//        private static class Decision {
//                Action action;
//                LocalDate deferDate; // dùng khi DEFER
//                String reason;       // mô tả ngắn khi SKIP
//
//                static Decision fire() {
//                        Decision d = new Decision(); d.action = Action.FIRE; return d;
//                }
//                static Decision defer(LocalDate when) {
//                        Decision d = new Decision(); d.action = Action.DEFER; d.deferDate = when; return d;
//                }
//                static Decision skip(String why) {
//                        Decision d = new Decision(); d.action = Action.SKIP; d.reason = why; return d;
//                }
//        }
//
//        /**
//         * Luật “đơn-máy + exact HH:mm + không grace”:
//         *  - Chỉ xem xét row nếu now == ORDERTIME.
//         *  - Nếu “hôm nay đúng lịch”:
//         *      + Nếu hôm nay là ngày làm việc => FIRE
//         *      + Nếu hôm nay là ngày nghỉ      => DEFER (dời bù sang next working day)
//         *  - Nếu “hôm nay KHÔNG đúng lịch” => SKIP
//         */
//        private static Decision evaluate(Map<String, String> row, LocalDate systemDate, LocalTime now) {
//                String cycle = lower(row.get("CYCLE"));
//                String orderTimeStr = row.get("ORDERTIME");
//                if (cycle == null || orderTimeStr == null) {
//                        return Decision.skip("missing cycle/time");
//                }
//
//                // 1) Khớp giờ tuyệt đối
//                LocalTime orderTime;
//                try { orderTime = LocalTime.parse(orderTimeStr, HHMM); }
//                catch (Exception e) { return Decision.skip("invalid time"); }
//                if (!now.equals(orderTime)) return Decision.skip("time mismatch");
//
//                // 2) Hôm nay có “trúng lịch” theo cycle?
//                boolean matches;
//                switch (cycle) {
//                        case "daily":
//                                matches = true;
//                                break;
//
//                        case "weekly": {
//                                DayOfWeek dow = parseInvestDay(row.get("INVESTDAY"));
//                                if (dow == null) return Decision.skip("invalid weekly day");
//                                matches = (systemDate.getDayOfWeek() == dow);
//                                break;
//                        }
//
//                        case "monthly": {
//                                Integer day = toInt(row.get("INVESTDAY"));
//                                if (day == null || day < 1) return Decision.skip("invalid monthly day");
//                                int targetDay = Math.min(day, systemDate.lengthOfMonth()); // 31 -> 30 nếu tháng chỉ có 30
//                                matches = (systemDate.getDayOfMonth() == targetDay);
//                                break;
//                        }
//
//                        default:
//                                return Decision.skip("unknown cycle");
//                }
//
//                if (!matches) return Decision.skip("not scheduled today");
//
//                // 3) Ngày làm việc hay không?
//                if (isWorkingDay(systemDate)) {
//                        return Decision.fire();
//                } else {
//                        return Decision.defer(nextWorkingDay(systemDate));
//                }
//        }
//
//        // ============== Helpers ==============
//
//        private static Map<String, String> row(String id, String cycle, String investDay, String orderTime) {
//                Map<String, String> m = new HashMap<>();
//                m.put("QUOTEID", id);
//                m.put("CYCLE", cycle);
//                m.put("INVESTDAY", investDay);
//                m.put("ORDERTIME", orderTime);
//                return m;
//        }
//
//        /** working day mặc định: Mon..Fri (thay bằng lịch Sở/ngày nghỉ lễ nếu cần) */
//        private static boolean isWorkingDay(LocalDate d) {
//                DayOfWeek w = d.getDayOfWeek();
//                return w != DayOfWeek.SATURDAY && w != DayOfWeek.SUNDAY;
//        }
//
//        private static LocalDate nextWorkingDay(LocalDate date) {
//                LocalDate x = date.plusDays(1);
//                while (!isWorkingDay(x)) x = x.plusDays(1);
//                return x;
//        }
//
//        /** Hỗ trợ 2..8 (2=Mon..8=Sun) hoặc mon..sun / monday..sunday */
//        private static DayOfWeek parseInvestDay(String raw) {
//                if (raw == null || raw.isBlank()) return null;
//                String s = raw.trim().toLowerCase(Locale.ROOT);
//
//                try {
//                        int vn = Integer.parseInt(s);
//                        switch (vn) {
//                                case 2: return DayOfWeek.MONDAY;
//                                case 3: return DayOfWeek.TUESDAY;
//                                case 4: return DayOfWeek.WEDNESDAY;
//                                case 5: return DayOfWeek.THURSDAY;
//                                case 6: return DayOfWeek.FRIDAY;
//                                case 7: return DayOfWeek.SATURDAY;
//                                case 8: return DayOfWeek.SUNDAY;
//                                default: /* fallthrough */ ;
//                        }
//                } catch (NumberFormatException ignore) { /* not a number */ }
//
//                switch (s) {
//                        case "mon": case "monday":    return DayOfWeek.MONDAY;
//                        case "tue": case "tuesday":   return DayOfWeek.TUESDAY;
//                        case "wed": case "wednesday": return DayOfWeek.WEDNESDAY;
//                        case "thu": case "thursday":  return DayOfWeek.THURSDAY;
//                        case "fri": case "friday":    return DayOfWeek.FRIDAY;
//                        case "sat": case "saturday":  return DayOfWeek.SATURDAY;
//                        case "sun": case "sunday":    return DayOfWeek.SUNDAY;
//                        default: return null;
//                }
//        }
//
//        private static String lower(String s) {
//                return s == null ? null : s.trim().toLowerCase(Locale.ROOT);
//        }
//
//        private static Integer toInt(String s) {
//                try { return (s == null) ? null : Integer.parseInt(s.trim()); }
//                catch (Exception e) { return null; }
//        }
//
//}
