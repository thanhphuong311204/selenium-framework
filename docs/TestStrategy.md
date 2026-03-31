# Test Strategy - ShopEasy

This Test Strategy defines how the QA function will approach quality for the ShopEasy e-commerce platform. The system includes Java Spring Boot APIs, a React web client, and a React Native mobile app. The team has 4 developers, 1 QA, 1 designer, and 1 PM. Sprint length is two weeks with monthly production releases. The goal is to maximize risk coverage for payment, authentication, and shopping flows while keeping CI fast and reliable.

## 1. Scope

In scope modules:
1. Registration and account creation. This is the entry point for new customers and directly impacts conversion.
2. Login and session management. This is required for purchase flows and must be stable across devices.
3. Search and product discovery. Search is the main navigation for large catalogs and is a key revenue driver.
4. Cart management. Any issues here cause direct revenue loss and bad user experience.
5. Checkout and payment, including installment options. This is the highest risk area because it involves money.

Out of scope modules:
1. Admin dashboard. This is scheduled for phase 2 and is not required for the current release. The team lacks stable UI requirements for admin functions.
2. Internal analytics module. Metrics collection is not a user-facing feature and has a lower immediate business risk compared to checkout and cart.

## 2. Test Types And Ratios

Proposed distribution:
1. Unit tests: 45%. Core business logic, validation, and calculation rules should be covered at unit level to keep feedback fast and stable.
2. API tests: 30%. The platform is API-driven and most business rules live in services, so API coverage prevents regressions across web and mobile.
3. UI tests: 20%. UI tests focus on critical user paths, not full coverage, to avoid flakiness and long CI times.
4. Performance tests: 3%. Weekly baselines for key APIs and search endpoints are sufficient given team size.
5. Security tests: 2%. Automated scans and pre-release checks reduce risk without slowing day-to-day delivery.

This mix balances speed and confidence. High business risk flows are validated end-to-end, while the majority of coverage is pushed down to unit and API levels for speed and maintainability.

## 3. Definition Of Done

A feature is considered done and release-ready when all conditions are met:
1. Smoke suite passes 100% in CI on main and staging environments.
2. Regression suite passes at least 95% with no open P1 defects and no more than two open P2 defects with documented workarounds.
3. Code coverage for new or modified backend logic is at least 80% unit coverage and at least 60% API coverage for new endpoints.
4. Critical user journeys for the sprint are validated on web and mobile, including checkout and payment.
5. Monitoring and rollback plans are documented for high-risk changes.

## 4. Risk Management

Risk 1. Payment gateway instability.
Probability: Medium.
Impact: High. Failed transactions can cause revenue loss and customer distrust.
Mitigation: Daily API contract tests with the gateway sandbox, fallback to cached payment options, and clear error handling for retry scenarios.

Risk 2. Data inconsistency between cart and checkout.
Probability: Medium.
Impact: High. Users can be charged for incorrect items or totals.
Mitigation: API tests for cart totals and price calculation, UI checks on summary values, and automated tests for promotions and discounts.

Risk 3. Search latency spikes during peak hours.
Probability: Medium.
Impact: Medium. Slow search reduces conversion and leads to abandonment.
Mitigation: Weekly performance baseline, alerting on 95th percentile response time, and caching validation in staging.

Risk 4. Authentication session expiry issues across web and mobile.
Probability: Low to Medium.
Impact: Medium to High. Users might be logged out during checkout.
Mitigation: Token lifecycle tests, refresh token validation, and long-session stability checks on both clients.

## 5. Test Schedule

| Test Type | Frequency | Trigger | Owner | Notes |
| --- | --- | --- | --- | --- |
| Smoke UI | Every commit | CI on push and PR | QA | Critical paths only |
| API regression | Nightly | Scheduled 2 AM | QA | Full API suite |
| UI regression | Nightly | Scheduled 2 AM | QA | Focused on checkout and cart |
| Performance | Weekly | Manual + CI job | QA + DevOps | Search and payment endpoints |
| Security scan | Before release | Release candidate | QA + DevOps | OWASP baseline + dependency scan |
