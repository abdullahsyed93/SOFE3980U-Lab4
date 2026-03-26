package com.ontariotechu.sofe3980U;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class App {

    public static void main(String[] args) {
        String[] models = {"model_1.csv", "model_2.csv", "model_3.csv"};

        double[] bceVals    = new double[3];
        double[] accVals    = new double[3];
        double[] precVals   = new double[3];
        double[] recallVals = new double[3];
        double[] f1Vals     = new double[3];
        double[] aucVals    = new double[3];

        for (int m = 0; m < models.length; m++) {
            try {
                CSVReader reader = new CSVReader(new FileReader(models[m]));
                List<String[]> rows = reader.readAll();
                reader.close();
                rows.remove(0);

                int n = rows.size();
                int[] trueVals    = new int[n];
                double[] predVals = new double[n];

                double bce = 0;
                int TP = 0, FP = 0, TN = 0, FN = 0;
                int nPositive = 0, nNegative = 0;

                for (int i = 0; i < n; i++) {
                    trueVals[i] = Integer.parseInt(rows.get(i)[0].trim());
                    predVals[i] = Float.parseFloat(rows.get(i)[1].trim());

                    // BCE using -log base 10
                    if (trueVals[i] == 1) {
                        bce += -Math.log10(predVals[i]);
                    } else {
                        bce += -Math.log10(1 - predVals[i]);
                    }

                    // Count positives and negatives
                    if (trueVals[i] == 1) nPositive++;
                    else nNegative++;

                    // Confusion matrix at threshold 0.5
                    int predBinary = predVals[i] >= 0.5 ? 1 : 0;
                    if      (trueVals[i] == 1 && predBinary == 1) TP++;
                    else if (trueVals[i] == 0 && predBinary == 1) FP++;
                    else if (trueVals[i] == 0 && predBinary == 0) TN++;
                    else                                           FN++;
                }

                bce = (bce / n) / Math.log10(Math.E);

                double accuracy  = (double)(TP + TN) / (TP + TN + FP + FN);
                double precision = (double) TP / (TP + FP);
                double recall    = (double) TP / (TP + FN);
                double f1        = (2.0 * TP) / (2.0 * TP + FP + FN);

                // ROC curve and AUC
                double[] xROC = new double[101];
                double[] yROC = new double[101];

                for (int i = 0; i <= 100; i++) {
                    double th = i / 100.0;
                    int tp = 0, fp = 0;
                    for (int j = 0; j < n; j++) {
                        if (trueVals[j] == 1 && predVals[j] >= th) tp++;
                        if (trueVals[j] == 0 && predVals[j] >= th) fp++;
                    }
                    yROC[i] = (double) tp / nPositive;
                    xROC[i] = (double) fp / nNegative;
                }

                double auc = 0;
                for (int i = 1; i <= 100; i++) {
                    auc += (yROC[i - 1] + yROC[i]) * Math.abs(xROC[i - 1] - xROC[i]) / 2;
                }

                bceVals[m]    = bce;
                accVals[m]    = accuracy;
                precVals[m]   = precision;
                recallVals[m] = recall;
                f1Vals[m]     = f1;
                aucVals[m]    = auc;

                System.out.println("for " + models[m]);
                System.out.println("\tBCE =" + (float) bce);
                System.out.println("\tConfusion matrix");
                System.out.println("\t\t\t\ty=1      y=0");
                System.out.println("\t\ty^=1\t" + TP + "\t" + FP);
                System.out.println("\t\ty^=0\t" + FN + "\t" + TN);
                System.out.println("\tAccuracy ="  + (float) accuracy);
                System.out.println("\tPrecision =" + (float) precision);
                System.out.println("\tRecall ="    + (float) recall);
                System.out.println("\tf1 score ="  + (float) f1);
                System.out.println("\tauc roc ="   + (float) auc);

            } catch (IOException | CsvException e) {
                e.printStackTrace();
            }
        }

        int bestBCE = 0, bestAcc = 0, bestPrec = 0, bestRec = 0, bestF1 = 0, bestAUC = 0;
        for (int i = 1; i < 3; i++) {
            if (bceVals[i]    < bceVals[bestBCE])      bestBCE  = i;
            if (accVals[i]    > accVals[bestAcc])       bestAcc  = i;
            if (precVals[i]   > precVals[bestPrec])     bestPrec = i;
            if (recallVals[i] > recallVals[bestRec])    bestRec  = i;
            if (f1Vals[i]     > f1Vals[bestF1])         bestF1   = i;
            if (aucVals[i]    > aucVals[bestAUC])       bestAUC  = i;
        }

        System.out.println("According to BCE, The best model is "       + models[bestBCE]);
        System.out.println("According to Accuracy, The best model is "  + models[bestAcc]);
        System.out.println("According to Precision, The best model is " + models[bestPrec]);
        System.out.println("According to Recall, The best model is "    + models[bestRec]);
        System.out.println("According to F1 score, The best model is "  + models[bestF1]);
        System.out.println("According to AUC ROC, The best model is "   + models[bestAUC]);
    }
}