package com.psy.admin.dto;

import com.psy.admin.entity.Dept;
import com.psy.util.DtoCheckUtil;

public class DeptCheck extends DtoCheckUtil<Dept> {
    public DeptCheck(Dept dept) {
        super(dept);
    }

    @Override
    protected void check() {

        if (isEmpty(t.getName())) {
            setErrors("名称不能为空！");
            return;
        }
        if (isEmpty(t.getMemo())) {
            setErrors("描述不能为空！");
            return;
        }

    }
}
