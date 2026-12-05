/*
 * Projet : KHADAMAT
 * Fichier : CategoryService.java
 * Description : Gestion des categories : creation, modification, activation (jamais de suppression)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.service;

import com.khadamat.admin.dao.CategoryDao;
import com.khadamat.admin.db.TransactionRunner;
import com.khadamat.admin.exception.BusinessRuleException;
import com.khadamat.admin.exception.NotFoundException;
import com.khadamat.admin.exception.ValidationException;
import com.khadamat.admin.model.CategoryView;
import com.khadamat.admin.util.Validators;

import java.util.List;

public class CategoryService {

    private final CategoryDao dao;
    private final AuditService audit;
    private final TransactionRunner tx;

    public CategoryService(CategoryDao dao, AuditService audit, TransactionRunner tx) {
        this.dao = dao;
        this.audit = audit;
        this.tx = tx;
    }

    public List<CategoryView> list() {
        return dao.findAll();
    }

    public int create(long adminId, String nameFr, String nameAr, String description, String icon) {
        String fr = Validators.requireMaxLength("Le nom français", nameFr, 60);
        String ar = optional("Le nom arabe", nameAr, 60);
        String desc = optional("La description", description, 255);
        String ic = optional("L'icône", icon, 40);
        if (dao.nameExists(fr, 0)) {
            throw duplicate(fr);
        }
        return tx.inTransaction(() -> {
            int id = dao.insert(fr, ar, desc, ic);
            audit.log(adminId, "CATEGORY_CREATED", "CATEGORY", (long) id, fr);
            return id;
        });
    }

    public void update(long adminId, int categoryId, String nameFr, String nameAr, String description, String icon) {
        String fr = Validators.requireMaxLength("Le nom français", nameFr, 60);
        String ar = optional("Le nom arabe", nameAr, 60);
        String desc = optional("La description", description, 255);
        String ic = optional("L'icône", icon, 40);
        load(categoryId);
        if (dao.nameExists(fr, categoryId)) {
            throw duplicate(fr);
        }
        tx.inTransaction(() -> {
            dao.update(categoryId, fr, ar, desc, ic);
            audit.log(adminId, "CATEGORY_UPDATED", "CATEGORY", (long) categoryId, fr);
        });
    }

    /** Une categorie inactive n'est plus proposee aux clients ; ses services existants ne sont pas supprimes. */
    public void setActive(long adminId, int categoryId, boolean active) {
        CategoryView category = load(categoryId);
        if (category.active() == active) {
            throw new BusinessRuleException(active ? "Cette catégorie est déjà active." : "Cette catégorie est déjà inactive.");
        }
        tx.inTransaction(() -> {
            dao.setActive(categoryId, active);
            audit.log(adminId, active ? "CATEGORY_ACTIVATED" : "CATEGORY_DEACTIVATED", "CATEGORY",
                    (long) categoryId, category.nameFr());
        });
    }

    private CategoryView load(int categoryId) {
        return dao.findById(categoryId).orElseThrow(() -> new NotFoundException("Catégorie introuvable."));
    }

    private static BusinessRuleException duplicate(String name) {
        return new BusinessRuleException("Une catégorie « " + name + " » existe déjà.");
    }

    /** @return null si le champ est vide */
    private static String optional(String label, String value, int max) {
        if (Validators.isBlank(value)) {
            return null;
        }
        String clean = value.trim();
        if (clean.length() > max) {
            throw new ValidationException(label + " ne doit pas dépasser " + max + " caractères.");
        }
        return clean;
    }
}
