package com.psy.sys.entity;

import com.alibaba.fastjson.JSON;
import com.psy.base.BaseEntity;
import com.psy.base.StatusEnum;
import com.psy.base.UploadFile;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.Table;
import java.util.List;


/**
 * 字典表使用
 * 1.字典表通过类型定义使用范围
 * 2.名称描述每条记录行维度信息
 * 3.通过子表描述列维度信息
 */
@Data
@Entity
@Table(name = "SYS_SUB_DICT")
public class SubDict extends BaseEntity {

    String name;
    String code;

    String type;
    Integer status = StatusEnum.正常.status;
    Integer sort = 0;

    String remark;

    //上级id
    String pid;

    @Lob
    String attach;

    public List<UploadFile> getAttach() {
        return JSON.parseArray(attach, UploadFile.class);
    }

    public void setAttach(List<UploadFile> list) {
        this.attach = JSON.toJSONString(list);
    }

    public String getStatusTips(){
        return StatusEnum.getTips(status);
    }

}
