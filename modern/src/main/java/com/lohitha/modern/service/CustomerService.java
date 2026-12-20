package com.lohitha.modern.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
* AFTER: pricing rules extracted from the legacy servlet into a pure,
* testable service. Behavior is identical to legacy/CustomerServlet.java
* and pinned by CustomerServiceCharacterizationTest.
* Sample/demo only - no employer code. Customer data is in-memory sample
* data; a real migration would inject a JPA repository here.
*/
@Service
public class CustomerService {

  private static final BigDecimal TAX_MULTIPLIER = new BigDecimal("1.07");
  private static final Map<String, String> SAMPLE_CUSTOMERS = Map.of(
      "1", "Sample Customer One",
      "2", "Sample Customer Two");

  public record Quote(String customerId, String customerName,
      BigDecimal amount, BigDecimal discountRate, BigDecimal total) {
  }

  public Quote quote(String customerId, BigDecimal amount) {
    String name = SAMPLE_CUSTOMERS.getOrDefault(customerId, "Unknown");
    BigDecimal discountRate = discountRateFor(amount);
    BigDecimal discounted = amount.subtract(amount.multiply(discountRate));
    BigDecimal total = discounted.multiply(TAX_MULTIPLIER)
        .setScale(2, RoundingMode.HALF_UP);
    return new Quote(customerId, name, amount, discountRate, total);
  }

  // Legacy rule, preserved exactly: thresholds are inclusive (>=).
  BigDecimal discountRateFor(BigDecimal amount) {
    if (amount.compareTo(new BigDecimal("500")) >= 0) {
      return new BigDecimal("0.10");
    }
    if (amount.compareTo(new BigDecimal("100")) >= 0) {
      return new BigDecimal("0.05");
    }
    return BigDecimal.ZERO;
  }
}
