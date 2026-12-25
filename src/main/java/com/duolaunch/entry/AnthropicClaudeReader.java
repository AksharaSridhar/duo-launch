package com.duolaunch.entry;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.PermissionDeniedException;
import com.anthropic.errors.UnauthorizedException;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.BetaThinkingConfigAdaptive;
import com.anthropic.models.beta.messages.StructuredMessage;
import com.anthropic.models.beta.messages.StructuredOutputConfig;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Calls Claude through Anthropic's Java SDK. Credentials come from ANTHROPIC_API_KEY or from
 * {@code ant auth login}, never from this project.
 */
@Component
class AnthropicClaudeReader implements ClaudeReader {

	private static final Logger log = LoggerFactory.getLogger(AnthropicClaudeReader.class);

	private final AnthropicClient client;

	private final String model;

	/** After a sign-in problem, skip Claude for a while instead of making her wait on every message. */
	private volatile Instant pausedUntil = Instant.MIN;

	AnthropicClaudeReader(@Value("${duo.claude.enabled:true}") boolean enabled,
			@Value("${duo.claude.model:claude-opus-5-5}") String model) {
		this.model = model;
		this.client = enabled ? connect() : null;
	}

	private static AnthropicClient connect() {
		// She is waiting with the check screen open, so give up early and use the rules instead.
		return AnthropicOkHttpClient.builder().fromEnv().timeout(Duration.ofSeconds(30)).maxRetries(1).build();
	}

	@Override
	public boolean ready() {
		return client != null && Instant.now().isAfter(pausedUntil);
	}

	@Override
	public Reading read(String instructions, String message) {
		if (client == null) {
			throw new ClaudeException("Claude is off");
		}
		StructuredMessage<Reading> reply;
		try {
			reply = client.beta()
				.messages()
				.create(com.anthropic.models.beta.messages.MessageCreateParams.builder()
					.model(model)
					.maxTokens(16000L)
					.thinking(BetaThinkingConfigAdaptive.builder().build())
					.outputConfig(StructuredOutputConfig.<Reading>builder()
						.format(Reading.class)
						.effort(BetaOutputConfig.Effort.LOW)
						.build())
					// If a safety check declines the request, Anthropic retries it on a suitable model.
					.addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
					.fallbacksDefault()
					.system(instructions)
					.addUserMessage(message)
					.build());
		}
		catch (UnauthorizedException | PermissionDeniedException ex) {
			pausedUntil = Instant.now().plus(Duration.ofMinutes(10));
			log.warn("Claude is off for 10 minutes: sign in with `ant auth login` or set ANTHROPIC_API_KEY");
			throw new ClaudeException("Claude refused the sign-in", ex);
		}
		catch (AnthropicServiceException ex) {
			// Anthropic's own explanation, such as "Your credit balance is too low". Her words are never logged.
			log.warn("Claude refused a message ({}): {}", ex.statusCode(), ex.apiMessage().orElse("no reason given"));
			throw new ClaudeException("Claude refused the message", ex);
		}
		catch (AnthropicException ex) {
			// No connection, a timeout or an unreadable answer. Never log the message: it is her business.
			log.warn("Claude could not read a message: {}", ex.getClass().getSimpleName());
			throw new ClaudeException("Claude did not answer", ex);
		}
		Optional<BetaStopReason> stop = reply.stopReason();
		if (stop.isPresent() && !stop.get().equals(BetaStopReason.END_TURN)) {
			throw new ClaudeException("Claude stopped early: " + stop.get());
		}
		return reply.content()
			.stream()
			.flatMap(block -> block.text().stream())
			.map(text -> text.text())
			.findFirst()
			.orElseThrow(() -> new ClaudeException("Claude gave no answer"));
	}

}
