package br.edu.ifpr.palmas.hotel.view.components;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.formdev.flatlaf.FlatClientProperties;

import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties.Property;

/**
 * <h2>{@link EntityTablePanel}</h2>
 *
 * Tabela de listagem de uma entidade.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class EntityTablePanel extends JPanel
{
  private static final int SIDE_MARGIN = 40;

  private final JTable table;
  private final DefaultTableModel model;
  private final JButton buttonAdd;
  private final JTextField searchField;
  private final TableRowSorter<DefaultTableModel> sorter;

  public EntityTablePanel(final String[] columns, final Object[][] rows)
  {
    model = new DefaultTableModel(columns, 0)
    {
      @Override
      public boolean isCellEditable(final int row, final int column)
      {
        return false;
      }
    };

    for (final var row : rows)
    {
      model.addRow(row);
    }

    table = new JTable(model);
    table.putClientProperty(FlatClientProperties.STYLE_CLASS, "EntityTable");
    table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    table.getTableHeader().setReorderingAllowed(false);
    table.getTableHeader()
        .putClientProperty(FlatClientProperties.STYLE_CLASS, "EntityTableHeader");
    sorter = new TableRowSorter<>(model);

    for (var column = 0; column < model.getColumnCount(); column++)
    {
      sorter.setComparator(column, EntityTablePanel::compareCells);
    }

    table.setRowSorter(sorter);
    table.setDefaultRenderer(Object.class, new TemporalRenderer());

    final var maxWidth =
        ConfigProperties.getInt(Property.APPLICATION_WIDTH, 800) - SIDE_MARGIN * 2;
    final var scrollPane = new JScrollPane(table);

    scrollPane.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
    scrollPane.getVerticalScrollBar()
        .putClientProperty(FlatClientProperties.STYLE_CLASS, "EntityScrollBar");
    scrollPane.getHorizontalScrollBar()
        .putClientProperty(FlatClientProperties.STYLE_CLASS, "EntityScrollBar");
    scrollPane.setMaximumSize(new Dimension(maxWidth, Integer.MAX_VALUE));
    scrollPane.setPreferredSize(new Dimension(maxWidth, 0));
    scrollPane.setMinimumSize(new Dimension(0, 0));

    buttonAdd = new JButton("Adicionar");
    buttonAdd.putClientProperty(FlatClientProperties.STYLE_CLASS, "AddButton");
    buttonAdd.setPreferredSize(new Dimension(160, 40));
    buttonAdd.setMaximumSize(new Dimension(160, 40));

    searchField = new JTextField();
    searchField.putClientProperty(FlatClientProperties.STYLE_CLASS, "SearchField");
    searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Pesquisar");
    searchField.setPreferredSize(new Dimension(0, 40));
    searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    searchField.addActionListener(e -> filter());

    final var searchButton = new JButton("Pesquisar");

    searchButton.setPreferredSize(new Dimension(160, 40));
    searchButton.setMaximumSize(new Dimension(160, 40));
    searchButton.addActionListener(e -> filter());

    final var addWrapper = new JPanel();

    addWrapper.setOpaque(false);
    addWrapper.setLayout(new BoxLayout(addWrapper, BoxLayout.X_AXIS));
    addWrapper.add(searchField);
    addWrapper.add(Box.createHorizontalStrut(8));
    addWrapper.add(searchButton);
    addWrapper.add(Box.createHorizontalStrut(8));
    addWrapper.add(buttonAdd);

    final var contentPanel = new JPanel(new BorderLayout());

    contentPanel.setOpaque(false);
    contentPanel.setMaximumSize(new Dimension(maxWidth, Integer.MAX_VALUE));
    contentPanel.setPreferredSize(new Dimension(maxWidth, 0));
    contentPanel.setMinimumSize(new Dimension(0, 0));
    contentPanel.add(addWrapper, BorderLayout.NORTH);
    contentPanel.add(scrollPane, BorderLayout.CENTER);

    setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
    add(Box.createHorizontalGlue());
    add(contentPanel);
    add(Box.createHorizontalGlue());
  }

  public JTable getTable()
  {
    return table;
  }

  public void focusSearch()
  {
    searchField.requestFocusInWindow();
  }

  public DefaultTableModel getModel()
  {
    return model;
  }

  public JButton getAddButton()
  {
    return buttonAdd;
  }

  private void filter()
  {
    final var text = searchField.getText().trim();

    sorter.setRowFilter(text.isEmpty()
        ? null
        : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
  }

  @SuppressWarnings("unchecked")
  private static int compareCells(final Object first, final Object second)
  {
    if (first == null || second == null)
    {
      return first == null ? (second == null ? 0 : -1) : 1;
    }
    if (first.getClass().equals(second.getClass()) && first instanceof Comparable)
    {
      return ((Comparable<Object>) first).compareTo(second);
    }

    return first.toString().compareTo(second.toString());
  }

  private static final class TemporalRenderer extends DefaultTableCellRenderer
  {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public Component getTableCellRendererComponent(
        final JTable table,
        final Object value,
        final boolean isSelected,
        final boolean hasFocus,
        final int row,
        final int column)
    {
      super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

      if (value instanceof LocalDate date)
      {
        setText(date.format(DATE));
      }
      else if (value instanceof LocalDateTime dateTime)
      {
        setText(dateTime.format(DATE_TIME));
      }

      return this;
    }
  }
}
