package com.student.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class OracleTestServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        boolean success = false;
        String message;
        String sysdate = null;
        String stackTrace = "";
        String jdbcUrl = "jdbc:oracle:thin:@localhost:1521:xe";
        String username = "system";
        String password = "oracle123";

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            con = DriverManager.getConnection(jdbcUrl, username, password);
            ps = con.prepareStatement("SELECT SYSDATE FROM DUAL");
            rs = ps.executeQuery();

            if (rs.next()) {
                sysdate = rs.getString(1);
            }

            success = true;
            message = "Oracle connection successful";
        } catch (Exception e) {
            message = "Oracle connection failed";
            e.printStackTrace();

            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            stackTrace = sw.toString();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                if (ps != null) {
                    ps.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        req.setAttribute("success", Boolean.valueOf(success));
        req.setAttribute("message", message);
        req.setAttribute("sysdate", sysdate);
        req.setAttribute("jdbcUrl", jdbcUrl);
        req.setAttribute("stackTrace", stackTrace);

        req.getRequestDispatcher("/oracle-test.jsp").forward(req, res);
    }
}
