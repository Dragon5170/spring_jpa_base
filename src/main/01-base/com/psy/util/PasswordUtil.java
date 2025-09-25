package com.psy.util;

import java.security.MessageDigest;

public class PasswordUtil {
	private final static String[] hexDigits = { "0", "1", "2", "3", "4", "5",
			"6", "7", "8", "9", "a", "b", "c", "d", "e", "f" };

	public final static String encode(String account, String password) {
		return encode(account,password,"md5") ;
	}
	
	/** 
	 * 密码加密
	 * @author G/2018/6/7 10:47
	 * @param salt 盐值加密
	 * @param password 密码
	 * @param algorithm 加密算法
	 */
	public final static String encode(String salt,String password,String algorithm) {
		String result = null;
		try {
			MessageDigest md = MessageDigest.getInstance(algorithm);
			// 加密后的字符串
			result = byteArrayToHexString(md.digest(mergePasswordAndSalt(salt,password).getBytes("utf-8")));
		} catch (Exception ex) {
		}
		return result;
	}

	//密码加盐
	private final static String mergePasswordAndSalt(String salt,String password) {
		if (password == null) {
			password = "";
		}
		if ((salt == null) || "".equals(salt)) {
			return password;
		} else {
			return password + "{" + salt.toString() + "}";
		}
	}

	//判断账号密码是否相同
	public final static boolean isSame(String account,String checkPassword,String password){
		//加密后的密码与旧密码是否相同
		if(encode(account,checkPassword).equals(password)){
			return true;
		}else{
			return false;
		}
	}
	
	/**
	 * 转换字节数组为16进制字串
	 * 
	 * @param b
	 *            字节数组
	 * @return 16进制字串
	 */
	private static String byteArrayToHexString(byte[] b) {
		StringBuffer resultSb = new StringBuffer();
		for (int i = 0; i < b.length; i++) {
			resultSb.append(byteToHexString(b[i]));
		}
		return resultSb.toString();
	}

	private static String byteToHexString(byte b) {
		int n = b;
		if (n < 0)
			n = 256 + n;
		int d1 = n / 16;
		int d2 = n % 16;
		return hexDigits[d1] + hexDigits[d2];
	}
	
	public static void main(String[] args) {
		String password ="ec7b8c3f180cc77ff2b8c4486545e766";
		String encode = encode("zs",null,"md5");
		System.out.println(encode);

		/*
		encode = encode("username","password","SHA");
		System.out.println(encode);
		System.out.println(encode.equals("1d26806da123dd76cdc52fc3daa9ad6777522935"));
	  */
	}
	 
}