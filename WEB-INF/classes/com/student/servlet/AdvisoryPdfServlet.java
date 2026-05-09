package com.student.servlet;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.student.dao.StudentDAO;

public class AdvisoryPdfServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null || session.getAttribute("role") == null
                || !"STUDENT".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?error=1&role=student");
            return;
        }

        String username = String.valueOf(session.getAttribute("username"));
        String displayName = session.getAttribute("displayName") != null ? session.getAttribute("displayName").toString() : username;
        StudentDAO dao = new StudentDAO();
        Map<String, Object> advisory = dao.getStudentAdvisory(username);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> prioritySubjects = (List<Map<String, Object>>) advisory.get("prioritySubjects");
        @SuppressWarnings("unchecked")
        List<String> recommendations = (List<String>) advisory.get("recommendations");

        List<String> lines = new ArrayList<String>();
        lines.add("EduPulse Learning Advisory");
        lines.add("Student: " + displayName);
        lines.add("");
        lines.add("Risk Level: " + value(advisory.get("riskLabel")));
        lines.add("Risk Score: " + value(advisory.get("riskScore")) + "/100");
        lines.add("Overall Average: " + value(advisory.get("overallAverage")) + "%");
        lines.add("Attendance Rate: " + value(advisory.get("attendanceRate")) + "%");
        lines.add("Weakest Subject: " + value(advisory.get("weakSubject")) + " (" + value(advisory.get("weakAverage")) + "%)");
        lines.add("Recommended Weekly Focus: " + value(advisory.get("recommendedHours")) + " hrs");
        lines.add("");
        lines.add("Prioritized Subjects:");
        if (prioritySubjects == null || prioritySubjects.isEmpty()) {
            lines.add("- No subject data available yet");
        } else {
            for (int i = 0; i < prioritySubjects.size(); i++) {
                Map<String, Object> subject = prioritySubjects.get(i);
                lines.add("- " + value(subject.get("subjectName")) + " | Avg: " + value(subject.get("average")) + "% | Attendance: " + value(subject.get("attendance")) + "% | Hours: " + value(subject.get("weeklyHours")));
            }
        }
        lines.add("");
        lines.add("Recommendations:");
        if (recommendations == null || recommendations.isEmpty()) {
            lines.add("- Maintain your current pace and keep weekly revision sessions consistent.");
        } else {
            for (int i = 0; i < recommendations.size(); i++) {
                lines.add("- " + recommendations.get(i));
            }
        }

        byte[] pdfBytes = buildPdf(lines);
        res.setContentType("application/pdf");
        res.setHeader("Content-Disposition", "attachment; filename=\"learning-advisory.pdf\"");
        res.setContentLength(pdfBytes.length);
        OutputStream out = res.getOutputStream();
        out.write(pdfBytes);
        out.flush();
    }

    private String value(Object input) {
        return input == null ? "" : String.valueOf(input);
    }

    private byte[] buildPdf(List<String> lines) throws IOException {
        StringBuilder stream = new StringBuilder();
        stream.append("BT\n");
        stream.append("/F1 18 Tf\n");
        stream.append("50 800 Td\n");
        boolean firstLine = true;
        for (int i = 0; i < lines.size(); i++) {
            if (!firstLine) {
                stream.append("0 -20 Td\n");
            }
            stream.append("(").append(escapePdf(lines.get(i))).append(") Tj\n");
            firstLine = false;
        }
        stream.append("ET\n");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<Integer>();
        write(out, "%PDF-1.4\n");

        offsets.add(Integer.valueOf(out.size()));
        write(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(Integer.valueOf(out.size()));
        write(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(Integer.valueOf(out.size()));
        write(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");

        byte[] streamBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);
        offsets.add(Integer.valueOf(out.size()));
        write(out, "4 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
        out.write(streamBytes);
        write(out, "endstream\nendobj\n");

        offsets.add(Integer.valueOf(out.size()));
        write(out, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

        int xrefOffset = out.size();
        write(out, "xref\n0 6\n");
        write(out, "0000000000 65535 f \n");
        for (int i = 0; i < offsets.size(); i++) {
            write(out, String.format("%010d 00000 n \n", offsets.get(i).intValue()));
        }
        write(out, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF");
        return out.toByteArray();
    }

    private void write(ByteArrayOutputStream out, String value) throws IOException {
        out.write(value.getBytes(StandardCharsets.ISO_8859_1));
    }

    private String escapePdf(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }
}
