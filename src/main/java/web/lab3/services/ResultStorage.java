package web.lab3.services;

import jakarta.servlet.ServletContext;
import web.lab3.models.CheckResult;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ResultStorage {
    private static final String RESULTS_ATTR = "results";

    public void prependAll(ServletContext context, List<CheckResult> newResults) {
        List<CheckResult> list = getOrCreateList(context);
        for (int i = newResults.size() - 1; i >= 0; i--) {
            list.add(0, newResults.get(i));
        }
    }

    @SuppressWarnings("unchecked")
    private List<CheckResult> getOrCreateList(ServletContext context) {
        synchronized (context) {
            List<CheckResult> results = (List<CheckResult>) context.getAttribute(RESULTS_ATTR);
            if (results == null) {
                results = new CopyOnWriteArrayList<>();
                context.setAttribute(RESULTS_ATTR, results);
            }
            return results;
        }
    }
}