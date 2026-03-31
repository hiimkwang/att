package com.bsc.autotrade.utility;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import com.bsc.autotrade.protocol.MarketInforProtos.MarketInfor;
import com.bsc.autotrade.protocol.StockInforProtos.StockInfor;
import com.bsc.autotrade.protocol.OddLotStockInforProtos.OddLotStockInfor;
import com.bsc.autotrade.protocol.TransLogProtos.TransLog;
import com.bsc.autotrade.protocol.CSIDXInforProtos.CSIDXInfor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SerializeUtils {
    public static byte[] GetBytes(int value) {
        ByteBuffer buffer = ByteBuffer.allocate(4).order(
                ByteOrder.nativeOrder());
        buffer.putInt(value);
        return buffer.array();
    }

    public static int FromBytes(byte[] value) {
        ByteBuffer buffer = ByteBuffer.allocate(4).order(
                ByteOrder.nativeOrder());
        buffer.put(value);
        buffer.flip();
        return buffer.getInt();
    }

    private static Base64Util base64Util = new Base64Util();

    public static String Serialize(Object obj) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            byte[] serializedBytes = null;
            if (obj instanceof MarketInfor) {
                MarketInfor proto = (MarketInfor) obj;
                serializedBytes = proto.toByteArray();
            }
            if (serializedBytes != null) {
                int lengthValue = serializedBytes.length;
                baos.write(GetBytes(getTypeIndex(obj)));
                baos.write(GetBytes(lengthValue));
                baos.write(serializedBytes);
            }
        } catch (IOException e) {
            log.error("Serialize.:IOException.:" + obj, e);
        }
        String stringBase64 = base64Util.uncompressBytes(baos.toByteArray());
        return stringBase64;
    }

    public static Object Deserialize(String stringBase64) {
        try {
            byte[] byteAfter64 = base64Util.compressBytes(stringBase64);
            ByteArrayInputStream bais = new ByteArrayInputStream(byteAfter64);
            byte[] headerPresen = new byte[4];
            byte[] lengthPresen = new byte[4];
            bais.read(headerPresen, 0, 4);
            bais.read(lengthPresen, 0, 4);
            int currentTypeIndex = FromBytes(headerPresen);
            int currentLength = FromBytes(lengthPresen);
            byte[] serializedBytes = new byte[currentLength];
            bais.read(serializedBytes, 0, currentLength);
            switch (currentTypeIndex) {
                case 0:
                    return StockInfor.parseFrom(serializedBytes);
                case 1:
                    return MarketInfor.parseFrom(serializedBytes);
                case 2:
                    return TransLog.parseFrom(serializedBytes);
                case 6:
                    return CSIDXInfor.parseFrom(serializedBytes);
                case 8:
                    return OddLotStockInfor.parseFrom(serializedBytes);
                default:
                    return null;
            }
        } catch (Exception e) {
            log.error("Deserialize.:" + stringBase64, e);
            return null;
        }
    }

    static Class[] allTypes = new Class[]{
            (StockInfor.newBuilder()).getClass(),
            (MarketInfor.newBuilder()).getClass(),
            (TransLog.newBuilder()).getClass()};

    static int getTypeIndex(Object o) {
        for (int i = 0; i < allTypes.length; i++) {
            if (allTypes[i].equals(o.getClass()))
                return i;
        }
        return 0;
    }

    static Class getTypeFromIndex(int index) {
        if (index >= 0 && index < allTypes.length)
            return allTypes[index];
        else
            return null;
    }
}
