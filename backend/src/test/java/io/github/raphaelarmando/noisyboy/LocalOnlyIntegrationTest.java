package io.github.raphaelarmando.noisyboy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.SocketException;
import java.util.Optional;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// A API mostra o conteúdo das specs, então o servidor só atende a própria máquina
@Tag("integration")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class LocalOnlyIntegrationTest {

	@LocalServerPort
	private int port;

	@Test
	@Tag("REQ-010/AC-5")
	void acceptsConnectionsFromThisMachine() throws IOException {
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress("127.0.0.1", port), 2000);

			assertThat(socket.isConnected()).isTrue();
		}
	}

	// Conectar pelo IP de rede desta máquina é o caminho que outro computador usaria
	@Test
	@Tag("REQ-010/AC-5")
	void refusesConnectionsThroughTheNetworkAddress() throws SocketException {
		Optional<InetAddress> networkAddress = networkAddress();
		assumeTrue(networkAddress.isPresent(), "this machine has no network address");

		assertThatThrownBy(() -> {
			try (Socket socket = new Socket()) {
				socket.connect(new InetSocketAddress(networkAddress.get(), port), 2000);
			}
		}).isInstanceOf(IOException.class);
	}

	private static Optional<InetAddress> networkAddress() throws SocketException {
		return NetworkInterface.networkInterfaces()
			.filter(LocalOnlyIntegrationTest::isActive)
			.flatMap(NetworkInterface::inetAddresses)
			.filter(address -> address instanceof Inet4Address && !address.isLoopbackAddress())
			.findFirst();
	}

	private static boolean isActive(NetworkInterface networkInterface) {
		try {
			return networkInterface.isUp() && !networkInterface.isLoopback();
		}
		catch (SocketException e) {
			return false;
		}
	}

}
