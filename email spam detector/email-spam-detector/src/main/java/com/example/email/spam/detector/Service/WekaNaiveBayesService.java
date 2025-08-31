package com.example.email.spam.detector.Service;

import org.springframework.stereotype.Service;
import weka.classifiers.bayes.NaiveBayes;
import weka.classifiers.Evaluation;
import weka.core.*;
import weka.core.converters.ConverterUtils.DataSource;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.StringToWordVector;

import java.io.File;
import java.util.ArrayList;
import java.util.Random;

@Service
public class WekaNaiveBayesService {

    private NaiveBayes nbModel;
    private Instances trainingSet;

    public String processArffFile(File file) {
        String result = "";

        try {
            DataSource source = new DataSource(file.getAbsolutePath());
            trainingSet = source.getDataSet();

            if (trainingSet.classIndex() == -1)
                trainingSet.setClassIndex(trainingSet.numAttributes() - 1);

            // Filter out string attributes and convert to word vector
            StringToWordVector filter = new StringToWordVector();
            filter.setInputFormat(trainingSet);
            Instances filteredData = Filter.useFilter(trainingSet, filter);

            nbModel = new NaiveBayes();
            nbModel.buildClassifier(filteredData);

            Evaluation eval = new Evaluation(filteredData);
            int folds = Math.min(5, filteredData.numInstances());
            eval.crossValidateModel(nbModel, filteredData, folds, new Random(1));

            result += "=== Naive Bayes Evaluation ===\n";
            result += eval.toSummaryString() + "\n";
            result += "Confusion Matrix:\n";

            for (double[] row : eval.confusionMatrix()) {
                for (double val : row)
                    result += ((int) val) + " ";
                result += "\n";
            }

        } catch (Exception e) {
            result += "Error: " + e.getMessage();
            e.printStackTrace();
        }

        return result;
    }

    public String classifyNewEmail(String emailText) {
        try {
            // Create structure with same attributes as trainingSet
            ArrayList<Attribute> attributes = new ArrayList<>();
            attributes.add(new Attribute("text", (ArrayList<String>) null)); // string attribute
            ArrayList<String> classVals = new ArrayList<>();
            classVals.add("spam");
            classVals.add("ham");
            attributes.add(new Attribute("class", classVals));

            Instances predictSet = new Instances("TestRelation", attributes, 1);
            predictSet.setClassIndex(1);

            DenseInstance newInstance = new DenseInstance(2);
            newInstance.setValue(attributes.get(0), emailText);
            predictSet.add(newInstance);

            // Apply the same word vector filter as training
            StringToWordVector filter = new StringToWordVector();
            filter.setInputFormat(trainingSet);  // Use training structure
            Instances filteredPredictSet = Filter.useFilter(predictSet, filter);

            double predictionIndex = nbModel.classifyInstance(filteredPredictSet.instance(0));
            String predictedClass = predictSet.classAttribute().value((int) predictionIndex);

            return "Predicted class: " + predictedClass;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error during prediction: " + e.getMessage();
        }
    }
}
