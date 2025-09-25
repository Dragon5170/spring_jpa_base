package com.psy;

import com.psy.util.DateUtil;
import com.psy.util.UrlUtil;

import javax.servlet.ServletRequestEvent;
import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpServletRequest;


/**
 * @author G
 * @date 2018/1/3 10:33.
 */
@WebListener
public class ServletListener implements javax.servlet.ServletRequestListener {

	@Override
	public void requestInitialized(ServletRequestEvent servletRequestEvent) {
		String urlLink = UrlUtil.getRequestURL((HttpServletRequest)servletRequestEvent.getServletRequest());
		//保存访问日志
		System.out.println(DateUtil.yearMonthDayTime() + " - 监听器： "+  urlLink);
	}

	@Override
	public void requestDestroyed(ServletRequestEvent servletRequestEvent) {
//		String urlLink = "后置监听器："+ UrlUtil.getRequestURL((HttpServletRequest)servletRequestEvent.getServletRequest());
		//保存访问日志
//		System.out.println(urlLink);
	}
}
