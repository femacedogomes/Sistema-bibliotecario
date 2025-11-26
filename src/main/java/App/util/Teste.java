package App.util;

import java.sql.Connection;

public class Teste {
    public static void main(String[] args) {
        try (Connection conn = Conexao.getConnection()) {
            System.out.println("Conexão bem-sucedida!");
        } catch (Exception e) {
            System.err.println("Erro na conexão: " + e.getMessage());
        }
    }
}
