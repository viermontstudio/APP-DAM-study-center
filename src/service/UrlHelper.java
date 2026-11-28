package service;

import model.Question;

public class UrlHelper {
    private static final String BASE_HOST = "github.com";
    private static final String REPO_PATH = "/viermontstudio/DAM-JobieFP/blob/main/";

    public static String buildSummaryUrl(String moduleFolder, String unitFolder, String summaryFile, Question question) {
        StringBuilder url = new StringBuilder("https://").append(BASE_HOST).append(REPO_PATH);

        if (moduleFolder != null && !moduleFolder.isEmpty()) {
            url.append(moduleFolder).append("/");
        }
        if (unitFolder != null && !unitFolder.isEmpty()) {
            url.append(unitFolder).append("/");
        }
        if (summaryFile != null && !summaryFile.isEmpty()) {
            url.append(summaryFile);
        }

        if (question != null && question.getSectionAnchor() != null && !question.getSectionAnchor().trim().isEmpty()) {
            url.append("#").append(question.getSectionAnchor().trim());
        }

        return url.toString();
    }
}
