package com.psy.sys.dto;

import com.psy.sys.entity.Dict;
import com.psy.util.DtoCheckUtil;

public class DictCheck extends DtoCheckUtil<Dict> {
    public DictCheck(Dict assetAllot) {
        super(assetAllot);
    }

    @Override
    protected void check() {

        if(isEmpty(t.getName())){
            setErrors("名称不能为空");
            return;
        }
       if(isEmpty(t.getCode())){
            setErrors("标签不能为空");
            return;
        }
       if(isEmpty(t.getType())){
            setErrors("类型不能为空");
            return;
        }

    }
}
