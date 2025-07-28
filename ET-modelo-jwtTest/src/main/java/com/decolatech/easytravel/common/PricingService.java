package com.decolatech.easytravel.common;

import com.decolatech.easytravel.domain.booking.enums.PaymentMethod;
import com.decolatech.easytravel.domain.bundle.entity.Bundle;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class PricingService {
    public BigDecimal calculateTotalPrice(Bundle bundle, PaymentMethod paymentMethod, Integer installments) {
        BigDecimal initialPrice = BigDecimal.valueOf(bundle.getInitialPrice());
        BigDecimal totalPrice = initialPrice;
        if (paymentMethod == PaymentMethod.PIX) {
            totalPrice = initialPrice.multiply(BigDecimal.valueOf(0.95)); // 5% de desconto
        } else if (paymentMethod == PaymentMethod.DEBIT) {
            totalPrice = initialPrice.multiply(BigDecimal.valueOf(0.90)); // 10% de desconto
        } else if (paymentMethod == PaymentMethod.CREDIT) {
            // Se for crédito e apenas 1 parcela, 8% de desconto
            if (installments != null && installments == 1) {
                totalPrice = initialPrice.multiply(BigDecimal.valueOf(0.92)); // 8% de desconto
            } else if (installments != null && installments > 1 && installments <= 4) {
                // Parcelamento até 4x sem juros, valor total não muda
            }
        } else if (paymentMethod == PaymentMethod.BANK_SLIP) {
            // Sem desconto
        }
        return totalPrice.setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}
