package com.xyz.booking.pricing;

import com.xyz.booking.dto.Dtos;
import com.xyz.booking.model.Show;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
public class PricingEngine {
    private static final BigDecimal AFTERNOON_DISCOUNT_RATE = new BigDecimal("0.20");
    private static final BigDecimal THIRD_TICKET_DISCOUNT_RATE = new BigDecimal("0.50");

    public Dtos.PriceBreakdown calculate(Show show, int numberOfTickets) {

        BigDecimal basePrice       = show.getBasePrice();
        boolean    isAfternoon     = show.isAfterNoonShow();

        BigDecimal pricePerTicket  = isAfternoon
                ? basePrice.multiply(BigDecimal.ONE.subtract(AFTERNOON_DISCOUNT_RATE))
                : basePrice;

        pricePerTicket = pricePerTicket.setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalBase          = basePrice.multiply(BigDecimal.valueOf(numberOfTickets));
        BigDecimal afternoonDiscount  = BigDecimal.ZERO;
        BigDecimal thirdTicketDiscount = BigDecimal.ZERO;

        if (isAfternoon) {
            afternoonDiscount = basePrice
                    .subtract(pricePerTicket)
                    .multiply(BigDecimal.valueOf(numberOfTickets))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // 3rd-ticket discount: every ticket at positions 3, 6, 9 ... gets 50% off pricePerTicket
        long thirdTicketCount = numberOfTickets / 3;
        if (thirdTicketCount > 0) {
            thirdTicketDiscount = pricePerTicket
                    .multiply(THIRD_TICKET_DISCOUNT_RATE)
                    .multiply(BigDecimal.valueOf(thirdTicketCount))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal finalAmount = totalBase
                .subtract(afternoonDiscount)
                .subtract(thirdTicketDiscount)
                .setScale(2, RoundingMode.HALF_UP);

        List<String> offers = new ArrayList<>();
        if (isAfternoon)        offers.add("Afternoon Show 20% discount");
        if (thirdTicketCount > 0) offers.add("3rd ticket 50% off ×" + thirdTicketCount);

        return new Dtos.PriceBreakdown(
                totalBase,
                afternoonDiscount,
                thirdTicketDiscount,
                finalAmount,
                String.join(", ", offers)
        );
    }

    /** Per-seat line-item prices (useful for receipt display) */
    public List<BigDecimal> perTicketPrices(Show show, int numberOfTickets) {
        BigDecimal basePrice     = show.getBasePrice();
        boolean    isAfternoon   = show.isAfterNoonShow();

        BigDecimal pricePerTicket = isAfternoon
                ? basePrice.multiply(BigDecimal.ONE.subtract(AFTERNOON_DISCOUNT_RATE))
                .setScale(2, RoundingMode.HALF_UP)
                : basePrice;

        BigDecimal discountedThird = pricePerTicket
                .multiply(BigDecimal.ONE.subtract(THIRD_TICKET_DISCOUNT_RATE))
                .setScale(2, RoundingMode.HALF_UP);

        List<BigDecimal> prices = new ArrayList<>();
        for (int i = 1; i <= numberOfTickets; i++) {
            prices.add(i % 3 == 0 ? discountedThird : pricePerTicket);
        }
        return prices;
    }
}
