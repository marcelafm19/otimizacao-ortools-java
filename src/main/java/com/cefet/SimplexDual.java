package com.cefet;

import com.google.ortools.Loader;
import com.google.ortools.linearsolver.MPConstraint;
import com.google.ortools.linearsolver.MPObjective;
import com.google.ortools.linearsolver.MPSolver;
import com.google.ortools.linearsolver.MPVariable;

public class SimplexDual {
    public static void main(String[] args) {
        // 1. Carrega as bibliotecas nativas
        Loader.loadNativeLibraries();

        // 2. Cria o solver utilizando o GLOP (Linear Programming)
        MPSolver solver = MPSolver.createSolver("GLOP");
        if (solver == null) {
            System.out.println("Não foi possível inicializar o solver GLOP.");
            return;
        }

        // 3. Definição das Variáveis Contínuas (x1 e x2 >= 0)
        double infinity = java.lang.Double.POSITIVE_INFINITY;
        MPVariable x1 = solver.makeNumVar(0.0, infinity, "x1");
        MPVariable x2 = solver.makeNumVar(0.0, infinity, "x2");

        // 4. Restrição 1: x1 + x2 >= 2
        MPConstraint c0 = solver.makeConstraint(2.0, infinity, "c0");
        c0.setCoefficient(x1, 1);
        c0.setCoefficient(x2, 1);

        // 5. Restrição 2: 2*x1 + x2 >= 3
        MPConstraint c1 = solver.makeConstraint(3.0, infinity, "c1");
        c1.setCoefficient(x1, 2);
        c1.setCoefficient(x2, 1);

        // 6. Função Objetivo: Minimizar 3*x1 + 2*x2
        MPObjective objective = solver.objective();
        objective.setCoefficient(x1, 3);
        objective.setCoefficient(x2, 2);
        objective.setMinimization();

        // 7. Resolve o problema
        MPSolver.ResultStatus resultStatus = solver.solve();

        // 8. Imprime os Resultados do Primal e as Informações do DUAL
        if (resultStatus == MPSolver.ResultStatus.OPTIMAL) {
            System.out.println("\nSOLUÇÃO PRIMAL");
            System.out.println("\nValor ótimo da Função Objetivo (Z) = " + objective.value());
            System.out.println("\nx1 = " + x1.solutionValue());
            System.out.println("\nx2 = " + x2.solutionValue());
            
            System.out.println("\nANÁLISE DUAL");
            // Extraindo o Preço-Sombra (Dual Value) das restrições
            System.out.println("\nValor Dual da Restrição 1 (Preço-Sombra): " + c0.dualValue());
            System.out.println("\nValor Dual da Restrição 2 (Preço-Sombra): " + c1.dualValue());
            
            // Extraindo os Custos Reduzidos das variáveis
            System.out.println("\nCusto Reduzido de x1: " + x1.reducedCost());
            System.out.println("\nCusto Reduzido de x2: " + x2.reducedCost());

        } else {
            System.out.println("O problema não possui solução ótima.");
        }
    }
}