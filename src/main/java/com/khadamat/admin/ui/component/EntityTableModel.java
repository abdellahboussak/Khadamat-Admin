/*
 * Projet : KHADAMAT
 * Fichier : EntityTableModel.java
 * Description : Modele de tableau generique : une liste d'objets et des colonnes definies par des fonctions
 * Responsable(s) :
 * - EL OUALI Ahmed
 * - BOUSSAK Abdellah
 * - BOUSSAK Abderrahman
 */
package com.khadamat.admin.ui.component;

import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.util.function.Function;

public class EntityTableModel<T> extends AbstractTableModel {

    public record Column<T>(String title, Function<T, Object> value) {
    }

    private final transient List<Column<T>> columns;
    private transient List<T> rows = List.of();

    public EntityTableModel(List<Column<T>> columns) {
        this.columns = List.copyOf(columns);
    }

    public void setRows(List<T> newRows) {
        this.rows = List.copyOf(newRows);
        fireTableDataChanged();
    }

    public T rowAt(int modelRow) {
        return rows.get(modelRow);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column).title();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return columns.get(columnIndex).value().apply(rows.get(rowIndex));
    }
}
