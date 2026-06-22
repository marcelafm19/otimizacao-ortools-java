package com.cefet;

import com.google.ortools.Loader;
import com.google.ortools.graph.LinearSumAssignment;

public class ProblemaDesignacao {
    public static void main(String[] args) {
        // Carrega a biblioteca do OR-Tools
        Loader.loadNativeLibraries();
        LinearSumAssignment assignment = new LinearSumAssignment();

        String[] nadadoras = {"Flor", "Gabriela", "Teresa", "Tieta"};
        String[] estilos = {"Livre", "Peito", "Borboleta", "Costas"};

        // Matriz de tempos em segundos
        int[][] tempos = {
            {54, 54, 51, 53}, // Flor
            {51, 57, 52, 52}, // Gabriela
            {50, 53, 54, 56}, // Teresa
            {56, 54, 55, 53}  // Tieta
        };

        // Adicionando Arcos e Custos ao Grafo Bipartido
        for (int i = 0; i < nadadoras.length; i++) {
            for (int j = 0; j < estilos.length; j++) {
                assignment.addArcWithCost(i, j, tempos[i][j]);
            }
        }

        // Executa o solucionador
        if (assignment.solve() == LinearSumAssignment.Status.OPTIMAL) {
            System.out.println("SOLUÇÃO ÓTIMA - PROBLEMA DA DESIGNAÇÃO");
            System.out.println("Tempo Total Mínimo da Equipe: " + assignment.getOptimalCost() + " segundos.");
            System.out.println("\nDesignação por Nadadora:");
            
            for (int i = 0; i < assignment.getNumNodes(); i++) {
                int tarefaAtribuida = assignment.getRightMate(i);
                System.out.println("- " + nadadoras[i] + " nadará o estilo " + 
                                   estilos[tarefaAtribuida] + 
                                   " (Tempo Individual: " + assignment.getAssignmentCost(i) + "s)");
            }
        } else {
            System.out.println("Não foi possível encontrar uma designação.");
        }
    }
}