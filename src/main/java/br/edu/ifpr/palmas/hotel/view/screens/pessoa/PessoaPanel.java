package br.edu.ifpr.palmas.hotel.view.screens.pessoa;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import br.edu.ifpr.palmas.hotel.controller.PessoaController;
import br.edu.ifpr.palmas.hotel.view.components.EntityTablePanel;
import br.edu.ifpr.palmas.hotel.view.dialog.DialogBox;

/**
 * <h2>{@link PessoaPanel}</h2>
 *
 * Tela de listagem de pessoas, carregada do banco a cada acesso.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class PessoaPanel extends JPanel
{
  private final PessoaController controller;
  private final EntityTablePanel tablePanel;
  private final DefaultTableModel model;

  public PessoaPanel(final PessoaController controller)
  {
    this.controller = controller;

    tablePanel = new EntityTablePanel(
        new String[] {"Id", "Nome", "CPF", "Tipo", "Telefone", "Ativo"},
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

      for (final var pessoa : controller.findAll())
      {
        model.addRow(new Object[] {
            pessoa.id(),
            pessoa.nome(),
            pessoa.cpf(),
            pessoa.tipo(),
            pessoa.telefone(),
            pessoa.ativo() ? "Sim" : "Não"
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
      final var pessoa = controller.findById(id)
          .orElseThrow(() -> new IllegalArgumentException("Pessoa não encontrada."));
      final var editPanel = new PessoaEditPanel(controller, pessoa);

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
      final var addPanel = new PessoaAddPanel(controller);

      rootPane.setGlassPane(addPanel);
      addPanel.setVisible(true);
    }
  }
}
