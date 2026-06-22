package com.cefet;

import com.google.ortools.Loader;
import com.google.ortools.linearsolver.MPConstraint;
import com.google.ortools.linearsolver.MPObjective;
import com.google.ortools.linearsolver.MPSolver;
import com.google.ortools.linearsolver.MPVariable;

public class SolucaoPLI {
    public static void main(String[] args) {
        // 1. Carrega as bibliotecas nativas do OR-Tools
        Loader.loadNativeLibraries();

        // 2. Cria o solver utilizando o SCIP (específico para programação inteira)
        MPSolver solver = MPSolver.createSolver("SCIP");
        if (solver == null) {
            System.out.println("Não foi possível inicializar o solver SCIP.");
            return;
        }

        // 3. Definição das Variáveis Inteiras (x e y >= 0)
        // O método makeIntVar é o que garante que a variável não será fracionária
        double infinity = java.lang.Double.POSITIVE_INFINITY;
        MPVariable x = solver.makeIntVar(0.0, infinity, "x");
        MPVariable y = solver.makeIntVar(0.0, infinity, "y");

        // 4. Definição das Restrições
        // Restrição 1: x + 2y <= 14
        MPConstraint c0 = solver.makeConstraint(-infinity, 14.0, "c0");
        c0.setCoefficient(x, 1);
        c0.setCoefficient(y, 2);

        // Restrição 2: 3x - y >= 0
        MPConstraint c1 = solver.makeConstraint(0.0, infinity, "c1");
        c1.setCoefficient(x, 3);
        c1.setCoefficient(y, -1);

        // Restrição 3: x - y <= 2
        MPConstraint c2 = solver.makeConstraint(-infinity, 2.0, "c2");
        c2.setCoefficient(x, 1);
        c2.setCoefficient(y, -1);

        // 5. Função Objetivo: Maximizar 3x + 4y
        MPObjective objective = solver.objective();
        objective.setCoefficient(x, 3);
        objective.setCoefficient(y, 4);
        objective.setMaximization();

        // 6. Resolve o problema
        MPSolver.ResultStatus resultStatus = solver.solve();

        // 7. Imprime os resultados
        if (resultStatus == MPSolver.ResultStatus.OPTIMAL) {
            System.out.println("\nSolução Ótima Encontrada!");
            System.out.println("\nValor da Função Objetivo (Z) = " + objective.value());
            System.out.println("\nValor de x = " + x.solutionValue());
            System.out.println("\nValor de y = " + y.solutionValue());
        } else {
            System.out.println("O problema não possui solução ótima.");
        }
    }
}