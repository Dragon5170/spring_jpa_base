package com.psy.sys.dto;

import com.psy.sys.entity.SubDict;
import com.psy.util.DtoCheckUtil;

public class SubDictCheck extends DtoCheckUtil<SubDict> {
    public SubDictCheck(SubDict subDict) {
        super(subDict);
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
       if(isEmpty(t.getPid())){
            setErrors("pid不能为空");
            return;
        }

    }
}
