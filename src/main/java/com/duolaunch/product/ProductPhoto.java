package com.duolaunch.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/** The picture of a product, kept apart from it so that reading her products doesn't read every picture too. */
@Entity
public class ProductPhoto {

	/** The page makes pictures 480 pixels wide, about 50 KB. */
	static final int MAX_BYTES = 500_000;

	private static final int MAX_SIDE = 1000;

	@Id
	private Long productId;

	@Column(nullable = false, length = MAX_BYTES)
	private byte[] jpeg;

	protected ProductPhoto() {
	}

	public ProductPhoto(Long productId, byte[] jpeg) {
		this.productId = productId;
		this.jpeg = jpeg;
	}

	public byte[] getJpeg() {
		return jpeg;
	}

	/** Whether this really is a small JPEG, whatever it was called. Only its header is read, so a huge picture is never unpacked. */
	static boolean isSmallJpeg(byte[] file) {
		if (file.length == 0 || file.length > MAX_BYTES) {
			return false;
		}
		ImageReader reader = ImageIO.getImageReadersByFormatName("jpeg").next();
		try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(file))) {
			reader.setInput(input, true, true);
			return reader.getWidth(0) <= MAX_SIDE && reader.getHeight(0) <= MAX_SIDE;
		}
		catch (IOException | RuntimeException notAPicture) {
			return false;
		}
		finally {
			reader.dispose();
		}
	}

}
