/*
 * Projet : KHADAMAT
 * Fichier : TransactionRunner.java
 * Description : Contrat d'execution transactionnelle (permet de tester les services sans MySQL)
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.db;

import java.util.function.Supplier;

public interface TransactionRunner {

    /** Execute work dans une seule transaction : commit si tout reussit, rollback sinon. */
    <T> T inTransaction(Supplier<T> work);

    default void inTransaction(Runnable work) {
        inTransaction(() -> {
            work.run();
            return null;
        });
    }

    /** Pour les tests : pas de transaction, le travail est simplement execute. */
    TransactionRunner NONE = new TransactionRunner() {
        @Override
        public <T> T inTransaction(Supplier<T> work) {
            return work.get();
        }
    };
}
