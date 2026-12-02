package listeners;

import org.testng.IReporter;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.xml.XmlSuite;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * Writes a single self-contained HTML report to execution-report/ExecutionReport_&lt;timestamp&gt;.html:
 * total execution time, per-test duration, status, error, and the failure screenshot embedded inline
 * (so the file can be shared on its own).
 */
public class ExecutionReport implements IReporter {

    static final Path REPORT_DIR = Paths.get("execution-report");

    @Override
    public void generateReport(List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
        List<ITestResult> results = new ArrayList<>();
        long start = Long.MAX_VALUE;
        long end = Long.MIN_VALUE;
        String suiteName = "";

        for (ISuite suite : suites) {
            suiteName = suite.getName();
            for (ISuiteResult suiteResult : suite.getResults().values()) {
                ITestContext context = suiteResult.getTestContext();
                start = Math.min(start, context.getStartDate().getTime());
                end = Math.max(end, context.getEndDate().getTime());
                results.addAll(context.getPassedTests().getAllResults());
                results.addAll(context.getFailedTests().getAllResults());
                results.addAll(context.getSkippedTests().getAllResults());
            }
        }
        if (results.isEmpty()) {
            return;
        }
        results.sort(Comparator.comparingLong(ITestResult::getStartMillis));

        try {
            Files.createDirectories(REPORT_DIR);
            String stamp = new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss").format(new Date(start));
            Path file = REPORT_DIR.resolve("ExecutionReport_" + stamp + ".html");
            Files.writeString(file, html(suiteName, start, end, results), StandardCharsets.UTF_8);
            System.out.println("Execution report: " + file.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Could not write execution report: " + e.getMessage());
        }
    }

    private String html(String suiteName, long start, long end, List<ITestResult> results) {
        long passed = results.stream().filter(r -> r.getStatus() == ITestResult.SUCCESS).count();
        long failed = results.stream().filter(r -> r.getStatus() == ITestResult.FAILURE).count();
        long skipped = results.size() - passed - failed;
        SimpleDateFormat time = new SimpleDateFormat("dd MMM yyyy HH:mm:ss");

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">")
          .append("<title>Execution Report - ").append(esc(suiteName)).append("</title><style>")
          .append("body{font-family:Segoe UI,Arial,sans-serif;margin:24px;color:#222;background:#f6f7f9}")
          .append("h1{margin:0 0 4px}.meta{color:#555;margin-bottom:16px}")
          .append(".cards{display:flex;gap:12px;margin-bottom:20px;flex-wrap:wrap}")
          .append(".card{background:#fff;border-radius:8px;padding:12px 18px;box-shadow:0 1px 3px #0002;min-width:110px}")
          .append(".card b{display:block;font-size:22px}")
          .append("table{border-collapse:collapse;width:100%;background:#fff;box-shadow:0 1px 3px #0002}")
          .append("th,td{padding:8px 10px;border-bottom:1px solid #e3e3e3;text-align:left;vertical-align:top}")
          .append("th{background:#2f3e4e;color:#fff}td.num{text-align:right;white-space:nowrap}")
          .append(".PASSED{color:#1a7f37;font-weight:600}.FAILED{color:#cf222e;font-weight:600}.SKIPPED{color:#9a6700;font-weight:600}")
          .append("tr.detail td{background:#fff5f5}img.shot{max-width:640px;border:1px solid #ccc;border-radius:4px}")
          .append("pre{white-space:pre-wrap;font-size:12px;max-height:300px;overflow:auto;background:#f3f3f3;padding:8px}")
          .append("</style></head><body>");

        sb.append("<h1>Execution Report</h1><div class=\"meta\">").append(esc(suiteName))
          .append(" &middot; Started ").append(time.format(new Date(start)))
          .append(" &middot; Finished ").append(time.format(new Date(end))).append("</div>");

        sb.append("<div class=\"cards\">")
          .append(card("Total execution time", duration(end - start)))
          .append(card("Tests", String.valueOf(results.size())))
          .append(card("Passed", String.valueOf(passed)))
          .append(card("Failed", String.valueOf(failed)))
          .append(card("Skipped", String.valueOf(skipped)))
          .append("</div>");

        sb.append("<table><tr><th>#</th><th>Class</th><th>Test</th><th>Status</th><th>Start</th><th>Duration</th><th>Error</th></tr>");
        SimpleDateFormat clock = new SimpleDateFormat("HH:mm:ss");
        int i = 1;
        for (ITestResult r : results) {
            String status = status(r);
            String name = r.getMethod().getDescription() != null && !r.getMethod().getDescription().isBlank()
                    ? r.getMethod().getDescription() : r.getMethod().getMethodName();
            Throwable error = r.getThrowable();
            sb.append("<tr><td>").append(i++).append("</td><td>").append(esc(r.getTestClass().getRealClass().getSimpleName()))
              .append("</td><td>").append(esc(name)).append("<br><small>").append(esc(r.getMethod().getMethodName())).append("</small>")
              .append("</td><td class=\"").append(status).append("\">").append(status)
              .append("</td><td class=\"num\">").append(clock.format(new Date(r.getStartMillis())))
              .append("</td><td class=\"num\">").append(duration(r.getEndMillis() - r.getStartMillis()))
              .append("</td><td>").append(error == null ? "" : esc(firstLine(error))).append("</td></tr>");

            if (r.getStatus() == ITestResult.FAILURE) {
                sb.append("<tr class=\"detail\"><td></td><td colspan=\"6\">");
                String shot = screenshot(r);
                if (shot != null) {
                    sb.append("<a href=\"").append(shot).append("\" target=\"_blank\"><img class=\"shot\" alt=\"Failure screenshot\" src=\"")
                      .append(shot).append("\"></a>");
                } else {
                    sb.append("<em>No screenshot captured (browser was not available).</em>");
                }
                if (error != null) {
                    sb.append("<details><summary>Stack trace</summary><pre>").append(esc(stackTrace(error))).append("</pre></details>");
                }
                sb.append("</td></tr>");
            }
        }
        sb.append("</table></body></html>");
        return sb.toString();
    }

    private static String screenshot(ITestResult r) {
        Object path = r.getAttribute(TestListener.SCREENSHOT_ATTRIBUTE);
        if (path == null) {
            return null;
        }
        try {
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(Files.readAllBytes(Paths.get(path.toString())));
        } catch (IOException e) {
            return null;
        }
    }

    private static String status(ITestResult r) {
        switch (r.getStatus()) {
            case ITestResult.SUCCESS: return "PASSED";
            case ITestResult.FAILURE: return "FAILED";
            default: return "SKIPPED";
        }
    }

    private static String card(String label, String value) {
        return "<div class=\"card\">" + esc(label) + "<b>" + esc(value) + "</b></div>";
    }

    static String duration(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        double seconds = (millis % 60_000) / 1000.0;
        return minutes > 0 ? String.format("%dm %.1fs", minutes, seconds) : String.format("%.1fs", seconds);
    }

    private static String firstLine(Throwable t) {
        String msg = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
        int nl = msg.indexOf('\n');
        return nl > 0 ? msg.substring(0, nl) : msg;
    }

    private static String stackTrace(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
