package com.psy.docTemplate.entity;

import com.alibaba.fastjson.JSON;
import com.psy.base.BaseEntity;
import com.psy.base.HashFMap;
import com.psy.base.UploadFile;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 模板文件
 */
@Data
@Table(name = "DOC_TEMPLATE")
@Entity
public class DocTemplate extends BaseEntity {

    //模板代号
    String code;

    //模板文件名称
    String name;

    //模板文件编号
    String no;

    //备注
    String memo;

    //模板类型
    String type;

    //模板状态{0:禁用，1:启用}
    Integer status = Status.启用.status;


    //模板文件正文地址json格式保存
    String docArray;


    @Transient
    List<UploadFile> docList;

    public void setDocList(List<UploadFile> docList) {
        this.docArray = JSON.toJSONString(docList);
    }

    public List<UploadFile> getDocList() {
        return JSON.parseArray(docArray, UploadFile.class);
    }

    //模板文件状态
    public enum Status {
        禁用(0), 启用(1);

        public Integer status;

        Status(Integer status) {
            this.status = status;
        }

        public static boolean noneMatch(Integer status) {
            return Arrays.stream(values()).noneMatch(t -> t.status.equals(status));
        }

        public static String getTips(Integer status) {
            return Arrays.stream(values()).filter(t -> t.status.equals(status)).findFirst().map(t -> t.name()).orElse("未知");
        }

        public static List getList() {
            return Arrays.stream(values()).map(t -> new HashFMap<>().p("key", t.status).p("val", t.name())).collect(Collectors.toList());
        }
    }


}
