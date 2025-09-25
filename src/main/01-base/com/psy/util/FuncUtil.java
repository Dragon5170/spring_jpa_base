package com.psy.util;

import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.math.BigDecimal;
import java.net.*;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import static com.psy.util.LogUtil.print;
import static java.util.Collections.reverseOrder;

public class FuncUtil {

    //常量零,用于比较
    public final static BigDecimal ZERO = new BigDecimal(0);

    //判断是否不为null 且 大于零
    public final static boolean gtZero(BigDecimal v) {
        if (v == null) {
            return false;
        }
        return (v.compareTo(FuncUtil.ZERO) > 0);
    }

    //BigDeciman保留两位小数
    public final static BigDecimal getBigDecimalScale(BigDecimal v) {
        if (v == null) {
            return v;
        }
        return v.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public final static BigDecimal getBigDecimalScale(BigDecimal v, int l) {
        if (v == null) {
            return v;
        }
        return v.setScale(l, BigDecimal.ROUND_HALF_UP);
    }

    //Double保留两位小数
    public final static Double getDoubleScale(Double v) {
        if (v == null) {
            return v;
        }
        return getBigDecimalScale(new BigDecimal(v)).doubleValue();
    }

    //去掉科学计数法显示
    public final static String getDoubleScaleStr(Double v) {
        if (v == null) {
            return null;
        }
        java.text.NumberFormat NF = java.text.NumberFormat.getInstance();
        NF.setGroupingUsed(false);//去掉科学计数法显示
        return NF.format(getBigDecimalScale(new BigDecimal(v)).doubleValue());
    }

    /**
     * 生成UUID，其格式为：xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx(8-4-4-4-12)
     *
     * @return
     * @author G/2017年4月12日 下午2:25:26
     */
    public final static String create_nonce_str() {
        return UUID.randomUUID().toString();
    }

    /**
     * 生成随机验证码
     *
     * @param l=4 表示4位
     * @return
     * @author G/2017年4月14日 下午3:35:45
     */
    public final static String getRandCode(int... l) {
        /**
         * 验证码字符串
         */
        char[] p_code = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 'L', 'M', 'N', 'P', 'Q', 'R', 'U', 'V', 'W', 'X', 'Y',
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'j', 'k', 'm', 'n', 'p', 'r', 'u', 'v', 'w', 'x', 'y',
                '2', '3', '4', '6', '8', '9'};
        //验证码生成
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        if (l.length > 0) {
            for (int i = 0; i < l[0]; i++) {
                sb.append(p_code[random.nextInt(p_code.length)]);
            }
        } else {
            for (int i = 0; i < 4; i++) {
                sb.append(p_code[random.nextInt(p_code.length)]);
            }
        }

        return sb.toString();
    }


    public final static String getRandName() {
        /**
         * 验证码字符串
         */
        char[] p_code = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'j', 'k', 'm', 'n', 'p', 'r', 'u', 'v', 'w', 'x', 'y',
                '2', '3', '4', '6', '8', '9'};
        //验证码生成
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(p_code[random.nextInt(p_code.length)]);
        }

        return sb.toString();
    }

    /**
     * 返回一个从a到b中的随机整数
     *
     * @param a
     * @param b
     * @return
     * @author G/2017年4月12日 下午2:25:41
     */
    public final static int getRandInt(int a, int b) {
        Random rand = new Random();
        a = rand.nextInt((b - a) + 1) + a;
        return a;
    }

    /**
     * 从b个整数中随机取3个整数
     * 利用shffle打乱次序
     * 返回集合中的前a个
     *
     * @param a
     * @param b
     * @return
     */
    public final static List<Integer> getRandList(int a, int b) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < b; i++) {
            list.add(i);
        }
        Collections.shuffle(list, new Random());

        return list.stream().limit(a).collect(Collectors.toList());
    }


    // String mt =
    // info.getContent().replaceAll("[A-Za-z\\/\\<\\>\\\\^\\#\\$\\!\\?\\%\\.\\%\\(\\)\\*\\:\\&\\-\\_\\=\\;\\\"]",
    // "");

    /**
     * 逗号规整字符串
     * 去掉首尾的及中间的多个
     * from ",0,7,,18,1,63,5,31,28,"
     * to "0,7,18,1,63,5,31,28"
     *
     * @param str
     * @return
     * @author G/2015-12-14 下午12:46:10
     */
    public final static String CleanComma(String str) {
        //先去掉两头空格
        str = CleanBlank(str);
        str = str.replaceAll("(^[,]*|[,]*$|(?<=[,])[,]+)", "");
        return str;
    }

    /**
     * 空格规整字符串
     * 去掉首尾的及中间的多个空格
     * from "0     18   28   11"
     * to "0 18 28 11"
     *
     * @param str
     * @return
     * @author G/2015-12-14 下午12:46:10
     */
    public final static String CleanBlank(String str) {
        str = str.replaceAll("(^[ ]*|[ ]*$|(?<=[ ])[ ]+)", "");
        return str;
    }

    /**
     * 字符串去重
     *
     * @param ostr 包含分割字符的字符串
     * @param s    分割字符可以是空格，逗号，竖线
     * @return 新的包含分隔符的字符串
     * @author G/2015-12-17 下午4:48:56
     */
    public final static String getPurStr(String ostr, String s) {
        StringBuffer sb = new StringBuffer();
        String[] nstrs = ostr.split(s);
        //竖线分割符号的处理
        if (s.equals("|")) {
            nstrs = ostr.split("\\|" + s);
        }
        for (String nstr : nstrs) {
            nstr = nstr.trim();
            if (!nstr.isEmpty() && sb.indexOf(nstr) < 0) {
                sb.append(nstr + s);
            }
        }
        if (sb.lastIndexOf(s) > -1)
            sb.deleteCharAt(sb.lastIndexOf(s));
        return sb.toString();
    }

    /**
     * 字符串去重
     *
     * @param ostr 包含分割字符的字符串
     * @param s    分割字符可以是空格，逗号，竖线
     * @param l    保留大于l的词
     * @return
     * @author G/2015-12-17 下午4:48:56
     */
    public final static String getPurStr(String ostr, String s, int l) {
        StringBuffer sb = new StringBuffer();
        String[] nstrs = ostr.split(s);
        if (s.equals("|")) {
            nstrs = ostr.split("\\|" + s);
        }
        for (String nstr : nstrs) {
            nstr = nstr.trim();
            if (nstr.length() >= l && sb.indexOf(nstr) < 0) {
                sb.append(nstr + s);
            }
        }
        if (sb.lastIndexOf(s) > -1)
            sb.deleteCharAt(sb.lastIndexOf(s));
        return sb.toString();
    }

    /**
     * 字符串去重
     *
     * @param ostr 包含分割字符的字符串
     * @param s    分割字符可以是空格，逗号，竖线
     * @param l    保留大于l的词
     * @param n    丢弃大于n的
     * @return
     * @author G/2015-12-17 下午4:48:56
     */
    public final static String getPurStr(String ostr, String s, int l, int n) {
        int i = 0;
        StringBuffer sb = new StringBuffer();
        String[] nstrs = ostr.split(s);
        if (s.equals("|")) {
            nstrs = ostr.split("\\|" + s);
        }
        for (String nstr : nstrs) {
            nstr = nstr.trim();
            if (nstr.length() >= l && sb.indexOf(nstr) < 0) {
                i++;
                sb.append(nstr + s);
            }
            if (i > n) break;
        }
        if (sb.lastIndexOf(s) > -1)
            sb.deleteCharAt(sb.lastIndexOf(s));
        return sb.toString();
    }

    /**
     * 统计子字符s在y中的出现的次数
     *
     * @param s
     * @param y
     * @return
     * @author G/2015-12-17 上午9:12:26
     */
    public final static int CountSubStr(String s, String y) {
        int count = 0;
        Pattern pat = Pattern.compile("(," + s + ",)");
        Matcher matcher = pat.matcher("," + y + ",");
        while (matcher.find()) {
            count = count + 1;
        }
        return count;
    }

    /**
     * 按照sub截取并返回第n个逗号之前的str
     * 分割符sub可以是逗号、空格、竖线
     *
     * @param sub
     * @param str
     * @param n   丢弃大于n的
     * @return
     * @author G/2015-12-17 上午9:36:25
     */
    public final static String getSubString(String sub, String str, int n) {
        int i = 0;
        StringBuffer sb = new StringBuffer();
        String[] nstrs = str.split(sub);
        if (sub.equals("|")) {
            nstrs = str.split("\\\\" + sub);
        }
        for (String nstr : nstrs) {
            i++;
            sb.append(nstr + sub);
            if (i > n) break;
        }
        if (sb.lastIndexOf(sub) > -1)
            sb.deleteCharAt(sb.lastIndexOf(sub));
        return sb.toString();
    }

    /**
     * @param strSource 用户输入的字符串
     * @param strFrom   数据库用需要替换的字符
     * @param strTo     需要替换的字符替换为该字符串
     * @return
     * @describe:可以替换特殊字符的替换方法,replaceAll只能替换普通字符串,含有特殊字符的不能替换
     */
    public final static String replace(String strSource, String strFrom, String strTo) {
        if (strSource == null) return null;
        int i = 0;
        if ((i = strSource.indexOf(strFrom, i)) >= 0) {
            char[] cSrc = strSource.toCharArray();
            char[] cTo = strTo.toCharArray();
            int len = strFrom.length();
            StringBuffer buf = new StringBuffer(cSrc.length);
            buf.append(cSrc, 0, i).append(cTo);
            i += len;
            int j = i;
            while ((i = strSource.indexOf(strFrom, i)) > 0) {
                buf.append(cSrc, j, i - j).append(cTo);
                i += len;
                j = i;
            }
            buf.append(cSrc, j, cSrc.length - j);
            return buf.toString();
        }
        return strSource;
    }

    /**
     * 搜索到的字符串标红
     *
     * @param content
     * @param sousuoSeg
     * @return
     */
    public final static String replace(String content, String[] sousuoSeg) {
        for (String s : sousuoSeg) {
            content = content.replaceAll(s, "<span class=\"ftclr1\">" + s + "</span>");
        }
        return content;
    }

    /**
     * 获取一个double类型数值的百分比
     * example: FormatPercent(0.33333333,2) = 33%
     *
     * @param number
     * @param newValue
     * @return
     * @author G/2015-12-23 下午5:20:56
     */
    public final static String FormatPercent(Double number, int newValue) {
        java.text.NumberFormat nf = java.text.NumberFormat.getPercentInstance();
        nf.setMinimumFractionDigits(newValue);
        return nf.format(number);
    }

    /**
     * 两个数组pids,quantitys有对应的关系，
     * 给一个pid 在pids内找到对应的数组下标，并利用这个下标找到对应的quantitys内的值
     *
     * @param pid
     * @param pids
     * @param quantitys
     * @return
     * @author G/2016-4-21 下午2:41:08
     */
    public static Integer getQuantity(Long pid, Long[] pids, Integer[] quantitys) {
        Integer r = -1;
        for (int i = 0; i < pids.length; i++) {
            if (pid.equals(pids[i])) {
                r = quantitys[i];
                break;
            }
        }
        return r;
    }

    /**
     * 长整型数组转换成逗号分割的字符串
     *
     * @param as
     * @return
     * @author G/2016-4-20 下午4:31:04
     */
    public final static String Array2Str(Long[] as) {
        StringBuffer str = new StringBuffer();
        for (Long a : as) {
            str.append(a + ",");
        }
        return CleanComma(str.toString());
    }

    /**
     * 逗号分割的字符串转为Long[]数组
     *
     * @param str
     * @author G/2018/6/21 11:05
     */
    public final static Long[] Str2LongArray(String str) {
        String[] rstrs = str.split(",");
        Long[] result = new Long[rstrs.length];
        for (int i = 0; i < rstrs.length; i++) {
            result[i] = Long.parseLong(rstrs[i]);
        }
        return result;
    }

    /**
     * 逗号分割的字符串转换成List<Long>
     *
     * @param str
     * @return
     */
    public final static List<Long> Str2List(String str) {
        return Array2List(Str2LongArray(str));
    }

    public final static List<Integer> Str2IntegerList(String str) {
        return Array2IntegerList(Str2IntegerArray(str));
    }

    public final static List<String> Str2StringList(String str) {
        return Arrays.asList(str.split(","));
    }

    public final static Integer[] Str2IntegerArray(String str) {
        String[] rstrs = str.split(",");
        Integer[] result = new Integer[rstrs.length];
        for (int i = 0; i < rstrs.length; i++) {
            result[i] = Integer.parseInt(rstrs[i]);
        }
        return result;
    }

    /**
     * 整型数组转List
     *
     * @param idsa
     * @return
     * @author G/2018年1月8日
     */
    public final static List<Long> Array2List(Long[] idsa) {
        if (!CheckUtil.isLongArray(idsa)) {
            return null;
        }

        List<Long> idsl = new LinkedList<>();
        for (Long a : idsa) {
            idsl.add(a);
        }
        return idsl;
    }

    public final static List<Integer> Array2IntegerList(Integer[] idsa) {
        if (!CheckUtil.isIntegerArray(idsa)) {
            return null;
        }

        List<Integer> idsl = new LinkedList<>();
        for (Integer a : idsa) {
            idsl.add(a);
        }
        return idsl;
    }


    /**
     * 整形数组转逗号分隔字符串
     *
     * @param as
     * @return
     * @author G/2016年1月6日
     */
    public final static String Array2Str(Integer[] as) {
        StringBuffer str = new StringBuffer();
        for (Integer a : as) {
            str.append(a + ",");
        }
        return CleanComma(str.toString());
    }

    /**
     * 逗号分割的字符串转为Long[]数组
     *
     * @param str
     * @author G/2018/6/21 11:05
     */
    public final static Integer[] Str2IntArray(String str) {
        String[] rstrs = str.split(",");
        Integer[] result = new Integer[rstrs.length];
        for (int i = 0; i < rstrs.length; i++) {
            result[i] = Integer.parseInt(rstrs[i]);
        }
        return result;
    }

    /**
     * 整型数组转List
     *
     * @param idsa
     * @return
     * @author G/2018年1月8日
     */
    public final static List<Integer> Array2List(Integer[] idsa) {
        if (!CheckUtil.isIntegerArray(idsa)) {
            return null;
        }

        List<Integer> idsl = new LinkedList<>();
        for (Integer a : idsa) {
            idsl.add(a);
        }
        return idsl;
    }

    /**
     * 字符串数组转换逗号分割的字符串
     *
     * @param as
     * @return
     * @author G/2017年6月7日 上午11:16:59
     */
    public final static String Array2Str(String[] as) {
        StringBuffer str = new StringBuffer();
        for (String a : as) {
            str.append(a + ",");
        }
        return CleanComma(str.toString());
    }

    /**
     * List<Long>集合转换成逗号分隔的字符串
     *
     * @param ls
     * @return
     */
    public final static String ListInteger(List<Integer> ls) {
        Collections.sort(ls);
        StringBuffer str = new StringBuffer();
        for (Integer a : ls) {
            str.append(a + ",");
        }
        return getPurStr(str.toString(), ",");
    }

    /**
     * List<Long>集合转换成逗号分隔的字符串
     *
     * @param ls
     * @return
     */
    public final static String List2Str(List<Long> ls) {
        Collections.sort(ls);
        StringBuffer str = new StringBuffer();
        for (Long a : ls) {
            str.append(a + ",");
        }
        return getPurStr(str.toString(), ",");
    }

    /**
     * List<Long>集合转换成逗号分隔的字符串 方法
     *
     * @param ls
     * @return
     */
    public final static String ListStr(List<Long> ls) {
        StringBuffer str = new StringBuffer();

        for (int i = 0; i < ls.size(); i++) {
            str.append(ls.get(i)).append(",");
        }
        return getPurStr(str.toString(), ",");
    }

    /**
     * 检索一个整数是否在数组内，如果在返回数组中的位置，否则返回0;
     *
     * @param iarray
     * @param s
     * @return
     * @author G/2015-11-12 上午9:31:02
     */
    public final static Integer findIntArray(Integer[] iarray, Integer s) {
        int r = 0;
        if (iarray != null && iarray.length > 0)
            for (int i = 0; i < iarray.length; i++) {
                if (s == iarray[i]) {
                    r = i + 1;
                    break;
                }
            }
        return r;
    }

    /**
     * 获取数值
     * example:FormatNumber("50%") = 0.5
     *
     * @param value
     * @return
     * @author G/2016-4-20 下午4:26:19
     */
    public final static double FormatNumber(String value) {
        double n = 0;
        java.text.NumberFormat nf = java.text.NumberFormat.getPercentInstance();
        try {
            n = nf.parse(value).doubleValue();
        } catch (ParseException e) {
        }
        return n;
    }

    /**
     * double转换成String并保留两位小说
     */
    public final static String DoubleToString(double value) {
        DecimalFormat df = new DecimalFormat("#0.00");
        return df.format(value);
    }


    /**
     * 把ip与端口及后面的整数转换成一个长整型
     *
     * @param ipStr
     * @return
     * @author G/2016-1-12 上午9:13:26
     */
    public final static Long ipStr2Long(String ipStr) {
        Long num = new Long(0);
        String[] ipp = ipStr.split(":");
        // ip地址转换长整型
        Long ipnum = ip2Long(ipp[0]);
        // 端口号转换4位长整型
        Long port = Long.parseLong(ipp[1]);

        // 防区号转换2位长整型
        Long number = Long.parseLong(ipp[2]);
        if (number < 10)
            number *= 10;
        // 合成一个新的长整型
        num = ipnum * 10000000 + port * 100 + number;
        return num;
    }

    /**
     * 根据当前的request 获取ip的长整形
     *
     * @param
     * @return
     * @author:G/2017年9月8日
     */
    public final static Long getIp2Long(HttpServletRequest request) {
        return ip2Long(getRealIpAddr(request));
    }

    /**
     * 把字符串ip地址转换成长整型
     *
     * @param ip
     * @return
     * @author G/2015-11-12 上午9:30:29
     */
    public final static Long ip2Long(String ip) {
        try {
            String[] ips = ip.split("\\.");
            Long w = Long.parseLong(ips[0]);
            Long x = Long.parseLong(ips[1]);
            Long y = Long.parseLong(ips[2]);
            Long z = Long.parseLong(ips[3]);
            Long ipnum = 16777216 * w + 65536 * x + 256 * y + z;
            return ipnum;
        } catch (Exception e) {
            return 1L;
        }
    }

    /**
     * 把长整型的ip地址转换成字符型的IP地址
     *
     * @param ipnum
     * @return
     * @author G/2015-11-12 上午9:30:20
     */
    public final static String Long2ip(Long ipnum) {
        String ip = "";
        String w = String.valueOf((ipnum / 16777216) % 256);
        String x = String.valueOf((ipnum / 65536) % 256);
        String y = String.valueOf((ipnum / 256) % 256);
        String z = String.valueOf((ipnum) % 256);
        ip = w + "." + x + "." + y + "." + z;
        return ip;
    }

    /**
     * 获取真实IP的方法()
     *
     * @param request
     * @return
     * @author G/2017年3月3日 下午3:26:27
     */
    public final static String getRealIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("x-real-ip");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        String[] ips = ip.split(",");
        if (ips.length > 1) {
            ip = ips[0];
        }
        return ip;
    }

    /**
     * 获取本机Ip
     * 通过 获取系统所有的networkInterface网络接口 然后遍历 每个网络下的InterfaceAddress组。
     * 获得符合 <code>InetAddress instanceof Inet4Address</code> 条件的一个IpV4地址
     *
     * @return
     */
    @SuppressWarnings("rawtypes")
    public final static String getLocalIp() {
        String ip = null;
        Enumeration allNetInterfaces;
        try {
            allNetInterfaces = NetworkInterface.getNetworkInterfaces();
            while (allNetInterfaces.hasMoreElements()) {
                NetworkInterface netInterface = (NetworkInterface) allNetInterfaces.nextElement();
                List<InterfaceAddress> InterfaceAddress = netInterface.getInterfaceAddresses();
                for (InterfaceAddress add : InterfaceAddress) {
                    InetAddress Ip = add.getAddress();
                    if (Ip != null && Ip instanceof Inet4Address) {
                        ip = Ip.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
        }
        return ip;
    }

    /**
     * 手机号中间4位加星
     *
     * @param phone
     * @return
     */
    public static String phoneEncryption(String phone) {
		/*if(!CheckUtil.isMobile(phone)){
			return phone;
		}*/
        return phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
    }

    /**
     * 匿名
     *
     * @param name
     * @return
     */
    public static String getAnonymous(String name) {
        char[] nameChar = name.toCharArray();
        if (nameChar.length == 1) {
            return "*";
        } else if (nameChar.length == 2) {
            nameChar[1] = '*';
        } else if (nameChar.length > 1 && nameChar.length < 10) {
            for (int i = 0; i < nameChar.length; i++) {
                if (i > 0 && i < nameChar.length - 1) {
                    nameChar[i] = '*';
                }
            }
        } else {
            for (int i = 0; i < nameChar.length; i++) {
                if (i > 2 && i < nameChar.length - 4) {
                    nameChar[i] = '*';
                }
            }
        }
        return String.valueOf(nameChar);

    }

    /**
     * 取得 www.abc.com 的IP地址
     *
     * @param dname
     * @return
     * @author G/2016-1-12 上午9:15:30
     */
    public final static String domain2Ip(String dname) {
        String ipaddress = "";
        try {
            InetAddress myServerIp = InetAddress.getByName(dname);
            ipaddress = myServerIp.getHostAddress();
        } catch (UnknownHostException e) {
            print("read error");
        }
        return ipaddress;
    }


    /**
     * 判断字符串中第一个数字位置
     *
     * @param str
     * @return
     */
    public static Integer firstNumberIndex(String str) {
        if (StringUtils.isEmpty(str)) {
            return -1;
        }
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) >= 48 && str.charAt(i) <= 57) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 获取字符串中的数字
     *
     * @param str
     * @return
     */
    public static Integer getNumberFromStr(String str) {
        if (CheckUtil.isEmpty(str)) {
            return null;
        }
        Integer b = firstNumberIndex(str);
        if (b < 0) {
            return null;
        }

        return Integer.parseInt(str.substring(b));
    }

    //生成单位代码
    public final static String getUnitNo(String v) {
        String uuid = UUID.randomUUID().toString();
        return uuid.replace("-", "");
    }

    /**
     * 读文件并转换成行
     * 特点快速
     *
     * @param filePath
     * @return
     */
    public final static String readFromFile(String filePath) {
        StringBuilder s = new StringBuilder();
        try {
            BufferedReader br = new BufferedReader(new FileReader(new File(filePath)));
            s.append(br.readLine());
            br.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return s.toString();
    }


    //ip地址文件路径(需要运行时设置)
    private static String iptxt = FuncUtil.class.getResource("/").getPath() + "ip.txt";
    //保存ip地址集合
    private static Vector<String[]> ipSet;

    /**
     * 读取文件
     *
     * @return
     */
    public final static void readIPBaseLine(String filePath, Vector<String[]> ipset) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(filePath)));
            String str;
            while ((str = br.readLine()) != null) {
                ipset.add(str.split(","));
            }
            br.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //根据ip地址获取对应城市
    public final static String getByIp(String ip) {
        if (ipSet == null) {
            ipSet = new Vector<>();
            readIPBaseLine(iptxt, ipSet);
        }
        long ip2long = ip2Long(ip);

        return ipSet.stream()
                .filter(ips -> ips.length > 2 && ip2long > ip2Long(ips[0]) && ip2long < ip2Long(ips[1]))
                .findFirst()
                .map(ips -> ips[2])
                .orElse("未知");

    }

    //根据给定字符s的串,按照l的长度，如不足，前面补0。
    public final static String getLengthFormatStr(String s, int l) {
        int j = (l - s.length());
        for (int i = 0; i < j; i++) {
            s = 0 + s;
        }
        return s;
    }


    public final static String zipStr(String param) {
        if (param == null)
            return null;
        return new String(compress(param));
    }
    public static final String unzipStr(String param) {
        if (param == null)
            return null;
        return decompress(param.getBytes()) ;
    }

    public static final byte[] compress(String paramString) {
        if (paramString == null)
            return null;
        ByteArrayOutputStream byteArrayOutputStream = null;
        ZipOutputStream zipOutputStream = null;
        byte[] arrayOfByte;
        try {
            byteArrayOutputStream = new ByteArrayOutputStream();
            zipOutputStream = new ZipOutputStream(byteArrayOutputStream);
            zipOutputStream.putNextEntry(new ZipEntry("0"));
            zipOutputStream.write(paramString.getBytes());
            zipOutputStream.closeEntry();
            arrayOfByte = byteArrayOutputStream.toByteArray();
        } catch (IOException localIOException5) {
            arrayOfByte = null;
        } finally {
            if (zipOutputStream != null)
                try {
                    zipOutputStream.close();
                } catch (IOException localIOException6) {
                }
            if (byteArrayOutputStream != null)
                try {
                    byteArrayOutputStream.close();
                } catch (IOException localIOException7) {
                }
        }
        return arrayOfByte;
    }

    public static final String decompress(byte[] paramArrayOfByte) {
        if (paramArrayOfByte == null)
            return null;
        ByteArrayOutputStream byteArrayOutputStream = null;
        ByteArrayInputStream byteArrayInputStream = null;
        ZipInputStream zipInputStream = null;
        String str;
        try {
            byteArrayOutputStream = new ByteArrayOutputStream();
            byteArrayInputStream = new ByteArrayInputStream(paramArrayOfByte);
            zipInputStream = new ZipInputStream(byteArrayInputStream);
            ZipEntry localZipEntry = zipInputStream.getNextEntry();
            byte[] arrayOfByte = new byte[1024];
            int i = -1;
            while ((i = zipInputStream.read(arrayOfByte)) != -1)
                byteArrayOutputStream.write(arrayOfByte, 0, i);
            str = byteArrayOutputStream.toString();
        } catch (IOException localIOException7) {
            str = null;
        } finally {
            if (zipInputStream != null)
                try {
                    zipInputStream.close();
                } catch (IOException localIOException8) {
                }
            if (byteArrayInputStream != null)
                try {
                    byteArrayInputStream.close();
                } catch (IOException localIOException9) {
                }
            if (byteArrayOutputStream != null)
                try {
                    byteArrayOutputStream.close();
                } catch (IOException localIOException10) {
                }
        }
        return str;
    }

    //==============================测试大量json导入=======================================/
    private final static void addToJson(Map a, com.alibaba.fastjson.JSONArray ja) {
        print("ja.size=>" + ja.size());
        ja.parallelStream().forEach(jo -> {
            a.put(com.alibaba.fastjson.JSON.parseObject(jo.toString()).getDate("bill_date"), jo);
        });
    }

    public final static void testImportJson() {


        Instant start = Instant.now();
        com.alibaba.fastjson.JSONArray ja1 = JsonUtil.readJsonArray("f://a/1.json");
        com.alibaba.fastjson.JSONArray ja2 = JsonUtil.readJsonArray("f://a/2.json");
        com.alibaba.fastjson.JSONArray ja3 = JsonUtil.readJsonArray("f://a/3.json");
        com.alibaba.fastjson.JSONArray ja4 = JsonUtil.readJsonArray("f://a/4.json");

        Instant add = Instant.now();
        ja1.addAll(ja1);
        ja1.addAll(ja1);
//        ja1.addAll(ja1);
//        ja1.addAll(ja1);
//        ja1.addAll(ja1);
//        ja1.addAll(ja1);
//        ja1.addAll(ja3);
//        ja1.addAll(ja3);
//        ja1.addAll(ja2);
//        ja1.addAll(ja2);
        ja1.addAll(ja1);
        ja1.addAll(ja1);

        print("记录数量=>" + ja1.size());
        print("文件加载时间=" + Duration.between(start, add).toMillis() + " 毫秒");


        Instant end1 = Instant.now();
        Map map = new TreeMap();
        addToJson(map, ja1);
        Instant end2 = Instant.now();
        print("排序时间=" + Duration.between(end1, end2).toMillis() + " 毫秒");
        print("map size=" + map.size());

        map.entrySet().stream().limit(10).forEach(k -> {
            print(k.toString());
        });

//        Instant end = Instant.now();
//        Stream<Object> sorted=
//                ja1.stream()
//                .sorted(Comparator.comparing(json -> ((com.alibaba.fastjson.JSONObject) json).getDate("bill_date")));
//        sorted.limit(10).forEach(m->LogUtil.print(m));
//        Instant end1 = Instant.now();
//        LogUtil.print("排序时间=" + Duration.between(end, end1).toMillis() + " 毫秒");

//        Optional dss =ja1.parallelStream()
//                .filter(json1 -> ((com.alibaba.fastjson.JSONObject) json1).get("ought_money") != null)
//                .map(json1 -> ((com.alibaba.fastjson.JSONObject) json1).getDouble("ought_money"))
//                .reduce(Double::sum);
//
//        Instant end2 = Instant.now();
//        LogUtil.print("记录求和=>" + dss.get());
//        LogUtil.print("记录平均=>" + dss.getAverage());
//        LogUtil.print("计算数量=>" + dss.getCount());
//        LogUtil.print("记录最大值=>" + dss.getMax());
//        LogUtil.print("记录最小值=>" + dss.getMin());

//        LogUtil.print("统计计算=" + Duration.between(end, end2).toMillis() + " 毫秒");
    }

    public final static void testMapSort() {
        Map<String, Integer> map = new HashMap();
        map.put("349", 12);
        map.put("329", 13);
        map.put("6", 14);
        map.put("399", 15);
        map.put("99", 16);
        map = map.entrySet()
                .stream()
                .sorted(reverseOrder(Map.Entry.comparingByKey())) //comparingByValue  ,comparingByKey排出来的329 、6 ......
                .collect(Collectors.toMap(k -> k.getKey(), v -> v.getValue(), (k, v) -> k, LinkedHashMap::new));
        print("map=" + map.toString());
    }

    public final static void testStringConcat() {

        List<String> names = new ArrayList<>();
        names.add("LEGAL");
        names.add("MAIN");
        names.add("CREATE");
        print("List拼接" + String.join(" ", names));

        String[] arrStr = new String[]{"LEGAL", "MAIN", "CREATE"};
        print("数组拼接" + String.join(",", arrStr));


        StringJoiner joiner = new StringJoiner(" ");
        joiner.add("LEGAL");
        joiner.add("LEGAL");
        joiner.add("LEGAL");
        joiner.add("LEGAL");
        joiner.add("LEGAL");
        print("joiner拼接" + joiner);
    }

    public final static void testStrContains() {
        String rightNumbersAll = "abc,acb,acc";
        String numbers = "abc,abb,add,acc";
        FuncUtil.Str2StringList(numbers)
                .stream()
                .filter(number -> !rightNumbersAll.contains(number))
                .forEach(number -> {
                    print("wrong number=" + number);
                });
    }

    public final static void testMain() {
//        testStringConcat();

//        testMapSort();

        //测试大文件排序
//        testImportJson();


//        testStrContains();

        //在Java 8中，您可以转换Map.entrySet()到stream由遵循filter()和collect()它。
        //Map -> Stream -> Filter -> String
//        String result = maps.entrySet().stream()
//                .filter(map -> "something".equals(map.getValue()))
//                .map(map->map.getValue())
//                .collect(Collectors.joining());

        //Map -> Stream -> Filter -> MAP
//        Map<String, String> collect = maps.entrySet().stream()
////                .filter(map -> map.getKey() == 2)
//                .collect(Collectors.toMap(p -> p.getKey(), p -> p.getValue()));


//        LogUtil.print("start=>"+DateUtil.yearMonthDayTime());
//        Map<String,String> a=new TreeMap<>();
//        for(int i=0;i<1000000;i++){
//            a.put(getRandCode(9),String.valueOf(getRandInt(11111111,99999999)));
//        }
//
//        LogUtil.print("a="+a.toString());
//        LogUtil.print("a="+a.keySet().stream().filter(s -> s.indexOf("w")>-1).collect(Collectors.joining(",")));
//        LogUtil.print("end=>"+DateUtil.yearMonthDayTime());
//        LogUtil.print("size="+Stream.of(a).map((k) -> k.keySet().stream().filter(s -> s.indexOf("w")>-1)).collect(Collectors.toMap()));

//        List<String> a=new ArrayList<>();
//        for(int i=0;i<1000000;i++){
//            a.add(getRandCode(10));
//        }
//
//        String b= a.parallelStream()
//                .sorted(Comparator.comparing(String::trim))
//                .collect(Collectors.joining(","));
//        LogUtil.print("a="+b);
//        LogUtil.print("end=>"+DateUtil.yearMonthDayTime());
//        LogUtil.print("size="+a.size());


//        int  aResult = Stream.of(1,2, 3, 4, 5,6)
//                .reduce(10,(a, b) -> {
//                    LogUtil.print("a : "  + a);
//                    a += b;
//                    LogUtil.print("b: " + b);
//                    LogUtil.print("a+ : "  + a);
//                    LogUtil.print("--------");
//                    return a;
//                });
//        LogUtil.print("aResult: " + aResult);
//        LogUtil.print("--------");
    }

    //==============================================================================//

    /**
     * //去除字符串中空格、换行、制表
     *
     * @param str
     * @return
     */
    public static String replaceSpecialtyStr(String str) {
        String pattern = "\\s*|\t|\r|\n";
        return Pattern.compile(pattern).matcher(str).replaceAll("");
    }


    /**
     * 逗号分割每个字符
     *
     * @param str
     * @return
     */
    public final static String SplitByComma(String str) {
        str = str.replace("", ",");
        return CleanComma(str);
    }


    /**
     * 获取字符串中的数值
     *
     * @param str
     * @return
     */
    public final static BigDecimal getNumber(String str) {
        try {
            StringJoiner code = new StringJoiner("");
            String regEx = "[0-9.]";
            Pattern pattern = Pattern.compile(regEx);
            Matcher matcher = pattern.matcher(str);
            while (matcher.find()) {
                String group = matcher.group();
                code.add(group);
            }
            String number = code.toString();

            return new BigDecimal(number.length() > 0 ? number : "0");
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }

    }


    /**
     * list集合按数量分组
     *
     * @param list
     * @param size
     * @return
     */
    public static <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> result = new ArrayList();
        if (list == null || list.size() < 1 || size < 2) {
            result.add(list);
            return result;
        }

        int count = 0;
        while (count < list.size()) {
            result.add(new ArrayList(list.subList(count, (count + size) > list.size() ? list.size() : count + size)));
            count += size;
        }

        return result;


//        List<List<T>> partition = Lists.partition(list, size);
    }


    public static void main(String[] args) throws InterruptedException {
//        print(getNumberFromStr("PKG1211111")+1);
//        print(getLengthFormatStr("121111",5));


        String a = "asdf咋士10.8/元夫asdf";
        System.out.println(getNumber(""));

    }


}
