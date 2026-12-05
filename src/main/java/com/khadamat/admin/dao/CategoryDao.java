/*
 * Projet : KHADAMAT
 * Fichier : CategoryDao.java
 * Description : Contrat d'acces aux categories de services
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.dao;

import com.khadamat.admin.model.CategoryView;

import java.util.List;
import java.util.Optional;

public interface CategoryDao {

    List<CategoryView> findAll();

    Optional<CategoryView> findById(int categoryId);

    /** @param excludeId categorie a ignorer (modification), 0 pour une creation */
    boolean nameExists(String nameFr, int excludeId);

    /** @return identifiant genere */
    int insert(String nameFr, String nameAr, String description, String icon);

    int update(int categoryId, String nameFr, String nameAr, String description, String icon);

    int setActive(int categoryId, boolean active);
}
