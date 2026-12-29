package com.trustmed.DoctorQuestionnaireService.util;

import java.sql.SQLException;

public final class MySqlExceptionUtils {

	private MySqlExceptionUtils() {
	}

	public static boolean isDuplicateKey(Throwable exception) {

		Throwable cause = exception;

		while (cause != null) {

			if (cause instanceof SQLException sqlException
					&& sqlException.getErrorCode() == 1062) {

				return true;
			}

			cause = cause.getCause();
		}

		return false;
	}
}