package br.edu.ifpr.palmas.hotel.view.screens.suite;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import br.edu.ifpr.palmas.hotel.controller.SuiteController;
import br.edu.ifpr.palmas.hotel.view.components.EntityTablePanel;
import br.edu.ifpr.palmas.hotel.view.dialog.DialogBox;

/**
 * <h2>{@link SuitePanel}</h2>
 *
 * Tela de listagem de suítes, carregada do banco a cada acesso.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class SuitePanel extends JPanel
{
  private final SuiteController controller;
  private final EntityTablePanel tablePanel;
  private final DefaultTableModel model;

  public SuitePanel(final SuiteController controller)
  {
    this.controller = controller;

    tablePanel = new EntityTablePanel(
        new String[] {"Id", "Número", "Categoria", "Situação", "Valor diária"},
        new Object[0][]);
    final var table = tablePanel.getTable();
    final var addTimer = new Timer(300, e -> openAdd());

    model = tablePanel.getModel();

    addTimer.setRepeats(false);
    tablePanel.getAddButton().addActionListener(e -> addTimer.restart());

    table.addMouseListener(new MouseAdapter()
    {
      @Override
      public void mouseClicked(final MouseEvent e)
      {
        final var row = table.getSelectedRow();

        if (e.getClickCount() == 2 && row >= 0)
        {
          openEdit(table, row);
        }
      }
    });

    setLayout(new BorderLayout());
    add(tablePanel, BorderLayout.CENTER);
  }

  public void refresh()
  {
    try
    {
      model.setRowCount(0);

      for (final var suite : controller.findAll())
      {
        model.addRow(new Object[] {
            suite.id(),
            suite.numero(),
            suite.categoria(),
            suite.situacao(),
            suite.valorDiaria()
        });
      }
    }
    catch (final SQLException e)
    {
      DialogBox.messageError(e.getMessage());
    }

    tablePanel.focusSearch();
  }

  private void openEdit(final JTable table, final int row)
  {
    final var rootPane = SwingUtilities.getRootPane(table);
    final var id = Long.parseLong(String.valueOf(table.getValueAt(row, 0)));

    if (rootPane == null)
    {
      return;
    }

    try
    {
      final var suite = controller.findById(id)
          .orElseThrow(() -> new IllegalArgumentException("Suíte não encontrada."));
      final var editPanel = new SuiteEditPanel(controller, suite);

      rootPane.setGlassPane(editPanel);
      editPanel.setVisible(true);
    }
    catch (final SQLException e)
    {
      DialogBox.messageError(e.getMessage());
    }
    catch (final IllegalArgumentException e)
    {
      DialogBox.messageWarning(e.getMessage());
    }
  }

  private void openAdd()
  {
    final var rootPane = SwingUtilities.getRootPane(this);

    if (rootPane != null)
    {
      final var addPanel = new SuiteAddPanel(controller);

      rootPane.setGlassPane(addPanel);
      addPanel.setVisible(true);
    }
  }
}
