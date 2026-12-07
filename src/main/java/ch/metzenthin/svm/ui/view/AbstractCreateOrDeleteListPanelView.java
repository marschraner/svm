package ch.metzenthin.svm.ui.view;

import static ch.metzenthin.svm.ui.components.UiComponentsUtils.setColumnCellRenderers;
import static ch.metzenthin.svm.ui.components.UiComponentsUtils.setJTableColumnWidthAccordingToCellContentAndHeader;
import static ch.metzenthin.svm.ui.components.UiComponentsUtils.setJTableColumnWidthAsPercentages;

import ch.metzenthin.svm.ui.componentmodel.TableModel;
import ch.metzenthin.svm.ui.components.AbstractCreateOrDeleteListPanel;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.RowSorter.SortKey;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;
import lombok.Getter;

/**
 * @author Hans Stamm
 */
public abstract class AbstractCreateOrDeleteListPanelView<T extends AbstractCreateOrDeleteListPanel>
    extends AbstractView<JComponent> {

  @Getter private final JComponent rootComponent;
  protected final T listPanel;
  protected final TableModel<?, ?> tableModel;
  protected final JTable table;
  private final JButton buttonNeu;
  private final JButton buttonLoeschen;
  private final JButton buttonAbbrechen;

  protected AbstractCreateOrDeleteListPanelView(
      TableModel<?, ?> tableModel, T listPanel, boolean sortable, ActionListener closeListener) {
    super(listPanel.getRootComponent());
    this.rootComponent = listPanel.getRootComponent();
    this.listPanel = listPanel;
    this.tableModel = tableModel;
    this.table = listPanel.getTable();
    this.buttonNeu = listPanel.getBtnNeu();
    this.buttonLoeschen = listPanel.getBtnLoeschen();
    this.buttonAbbrechen = listPanel.getBtnAbbrechen();
    configTable(this.table, tableModel);
    if (sortable) {
      configTableColumnsSort();
    }
    addButtonAbbrechenActionListener(closeListener);
  }

  private static void configTable(JTable table, TableModel<?, ?> tableModel) {
    table.setModel(tableModel);

    setColumnCellRenderers(table, tableModel);

    double[] columnWithsPercentages = tableModel.getColumnWidthsPercentages();
    if (columnWithsPercentages != null && columnWithsPercentages.length > 0) {
      setJTableColumnWidthAsPercentages(table, columnWithsPercentages);
    } else if (tableModel.isTableColumnWidthAccordingToCellContentAndHeader()) {
      table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
      setJTableColumnWidthAccordingToCellContentAndHeader(table);
    }

    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  }

  private void configTableColumnsSort() {
    table.setAutoCreateRowSorter(true);

    // Das Setzen der SortKeys muss initial gemacht werden, damit eingefügte Rows am richtigen Ort
    // einsortiert werden.
    List<SortKey> sortKeys = tableModel.getSortKeys();
    if (!sortKeys.isEmpty()) {
      RowSorter<?> rowSorter = table.getRowSorter();
      if (rowSorter instanceof TableRowSorter<?> tableRowSorter) {
        // Damit nach dem Ändern oder Löschen von Rows die Tabellen-Sortierung neu berechnet wird.
        tableRowSorter.setSortsOnUpdates(true);

        Map<Integer, Comparator<?>> comparators = tableModel.getComparatorsByColumnIndex();
        for (Map.Entry<Integer, Comparator<?>> comparatorEntry : comparators.entrySet()) {
          tableRowSorter.setComparator(comparatorEntry.getKey(), comparatorEntry.getValue());
        }
      }
      rowSorter.setSortKeys(sortKeys);
    }
  }

  public void configListeners(Runnable mouseListenerAction, Runnable listSelectionListenerAction) {
    addMouseListener(createMouseListener(mouseListenerAction));
    addListSelectionListener(createListSelectionListener(listSelectionListenerAction));
  }

  private MouseListener createMouseListener(Runnable mouseListenerAction) {
    return new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent me) {
        if (me.getClickCount() == 2) {
          mouseListenerAction.run();
        }
      }
    };
  }

  private ListSelectionListener createListSelectionListener(Runnable listSelectionListenerAction) {
    return e -> {
      if (e.getValueIsAdjusting()) {
        return;
      }
      listSelectionListenerAction.run();
    };
  }

  private void addListSelectionListener(ListSelectionListener listSelectionListener) {
    table.getSelectionModel().addListSelectionListener(listSelectionListener);
  }

  private void addMouseListener(MouseListener mouseListener) {
    table.addMouseListener(mouseListener);
  }

  public int getIndexOfSelectedRow() {
    return table.getSelectedRow();
  }

  public int convertRowIndexToModel() {
    return table.convertRowIndexToModel(table.getSelectedRow());
  }

  public void clearSelection() {
    table.clearSelection();
  }

  public void fireTableDataChanged() {
    tableModel.fireTableDataChanged();
    table.addNotify();
  }

  public void fireTableRowInserted(int indexOfInsertedRow) {
    tableModel.fireTableRowsInserted(indexOfInsertedRow, indexOfInsertedRow);
    int rowIndexToView = table.convertRowIndexToView(indexOfInsertedRow);
    table.changeSelection(rowIndexToView, 0, false, false);
    table.addNotify();
  }

  public void fireTableRowUpdated(int indexOfUpdatedRow) {
    tableModel.fireTableRowsUpdated(indexOfUpdatedRow, indexOfUpdatedRow);
    table.addNotify();
  }

  public void fireTableRowDeleted(int indexOfDeletedRow) {
    tableModel.fireTableRowsDeleted(indexOfDeletedRow, indexOfDeletedRow);
    table.addNotify();
  }

  public void addButtonNeuActionListener(ActionListener actionListener) {
    buttonNeu.addActionListener(actionListener);
  }

  public void addButtonLoeschenActionListener(ActionListener actionListener) {
    buttonLoeschen.addActionListener(actionListener);
  }

  public void addButtonAbbrechenActionListener(ActionListener actionListener) {
    buttonAbbrechen.addActionListener(actionListener);
  }

  public void setButtonLoeschenEnabled(boolean enabled) {
    buttonLoeschen.setEnabled(enabled);
  }

  public void setButtonNeuFocusPainted(boolean focusPainted) {
    buttonNeu.setFocusPainted(focusPainted);
  }

  public void setButtonLoeschenFocusPainted(boolean focusPainted) {
    buttonLoeschen.setFocusPainted(focusPainted);
  }
}
