package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

import org.springframework.stereotype.Component;
import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;

import java.util.HashMap;
import java.util.Map;

/**
 * Adapter verso il mockup del sistema di pagamento esterno.
 * Traduce Team e premio nel payload atteso da PaymentService.
 */
@Component
public class PaymentAdapter implements PaymentGateway {

    private final PaymentService paymentService;

    public PaymentAdapter(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Override
    public String erogaPremio(Team team, double premioDenaro) {
        Map<String, Object> dati = new HashMap<>();
        dati.put("team", team.getNome());
        dati.put("coordinatePagamento", team.getCoordinatePagamento());
        dati.put("premio", premioDenaro);
        return paymentService.processPayment(dati);
    }
}
