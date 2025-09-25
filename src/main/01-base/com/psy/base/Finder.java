package com.psy.base;

import com.psy.util.CheckUtil;
import lombok.Data;

import java.util.List;

/**
 * 基本查询类
 * @author G/2014-05-06
 *
 */

@Data
public class Finder {

	//查询关键词
	String keyword;

	//查询名称
	String name;
	//查询标题
	String title;
	//查询编号
	String no;

	//部门名称
	String deptId;
	String deptName;

	//按用户id查询
	String userId;

	//查询语句
	String hql;

	//查询起始页数，默认为0
	int pageNo=0;

	//每页显示记录数
	int pageSize = 10;

	String sort;

	/**
	 * 支持layer的分页参数
	 * page 代表当前页码、limit 代表每页数据量
	 * layer会自动传递两个参数：?page=1&limit=30（该参数可通过 request 自定义）
	 */
	public final void setLimit(int limit) {
		this.pageSize = limit;
	}

	public final void setPage(int page) {
		this.pageNo = page;
	}

	public final int getStartIndex() {
		return this.pageSize*(pageNo>0?pageNo-1:0);
	}

	//开始时间
	String startTime;
	//结束时间
	String endTime;
	//到结束日期的最后1秒
	String sj = " 23:59:59";

	//控制查询类型
	Integer type;
	//控制查询状态
	public Integer status;

	List statusList;

	public String[] getKeywordSeg(){
		return (this.keyword!=null?this.keyword.split(","):null);
	}

	public final String getEndTime() {
		//如果传的是日期型，则后面加到当然最后一秒
		if(CheckUtil.isDate(endTime)){
			return endTime+sj;
		}else{
			//如果是时间型则直接返回
			return endTime;
		}
	}

	public String getOracleStartDate(){
		return "to_date('"+startTime+" 00:00:00','yyyy-mm-dd hh24:mi:ss')";
	}
	public String getOracleEndDate(){
		return "to_date('"+endTime+" 23:59:59','yyyy-mm-dd hh24:mi:ss')";
	}

}
