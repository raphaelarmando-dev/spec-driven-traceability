package io.github.raphaelarmando.noisyboy.git;

// Reduz um código Java ou TypeScript ao que importa: sem comentários e sem espaços de formatação.
// Textos entre aspas ficam como estão. Na dúvida mantém a diferença, para não esconder uma mudança real.
final class SourceNormalizer {

	private SourceNormalizer() {
	}

	static boolean supports(String file) {
		return file.endsWith(".java") || file.endsWith(".ts") || file.endsWith(".tsx");
	}

	static String normalize(String source) {
		StringBuilder out = new StringBuilder(source.length());
		boolean space = false;
		int i = 0;
		while (i < source.length()) {
			char c = source.charAt(i);
			if (source.startsWith("//", i)) {
				int end = source.indexOf('\n', i);
				i = end < 0 ? source.length() : end;
				space = true;
			}
			else if (source.startsWith("/*", i)) {
				int end = source.indexOf("*/", i + 2);
				i = end < 0 ? source.length() : end + 2;
				space = true;
			}
			else if (Character.isWhitespace(c)) {
				i++;
				space = true;
			}
			else {
				// Um espaço só é mantido quando separa duas palavras ("int a" não é "inta")
				if (space && !out.isEmpty() && isWord(out.charAt(out.length() - 1)) && isWord(c)) {
					out.append(' ');
				}
				space = false;
				int end = c == '"' || c == '\'' || c == '`' ? endOfText(source, i) : i + 1;
				out.append(source, i, end);
				i = end;
			}
		}
		return out.toString();
	}

	private static boolean isWord(char c) {
		return Character.isJavaIdentifierPart(c);
	}

	// Posição logo depois do texto entre aspas que começa em start
	private static int endOfText(String source, int start) {
		if (source.startsWith("\"\"\"", start)) {
			int end = source.indexOf("\"\"\"", start + 3);
			return end < 0 ? source.length() : end + 3;
		}
		char quote = source.charAt(start);
		for (int i = start + 1; i < source.length(); i++) {
			char c = source.charAt(i);
			if (c == '\\') {
				i++;
			}
			else if (c == quote) {
				return i + 1;
			}
			else if (c == '\n' && quote != '`') {
				return i;
			}
		}
		return source.length();
	}

}
