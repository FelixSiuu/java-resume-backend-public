package com.felixsiu.resume.utils;

public final class EmailUtil {
		public static String mask(String originEmail) {
				return originEmail.charAt(0) + "****" + "@" + originEmail.split("@")[1];
		}
}
