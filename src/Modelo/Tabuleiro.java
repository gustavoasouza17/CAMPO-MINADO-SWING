package Modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class Tabuleiro implements CampoObservador {

    private final int qtdLinhas;
    private final int qtdColunas;
    private final int qtdMinas;


    public void paraCada (Consumer<Campo> funcao){
        campos.forEach(funcao);
    }
    public int getQtdLinhas() {
        return qtdLinhas;
    }

    public int getQtdColunas() {
        return qtdColunas;
    }

    private List<Campo> campos = new ArrayList<>();
    private List<Consumer<ResultadoEvento>> observadores = new ArrayList<>();

    public void registrarObservador (Consumer<ResultadoEvento> observador){
        observadores.add(observador);
    }

    public void notificarObservadores (Boolean resultado){
        observadores.stream().forEach(o -> o.accept(new ResultadoEvento(resultado)));
    }

    public Tabuleiro(int qtdLinhas, int qtdColunas, int qtdMinas) {
        this.qtdLinhas = qtdLinhas;
        this.qtdColunas = qtdColunas;
        this.qtdMinas = qtdMinas;

        gerarCampos();
        associarVizinhos();
        sortearMinas();
    }

    private void gerarCampos() {
        for (int linha = 0; linha < qtdLinhas; linha++){
            for (int coluna = 0; coluna < qtdColunas; coluna++){
                Campo campo = new Campo(linha, coluna);
                campo.registrarObservador(this);
                campos.add(campo);
            }
        }

    }

    private void associarVizinhos() {
        for (Campo c1: campos){
            for (Campo c2: campos){
                c1.addVizinho(c2);
            }
        }
    }

    private void sortearMinas() {
        long minasArmadas = 0;
        Predicate<Campo> minado = c-> c.isMinado();

        do {
            int qtdAleatoria = (int) (Math.random() * campos.size());
            campos.get(qtdAleatoria).minar();
            minasArmadas = campos.stream().filter(minado).count();
        } while (minasArmadas < qtdMinas);
    }

    public boolean objetivoAlcançado () {
        return campos.stream().allMatch(c -> c.objetivoAlcancado());
    }

    public void reiniciarJogo () {
        campos.stream().forEach(c -> c.reiniciar());
        sortearMinas();
    }

    public void abrir(int linha, int coluna) {
        campos.parallelStream()
                .filter(c -> c.getLinha() == linha && c.getColuna() == coluna)
                .findFirst()
                .ifPresent(c -> c.abrir());

    }

    private void mostrarMinas (){
        campos.stream()
                .filter(c -> c.isMinado())
                .filter(c -> !c.isMarcado())
                .forEach(c -> c.setAberto(true));
    }

    public void alternarMarcacao(int linha, int coluna) {
        campos.parallelStream()
                .filter(c -> c.getLinha() == linha && c.getColuna() == coluna)
                .findFirst()
                .ifPresent(c -> c.alternarMarcacao());
    }

    @Override
    public void eventoOcorreu(Campo c, CampoEvento evento) {
        if (evento == CampoEvento.EXPLODIR){
            mostrarMinas();
            notificarObservadores(false);
        } else if (objetivoAlcançado()) {
            notificarObservadores(true);
        }
    }
}
