package web.lab3.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "ControllerServlet", urlPatterns = { "/controller", "" })
public class ControllerServlet extends HttpServlet {

    public static final String FROM_CONTROLLER_ATTR = "fromController";
    private static final String AREA_CHECK_PATH = "/area-check";
    private static final String FORM_JSP_PATH = "/index.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (hasCoordinateParameters(req)) {
            req.setAttribute(FROM_CONTROLLER_ATTR, Boolean.TRUE);
            forwardTo(req, resp, AREA_CHECK_PATH);
        } else {
            forwardTo(req, resp, FORM_JSP_PATH);
        }
    }

    private boolean hasCoordinateParameters(HttpServletRequest req) {
        String[] xParams = req.getParameterValues("x");
        String yParam = req.getParameter("y");
        String rParam = req.getParameter("r");
        return xParams != null && xParams.length > 0 && isNotBlank(yParam) && isNotBlank(rParam);
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    private void forwardTo(HttpServletRequest req, HttpServletResponse resp, String target)
            throws ServletException, IOException {
        req.getRequestDispatcher(target).forward(req, resp);
    }
}