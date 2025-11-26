package App.dao;

import App.model.Aluno;
import App.model.Emprestimo;
import App.model.Livro;
import App.util.Conexao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final LivroDAO livroDAO = new LivroDAO();

    public void insert(Emprestimo emprestimo) {
        String sql = "INSERT INTO Emprestimos (id_aluno, id_livro, data_emprestimo, data_devolucao) VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, emprestimo.getAluno().getId());
            stmt.setInt(2, emprestimo.getLivro().getId());
            stmt.setDate(3, Date.valueOf(emprestimo.getDataEmprestimo()));
            if (emprestimo.getDataDevolucao() != null) {
                stmt.setDate(4, Date.valueOf(emprestimo.getDataDevolucao()));
            } else {
                stmt.setNull(4, Types.DATE);
            }
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                emprestimo.setId(rs.getInt(1));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public List<Emprestimo> list() {
        List<Emprestimo> emprestimos = new ArrayList<>();
        String sql = "SELECT * FROM Emprestimos";

        try (Connection conn = Conexao.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Aluno aluno = alunoDAO.findById(rs.getInt("id_aluno"));
                Livro livro = livroDAO.findById(rs.getInt("id_livro"));

                Date dataDevolucaoSql = rs.getDate("data_devolucao");
                LocalDate dataDevolucao = dataDevolucaoSql != null ? dataDevolucaoSql.toLocalDate() : null;

                Emprestimo emprestimo = new Emprestimo(
                        rs.getInt("id_emprestimo"),
                        aluno,
                        livro,
                        rs.getDate("data_emprestimo").toLocalDate(),
                        dataDevolucao
                );

                emprestimos.add(emprestimo);
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }

        return emprestimos;
    }

    public Emprestimo findById(int id) {
        String sql = "SELECT * FROM Emprestimos WHERE id_emprestimo = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Aluno aluno = alunoDAO.findById(rs.getInt("id_aluno"));
                Livro livro = livroDAO.findById(rs.getInt("id_livro"));
                LocalDate dataEmprestimo = rs.getDate("data_emprestimo").toLocalDate();
                Date dataDev = rs.getDate("data_devolucao");

                return new Emprestimo(
                        id,
                        aluno,
                        livro,
                        dataEmprestimo,
                        dataDev != null ? dataDev.toLocalDate() : null
                );
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        return null;
    }

    public void update(Emprestimo emprestimo) {
        String sql = "UPDATE Emprestimos SET data_devolucao = ? WHERE id_emprestimo = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (emprestimo.getDataDevolucao() != null) {
                stmt.setDate(1, Date.valueOf(emprestimo.getDataDevolucao()));
            } else {
                stmt.setNull(1, Types.DATE);
            }
            stmt.setInt(2, emprestimo.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }}
