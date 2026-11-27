package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class PaymentAdapterTest {

    @Test
    void traduceTeamEPremioNelPayloadDelServizio() {
        Object[] ricevuti = new Object[1];
        PaymentService paymentService = new PaymentService() {
            @Override
            public String processPayment(Object dati) {
                ricevuti[0] = dati;
                return "PAY-1";
            }
        };
        PaymentAdapter adapter = new PaymentAdapter(paymentService);
        Team team = new Team("Team Alpha");
        team.setCoordinatePagamento("IT60X0542811101000000123456");

        String idPagamento = adapter.erogaPremio(team, 1500.0);

        assertEquals("PAY-1", idPagamento);
        assertInstanceOf(Map.class, ricevuti[0]);
        Map<?, ?> dati = (Map<?, ?>) ricevuti[0];
        assertEquals("Team Alpha", dati.get("team"));
        assertEquals("IT60X0542811101000000123456", dati.get("coordinatePagamento"));
        assertEquals(1500.0, ((Number) dati.get("premio")).doubleValue());
    }
}
