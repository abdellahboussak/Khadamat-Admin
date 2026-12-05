/*
 * Projet : KHADAMAT
 * Fichier : ChatMessage.java
 * Description : Message echange entre client et professionnel (lecture seule)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

import java.time.LocalDateTime;

public record ChatMessage(String senderName, String body, LocalDateTime sentAt) {
}
