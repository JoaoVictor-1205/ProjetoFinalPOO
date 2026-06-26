package util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class FileUtil {
    private FileUtil() {
    }

    public static List<String> lerLinhas(String caminhoArquivo) throws IOException {
        Path caminho = Paths.get(caminhoArquivo);

        if (!Files.exists(caminho)) {
            return new ArrayList<>();
        }

        return Files.readAllLines(caminho, StandardCharsets.UTF_8);
    }

    public static void salvarLinhas(String caminhoArquivo, List<String> linhas) throws IOException {
        Path caminho = Paths.get(caminhoArquivo);
        Path pasta = caminho.getParent();

        if (pasta != null) {
            Files.createDirectories(pasta);
        }

        Files.write(
                caminho,
                linhas,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }

    public static String juntarCampos(String... campos) {
        List<String> camposEscapados = new ArrayList<>();

        for (String campo : campos) {
            camposEscapados.add(escapar(campo));
        }

        return String.join(";", camposEscapados);
    }

    public static List<String> separarCampos(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder campoAtual = new StringBuilder();
        boolean escapando = false;

        for (int i = 0; i < linha.length(); i++) {
            char caractere = linha.charAt(i);

            if (escapando) {
                campoAtual.append(converterEscape(caractere));
                escapando = false;
            } else if (caractere == '\\') {
                escapando = true;
            } else if (caractere == ';') {
                campos.add(campoAtual.toString());
                campoAtual.setLength(0);
            } else {
                campoAtual.append(caractere);
            }
        }

        if (escapando) {
            campoAtual.append('\\');
        }

        campos.add(campoAtual.toString());
        return campos;
    }

    private static String escapar(String valor) {
        if (valor == null) {
            return "";
        }

        return valor
                .replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private static char converterEscape(char caractere) {
        switch (caractere) {
            case 'n':
                return '\n';
            case 'r':
                return '\r';
            case ';':
                return ';';
            case '\\':
                return '\\';
            default:
                return caractere;
        }
    }
}
