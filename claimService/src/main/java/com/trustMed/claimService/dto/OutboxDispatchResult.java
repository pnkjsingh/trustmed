package com.trustMed.claimService.dto;

public record OutboxDispatchResult(
		boolean successful,
		boolean retryable,
		String errorMessage
) {

	public static OutboxDispatchResult success() {

		return new OutboxDispatchResult(
				true, false, null);
	}

	public static OutboxDispatchResult failure(
			boolean retryable,
			String errorMessage) {

		return new OutboxDispatchResult(
				false, retryable, errorMessage);
	}
}