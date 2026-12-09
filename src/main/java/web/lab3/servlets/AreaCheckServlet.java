package web.lab3.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import web.lab3.models.CheckResult;
import web.lab3.models.ParsedCoordinates;
import web.lab3.services.AreaChecker;
import web.lab3.services.RequestValidator;
import web.lab3.services.ResultStorage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "AreaCheckServlet", urlPatterns = { "/area-check" })
public class AreaCheckServlet extends HttpServlet {

    private static final String RESULT_JSP_PATH = "/result.jsp";

    private final RequestValidator validator = new RequestValidator();
    private final AreaChecker areaChecker = new AreaChecker();
    private final ResultStorage resultStorage = new ResultStorage();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!Boolean.TRUE.equals(req.getAttribute(ControllerServlet.FROM_CONTROLLER_ATTR))) {
            resp.sendRedirect(req.getContextPath() + "/controller");
            return;
        }

        handleCheck(req, resp);
        req.getRequestDispatcher(RESULT_JSP_PATH).forward(req, resp);
    }

    private void handleCheck(HttpServletRequest req, HttpServletResponse resp) {
        try {
            ParsedCoordinates coords = validator.parseAndValidate(req);
            List<CheckResult> currentResults = evaluateAllPoints(coords);
            resultStorage.prependAll(getServletContext(), currentResults);
            req.setAttribute("currentResults", currentResults);
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("errorMessage", e.getMessage());
        }
    }

    private List<CheckResult> evaluateAllPoints(ParsedCoordinates coords) {
        List<CheckResult> results = new ArrayList<>();
        for (BigDecimal x : coords.xValues()) {
            results.add(evaluateSinglePoint(x, coords.y(), coords.r()));
        }
        return results;
    }

    private CheckResult evaluateSinglePoint(BigDecimal x, BigDecimal y, BigDecimal r) {
        long startTime = System.nanoTime();
        boolean hit = areaChecker.isPointInArea(x, y, r);
        long elapsed = System.nanoTime() - startTime;
        return CheckResult.of(x, y, r, hit, elapsed);
    }
}