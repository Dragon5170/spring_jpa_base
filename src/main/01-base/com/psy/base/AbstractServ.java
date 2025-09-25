package com.psy.base;

import com.psy.util.FuncUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public abstract class AbstractServ extends BaseBean{
    /**
     * 分离正确执行的和不能执行的
     * @param numbers
     * @param rightNumbers
     * @return
     */
    protected Map getReturnJson(String numbers, List<String> rightNumbers) {
        List<String> wrongNumbers = new ArrayList<>();
        findRight(numbers, wrongNumbers, rightNumbers);

        Map jo = new TreeMap();
        jo.put("errorNumbers", wrongNumbers.stream().collect(Collectors.joining(",")));
        jo.put("errorCount", wrongNumbers.size());
        jo.put("successCount", rightNumbers.size());
        wrongNumbers.clear();
        rightNumbers.clear();
        return jo;
    }

    //找出错误编号集合，正确编号集合
    protected void findRight(String numbers, List<String> wrongNumbers, List<String> rightNumbers) {
        //集合改为逗号分隔的字符串(便于下面的比较)
        String rightNumbersAll = rightNumbers.stream().collect(Collectors.joining(","));
        //不匹配的集合添加到错误的集合
        FuncUtil.Str2StringList(numbers)
                .stream()
                .filter(number->!rightNumbersAll.contains(number))
                .forEach(number -> wrongNumbers.add(number));
    }



}
                                                  