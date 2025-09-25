package com.psy.base;

import com.psy.admin.api.UserDetails;
import com.psy.admin.entity.Dept;
import com.psy.admin.entity.Role;
import com.psy.admin.entity.User;
import com.psy.admin.service.DeptServ;
import com.psy.admin.service.UserServ;
import com.psy.admin.util.UserContextHolder;
import com.psy.util.CheckUtil;
import com.psy.util.ImageUtil;
import com.psy.util.MobileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.imageio.ImageIO;
import javax.servlet.ServletContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.util.stream.Collectors;

public abstract class BaseController extends BaseBean {


	@Autowired
	UserServ userServ;
	@Autowired
	DeptServ deptServ;


	/**
	 * 判断当前请求是否为移动端
	 * @author G/2015-11-27 上午9:04:39
	 * @return
	 */
	protected final boolean isMobile(){
		boolean r=false;
		if(MobileUtil.isMobile(getRequest().getHeader("USER-AGENT").toLowerCase())){
			r=true;
		}
		return r;
	}

	/**
	 * 获取当前用户信息
	 * @author G/2018/6/8 17:41
	 */

	protected User getUser(){
		return UserContextHolder.get().getUser();
	}
	protected User getUserById(String id){
		return userServ.findById(id);
	}
	protected Dept getDeptById(String id){
		return deptServ.findById(id);
	}

	protected final UserDetails getCurrentUser() {
		return UserContextHolder.get();
	}

	protected final String findProjectIdsByRoleSet() {
		User user = userServ.findById(getUser().getId());
		return user.getRoles().stream().filter(role -> !CheckUtil.isEmpty(role)).map(Role::getProjectIds).collect(Collectors.joining(","));
	}

	/**
	 * 获取参数
	 * @param name
	 * @return
	 */
	protected final Object getPara(String name) {
		return getRequest().getParameter(name);
	}

	/**
	 * 获取response对象
	 *
	 * @return
	 */
	protected final HttpServletResponse getResponse() {
		return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();
	}
	protected final HttpServletRequest getRequest() {
		return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
	}
	/**
	 * 获取Session对象
	 * @return
	 */
	protected final HttpSession getSession(){
		return getRequest().getSession();
	}

	/**
	 * 获取上下文
	 * @return
	 */
	protected final ServletContext getServletContext(){
		return getSession().getServletContext();
	}

	/**
	 * 下载文件-不在浏览器中展示，直接下载到客户端电脑
	 * @param file
	 */
	protected final void sendFile(File file) {
		try {
			if (!file.exists()) {
				return;
			}

			FileInputStream in = new FileInputStream(file);
			String name = file.getName();

			// 处理中文名称在各个浏览器内的编码问题

			name = java.net.URLEncoder.encode(name, "UTF-8");

			// 设置返回头部
			getResponse().reset();

			getResponse().addHeader("Content-disposition", "attachment;filename=\"" + name + "\"");
			getResponse().addHeader("Content-Length", "" + file.length());
			getResponse().setContentType("application/octet-stream");

			// 通过response获取ServletOutputStream对象（out）
			ServletOutputStream out = getResponse().getOutputStream();

			// 创建数据缓冲区
			byte[] buffter = new byte[1024];
			int b = 0;
			while (b != -1) {
				b = in.read(buffter);
				// 写到输出流（out）中
				out.write(buffter, 0, b);
			}
			out.flush();

			out.close();
			in.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	protected final void download(String name,File file) {
		try {
			if (!file.exists()) {
				return;
			}

			FileInputStream in = new FileInputStream(file);
			if(CheckUtil.isEmpty(name)){
				name = file.getName();
			}


			// 处理中文名称在各个浏览器内的编码问题
			name = java.net.URLEncoder.encode(name, "UTF-8");

			// 设置返回头部
			getResponse().reset();

			getResponse().addHeader("Content-disposition", "attachment;filename=\"" + name + "\"");
			getResponse().addHeader("Content-Length", "" + file.length());
			getResponse().setContentType("application/octet-stream");

			// 通过response获取ServletOutputStream对象（out）
			ServletOutputStream out = getResponse().getOutputStream();

			// 创建数据缓冲区
			byte[] buffter = new byte[1024];
			int b = 0;
			while (b != -1) {
				b = in.read(buffter);
				// 写到输出流（out）中
				out.write(buffter, 0, b);
			}
			out.flush();

			out.close();
			in.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 下载文件-可在浏览器中直接展示
	 * @param file
	 */
	protected final void download(File file){
		try {
			if (!file.exists()) {
				return;
			}

			HttpServletResponse response = getResponse();
			BufferedInputStream br = new BufferedInputStream(new FileInputStream(file));
			byte[] buf = new byte[1024];
			int len = 0;

			response.reset();

			URL u = new URL("file:///" + file.getAbsolutePath());
			response.setContentType(u.openConnection().getContentType());
			response.setHeader("Content-Disposition", "inline; filename=" + file.getName());
			OutputStream out = response.getOutputStream();
			while ((len = br.read(buf)) > 0)
				out.write(buf, 0, len);

			br.close();
			out.close();

		}catch (Exception e){
			e.printStackTrace();
		}
	}

	/**
	 * 发送Img
	 * @param image 图片
	 * @param style 图片格式
	 */
	protected final void sendImage(BufferedImage image, String style) {
		try {
			ImageIO.write(image,style,getResponse().getOutputStream());
		}catch (IOException e){
			e.printStackTrace();
		}
	}

	public final void sendImage(byte[] bytes,String style) {
		sendImage(ImageUtil.getBufferedImage(bytes),style);
	}


	public final void sendImage(String filePath){
		if(CheckUtil.isEmpty(filePath)){
			sendJson(ResultUtil.error());
		}else{
			try {
				sendImage(new File(filePath));
			} catch (IOException e) {
				e.printStackTrace();
				sendJson(ResultUtil.error());
			}
		}
	}

	public final void sendImage(File image) throws IOException {
		FileInputStream in = new FileInputStream(image);
		int length = in.available();
		byte data[] = new byte[length];
		getResponse().setContentLength(length);
		String fileType = image.getName().substring(image.getName().lastIndexOf(".") + 1).toLowerCase();
		getResponse().setContentType("image/"+fileType);
		in.read(data);
		OutputStream out = getResponse().getOutputStream();
		out.write(data);
		out.flush();
	}

	//文件分片
	public final void sendFile(String name,byte[] buff){
		HttpServletResponse response = getResponse();
		try {

			//处理中文名称在各个浏览器内的编码问题
			String userAgent = getRequest().getHeader("User-Agent");
			// 针对IE或者以IE为内核的浏览器：
			if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
				name = java.net.URLEncoder.encode(name, "UTF-8");
			} else {
				// 非IE浏览器的处理：
				name = new String(name.getBytes("UTF-8"), "ISO-8859-1");
			}

			//设置返回头部
			response.reset();
			response.setContentType("application/x-download");
			response.addHeader("Content-disposition","attachment; filename=\""+name+"\"");
			response.addHeader("Content-Length", "" + buff.length);
			response.setContentType("application/octet-stream");


			//3.通过response获取ServletOutputStream对象(out)
			OutputStream out = new BufferedOutputStream(response.getOutputStream());
			InputStream in = new BufferedInputStream(new ByteArrayInputStream(buff));

			byte[] buffer = new byte[1024];
			int i = -1;
			//不能一次性读完，大文件会内存溢出（不能直接fis.read(buffer);）
			while ((i = in.read(buffer)) != -1) {
				out.write(buffer, 0, i);
			}
			in.close();
			out.flush();
			out.close();
		}catch (IOException e){
			e.printStackTrace();
			sendJson(ResultUtil.error());
		}
	}

	public final void sendFile(String name,String path){
		HttpServletResponse response = getResponse();
		try {
			File file = new File(path);
			if(!file.exists()){
				sendJson(ResultUtil.error());
				return;
			}

			//处理中文名称在各个浏览器内的编码问题
			String userAgent = getRequest().getHeader("User-Agent");
			// 针对IE或者以IE为内核的浏览器：
			if (userAgent.contains("MSIE") || userAgent.contains("Trident")) {
				name = java.net.URLEncoder.encode(name, "UTF-8");
			} else {
				// 非IE浏览器的处理：
				name = new String(name.getBytes("UTF-8"), "ISO-8859-1");
			}

			//设置返回头部
			response.reset();
			response.setContentType("application/x-download");
			response.addHeader("Content-disposition","attachment; filename=\""+name+"\"");
			response.addHeader("Content-Length", "" + file.length());
			response.setContentType("application/octet-stream");


			//3.通过response获取ServletOutputStream对象(out)
			OutputStream out = new BufferedOutputStream(response.getOutputStream());
			InputStream in = new BufferedInputStream(new FileInputStream(file));

			byte[] buffer = new byte[1024];
			int i = -1;
			//不能一次性读完，大文件会内存溢出（不能直接fis.read(buffer);）
			while ((i = in.read(buffer)) != -1) {
				out.write(buffer, 0, i);
			}
			in.close();
			out.flush();
			out.close();
		}catch (IOException e){
			e.printStackTrace();
			sendJson(ResultUtil.error());
		}
	}

	/**
	 * 发生url跳转
	 */
	protected final void sendRedirect(String url) {
		try {
			getResponse().sendRedirect(url);
		} catch (IOException e) {
			e.printStackTrace();
			sendJson(ResultUtil.error());

		}
	}


	protected final void sendJson(Object json) {
		getResponse().setContentType("text/plain;charset=UTF-8");
		try{
			getResponse().getWriter().write(json.toString());
		}catch (final IOException ex){
			ex.printStackTrace();
		}
	}

	protected final void sendHtml(String html) {
		getResponse().setContentType("text/html;charset=UTF-8");
		try{
			getResponse().getWriter().write(html);
		}catch (final IOException ex){
			ex.printStackTrace();
		}
	}


/*
	protected User getUser(){
		return ShiroUtils.getUser();
	}
	protected User getUserById(String userId){
		return  userServ.findById(userId);
	}

	//获取部门信息
	protected Dept getDeptById(String deptId){
		return organService.getDeptById(deptId);
	}

	//获取当前用户单位
	protected Dept getOrgan(){
		return organService.getOrgan();
	}

	//获取当前用户单位id
	protected Dept getOrgan(String deptId){
		return organService.getOrgan(deptId);
	}

	protected Set<String> getRoleList(String userId){
		return roleService.selectRoleKeys(userId);
	}

	//判断当前用户是否有roleKey权限
	protected boolean hasRole(String roleKey){
		Set<String> roleKeys = roleService.selectRoleKeys(getUser().getUserId());
		return roleKeys.stream().filter(k->k.equals(roleKey)).findAny().isPresent();
	}
	//判断当前用户是否有postKey权限
	protected boolean hasPost(String postKey){
		List<String> postKeys = organService.getPostsByUserId(getUser().getUserId());
		return postKeys.stream().filter(k->k.equals(postKey)).findAny().isPresent();
	}

	@Autowired
	IDictDataService dictDataService;

	//字典键值转名称
	protected String getByDict(String type, String key) {
		DictData dictData = new DictData();
		dictData.setDictType(type);
		return dictDataService.selectDictDataList(dictData).stream().filter(d -> d.getDictValue().equals(key)).map(DictData::getDictLabel).findAny().orElse("");
	}

	protected List<DictData> getByDict(String type) {
		DictData dictData = new DictData();
		dictData.setDictType(type);
		return dictDataService.selectDictDataList(dictData);
	}


	protected void setPageInfo(Object obj){
		PageDomain page = (PageDomain) obj;
		if (StringUtils.isNotNull(page.getPageNum()) && StringUtils.isNotNull(page.getPageSize()))
		{
			int pageNum = Integer.valueOf(page.getPageNum());
			int pageSize = Integer.valueOf(page.getPageSize());
			String orderBy = page.getOrderBy();
			PageHelper.startPage(pageNum, pageSize, orderBy);
		}
	}

	protected void valid(BindingResult validator){
		if(validator.hasErrors()){
			String collect = validator.getFieldErrors()
					.stream()
					.map(FieldError::getDefaultMessage)
					.collect(Collectors.joining(","));
			throw new ValidException(collect);
		}
	}
	*/
}
