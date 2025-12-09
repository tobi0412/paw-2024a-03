package ar.edu.itba.paw.models;

public final class SQLEscape {

    private SQLEscape() {
        throw new AssertionError("Utility class - do not instantiate");
    }

    public static String escapeSql(String input) {
        if (input == null) {
            return null;
        }

        StringBuilder escapedString = new StringBuilder(input.length() * 2);

        for (char c : input.toCharArray()) {
            switch (c) {
                case '\'':
                    escapedString.append("''"); // Reemplaza una comilla simple por dos comillas simples
                    break;
                case '\"':
                    escapedString.append("\\\""); // Reemplaza una comilla doble por una barra invertida seguida de una
                                                  // comilla doble
                    break;
                case '\\':
                    escapedString.append("\\\\"); // Reemplaza una barra invertida por dos barras invertidas
                    break;
                case '\0':
                    escapedString.append("\\0"); // Reemplaza un carácter nulo por una barra invertida seguida de un
                                                 // cero
                    break;
                case '\n':
                    escapedString.append("\\n"); // Reemplaza una nueva línea por una barra invertida seguida de una 'n'
                    break;
                case '\r':
                    escapedString.append("\\r"); // Reemplaza un retorno de carro por una barra invertida seguida de una
                                                 // 'r'
                    break;
                case '\b':
                    escapedString.append("\\b"); // Reemplaza un retroceso por una barra invertida seguida de una 'b'
                    break;
                case '\t':
                    escapedString.append("\\t"); // Reemplaza una tabulación por una barra invertida seguida de una 't'
                    break;
                case '\u001A':
                    escapedString.append("\\Z"); // Reemplaza un carácter de sustitución (EOF) por una barra invertida
                                                 // seguida de una 'Z'
                    break;
                default:
                    escapedString.append(c);
            }
        }

        return escapedString.toString();
    }

    /**
     * Escapes special characters used in SQL LIKE patterns.
     * This method escapes % and _ characters which are wildcards in LIKE clauses.
     * 
     * @param input the string to escape
     * @return the escaped string safe for use in LIKE patterns
     */
    public static String escapeLikePattern(String input) {
        if (input == null) {
            return null;
        }

        // Escape LIKE wildcards: % and _
        // We use backslash as the escape character
        return input.replace("\\", "\\\\") // Escape backslash first
                .replace("%", "\\%") // Escape percent
                .replace("_", "\\_"); // Escape underscore
    }
}
