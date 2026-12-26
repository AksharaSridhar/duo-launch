package com.duolaunch.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.duolaunch.account.AccountRepository;
import com.duolaunch.entry.LedgerEntryRepository;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class ProductPhotoTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private AccountRepository accounts;

	@Autowired
	private ProductRepository products;

	@Autowired
	private ProductPhotoRepository photos;

	@Autowired
	private LedgerEntryRepository entries;

	private MockHttpSession kavya;

	private Long bag;

	@BeforeEach
	void startWithOneProduct() throws Exception {
		entries.deleteAll();
		photos.deleteAll();
		products.deleteAll();
		accounts.deleteAll();
		kavya = signUp("9876543210");
		bag = products.save(new Product(accounts.findByMobile("9876543210").orElseThrow(), "Bag", null,
				new BigDecimal("450"), new BigDecimal("150"), BigDecimal.TEN)).getId();
	}

	@Test
	void keepsAPictureUntilSheRemovesIt() throws Exception {
		byte[] picture = picture("jpeg", 480, 480);
		send(kavya, picture).andExpect(status().isOk()).andExpect(jsonPath("$.photo").isNumber());
		mvc.perform(get(path()).session(kavya))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.IMAGE_JPEG))
			.andExpect(content().bytes(picture));

		// Changing the product keeps its picture.
		mvc.perform(put("/api/products/" + bag).session(kavya)
			.with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"name\":\"Big bag\",\"price\":500,\"cost\":150,\"stock\":10}"))
			.andExpect(jsonPath("$.photo").isNumber());

		mvc.perform(delete(path()).session(kavya).with(csrf()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.photo").isEmpty());
		mvc.perform(get(path()).session(kavya)).andExpect(status().isNotFound());
		assertThat(photos.count()).isZero();
	}

	@Test
	void takesOnlySmallJpegs() throws Exception {
		send(kavya, "<script>alert(1)</script>".getBytes()).andExpect(status().isUnsupportedMediaType());
		send(kavya, picture("png", 100, 100)).andExpect(status().isUnsupportedMediaType());
		send(kavya, picture("jpeg", 1200, 100)).andExpect(status().isUnsupportedMediaType());
		send(kavya, new byte[0]).andExpect(status().isUnsupportedMediaType());
		assertThat(photos.count()).isZero();
	}

	@Test
	void nobodyElseCanSeeOrChangeIt() throws Exception {
		send(kavya, picture("jpeg", 480, 480)).andExpect(status().isOk());
		MockHttpSession devi = signUp("9876543211");
		mvc.perform(get(path()).session(devi)).andExpect(status().isNotFound());
		send(devi, picture("jpeg", 480, 480)).andExpect(status().isNotFound());
		mvc.perform(delete(path()).session(devi).with(csrf())).andExpect(status().isNotFound());
		mvc.perform(get(path())).andExpect(status().isUnauthorized());
		assertThat(photos.count()).isOne();
	}

	private String path() {
		return "/api/products/" + bag + "/photo";
	}

	private ResultActions send(MockHttpSession session, byte[] file) throws Exception {
		return mvc.perform(multipart(path()).file(new MockMultipartFile("photo", "photo.jpg", "image/jpeg", file))
			.session(session)
			.with(csrf()));
	}

	private static byte[] picture(String format, int width, int height) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, out);
		return out.toByteArray();
	}

	private MockHttpSession signUp(String mobile) throws Exception {
		return (MockHttpSession) mvc
			.perform(post("/api/account/signup").session(new MockHttpSession())
				.with(csrf())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Kavya","businessName":"Kavya Crochet","mobile":"%s","pin":"135790"}""".formatted(mobile)))
			.andExpect(status().is2xxSuccessful())
			.andReturn()
			.getRequest()
			.getSession(false);
	}

}
