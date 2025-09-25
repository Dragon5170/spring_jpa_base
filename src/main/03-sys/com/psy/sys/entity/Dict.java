package com.psy.sys.entity;

import com.psy.base.BaseEntity;
import com.psy.base.StatusEnum;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.List;

/**
 * 字典表使用
 * 1.字典表通过类型定义使用范围
 * 2.名称描述每条记录行维度信息
 * 3.通过子表描述列维度信息
 *
 * 客户相关字典设置
 * 一级行业 FIRST_CLASS
 * 二级级行业 SECOND_CLASS
 * 客户类型 CUSTOMER_TYPE
 * 客开类型 CUSTOMER_SERVICE_TYPE
 * 货源类型 TYPE_SOURCE
 * 主营行业 MAIN_INDUSTRY
 * 主推商品 MAIN_PRODUCT
 *
 * 系统设置
 * 公海设置 HIGH_SEAS_SETTING
 *      调入公海时效(天)  TRANSFER_TO_HIGH_SEAS
 *      自动分配时间(时间) AUTOMATIC_TIME_ALLOCATION
 * 预警设置 EARLY_WARNING_SETTINGS
 *      账户余额预警 账户余额低于日均消耗_%时，在客户群中推送预警消息 ACCOUNT_BALANCE_WARNING
 * 后返税点设置  POST-TAX_REBATE_POINT_SETTING
 *      后返税点：POST-TAX_REBATE_POINT
 *      演员平台结算税点: ACTOR_PLATFORM_SETTLEMENT_TAX_POINTS
 *
 * 合同模板类型 CONTRACT_TEMPLATE_TYPE
 *      广告业务合同 ADVERTISING
 *      视频业务合同 VIDEO
 *      品牌业务合同 BRAND
 *
 *      合同到期预警: CONTRACT_EXPIRATION_WARNING
 */

@Data
@Entity
@Table(name = "SYS_DICT")
public class Dict extends BaseEntity {

    String name;
    //标签
    String code;

    //类型
    String type;
    Integer status = StatusEnum.正常.status;
    String remark;

    @Transient
    List<SubDict> subDictSet;

    public String getStatusTips(){
        return StatusEnum.getTips(status);
    }
}
