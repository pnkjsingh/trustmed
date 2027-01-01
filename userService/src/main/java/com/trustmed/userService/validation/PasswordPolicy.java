package com.trustmed.userService.validation;

import java.nio.charset.StandardCharsets;

public final class PasswordPolicy {

	public static final int MIN_CHARACTERS = 15;

	public static final int MAX_UTF8_BYTES = 72;

	private PasswordPolicy() {
	}

	public static boolean hasMinimumLength(String password) {

		return password != null
				&& password.codePointCount(
						0, password.length())
				>= MIN_CHARACTERS;
	}

	public static boolean fitsBcryptLimit(String password) {

		return password != null

				&& StandardCharsets.UTF_8
				.newEncoder()
				.canEncode(password)

				&& password.getBytes(
						StandardCharsets.UTF_8).length
						<= MAX_UTF8_BYTES;
    }

	public static boolean isValidNewPassword(String password) {

		return password != null
				&& !password.isBlank()
				&& hasMinimumLength(password)
                && fitsBcryptLimit(password);
	}
}