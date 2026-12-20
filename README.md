# Legacy Java Modernization Demo (Sample / Demo)

> Honest framing: personal sample/demo by Lohitha Vedururi showing migration patterns I apply in legacy Java work. All code here is synthetic and written for this repo — **no employer code, data, or proprietary logic**.

A small before/after example: a classic **JSP + Servlet + raw JDBC** customer lookup with pricing rules buried in the servlet, migrated to a layered **Spring Boot REST service** — without changing the business rules.

## Before (legacy/)
- `CustomerServlet.java` — request parsing, SQL string building, pricing/discount logic and HTML concerns in one class; no tests; hard-coded datasource.
- `customer.jsp` — scriptlets mixing Java, HTML and formatting; unescaped output (XSS risk).

## After (modern/)
- `api/CustomerController.java` — thin REST layer, validation, DTOs, proper status codes.
- `service/CustomerService.java` — pricing rules extracted into a pure, testable service.
- `domain/Customer.java` — immutable record instead of loose request attributes.
- `CustomerServiceCharacterizationTest.java` — characterization (golden-master) tests that pin down the legacy behavior BEFORE refactoring.

## Migration patterns demonstrated
1. **Characterize first:** write tests against current behavior (including quirks like discount thresholds and rounding) before moving code. If a test changes, it should be a deliberate decision.
2. **Strangler fig:** route one endpoint at a time to the new service; keep the legacy app running until parity is proven.
3. **Extract pure logic:** pull calculations out of servlets/JSPs into services with no web/DB dependencies — instantly unit-testable.
4. **Replace scriptlets with DTOs + JSON:** the front end (Angular/React) consumes an API instead of server-rendered scriptlet pages.
5. **Parameterize SQL / use JPA:** no string-concatenated queries; eliminates SQL injection.
6. **Externalize config:** datasource and secrets move to environment/config, never hard-coded.
7. **Small, reversible steps:** each step compiles, passes characterization tests, and can be rolled back.

## Characterization tests
The tests in `modern/src/test/java/.../CustomerServiceCharacterizationTest.java` encode the legacy pricing rules exactly:
- 0% discount under $100, 5% from $100, 10% from $500
- tax applied after discount, rounded HALF_UP to 2 decimals
- legacy quirk preserved and documented: amounts exactly at a threshold get the higher discount

## How to run the modern service
Prerequisites: JDK 21, Maven.
```bash
cd modern
mvn test
mvn spring-boot:run
curl http://localhost:8080/api/customers/1/quote?amount=250.00
```

## Roadmap
- [ ] JPA repository + PostgreSQL instead of in-memory sample data
- [ ] OpenAPI docs
- [ ] Angular front end consuming the REST API
- [ ] CI with GitHub Actions

## Author
Lohitha Vedururi — Java Full Stack Developer (6+ years), Cedar Rapids, Iowa.
LinkedIn: https://www.linkedin.com/in/lohitha-vedururi-javadeveloper
