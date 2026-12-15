package com.fitzone.oop;

/**
 * Demonstrates the Adapter Design Pattern (BCSOO307 Part A-10)
 * unifying incompatible PayPal and Stripe payment gateway APIs for FITZONE memberships.
 */
public class PaymentGatewayAdapter {

    public interface PaymentProcessor {
        String pay(double amount);
    }

    public static class PayPalAPI {
        public String sendPayment(double amount) {
            return "Payment of ₹" + amount + " processed using PayPal.";
        }
    }

    public static class StripeAPI {
        public String makeCharge(double amount) {
            return "Payment of ₹" + amount + " processed using Stripe.";
        }
    }

    public static class PayPalAdapter implements PaymentProcessor {
        private final PayPalAPI paypal;

        public PayPalAdapter(PayPalAPI paypal) {
            this.paypal = paypal;
        }

        @Override
        public String pay(double amount) {
            return paypal.sendPayment(amount);
        }
    }

    public static class StripeAdapter implements PaymentProcessor {
        private final StripeAPI stripe;

        public StripeAdapter(StripeAPI stripe) {
            this.stripe = stripe;
        }

        @Override
        public String pay(double amount) {
            return stripe.makeCharge(amount);
        }
    }
}
