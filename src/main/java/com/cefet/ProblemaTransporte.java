package com.cefet;

import com.google.ortools.Loader;
import com.google.ortools.graph.MinCostFlow;

public class ProblemaTransporte {
    public static void main(String[] args) {
        // Carrega a biblioteca do OR-Tools
        Loader.loadNativeLibraries();
        MinCostFlow minCostFlow = new MinCostFlow();

        // Matriz de Custos: Linhas = Fábricas (F1, F2, F3), Colunas = Depósitos (D1, D2, D3, D4)
        int[][] custos = {
            {10, 5, 12, 4},
            {2, 0, 1, 9},
            {13, 11, 14, 6}
        };

        int numFabricas = 3;
        int numDepositos = 4;
        // Capacidade dos arcos (como a oferta máxima é 110, 1000 é mais que suficiente)
        long capacidadeInfinita = 1000; 

        // Adicionando Arcos: (Origem, Destino, Capacidade, Custo Unitário)
        // Os nós de 0 a 2 são as Fábricas. Os nós de 3 a 6 são os Depósitos.
        for (int i = 0; i < numFabricas; i++) {
            for (int j = 0; j < numDepositos; j++) {
                minCostFlow.addArcWithCapacityAndUnitCost(i, j + numFabricas, capacidadeInfinita, custos[i][j]);
            }
        }

        // Definindo Ofertas (+) para as Fábricas
        minCostFlow.setNodeSupply(0, 40);  // F1
        minCostFlow.setNodeSupply(1, 80);  // F2
        minCostFlow.setNodeSupply(2, 110); // F3
        
        // Definindo Demandas (-) para os Depósitos
        minCostFlow.setNodeSupply(3, -20);  // D1
        minCostFlow.setNodeSupply(4, -30);  // D2
        minCostFlow.setNodeSupply(5, -100); // D3
        minCostFlow.setNodeSupply(6, -80);  // D4

        // Executa o solucionador
        if (minCostFlow.solve() == MinCostFlow.Status.OPTIMAL) {
            System.out.println("SOLUÇÃO ÓTIMA - PROBLEMA DO TRANSPORTE");
            System.out.println("Custo Total Mínimo: " + minCostFlow.getOptimalCost());
            System.out.println("\nPlano de Distribuição:");
            
            for (int i = 0; i < minCostFlow.getNumArcs(); i++) {
                long fluxo = minCostFlow.getFlow(i);
                if (fluxo > 0) {
                    int origem = minCostFlow.getTail(i) + 1; // Ajuste para exibir 1, 2, 3...
                    int destino = minCostFlow.getHead(i) - numFabricas + 1;
                    long custoDaRota = fluxo * minCostFlow.getUnitCost(i);
                    System.out.println("Fábrica " + origem + " -> Depósito " + destino + 
                                       " | Quantidade: " + fluxo + 
                                       " | Custo da Rota: " + custoDaRota);
                }
            }
        } else {
            System.out.println("Não foi encontrada solução ótima.");
        }
    }
}