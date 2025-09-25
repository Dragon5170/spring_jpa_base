package com.psy.admin.entity;

import com.psy.base.BaseEntity;
import com.psy.base.StatusEnum;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
/**
 * 岗位对象 sys_post
 * @author huazhou
 */

@Data
@Entity
@Table(name = "sys_post")
public class Post extends BaseEntity {

    /** 单位ID */
    String deptId;
    //单位名称(编辑显示用)
    String deptName;

    /** 岗位ID */
    String postId;
    /** 岗位编码 */
    String postCode;
    /** 岗位名称 */
    String postName;
    /** 岗位排序 */
    String postSort = "0";
    /** 状态 */
    Integer status = StatusEnum.正常.status;

    /** 备注 */
    String remark;

    public String getStatusTips(){
        return StatusEnum.getTips(status);
    }

}
