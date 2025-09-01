package com.telus;

import com.telus.api.MetricNormalizer;
import com.telus.model.Metric;
import com.telus.model.NormalizeReport;
import com.telus.model.Provider;
import com.telus.parser.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException {
        String aws = Files.readString(Path.of("src/main/resources/aws.json"));
        String azure = Files.readString(Path.of("src/main/resources/azure.csv"));
        String gcp = Files.readString(Path.of("src/main/resources/gcp.json"));

        MetricNormalizer metricNormalizer = new MetricNormalizerService();
        List<Metric> normalize = metricNormalizer.normalize(Provider.AWS, aws);
        normalize.forEach(System.out::println);
        NormalizeReport report = metricNormalizer.getReport();
        System.out.println(report);


    }
}