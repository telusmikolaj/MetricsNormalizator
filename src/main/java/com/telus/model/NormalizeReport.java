package com.telus.model;

import java.util.Map;

public record NormalizeReport(int total, int success, int rejected, Map<String, Integer> reasons) {}
