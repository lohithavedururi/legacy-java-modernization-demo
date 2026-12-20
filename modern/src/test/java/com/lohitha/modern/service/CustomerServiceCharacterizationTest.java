package com.lohitha.modern.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
* Characterization (golden-master) tests.
*
* These pin down the LEGACY pricing behavior exactly as it existed in
* legacy/CustomerServlet.java, including quirks:
*  - discount thresholds are inclusive (exactly $100 gets 5%)
*  - tax (7%) is applied AFTER discount
*  - rounding is HALF_UP to 2 decimals
* Write these BEFORE refactoring; if one fails during migration, stop
* and decide deliberately whether the change is intended.
*/
class CustomerServiceCharacterizationTest {

  private final CustomerService service = new CustomerService();

  @ParameterizedTest
  @CsvSource({
      "50.00, 0.00, 53.50",
      "99.99, 0.00, 106.99",
      "100.00, 0.05, 101.65",
      "250.00, 0.05, 254.13",
      "500.00, 0.10, 481.50",
      "1000.00, 0.10, 963.00"
  })
  void legacyPricingBehaviorIsPreserved(String amount, String rate, String total) {
    CustomerService.Quote quote = service.quote("1", new BigDecimal(amount));
    assertThat(quote.discountRate()).isEqualByComparingTo(rate);
    assertThat(quote.total()).isEqualByComparingTo(total);
  }

  @Test
  void unknownCustomerStillGetsQuoteLikeLegacy() {
    // Legacy code left customerName null/unknown but still quoted.
    CustomerService.Quote quote = service.quote("999", new BigDecimal("10.00"));
    assertThat(quote.customerName()).isEqualTo("Unknown");
    assertThat(quote.total()).isEqualByComparingTo("10.70");
  }
}
