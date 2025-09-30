package com.example.bankcards.util;

import org.springframework.stereotype.Component;

@Component
public class CardMask {

    public String createCardMask(int last4Numbers) {
        return "**** **** **** " + last4Numbers;
    }

    public String createCardMask(String last4Numbers) {
        return "**** **** **** " + last4Numbers;
    }

}
