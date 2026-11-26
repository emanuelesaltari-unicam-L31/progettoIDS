package com.github.emanuelesaltari_unicam_L31.progettoIDS.adapter;

import com.github.emanuelesaltari_unicam_L31.progettoIDS.model.Team;

public interface PaymentGateway {

    String erogaPremio(Team team, double premioDenaro);
}
