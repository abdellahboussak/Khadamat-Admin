/*
 * Projet : KHADAMAT
 * Fichier : FilterCombo.java
 * Description : Liste deroulante de filtre : une entree « Tous » puis les valeurs d'une enumeration
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import com.khadamat.admin.util.Messages;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import java.awt.Component;
import java.util.function.Function;

public class FilterCombo<E extends Enum<E>> extends JComboBox<Object> {

    private static final Object ALL = new Object();

    private final transient Class<E> type;

    public FilterCombo(Class<E> type, Function<E, String> label) {
        this.type = type;
        addItem(ALL);
        for (E value : type.getEnumConstants()) {
            addItem(value);
        }
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                String text = type.isInstance(value) ? label.apply(type.cast(value)) : Messages.get("common.all");
                return super.getListCellRendererComponent(list, text, index, selected, focus);
            }
        });
    }

    /** @return la valeur choisie, ou null pour « Tous » */
    public E selected() {
        Object item = getSelectedItem();
        return type.isInstance(item) ? type.cast(item) : null;
    }
}
