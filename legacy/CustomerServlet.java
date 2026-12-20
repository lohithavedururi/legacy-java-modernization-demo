// BEFORE: synthetic legacy example written for this demo.
// No employer code. Problems intentionally shown:
//  - request parsing, SQL, pricing rules and view concerns in one class
//  - string-concatenated SQL (injection risk)
//  - hard-coded datasource, no tests, pricing rules impossible to reuse
package legacy;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class CustomerServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp)
      throws ServletException, IOException {
    String customerId = req.getParameter("customerId");
    BigDecimal amount = new BigDecimal(req.getParameter("amount"));
    String customerName = null;
    try {
      Class.forName("com.mysql.cj.jdbc.Driver");
      Connection conn = DriverManager.getConnection(
          "jdbc:mysql://localhost:3306/legacy", "root", "password");
      Statement st = conn.createStatement();
      // UNSAFE: user input concatenated into SQL
      ResultSet rs = st.executeQuery(
          "SELECT name FROM customers WHERE id = '" + customerId + "'");
      if (rs.next()) {
        customerName = rs.getString("name");
      }
      conn.close();
    } catch (Exception e) {
      e.printStackTrace();
    }
    // Pricing rules buried in the servlet (see characterization tests)
    BigDecimal discountRate = BigDecimal.ZERO;
    if (amount.compareTo(new BigDecimal("500")) >= 0) {
      discountRate = new BigDecimal("0.10");
    } else if (amount.compareTo(new BigDecimal("100")) >= 0) {
      discountRate = new BigDecimal("0.05");
    }
    BigDecimal discounted = amount.subtract(amount.multiply(discountRate));
    BigDecimal total = discounted.multiply(new BigDecimal("1.07"))
        .setScale(2, RoundingMode.HALF_UP);
    req.setAttribute("customerName", customerName);
    req.setAttribute("total", total);
    req.getRequestDispatcher("/customer.jsp").forward(req, resp);
  }
}
