package com.example.itjobportal.service;

import com.example.itjobportal.dto.PaymentStatusResponse;
import com.example.itjobportal.dto.StripeRequest;
import com.example.itjobportal.dto.StripeResponse;
import com.example.itjobportal.entity.PaymentPackage;
import com.example.itjobportal.entity.PaymentTransaction;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.repository.PaymentPackageRepository;
import com.example.itjobportal.repository.PaymentTransactionRepository;
import com.example.itjobportal.repository.UserRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StripeService {

    @Value("${stripe.secretKey}")
    private String secretKey;

    @Value("${stripe.success-url:http://localhost:3000/payment/success?session_id={CHECKOUT_SESSION_ID}}")
    private String successUrl;

    @Value("${stripe.cancel-url:http://localhost:3000/payment/cancel}")
    private String cancelUrl;

    private final PaymentPackageRepository packageRepository;
    private final UserRepository userRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final PaymentWebhookService paymentWebhookService;


    public StripeResponse checkout(StripeRequest stripeRequest, Principal principal){
        Stripe.apiKey= secretKey;

        //find user
        String email = principal.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // payment package
        PaymentPackage selectedPackage = packageRepository.findById(stripeRequest.getPackageId())
                .orElseThrow(() -> new RuntimeException("PaymentPackage is not exist"));

        if (Boolean.FALSE.equals(selectedPackage.getIsActive())) {
            throw new RuntimeException("this PaymentPackage is not available");
        }

        SessionCreateParams.LineItem.PriceData.ProductData productData = SessionCreateParams.LineItem.PriceData.ProductData.builder()
                .setName(selectedPackage.getName()).build();

        SessionCreateParams.LineItem.PriceData priceData = SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency(stripeRequest.getCurrency() == null ? "vnd" : stripeRequest.getCurrency())
                .setUnitAmount(selectedPackage.getPrice().longValue())
                .setProductData(productData)
                .build();

        SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                .setQuantity(stripeRequest.getQuantity() != null ? stripeRequest.getQuantity() : 1L)
                .setPriceData(priceData)
                .build();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .addLineItem(lineItem)

                .putMetadata("userId", String.valueOf(currentUser.getId()))
                .putMetadata("packageId", String.valueOf(selectedPackage.getId()))
                .putMetadata("points", String.valueOf(selectedPackage.getPoints()))
                .putMetadata("packageName", selectedPackage.getName())
                .build();

        Session session=null;

        try {
            session = Session.create(params);
        } catch (StripeException ex){
            return StripeResponse.builder()
                    .status("FAILED")
                    .message(ex.getMessage())
                    .build();
        }

        return StripeResponse.builder()
                .status("SUCCESS")
                .message("Payment session create")
                .sessionId(session.getId())
                .sessionUrl(session.getUrl())
                .build();


    }

    /**
     * Verifies Stripe checkout session status and ensures paid sessions are fulfilled idempotently.
     */
    public PaymentStatusResponse getCheckoutStatus(String sessionId, Principal principal) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId must not be blank");
        }
        String cleanSessionId = sessionId.trim();
        User currentUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Optional<PaymentTransaction> existingTx = transactionRepository.findByStripeSessionIdWithUser(cleanSessionId);
        if (existingTx.isPresent()) {
            return buildResponseFromTransaction(existingTx.get(), currentUser);
        }

        Stripe.apiKey = secretKey;
        Session session;
        try {
            session = Session.retrieve(cleanSessionId);
        } catch (StripeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or unknown payment session");
        }

        Map<String, String> metadata = session.getMetadata();
        String ownerUserId = metadata != null ? metadata.get("userId") : null;
        if (ownerUserId == null || !ownerUserId.equals(String.valueOf(currentUser.getId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to view this payment session");
        }

        if ("paid".equalsIgnoreCase(session.getPaymentStatus())
                && "complete".equalsIgnoreCase(session.getStatus())) {
            try {
                paymentWebhookService.fulfillOrderDirectly(
                        session.getId(),
                        session.getAmountTotal() != null ? session.getAmountTotal() : 0L,
                        session.getCurrency() != null ? session.getCurrency() : "vnd",
                        metadata
                );
            } catch (DataIntegrityViolationException ignored) {
                // Concurrent webhook already fulfilled this session; re-read committed transaction below.
            }

            PaymentTransaction fulfilledTx = transactionRepository.findByStripeSessionIdWithUser(cleanSessionId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Payment was processed but transaction record could not be loaded"
                    ));
            return buildResponseFromTransaction(fulfilledTx, fulfilledTx.getUser());
        }

        if ("expired".equalsIgnoreCase(session.getStatus())) {
            return PaymentStatusResponse.builder()
                    .sessionId(cleanSessionId)
                    .status("FAILED")
                    .message("Payment session has expired")
                    .currentPoints(currentUser.getPoints())
                    .build();
        }

        return PaymentStatusResponse.builder()
                .sessionId(cleanSessionId)
                .status("PENDING")
                .message("Payment is not completed yet")
                .currentPoints(currentUser.getPoints())
                .build();
    }

    private PaymentStatusResponse buildResponseFromTransaction(PaymentTransaction tx, User currentUser) {
        if (!tx.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to view this payment session");
        }
        int points = tx.getUser().getPoints() != null ? tx.getUser().getPoints() : 0;
        return PaymentStatusResponse.builder()
                .sessionId(tx.getStripeSessionId())
                .status(tx.getStatus().name())
                .message("Payment completed successfully")
                .packageName(tx.getPackageName())
                .pointsAwarded(tx.getPointsAwarded())
                .amount(tx.getAmount())
                .currency(tx.getCurrency())
                .currentPoints(points)
                .createdAt(tx.getCreatedAt())
                .build();
    }

}
