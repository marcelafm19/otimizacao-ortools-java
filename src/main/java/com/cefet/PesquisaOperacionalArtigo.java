package com.cefet;

import com.google.ortools.Loader;
import com.google.ortools.linearsolver.MPConstraint;
import com.google.ortools.linearsolver.MPObjective;
import com.google.ortools.linearsolver.MPSolver;
import com.google.ortools.linearsolver.MPVariable;

public class PesquisaOperacionalArtigo {

    public static void main(String[] args) {
        // Carrega as bibliotecas nativas do OR-Tools (Obrigatório em Java)
        Loader.loadNativeLibraries();

        resolverProblemaTransporte();
          
        resolverProblemaProducao();
    }

    private static void resolverProblemaTransporte() {
        System.out.println("\nPROBLEMA 1: TRANSPORTE");
        
        // Instancia o solver usando o GLOP 
        MPSolver solver = MPSolver.createSolver("GLOP");
        if (solver == null) {
            System.out.println("Não foi possível criar o solver GLOP.");
            return;
        }

        int numFontes = 10;
        int numDestinos = 4;

        // Capacidades dos canteiros e demandas dos locais
        double[] capacidades = {540, 540, 540, 540, 540, 540, 540, 540, 540, 540};
        double[] demandas = {2500, 1000, 1000, 900};
        
        // Custos para cada um dos 4 destinos (iguais para todas as fontes)
        double[] custos = {0.05, 0.20, 0.25, 0.40};

        // Variáveis de decisão representadas na matriz x[i][j], 
        MPVariable[][] x = new MPVariable[numFontes][numDestinos];
        for (int i = 0; i < numFontes; i++) {
            for (int j = 0; j < numDestinos; j++) {
                // (i+1) e (j+1) garantem que a contagem comece do 1 (ex: x11 em vez de x00)
                String nomeVariavel = "x" + (i + 1) + (j + 1);
                x[i][j] = solver.makeNumVar(0.0, Double.POSITIVE_INFINITY, nomeVariavel);
            }
        }

        // Restrições de Capacidade (Oferta de cada canteiro)
        for (int i = 0; i < numFontes; i++) {
            MPConstraint constraint = solver.makeConstraint(0.0, capacidades[i], "capacidade_" + i);
            for (int j = 0; j < numDestinos; j++) {
                constraint.setCoefficient(x[i][j], 1.0);
            }
        }

        // Restrições de Demanda (O que cada destino precisa receber)
        for (int j = 0; j < numDestinos; j++) {
            MPConstraint constraint = solver.makeConstraint(demandas[j], demandas[j], "demanda_" + j);
            for (int i = 0; i < numFontes; i++) {
                constraint.setCoefficient(x[i][j], 1.0);
            }
        }

        // Função Objetivo: Minimizar custos de transporte
        MPObjective objetivo = solver.objective();
        for (int i = 0; i < numFontes; i++) {
            for (int j = 0; j < numDestinos; j++) {
                objetivo.setCoefficient(x[i][j], custos[j]);
            }
        }
        objetivo.setMinimization();

        // Resolve o problema
        MPSolver.ResultStatus status = solver.solve();

        if (status == MPSolver.ResultStatus.OPTIMAL) {
            System.out.printf("\nCusto Mínimo de Transporte: R$ %.2f\n", objetivo.value());
            System.out.println("\nSolução Ótima (Variáveis de Decisão):");
            
            for (int i = 0; i < numFontes; i++) {
                for (int j = 0; j < numDestinos; j++) {
                    if (x[i][j].solutionValue() > 0) {
                        System.out.printf("%s = %.0f kg\n", x[i][j].name(), x[i][j].solutionValue());
                    }
                }
            }
        } else {
            System.out.println("Não foi encontrada uma solução ótima.");
        }
    }

    private static void resolverProblemaProducao() {
        System.out.println("\nPROBLEMA 2: PRODUÇÃO AGRÍCOLA");
        
        MPSolver solver = MPSolver.createSolver("GLOP");
        if (solver == null) {
            System.out.println("Não foi possível criar o solver GLOP.");
            return;
        }

        // Variáveis de decisão nomeadas exatamente como no artigo
        MPVariable x1 = solver.makeNumVar(2600.0, Double.POSITIVE_INFINITY, "x1");
        MPVariable x2 = solver.makeNumVar(1600.0, Double.POSITIVE_INFINITY, "x2");
        MPVariable x3 = solver.makeNumVar(500.0, Double.POSITIVE_INFINITY, "x3");
        MPVariable x4 = solver.makeNumVar(700.0, Double.POSITIVE_INFINITY, "x4");

        // Restrição de área cultivável total (máximo de 12.000 m²)
        MPConstraint restArea = solver.makeConstraint(0.0, 12000.0, "AreaTotal");
        restArea.setCoefficient(x1, 1.0);
        restArea.setCoefficient(x2, 1.0);
        restArea.setCoefficient(x3, 1.0);
        restArea.setCoefficient(x4, 1.0);

        // Restrição de armazenamento (máximo de 5400 kg) baseada na produtividade de cada cultura
        MPConstraint restArmazenamento = solver.makeConstraint(0.0, 5400.0, "Armazenamento");
        restArmazenamento.setCoefficient(x1, 0.15);
        restArmazenamento.setCoefficient(x2, 0.10);
        restArmazenamento.setCoefficient(x3, 0.28);
        restArmazenamento.setCoefficient(x4, 0.11);

        // Função Objetivo: Maximizar o lucro
        MPObjective objetivo = solver.objective();
        objetivo.setCoefficient(x1, 0.165);
        objetivo.setCoefficient(x2, 0.095);
        objetivo.setCoefficient(x3, 0.238);
        objetivo.setCoefficient(x4, 0.0825);
        objetivo.setMaximization();

        // Resolve o problema
        MPSolver.ResultStatus status = solver.solve();

        if (status == MPSolver.ResultStatus.OPTIMAL) {
            System.out.printf("\nLucro Máximo de Produção: R$ %.2f\n", objetivo.value());
            System.out.println("\nSolução Ótima (Variáveis de Decisão):");
            System.out.printf("%s (Alface)    = %.0f m²\n", x1.name(), x1.solutionValue());
            System.out.printf("%s (Tomate)    = %.0f m²\n", x2.name(), x2.solutionValue());
            System.out.printf("%s (Tomatinho) = %.0f m²\n", x3.name(), x3.solutionValue());
            System.out.printf("%s (Pimentão)  = %.0f m²\n", x4.name(), x4.solutionValue());
        } else {
            System.out.println("Não foi encontrada uma solução ótima.");
        }
    }
}