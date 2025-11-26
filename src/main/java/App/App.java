package App;
import App.dao.AlunoDAO;
import App.model.Aluno;
import App.dao.LivroDAO;
import App.model.Livro;
import App.model.Emprestimo;
import App.dao.EmprestimoDAO;
import java.time.LocalDate;
import java.util.Scanner;

public class App {
    private static final Scanner sc = new Scanner(System.in);
    private static final AlunoDAO alunoDAO = new AlunoDAO();

    public static void main(String[] args) {
        int opcao;
        do {
            System.out.println("\n---- Sistema de Biblioteca ----");
            System.out.println("1. Cadastrar aluno");
            System.out.println("2. Cadastrar Livro");
            System.out.println("3. Realizar Emprestimo");
            System.out.println("4. Realizar Devolução");
            System.out.println("5. Listar alunos");
            System.out.println("6. Listar livros");
            System.out.println("7. Listar emprestimos");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");
            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao) {
                case 1 -> cadastrarAluno();
                case 2 -> cadastrarLivro();
                case 3 -> realizarEmprestimo();
                case 4 -> realizarDevolucao();
                case 5 -> listarAlunos();
                case 6 -> listarLivros();
                case 7 -> listarEmprestimos();
                case 0 -> System.out.println("Encerrando...");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private static void cadastrarAluno() {
        System.out.print("Nome: ");
        String nome = sc.nextLine();
        System.out.print("Matrícula: ");
        String matricula = sc.nextLine();
        System.out.print("Data de nascimento (AAAA-MM-DD): ");
        String data = sc.nextLine();

        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setMatricula(matricula);
        aluno.setDataNascimento(LocalDate.parse(data));

        alunoDAO.insert(aluno);
        System.out.println("Aluno cadastrado com sucesso!");
    }

    private static void cadastrarLivro() {
        System.out.print("Título: ");
        String titulo = sc.nextLine();
        System.out.print("Autor: ");
        String autor = sc.nextLine();
        System.out.print("Ano de publicação: ");
        int ano = sc.nextInt();
        System.out.print("Quantidade em estoque: ");
        int quantidade = sc.nextInt();
        sc.nextLine();

        Livro livro = new Livro(0, titulo, autor, ano, quantidade);
        new LivroDAO().insert(livro);
        System.out.println("Livro cadastrado com sucesso!");
    }

    private static void listarAlunos() {
        alunoDAO.listar().forEach(aluno ->
                System.out.println(aluno.getId() + " - " + aluno.getNome())
        );
    }

    private static void listarLivros() {
        new LivroDAO().list().forEach(livro ->
                System.out.printf("%d - %s (Estoque: %d)\n",
                        livro.getId(), livro.getTitulo(), livro.getQuantidadeEstoque())
        );
    }

    private static void realizarEmprestimo() {
        System.out.print("ID do aluno: ");
        int idAluno = sc.nextInt();
        System.out.print("ID do livro: ");
        int idLivro = sc.nextInt();
        sc.nextLine();

        Aluno aluno = new AlunoDAO().findById(idAluno);
        Livro livro = new LivroDAO().findById(idLivro);

        if (aluno == null || livro == null) {
            System.out.println("Aluno ou livro não encontrado.");
            return;
        }

        if (livro.getQuantidadeEstoque() <= 0) {
            System.out.println("Livro indisponível no estoque.");
            return;
        }

        Emprestimo emprestimo = new Emprestimo(0, aluno, livro, LocalDate.now(), null);
        new EmprestimoDAO().insert(emprestimo);

        livro.setQuantidadeEstoque(livro.getQuantidadeEstoque() - 1);
        new LivroDAO().update(livro);

        System.out.println("Empréstimo realizado com sucesso.");
    }

    private static void realizarDevolucao() {
        System.out.print("ID do empréstimo: ");
        int idEmprestimo = sc.nextInt();
        sc.nextLine();

        EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
        Emprestimo emprestimo = emprestimoDAO.findById(idEmprestimo);

        if (emprestimo == null) {
            System.out.println("Empréstimo não encontrado.");
            return;
        }

        if (emprestimo.getDataDevolucao() != null) {
            System.out.println("Este empréstimo já foi devolvido.");
            return;
        }

        emprestimo.setDataDevolucao(LocalDate.now());
        emprestimoDAO.update(emprestimo);

        Livro livro = emprestimo.getLivro();
        livro.setQuantidadeEstoque(livro.getQuantidadeEstoque() + 1);
        new LivroDAO().update(livro);

        System.out.println("Livro devolvido com sucesso.");
    }

    private static void listarEmprestimos() {
        new EmprestimoDAO().list().forEach(emp -> {
            System.out.printf("Empréstimo #%d | Aluno: %s | Livro: %s | Empréstimo: %s | Devolução: %s\n",
                    emp.getId(), emp.getAluno().getNome(), emp.getLivro().getTitulo(),
                    emp.getDataEmprestimo(), emp.getDataDevolucao() != null ? emp.getDataDevolucao() : "Pendente");
        });
    }

}

