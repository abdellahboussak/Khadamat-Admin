/*
 * Projet : KHADAMAT
 * Fichier : CategoryView.java
 * Description : Categorie de services avec le nombre de services qui l'utilisent
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.model;

public record CategoryView(int id, String nameFr, String nameAr, String description, String icon,
                           boolean active, int serviceCount) {
}
