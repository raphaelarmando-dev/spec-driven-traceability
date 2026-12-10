package io.github.raphaelarmando.noisyboy.marker;

// Apaga comentários e o conteúdo dos textos de um código Java ou TypeScript, trocando por espaços.
// O resultado tem o mesmo tamanho do original: o que for achado nele está na mesma posição lá.
// Assim um marcador escrito num comentário ou dentro de um texto de exemplo não conta como teste.
final class SourceMask {

	private SourceMask() {
	}

	static String mask(String source) {
		char[] masked = source.toCharArray();
		int i = 0;
		while (i < source.length()) {
			if (source.startsWith("//", i)) {
				int end = endOr(source.indexOf('\n', i), source);
				blank(masked, i, end);
				i = end;
			}
			else if (source.startsWith("/*", i)) {
				int close = source.indexOf("*/", i + 2);
				int end = close < 0 ? source.length() : close + 2;
				blank(masked, i, end);
				i = end;
			}
			else if (source.startsWith("\"\"\"", i)) {
				// Bloco de texto do Java: as três aspas ficam, o conteúdo some
				int close = closing(source, i + 3, "\"\"\"", true);
				int end = close < 0 ? source.length() : close;
				blank(masked, i + 3, end);
				i = end + 3;
			}
			else if (source.charAt(i) == '"' || source.charAt(i) == '\'' || source.charAt(i) == '`') {
				String quote = String.valueOf(source.charAt(i));
				int close = closing(source, i + 1, quote, quote.equals("`"));
				if (close < 0) {
					// Aspa sem par na linha (por exemplo, dentro de uma regex): segue como caractere comum
					i++;
				}
				else {
					blank(masked, i + 1, close);
					i = close + 1;
				}
			}
			else {
				i++;
			}
		}
		return new String(masked);
	}

	// Posição da aspa que fecha, pulando as escapadas com "\"; -1 se não houver
	private static int closing(String source, int from, String quote, boolean multiline) {
		for (int i = from; i < source.length(); i++) {
			if (source.charAt(i) == '\\') {
				i++;
			}
			else if (source.startsWith(quote, i)) {
				return i;
			}
			else if (!multiline && source.charAt(i) == '\n') {
				return -1;
			}
		}
		return -1;
	}

	private static int endOr(int index, String source) {
		return index < 0 ? source.length() : index;
	}

	// As quebras de linha ficam
	private static void blank(char[] chars, int from, int to) {
		for (int i = from; i < to && i < chars.length; i++) {
			if (chars[i] != '\n') {
				chars[i] = ' ';
			}
		}
	}

}
