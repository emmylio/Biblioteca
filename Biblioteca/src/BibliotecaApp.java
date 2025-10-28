import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BibliotecaApp {


    static class Endereco {
        String rua;
        String numero;
        String cidade;
        String estado;
        String cep;

        Endereco(String rua, String numero, String cidade, String estado, String cep) {
            this.rua = rua; this.numero = numero; this.cidade = cidade; this.estado = estado; this.cep = cep;
        }

        @Override
        public String toString() {
            return rua + ", " + numero + " - " + cidade + "/" + estado + " (" + cep + ")";
        }
    }

    static class Aluno {
        String ra;
        String nome;
        String curso;
        String telefone;
        String email;
        Endereco endereco;

        Aluno(String ra, String nome, String curso, String telefone, String email, Endereco endereco) {
            this.ra = ra; this.nome = nome; this.curso = curso; this.telefone = telefone; this.email = email; this.endereco = endereco;
        }

        @Override
        public String toString() {
            return String.format("%s - %s (%s)", ra, nome, curso);
        }
    }

    static class Editora {
        String nome;
        String cnpj; // opcional

        Editora(String nome, String cnpj) { this.nome = nome; this.cnpj = cnpj; }

        @Override
        public String toString() { return nome; }
    }


    static class Unidade {
        String cnpj;
        String nome;
        Endereco endereco;
        String responsavel;

        Unidade(String cnpj, String nome, Endereco endereco, String responsavel) {
            this.cnpj = cnpj; this.nome = nome; this.endereco = endereco; this.responsavel = responsavel;
        }

        @Override
        public String toString() {
            return nome + " (Responsável: " + responsavel + ")";
        }
    }


    static class Livro {
        String titulo;
        String autor;
        int ano;
        String isbn;
        String categoria;
        int exemplaresDisponiveis;
        Editora editora;

        Livro(String titulo, String autor, int ano, String isbn, String categoria, int exemplaresDisponiveis, Editora editora) {
            this.titulo = titulo; this.autor = autor; this.ano = ano; this.isbn = isbn; this.categoria = categoria;
            this.exemplaresDisponiveis = exemplaresDisponiveis; this.editora = editora;
        }

        boolean temExemplar() { return exemplaresDisponiveis > 0; }

        boolean retirarExemplar() {
            if (exemplaresDisponiveis <= 0) return false;
            exemplaresDisponiveis--; return true;
        }

        void devolverExemplar() { exemplaresDisponiveis++; }

        @Override
        public String toString() {
            return String.format("%s - %s (%d) [%s] - %d disp.", titulo, autor, ano, categoria, exemplaresDisponiveis);
        }
    }


    static class Funcionario {
        String id;
        String nome;

        Funcionario(String id, String nome) { this.id = id; this.nome = nome; }

        @Override
        public String toString() { return nome; }
    }


    static class Supervisor extends Funcionario {
        Supervisor(String id, String nome) { super(id, nome); }
        boolean autorizarRenovacaoEspecial(Aluno a, Emprestimo e) {
            // Regras simples: autoriza se o aluno não tiver mais de 2 atrasos registrados (exemplo)
            long atrasos = e.historicoAtrasos; // valor simulado do empréstimo
            boolean ok = atrasos <= 2;
            System.out.println("Supervisor " + nome + " avaliou renovação: " + (ok?"AUTORIZADA":"NEGADA") + " (atrasos="+atrasos+")");
            return ok;
        }
    }


    static class Requisicao {
        String id;
        Aluno aluno;
        List<Livro> livrosSolicitados;
        LocalDate dataEmprestimo;
        LocalDate dataPrevistaDevolucao;
        Funcionario atendente;
        boolean finalizada = false;

        Requisicao(String id, Aluno aluno, List<Livro> livrosSolicitados, LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao, Funcionario atendente) {
            this.id = id; this.aluno = aluno; this.livrosSolicitados = new ArrayList<>(livrosSolicitados);
            this.dataEmprestimo = dataEmprestimo; this.dataPrevistaDevolucao = dataPrevistaDevolucao; this.atendente = atendente;
        }

        @Override
        public String toString() {
            return String.format("Req[%s] %s -> %d livros (prev: %s)", id, aluno.ra, livrosSolicitados.size(), dataPrevistaDevolucao);
        }
    }


    static class Emprestimo {
        String id;
        Aluno aluno;
        List<Livro> livros;
        LocalDate dataEmprestimo;
        LocalDate dataPrevistaDevolucao;
        LocalDate dataDevolucao; // null até devolução
        Funcionario atendente;
        long historicoAtrasos = 0; // contador simples de atrasos (apenas para exemplo)

        Emprestimo(String id, Aluno aluno, List<Livro> livros, LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao, Funcionario atendente) {
            this.id = id; this.aluno = aluno; this.livros = new ArrayList<>(livros);
            this.dataEmprestimo = dataEmprestimo; this.dataPrevistaDevolucao = dataPrevistaDevolucao; this.atendente = atendente;
        }

        boolean estaAtrasado() {
            if (dataDevolucao == null) return LocalDate.now().isAfter(dataPrevistaDevolucao);
            return dataDevolucao.isAfter(dataPrevistaDevolucao);
        }

        long diasAtraso() {
            if (dataDevolucao == null) return ChronoUnit.DAYS.between(dataPrevistaDevolucao, LocalDate.now());
            return ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataDevolucao);
        }

        @Override
        public String toString() {
            return String.format("Emp[%s] %s -> %d livros (prev: %s)", id, aluno.ra, livros.size(), dataPrevistaDevolucao);
        }
    }



    static class Repositorios {

        List<Aluno> alunos = new ArrayList<>(); // ArrayList
        List<Livro> livros = new ArrayList<>(); // ArrayList
        List<Editora> editoras = new ArrayList<>();
        List<Unidade> unidades = new ArrayList<>();
        List<Funcionario> funcionarios = new ArrayList<>();


        Queue<Requisicao> filaAtendimento = new LinkedList<>();

        Stack<Livro> pilhaConferencia = new Stack<>();


        Map<String, List<Emprestimo>> emprestimosAtivos = new HashMap<>();

        Set<String> categorias = new HashSet<>();


        List<Emprestimo> historicoEmprestimos = new ArrayList<>();
    }

    static class BibliotecaService {
        Repositorios repo;
        int seqReq = 1;
        int seqEmp = 1;

        BibliotecaService(Repositorios repo) { this.repo = repo; }

        void cadastrarAluno(Aluno a) { repo.alunos.add(a); System.out.println("Aluno cadastrado: " + a); }
        void cadastrarEditora(Editora e) { repo.editoras.add(e); }
        void cadastrarUnidade(Unidade u) { repo.unidades.add(u); }
        void cadastrarFuncionario(Funcionario f) { repo.funcionarios.add(f); }
        void cadastrarLivro(Livro l) { repo.livros.add(l); repo.categorias.add(l.categoria); }


        Requisicao criarRequisicao(Aluno aluno, List<Livro> livros, LocalDate dataEmprestimo, LocalDate dataPrevistaDevolucao, Funcionario atendente) {
            String id = String.format("R%04d", seqReq++);
            Requisicao r = new Requisicao(id, aluno, livros, dataEmprestimo, dataPrevistaDevolucao, atendente);
            repo.filaAtendimento.add(r);
            System.out.println("Requisição criada e enfileirada: " + r);
            return r;
        }


        Emprestimo processarProximaRequisicao() {
            Requisicao r = repo.filaAtendimento.poll();
            if (r == null) { System.out.println("Fila vazia."); return null; }
            System.out.println("Processando: " + r);


            List<Livro> livrosRetirados = new ArrayList<>();
            for (Livro l : r.livrosSolicitados) {
                if (l.temExemplar()) {
                    l.retirarExemplar();
                    livrosRetirados.add(l);
                } else {
                    System.out.println("Livro indisponível: " + l.titulo + " (ISBN: " + l.isbn + ")");
                }
            }

            if (livrosRetirados.isEmpty()) { System.out.println("Nenhum livro disponível para empréstimo nesta requisição."); return null; }


            String id = String.format("E%04d", seqEmp++);
            Emprestimo e = new Emprestimo(id, r.aluno, livrosRetirados, r.dataEmprestimo, r.dataPrevistaDevolucao, r.atendente);
            repo.emprestimosAtivos.computeIfAbsent(r.aluno.ra, k -> new ArrayList<>()).add(e);
            repo.historicoEmprestimos.add(e);
            r.finalizada = true;
            System.out.println("Empréstimo efetivado: " + e);
            return e;
        }


        void devolverLivros(Emprestimo e, List<Livro> livrosDevolvidos) {
            System.out.println("Registrando devolução para empréstimo: " + e.id + ", livros: " + livrosDevolvidos.size());
            for (Livro l : livrosDevolvidos) {
                repo.pilhaConferencia.push(l);
            }


            e.dataDevolucao = LocalDate.now();


            List<Emprestimo> lista = repo.emprestimosAtivos.getOrDefault(e.aluno.ra, new ArrayList<>());
            lista.remove(e);
            if (lista.isEmpty()) repo.emprestimosAtivos.remove(e.aluno.ra);


            if (e.estaAtrasado()) {
                long dias = e.diasAtraso();
                e.historicoAtrasos += Math.max(0, dias);
                System.out.println("Empréstimo devolvido com atraso: " + dias + " dias.");
            }
        }


        void processarPilhaConferencia(int maxProcessar) {
            System.out.println("Processando pilha de conferência (até " + maxProcessar + " itens)");
            int cont = 0;
            while (!repo.pilhaConferencia.isEmpty() && cont < maxProcessar) {
                Livro l = repo.pilhaConferencia.pop();

                boolean aprovado = true; // simplificação
                if (aprovado) {
                    l.devolverExemplar();
                    System.out.println("Livro conferido e reinserido: " + l.titulo);
                } else {
                    System.out.println("Livro danificado - para manutenção: " + l.titulo);
                }
                cont++;
            }
        }


        List<Emprestimo> listarEmprestimosPorAluno(String ra) {
            return repo.emprestimosAtivos.getOrDefault(ra, Collections.emptyList());
        }

        void relatorioAtrasos() {
            System.out.println("Relatório de alunos com empréstimos atrasados:");
            for (Map.Entry<String, List<Emprestimo>> en : repo.emprestimosAtivos.entrySet()) {
                for (Emprestimo e : en.getValue()) {
                    if (e.estaAtrasado()) {
                        System.out.println(e + " - dias atraso: " + e.diasAtraso());
                    }
                }
            }
        }

        void relatorioTitulosMaisSolicitados(int topN) {
            // Contagem simples por título no histórico
            Map<String, Integer> contagem = new HashMap<>();
            for (Emprestimo e : repo.historicoEmprestimos) {
                for (Livro l : e.livros) { contagem.merge(l.titulo, 1, Integer::sum); }
            }
            List<Map.Entry<String,Integer>> list = new ArrayList<>(contagem.entrySet());
            list.sort((a,b)->b.getValue()-a.getValue());
            System.out.println("Top " + topN + " títulos mais solicitados:");
            for (int i=0;i<Math.min(topN,list.size());i++) {
                System.out.println((i+1)+". " + list.get(i).getKey() + " -> " + list.get(i).getValue());
            }
        }

        boolean renovarEmprestimo(Emprestimo e, Supervisor sup, int diasExtra) {
            // Regra padrão: não ultrapassa X dias sem autorização. Aqui simulamos autorização especial.
            System.out.println("Solicitando renovação especial para empréstimo " + e.id + " por " + diasExtra + " dias.");
            boolean autorizado = sup.autorizarRenovacaoEspecial(e.aluno, e);
            if (autorizado) {
                e.dataPrevistaDevolucao = e.dataPrevistaDevolucao.plusDays(diasExtra);
                System.out.println("Renovação aplicada. Nova data prevista: " + e.dataPrevistaDevolucao);
                return true;
            }
            return false;
        }
    }



    public static void main(String[] args) {
        System.out.println("--- Sistema de Bibliotecas - Demonstração ---");

        Repositorios repo = new Repositorios();
        BibliotecaService svc = new BibliotecaService(repo);

        // Cadastrar  editoras
        Editora ed1 = new Editora("Editora Alfa", "00.000.000/0001-01");
        Editora ed2 = new Editora("Editora Beta", "00.000.000/0001-02");
        svc.cadastrarEditora(ed1); svc.cadastrarEditora(ed2);

        // Cadastrar livros
        Livro l1 = new Livro("Algoritmos e Estruturas de Dados", "T. Cormen", 2009, "ISBN-A", "Computação", 3, ed1);
        Livro l2 = new Livro("Introdução a Banco de Dados", "R. Elmasri", 2011, "ISBN-B", "Computação", 2, ed1);
        Livro l3 = new Livro("Engenharia de Software", "I. Sommerville", 2016, "ISBN-C", "Engenharia", 1, ed2);
        svc.cadastrarLivro(l1); svc.cadastrarLivro(l2); svc.cadastrarLivro(l3);

        // Cadastrar unidades
        Unidade u1 = new Unidade("11.111.111/0001-11","Biblioteca Central", new Endereco("Av. Uni","100","Cidade","ST","11111-111"), "Mariana Silva");
        svc.cadastrarUnidade(u1);

        // Cadastrar funcionários e supervisor
        Funcionario f1 = new Funcionario("F001","Carlos");
        Supervisor sup = new Supervisor("S001","Dona Helena");
        svc.cadastrarFuncionario(f1); svc.cadastrarFuncionario(sup);

        // Cadastrar alunos
        Aluno a1 = new Aluno("20201234","João Silva","ADS","(11)99999-0000","joao@uni.edu", new Endereco("Rua A","12","Cidade","ST","22222-222"));
        Aluno a2 = new Aluno("20204321","Maria Souza","Engenharia","(11)98888-1111","maria@uni.edu", new Endereco("Rua B","22","Cidade","ST","33333-333"));
        svc.cadastrarAluno(a1); svc.cadastrarAluno(a2);

        // Simular requisições
        List<Livro> pedidos1 = Arrays.asList(l1, l2);
        List<Livro> pedidos2 = Arrays.asList(l3);

        Requisicao r1 = svc.criarRequisicao(a1, pedidos1, LocalDate.now(), LocalDate.now().plusDays(7), f1);
        Requisicao r2 = svc.criarRequisicao(a2, pedidos2, LocalDate.now(), LocalDate.now().plusDays(7), f1);

        // Processar fila
        Emprestimo e1 = svc.processarProximaRequisicao();
        Emprestimo e2 = svc.processarProximaRequisicao();

        // Mostrar mapa de empréstimos ativos
        System.out.println("Empréstimos ativos por RA: " + repo.emprestimosAtivos.keySet());


        if (e1 != null) {
            svc.devolverLivros(e1, e1.livros);
        }


        svc.processarPilhaConferencia(10);


        svc.relatorioTitulosMaisSolicitados(5);
        svc.relatorioAtrasos();


        if (e2 != null) {
            svc.renovarEmprestimo(e2, sup, 14);
        }


        System.out.println("Categorias no sistema: " + repo.categorias);

        System.out.println("--- Fim da Demonstração ---");
    }
}
