package com.telus.parser;

import com.telus.model.Metric;
import com.telus.model.NormalizeReport;

import java.util.List;

interface ProviderParser {
  List<Metric> parse(String payload);
  NormalizeReport getReport();
}