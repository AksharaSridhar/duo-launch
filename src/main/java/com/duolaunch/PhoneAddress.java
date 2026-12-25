package com.duolaunch;

import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** With the phone setting on, says which address to open on a phone on the same Wi-Fi. */
@Component
@Profile("phone")
class PhoneAddress implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(PhoneAddress.class);

	private final WebServerApplicationContext context;

	PhoneAddress(WebServerApplicationContext context) {
		this.context = context;
	}

	@Override
	public void run(ApplicationArguments args) throws SocketException {
		int port = context.getWebServer().getPort();
		List<String> addresses = Collections.list(NetworkInterface.getNetworkInterfaces())
			.stream()
			.filter(network -> isUp(network))
			.flatMap(network -> Collections.list(network.getInetAddresses()).stream())
			.filter(address -> address instanceof Inet4Address && address.isSiteLocalAddress())
			.map(address -> "https://" + address.getHostAddress() + ":" + port)
			.toList();
		if (addresses.isEmpty()) {
			log.info("No Wi-Fi address found. Connect this computer to the same Wi-Fi as the phone.");
		}
		for (String address : addresses) {
			log.info("On a phone on the same Wi-Fi, open {} and accept the certificate warning once", address);
		}
	}

	private static boolean isUp(NetworkInterface network) {
		try {
			return network.isUp() && !network.isLoopback();
		}
		catch (SocketException ex) {
			return false;
		}
	}

}
