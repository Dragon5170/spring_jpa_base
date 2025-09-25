package com.psy.admin.dto;

import com.psy.admin.entity.Post;
import com.psy.util.DtoCheckUtil;

public class PostCheck extends DtoCheckUtil<Post> {
    public PostCheck(Post dept) {
        super(dept);
    }

    @Override
    protected void check() {

        if (isEmpty(t.getPostName())) {
            setErrors("岗位名称不能为空！");
            return;
        }
        if (isEmpty(t.getPostCode())) {
            setErrors("岗位编码不能为空！");
            return;
        }

    }
}
