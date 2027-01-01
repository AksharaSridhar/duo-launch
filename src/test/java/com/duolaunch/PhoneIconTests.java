package com.duolaunch;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

/** The home screen icon is written into the page, so it has to be changed there too when the picture changes. */
class PhoneIconTests {

	@Test
	void theIconInThePageIsTheIconFile() throws IOException {
		String page = new ClassPathResource("static/index.html").getContentAsString(StandardCharsets.UTF_8);
		byte[] icon = new ClassPathResource("static/icon-180.png").getContentAsByteArray();

		assertThat(page).contains("<link rel=\"apple-touch-icon\" sizes=\"180x180\" href=\"data:image/png;base64,"
				+ Base64.getEncoder().encodeToString(icon) + "\">");
	}

}
