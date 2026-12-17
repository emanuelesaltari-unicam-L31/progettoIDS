package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

import org.springframework.stereotype.Component;

/**
 * Mockup del sistema di pagamento esterno.
 * Non e' collegato a un provider reale: simula la risposta del servizio
 * restituendo un identificativo di pagamento.
 */
@Component
public class PaymentService {

    public String processPayment(Object dati) {
        if (dati == null) {
            return null;
        }
        return "PAY-" + System.nanoTime();
    }
}
