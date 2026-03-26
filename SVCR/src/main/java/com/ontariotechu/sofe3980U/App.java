package com.ontariotechu.sofe3980U;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class App {

    public static void main(String[] args) {
        String[] models = {"model_1.csv", "model_2.csv", "model_3.csv"};

        double[] mseVals  = new double[3];
        double[] maeVals  = new double[3];
        double[] mareVals = new double[3];

        for (int m = 0; m < models.length; m++) {
            try {
                CSVReader reader = new CSVReader(new FileReader(models[m]));
                List<String[]> rows = reader.readAll();
                reader.close();
                rows.remove(0);

                int n = rows.size();
                double mse = 0, mae = 0, mare = 0;
                double epsilon = 1e-10;

                for (String[] row : rows) {
                    double actual    = Float.parseFloat(row[0].trim());
                    double predicted = Float.parseFloat(row[1].trim());
                    double diff = actual - predicted;

                    mse  += diff * diff;
                    mae  += Math.abs(diff);
                    mare += Math.abs(diff) / (Math.abs(actual) + epsilon);
                }

                mse  /= n;
                mae  /= n;
                mare /= n;

                mseVals[m]  = mse;
                maeVals[m]  = mae;
                mareVals[m] = mare;

                System.out.println("for " + models[m]);
                System.out.println("\tMSE ="  + (float) mse);
                System.out.println("\tMAE ="  + (float) mae);
                System.out.println("\tMARE =" + (float) mare);

            } catch (IOException | CsvException e) {
                e.printStackTrace();
            }
        }

        int bestMSE = 0, bestMAE = 0, bestMARE = 0;
        for (int i = 1; i < 3; i++) {
            if (mseVals[i]  < mseVals[bestMSE])   bestMSE  = i;
            if (maeVals[i]  < maeVals[bestMAE])   bestMAE  = i;
            if (mareVals[i] < mareVals[bestMARE])  bestMARE = i;
        }

        System.out.println("According to MSE, The best model is "  + models[bestMSE]);
        System.out.println("According to MAE, The best model is "  + models[bestMAE]);
        System.out.println("According to MARE, The best model is " + models[bestMARE]);
    }
}