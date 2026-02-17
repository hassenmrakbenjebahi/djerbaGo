### DjerbaGo Payment System Architecture Report

#### 1. Overview
The DjerbaGo Payment System is designed to handle secure transactions between tourists, providers, and the platform. It integrates **Stripe** for external payment processing and maintains an internal **Wallet System** for providers to track their earnings, pending balances, and platform commissions.

#### 2. Core Entities & Data Model
The system relies on several key entities to manage the financial lifecycle of a booking:

*   **Booking**: The central entity representing a reservation. It stores `totalPrice`, `depositAmount`, `remainingAmount`, and commission details (`platformCommissionRate`, `platformCommissionAmount`).
*   **Payment**: Records individual payment attempts and successes, linked to a Stripe `transactionId`.
*   **Wallet**: Each Provider has a dedicated wallet containing:
    *   `pendingBalance`: Funds held during the booking process (e.g., after deposit is paid but before activity is completed).
    *   `availableBalance`: Cleared funds ready for withdrawal.
    *   `totalWithdrawn`: Historical record of all successful withdrawals.
*   **WalletTransaction**: Granular logs of all financial movements within a wallet, including `DEPOSIT_RECEIVED`, `BOOKING_COMMISSION`, and `ACTIVITY_PAYOUT`.

#### 3. Payment & Booking Lifecycle

The following flow describes the typical journey from booking to payout:

| Phase | Action | System Impact |
| :--- | :--- | :--- |
| **1. Booking Creation** | Tourist selects an activity and dates. | `Booking` record created with status `PENDING`. |
| **2. Checkout** | Tourist initiates payment via Stripe. | `PaymentController` creates a Stripe Checkout Session. |
| **3. Payment Confirmation** | Stripe Webhook notifies successful payment. | `Booking` status updated to `CONFIRMED`. `PaymentStatus` set to `COMPLETED`. |
| **4. Wallet Deposit** | Internal logic processes the deposit. | `WalletService` adds (Deposit - Commission) to Provider's `pendingBalance`. Logs `DEPOSIT_RECEIVED` and `BOOKING_COMMISSION` transactions. |
| **5. Activity Completion** | Provider marks the booking as completed. | `Booking` status set to `COMPLETED`. |
| **6. Fund Release** | `WalletService` clears funds. | `pendingBalance` is reduced; `availableBalance` is increased by the full net amount (Total Price - Commission). |

#### 4. Commission Structure
DjerbaGo operates on a commission-based model. 
*   **Rate**: Currently set at a default rate (e.g., 10% or 15% as defined in `BookingServiceImpl`).
*   **Collection**: The platform commission is calculated at the time of booking and deducted from the provider's earnings during the `processBookingDeposit` phase.
*   **Visibility**: All commission deductions are recorded as `BOOKING_COMMISSION` transactions in the provider's wallet for transparency.

#### 5. Wallet & Transaction Management
Providers can monitor their financial health through the `/wallets/my` and `/wallets/my/transactions` endpoints. 
*   **Security**: Wallet access is strictly restricted to the account owner (`hasAuthority('PROVIDER')`).
*   **Transaction Integrity**: All wallet updates are wrapped in `@Transactional` blocks to ensure atomicity and prevent data inconsistency.

#### 6. Cancellation & Refunds
The system implements a **24-hour free cancellation policy**:
*   **Within Window**: If cancelled >24h before the activity, the tourist is eligible for a refund (Stripe Refund).
*   **Late Cancellation**: If cancelled <24h before the activity, the deposit remains non-refundable and is typically retained to compensate the provider/platform.

#### 7. Future Roadmap
*   **Automated Withdrawals**: Integration with Stripe Connect for seamless payouts to provider bank accounts.
*   **Dispute Management**: Formalized workflow for handling payment disputes and chargebacks.
*   **Multi-currency Support**: Expanding beyond EUR to support global tourists.

---
*Report Generated: 2026-02-16*