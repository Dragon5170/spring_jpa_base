package com.psy.admin.util;


import com.psy.admin.dto.AuthDto;
import com.psy.util.CheckUtil;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class AuthUtil {

    public static List<AuthDto> getTreeList(List<AuthDto> list) {
        // 先找到所有的根节点
        List<AuthDto> roots = list.parallelStream()
                .filter(node -> CheckUtil.isEmpty(node.getPid())) // 根据你的根节点标识调整
                .collect(Collectors.toList());
        // 为每一个根节点递归查找并设置其子节点
        for (AuthDto root : roots) {
            findChildren(root, list);
        }
        return roots;
    }

    private static void findChildren(AuthDto parent, List<AuthDto> allNodes) {
        // 遍历所有节点，找到当前父节点的所有直接子节点
        List<AuthDto> children = allNodes.parallelStream()
                .filter(node -> Objects.equals(node.getPid(), parent.getId()))
                .collect(Collectors.toList());

        // 如果找到了子节点
        if (!children.isEmpty()) {
            parent.setChildren(children); // 设置子节点列表
            // 递归为每一个子节点继续查找它们的子节点
            for (AuthDto child : children) {
                findChildren(child, allNodes);
            }
        }
    }
}
