package com.psy.docTemplate.dto;

import com.psy.docTemplate.entity.DocTemplate;
import com.psy.util.DtoCheckUtil;

/**
 * 询价项目校验器
 */
public class DocCheck extends DtoCheckUtil<DocTemplate> {
    public DocCheck(DocTemplate inquiry) {
        super(inquiry);
        check();
    }

    @Override
    protected void check() {
        if (!isCorrect(t.getNo(),2,32)) {
            setErrors("编号填写不正确");
            return;
        }

        if (!isCorrect(t.getName(),2,200)) {
            setErrors("名称填写不正确");
            return;
        }

        if (isEmpty(t.getDocList())) {
            setErrors("文档不能为空");
            return;
        }

        if(t.getDocList().size()>1){
            setErrors("只能上传一个文档");
            return;
        }
    }
}
