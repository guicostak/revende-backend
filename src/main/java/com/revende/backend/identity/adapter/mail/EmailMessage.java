package com.revende.backend.identity.adapter.mail;

/** E-mail transacional em texto puro: sem HTML, nada para o filtro de spam estranhar. */
public record EmailMessage(String to, String subject, String text) {}
