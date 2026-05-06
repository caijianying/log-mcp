package com.example.logmcp.util;

import java.util.ArrayList;
import java.util.List;

public class FilePatternResolver {

    private final String pattern;

    public FilePatternResolver(String pattern) {
        this.pattern = pattern;
    }

    public List<String> resolveFiles(String logRootPath, List<String> levels,
                                     String startDate, String endDate) {
        List<String> files = new ArrayList<>();
        List<String> dates = DateUtils.getDateRange(startDate, endDate);

        for (String level : levels) {
            for (String date : dates) {
                // Generate file paths for sequence 0-9
                for (int seq = 0; seq < 10; seq++) {
                    String filePath = buildFilePath(level, date, seq);
                    files.add(logRootPath + "/" + filePath);
                }
            }
        }

        return files;
    }

    private String buildFilePath(String level, String date, int seq) {
        return pattern
                .replace("{level}", level)
                .replace("{date}", date)
                .replace("{seq}", String.valueOf(seq));
    }

    public String buildSingleFile(String level, String date, int seq) {
        return buildFilePath(level, date, seq);
    }
}