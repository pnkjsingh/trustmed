package com.trustMed.claimService.util;

import java.sql.SQLException;

//	This helps distinguish MySQL duplicate key errors from other database failures, such as foreign key errors.
public final class MySqlExceptionUtils {

	private MySqlExceptionUtils() {
    }

	public static boolean isDuplicateKey(Throwable exception) {

		Throwable cause = exception;

		while (cause != null) {

			if (cause instanceof SQLException sqlException) {

				if (sqlException.getErrorCode() == 1062) {
					return true;
				}
			}

			cause = cause.getCause();
		}

		return false;
	}
}