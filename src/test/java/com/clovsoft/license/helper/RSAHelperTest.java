package com.clovsoft.license.helper;

import org.apache.commons.codec.binary.Base64;
import org.junit.Test;

import java.nio.charset.Charset;

public class RSAHelperTest {

    private static final String DEFAULT_PUBLIC_KEY =
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAtIKsot0pC78wyU+m6Lsk" + "\r" +
                    "EwJIbIp1znfaZVxUn85z4u/DXFERMjvyqa6Hgx2V71NjHn+a+pAy79rWJm8oDCgu" + "\r" +
                    "Nv4GZQQS8hEYZHgPF1WxLeApyT1i8o9LVAcfngizGNlWI54zQOsNbiOy5O+IX01S" + "\r" +
                    "m2vPF0JYGHoVsH9LqByFyo8eoNdwGQ9LjPHTziemP7rbcC0S64QThjLHbUwKe/Dw" + "\r" +
                    "7P1tfGQv83jRRY1AV4osnIDFaHY8BO1T/qh7JWxiVpbMudyRgjDqUOdGZExI3yIW" + "\r" +
                    "x5K+6mzVKbIcFDo8Pg48shT2eTvn5pByY0BfCbJ75dDY+xucWJpiBmR4cc26yDDa" + "\r" +
                    "PwIDAQAB" + "\r";

    private static final String DEFAULT_PRIVATE_KEY =
            "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQC0gqyi3SkLvzDJ" + "\r" +
                    "T6bouyQTAkhsinXOd9plXFSfznPi78NcUREyO/KproeDHZXvU2Mef5r6kDLv2tYm" + "\r" +
                    "bygMKC42/gZlBBLyERhkeA8XVbEt4CnJPWLyj0tUBx+eCLMY2VYjnjNA6w1uI7Lk" + "\r" +
                    "74hfTVKba88XQlgYehWwf0uoHIXKjx6g13AZD0uM8dPOJ6Y/uttwLRLrhBOGMsdt" + "\r" +
                    "TAp78PDs/W18ZC/zeNFFjUBXiiycgMVodjwE7VP+qHslbGJWlsy53JGCMOpQ50Zk" + "\r" +
                    "TEjfIhbHkr7qbNUpshwUOjw+DjyyFPZ5O+fmkHJjQF8Jsnvl0Nj7G5xYmmIGZHhx" + "\r" +
                    "zbrIMNo/AgMBAAECggEAAVX6OxZR6HFYxhSd0pkX8kAREySPLKD8b8WYJrqbZvGJ" + "\r" +
                    "S5SaAPoqmJDfFdxRML04PZCKMBKDHf1Lmms2K6jcdrG4kGTQUxRHTu8IhY6vyfwf" + "\r" +
                    "swqOQedHkm6fEEdWM/ffyFGyZWeX6NnAyCrxomrrEpVgqfZmun+ky3KVt7/GSbJ0" + "\r" +
                    "P9nc4zkSs7QoMRsIjmj3PVBQg9i/QdSkFIxJm/fGbZ9kSMfiTG6d0ZDiM+0JADVu" + "\r" +
                    "VKpgqZemjpaXdQtIa5NNalveAl/u3zWvEurd9aKwWzml2RnTb+8q0HBBcLGIloyN" + "\r" +
                    "mmGE1CUpyGjuivumSL19YuGQzJ+QTyR5ltXzAq7L8QKBgQDt7jKp7NpC3i5Buco7" + "\r" +
                    "DYG25ZkP72vp4kAxthjZcjT+5Wf/f5fFhCq8fR/26kVpGm6sXNfomjz2RC8zzSE0" + "\r" +
                    "kyOHmv4AfZrgKxbnWdxyaxyO2ogYP+/uPPQOy9+nmRIeZXGxBTEjEEkQvCg1Zycv" + "\r" +
                    "AKuecCS0mQD47lpQC3pFzgJFiQKBgQDCOCBs7FwiIvZMREdtme5gCgWWKmfPmoAX" + "\r" +
                    "dpwl0ZStM30yx2X5T64Dy8BHaoD5vxJXR2rz5Ps9Z4ZzWPVsppDVZfpY8I8MLwWI" + "\r" +
                    "bB4WlXX20RBrJzqjfQzVAyuq1ySc76oNiZ5zuk7PI9Bm6KUF9aCs4yNpfwMDYHeP" + "\r" +
                    "sP6Oge/3hwKBgAZ76VGMLN6Jo4UTBRna4mATnbo7chtrmQhByCeU3zDbG5xw47f0" + "\r" +
                    "RB3i4w4dkEqu97kmxpOGMIcdkJO+0VrXb65wYN+ujJvzUKp5XnKXzK1v8ymGBInf" + "\r" +
                    "i18j2zJ8D2xYo2KJm68y8GrOVeIur3iucf7dW4K4cLhX9oob5fclCBbRAoGAbmAx" + "\r" +
                    "ZVWqQqg16z/+i/YoN6JabG3rE1vNoggBU6jY4tnZNAuIE3jJ/1RDERMg+04wYTOw" + "\r" +
                    "P62JbusvyMvspnO+6dgLv5Hu6dCrR02Sh+km4j8MIqlntNPzf/dOUMf2Ac5eiVUF" + "\r" +
                    "nOVrtmK3JFTgvBNM3hQz4teQ4dFoAVxoPprvwm8CgYA+hAfxkYbjKyBFIe8UUsEt" + "\r" +
                    "DqnDzU9GJMeasMrB9b26XAQqn3J2vWu1NO4eyMQjuRg9y2Kn+al3s9+QZZydxeTX" + "\r" +
                    "Zy7l97MLUEcQrusrUxv6tYMQ+JNhvBIjPJin1YlT7/N/c5C8QxetHlO0YpRpKHqQ" + "\r" +
                    "bwM1WJKZ8yqkIFqRIbVuZw==" + "\r";


    private static final String DEFAULT_PUBLIC_KEY1 =
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA4TuJ7TmJ7rd6UWNrmiNE" + "\r" +
                    "OUJkDFuLyV+Snuj0ARmz0E68Pe9RhmWKV8NZG+UMY9NAObWCXtNtIEAhgQlfasD1" + "\r" +
                    "BPhD+HS3d5hMl50M4Dl4oW69QfQ+WKPG4xklXUIkoBgOBSG4OcamleN1pdmq8cli" + "\r" +
                    "LvlOqCl27vrXg7LAcTfGGjjAMvmQ4Faxhu/P8J2dOejvmAUB7Ez3hoiol6UKsCpd" + "\r" +
                    "QuVqdR54peRX6I4jUlBO2geHh/HwDGGT6sOO2b7vXU5nJf99j4G1SQbYRRFSEDtH" + "\r" +
                    "3VqwIiPx2Ks0vmNr5wb5RoxxDXFfqMK6gXvfT3lB4jiCsQqrQkPS0le/TMg7ynIA" + "\r" +
                    "OQIDAQAB" + "\r";

    private static final String DEFAULT_PRIVATE_KEY1 =
            "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQDhO4ntOYnut3pR" + "\r" +
                    "Y2uaI0Q5QmQMW4vJX5Ke6PQBGbPQTrw971GGZYpXw1kb5Qxj00A5tYJe020gQCGB" + "\r" +
                    "CV9qwPUE+EP4dLd3mEyXnQzgOXihbr1B9D5Yo8bjGSVdQiSgGA4FIbg5xqaV43Wl" + "\r" +
                    "2arxyWIu+U6oKXbu+teDssBxN8YaOMAy+ZDgVrGG78/wnZ056O+YBQHsTPeGiKiX" + "\r" +
                    "pQqwKl1C5Wp1Hnil5FfojiNSUE7aB4eH8fAMYZPqw47Zvu9dTmcl/32PgbVJBthF" + "\r" +
                    "EVIQO0fdWrAiI/HYqzS+Y2vnBvlGjHENcV+owrqBe99PeUHiOIKxCqtCQ9LSV79M" + "\r" +
                    "yDvKcgA5AgMBAAECggEAbnTQc3JgXp3Ect2bC4B4GMyiXB0ZNKyWLzB3WYLNWD8E" + "\r" +
                    "uir/hDWP3vKCZNezd9FGEgcd5HszbTmGNM3v6V6vyrwmOVakExaxmTj/84a7zg+M" + "\r" +
                    "6Sdq2/WVuBHA7Tde1tR1K7cZrdvqHl/qdmeFGgZ1DCxfksCi/xgtUPz8u4lqsbhv" + "\r" +
                    "oE+xOI76KZpoSAtLRvhomP5IuXT1H3wPVBlmnoX9rhQzQ5O+JMnOA0Fj1kKOiqgh" + "\r" +
                    "ve5yQJjPsPW0hQccfJKKL4Rx9ng4nhpX8sPoVLTLN9UYOC2c6kkC8PGonLNpuyLM" + "\r" +
                    "9/EfkgYb1DKf9QQdz8xKHYAHNjyeh9tTKbhhhIn2AQKBgQDyxIOdd0pRpO7YdKbX" + "\r" +
                    "b3gKo/KZTXDKl5STLHkT1BZvsNQQekExRhlkOrAdHoOToiZ9fUgeOFr0Odhyehcv" + "\r" +
                    "+kk3bHxfbz1Dv7GiNZtNRADfIdBbh4QZXKYY0a95Bk3Tckc0/yN/TSyJzzyGTpDd" + "\r" +
                    "JLcuPDLvQjgQmdhaXsg7SsNT6QKBgQDtgljhucgTWVlday1CeaUeCVTzqY1Eolnj" + "\r" +
                    "RM5Fv0VfwimOCr0mTHQsUaK0/hBNIVUSiDFSRBZMAtIm9iLH/d7eNXX6tKgcWsLL" + "\r" +
                    "mvKqJkHddwF09tik93bnyPt+ynPU4get1xK3Er1tf/Otb+CxTU6oAzXwxnF7xel/" + "\r" +
                    "dhSO4GIn0QKBgEeufMpHCdu3noqtTwI3uLMzm5NmiVJYlZcrP4j6S7Go/cTrxEof" + "\r" +
                    "T6oHpi7C7sjtzP2qu1uo+jo4xk9u+1/AQFQsJUEsoGNbu8CQoY2b8cHwwwvzpK60" + "\r" +
                    "a5rSd0R99wbjLGFaoImbKPZ8CXwCwMV7bNcrEUMSQ2mrc3WjnO3c8nXZAoGALkDz" + "\r" +
                    "REpk73e4EpxbvRVplZblp2o+q74eWUc+EJE2Vna+lv36Zin/ed4QHMVZsVurcKd7" + "\r" +
                    "S3UdDoKCILpQfbgwHgA1ULS8BIGcbABp/77hltqlOv0TpdTXoD4g1EljE3NNYYqA" + "\r" +
                    "B40rvNZtQzqFfKH8jnXJnHFZCmy5k2wQht6l3vECgYB/9sDR75p07LCbl6QyOjTZ" + "\r" +
                    "gYHcYxT1suIfOC2AYA2cfvDSu+vkB6QJ7o9eAK/GAyY5UmC0kcH2NoWFd6rOYrlW" + "\r" +
                    "F4llOlEAscvfBxkrjYixtVHLrWmOZ0zrpaaHw4Y/HT2nTqKFPct/9WWxDIyZ9gRB" + "\r" +
                    "KWytbrb9DK+pFo/TiYr68Q==" + "\r";

    //@Test
    public void testEncrypt() throws Exception {
        RSAHelper rsaHelper = new RSAHelper();
        // 加载公钥
        try {
            rsaHelper.loadPublicKey(DEFAULT_PUBLIC_KEY);
            System.out.println("加载公钥成功");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.err.println("加载公钥失败");
        }

        // 加载私钥
        try {
            rsaHelper.loadPrivateKey(DEFAULT_PRIVATE_KEY);
            System.out.println("加载私钥成功");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.err.println("加载私钥失败");
        }

        // 测试字符串
        String encryptStr = "12345678";

        try {
            // 加密
            byte[] cipher = rsaHelper.encrypt(rsaHelper.getPublicKey(), encryptStr.getBytes());

            System.out.println(new String(new Base64().encode(cipher)));

            // 解密
            byte[] plainText = rsaHelper.decrypt(rsaHelper.getPrivateKey(), cipher);
            System.out.println("密文长度:" + cipher.length);
            System.out.println(RSAHelper.byteArrayToString(cipher));
            System.out.println("明文长度:" + plainText.length);
            System.out.println(RSAHelper.byteArrayToString(plainText));
            System.out.println(new String(plainText));
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    //@Test
    public void testDecrypt() throws Exception {
        RSAHelper rsaHelper = new RSAHelper();
        // 加载私钥
        try {
            rsaHelper.loadPrivateKey(DEFAULT_PRIVATE_KEY1);
            System.out.println("加载私钥成功");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.err.println("加载私钥失败");
        }

        // 测试字符串
        //String decryptStr = "XKRPqu+SqdBPpAEi8b+cG/ir8T+tZrEg/5j0rc2wO5NkxqDNThSmlv+YdQxr82Krc6GFzDneW63elAG7q5Tq36ciTjGJ+bP8JswsDC0zEU3yTVbr/mL6vcWINqvHnnLeaTFO1BSxKA4HYfrgKF+Jj9iu7KhLZyZIoaz9XA1J3yQk9zjx16725wHR7sZyys0/TJE8kHE3q9WdVtua8b8x5GW2xacX4au2g6Glr3PLonombUBjLZk7NhpCxfBhDKmQrmQw610R8x9JR/5fapqK9igBdLvUy3kTOKzXilKXOme1eXdG0j/bNT5Z0/jIsWA72LnYR8YSmd1uCNaTRRmM5w==";
        String decryptStr1 = "2oY/IEVv+GrrSFAno8ZkEhK4zUMIfDjOfj5FrL7yWdzMNqdiggsfInY+ktjwnfzup7dXiwZgOhhcsHMh+mziuK95y4WG05zcZvBSh79q+PyZXELjM4bpQOBlu1eSAuDlwBLzXRsgV9oviJzKguLbNGoTn4HGwkBliJKu/oZnIoKJHS/QUHgNsN2FuS9QlEjhEVL1cXeWsZrc9qakj3jfdXyf0L+sAZXADEUIFCQ9pMU9GJzBBPtpm7B/cbRED4N4IZ1T14C2CQPKhhvJ90WUE+cjIYgAH1DQvNiwVa2jlpzDT7/upavkNRUJ6lE2PRCZMEt7aehMwe9XIIfGDvrKTQ==";
        //String decryptStr1 ="YYjC8zB6sNX6ABDc3x3vU7Zp4G93K5TT6qhjG7Pc8UYvHxO7UizXw41QL8B7LMO9MufAuHi3KaqOxysobl7tgLuRxUAqBZKe6jvygcuIuJ69/azrT+MS8NJn+2S6naVYZrdAIJNxMTBlfi4eMuhQK3fqdLlYwYv54ScbcZi6bjhJB5uClxSMCM0mapGg252ts6QGTivtm7MrrIih+Z7Zce4hb2XnL4Dwsv+lXU37j4v3SWw70JUFxnzbGx4yDUdxg16A5HTiRC1o4110FAObKMeW8Dfm7WEk8nf8qEL6STkN/4uyJ3elb3yTlBY0q8f6t2ds5FUP+5T3chakC4yazA==";
        System.out.println(new Base64().decode(decryptStr1));

        try {
            // 解密
            byte[] plainText = rsaHelper.decrypt(rsaHelper.getPrivateKey(), new Base64().decode(decryptStr1));

            System.out.println("明文长度:" + plainText.length);
            System.out.println(RSAHelper.byteArrayToString(plainText));
            System.out.println(new String(plainText));
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}