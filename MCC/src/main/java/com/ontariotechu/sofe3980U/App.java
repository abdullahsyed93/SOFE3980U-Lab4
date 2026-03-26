package com.ontariotechu.sofe3980U;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class App {

    public static void main(String[] args) {
        try {
            CSVReader reader = new CSVReader(new FileReader("model.csv"));
            List<String[]> rows = reader.readAll();
            reader.close();
            rows.remove(0);

            int n = rows.size();
            int numClasses = 5;

            // confMatrix[predictedClass][actualClass]
            int[][] confMatrix = new int[numClasses + 1][numClasses + 1];

            double ce = 0;

            for (String[] row : rows) {
                int actualClass = Integer.parseInt(row[0].trim());

                double[] probs = new double[numClasses + 1];
                for (int j = 1; j <= numClasses; j++) {
                    probs[j] = Float.parseFloat(row[j].trim());
                }

                // Cross entropy: log of probability of actual class
                ce += Math.log(probs[actualClass]);

                // Predicted class = index of highest probability
                int predictedClass = 1;
                for (int j = 2; j <= numClasses; j++) {
                    if (probs[j] > probs[predictedClass]) {
                        predictedClass = j;
                    }
                }

                confMatrix[predictedClass][actualClass]++;
            }

            ce = -ce / n;

            System.out.println("CE =" + (float) ce);
            System.out.println("Confusion matrix");

            System.out.print("\t\t");
            for (int j = 1; j <= numClasses; j++) {
                System.out.print("\ty=" + j + "\t");
            }
            System.out.println();

            for (int i = 1; i <= numClasses; i++) {
                System.out.print("\ty^=" + i + "\t");
                for (int j = 1; j <= numClasses; j++) {
                    System.out.print(confMatrix[i][j] + "\t");
                }
                System.out.println();
            }

        } catch (IOException | CsvException e) {
            e.printStackTrace();
        }
    }
}