# Test Plan - Sprint 5 (VPBank Installment Payment)

Sprint goal: Deliver installment payment via VPBank with terms 3, 6, and 12 months, and 0% fee for orders >= 3,000,000 VND.

## 1. Business Risk Analysis

Five scenarios that could lead to financial loss:
1. Incorrect minimum order validation allows installments for orders below 3,000,000 VND.
2. Fee calculation is wrong, charging a fee when it should be 0% or vice versa.
3. Payment status is marked APPROVED without confirmation from VPBank, leading to unpaid orders being shipped.
4. Duplicate charge occurs when user retries or refreshes during payment redirect.
5. Currency or rounding errors cause the total charged amount to differ from the order summary.

## 2. Test Cases

| TC-ID | Title | Type | Priority | Steps Summary | Expected Result |
| --- | --- | --- | --- | --- | --- |
| TC-001 | Installment 3 months success with order >= 3,000,000 | API | P1 | Create order 3,000,000, call installment API | 201, status=APPROVED |
| TC-002 | Installment rejected when order < 3,000,000 | API | P1 | Create order 2,500,000, call installment API | 400, error=ORDER_TOO_SMALL |
| TC-003 | UI shows 3 options 3/6/12 months | UI | P1 | Open checkout payment section | 3 radio options visible |
| TC-004 | Zero fee applied for >= 3,000,000 | API | P1 | Create order 3,500,000 | fee=0, total unchanged |
| TC-005 | Fee applied for < 3,000,000 | API | P2 | Create order 2,900,000 | fee > 0, total updated |
| TC-006 | Reject invalid term | API | P2 | Send term=9 months | 400, error=INVALID_TERM |
| TC-007 | Duplicate payment prevention | API | P1 | Submit payment twice quickly | Only one transaction approved |
| TC-008 | Payment status polling | API | P2 | Poll until status final | Final status returned within SLA |
| TC-009 | Payment callback signature validation | API | P1 | Send invalid signature | 401 or 403, no status change |
| TC-010 | UI shows order summary and installment plan | UI | P2 | Select installment and review summary | Correct term and total shown |
| TC-011 | Mobile app installment flow | UI | P1 | Complete installment on mobile | Approved and order placed |
| TC-012 | User cancels during redirect | UI | P2 | Cancel on bank page | Order remains unpaid, status=CANCELLED |
| TC-013 | Retry after timeout | UI | P2 | Simulate timeout then retry | Single successful transaction |
| TC-014 | Logging and audit trail | API | P3 | Complete installment | Audit record exists |
| TC-015 | Regression with standard payment | UI | P1 | Pay with normal card | Success, no regression |

## 3. Blockers

1. VPBank sandbox not available or unstable.
2. Test accounts for VPBank not provisioned.
3. Staging environment lacks final payment callback configuration.
4. Missing test data for orders above and below 3,000,000 VND.

## 4. Pipeline Updates

Add a CI workflow that runs `testng-payment.xml` for PRs targeting `feature/vpbank-payment`. The workflow is included in `.github/workflows/selenium-payment.yml` and will run on every pull request to that branch.
