package com.lohitha.modern.api;

import com.lohitha.modern.service.CustomerService;
import com.lohitha.modern.service.CustomerService.Quote;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
* AFTER: thin REST layer replacing the legacy servlet + JSP.
* Returns JSON for an Angular/React front end; output is encoded by the
* framework, removing the scriptlet XSS risk. Sample/demo only.
*/
@RestController
@RequestMapping("/api/customers")
@Validated
public class CustomerController {

  private final CustomerService service;

  public CustomerController(CustomerService service) {
    this.service = service;
  }

  @GetMapping("/{customerId}/quote")
  public Quote quote(@PathVariable String customerId,
      @RequestParam @DecimalMin("0.01") BigDecimal amount) {
    return service.quote(customerId, amount);
  }
}
