package com.psy.file.entity;

import com.psy.base.BaseEntity;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 文件链接
 * business
 */
@Data
@Entity
@Table(name = "file_index")
public class FileIndex extends BaseEntity {

	//名称
	String name;

	//文件存储路径
	String path;

	//大小
	Long fileSize;

	//类型{0:头像,1:}
	Integer type;

	Integer status;
	

}
