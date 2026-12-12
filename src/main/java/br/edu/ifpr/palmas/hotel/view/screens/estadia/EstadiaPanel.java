package br.edu.ifpr.palmas.hotel.view.screens.estadia;

import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import br.edu.ifpr.palmas.hotel.controller.EstadiaController;
import br.edu.ifpr.palmas.hotel.controller.PessoaController;
import br.edu.ifpr.palmas.hotel.controller.SuiteController;
import br.edu.ifpr.palmas.hotel.view.components.EntityTablePanel;
import br.edu.ifpr.palmas.hotel.view.dialog.DialogBox;

/**
 * <h2>{@link EstadiaPanel}</h2>
 *
 * Tela de listagem das estadias, carregada do banco a cada acesso.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class EstadiaPanel extends JPanel
{
  private final EstadiaController estadiaController;
  private final PessoaController pessoaController;
  private final SuiteController suiteController;
  private final EntityTablePanel tablePanel;
  private final DefaultTableModel model;

  public EstadiaPanel(
      final EstadiaController estadiaController,
      final PessoaController pessoaController,
      final SuiteController suiteController)
  {
    this.estadiaController = estadiaController;
    this.pessoaController = pessoaController;
    this.suiteController = suiteController;

    tablePanel = new EntityTablePanel(
        new String[] {
            "Id", "Suíte", "Cliente", "Atendente", "Entrada", "Saída", "Dias", "Total",
            "Situação"
        },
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
      final var pessoas = new HashMap<Long, String>();
      final var suites = new HashMap<Long, Integer>();

      for (final var pessoa : pessoaController.findAll())
      {
        pessoas.put(pessoa.id(), pessoa.nome());
      }

      for (final var suite : suiteController.findAll())
      {
        suites.put(suite.id(), suite.numero());
      }

      model.setRowCount(0);

      for (final var estadia : estadiaController.findAll())
      {
        final var suiteNumero = suites.get(estadia.suiteId());
        final var clienteNome = pessoas.get(estadia.clienteId());
        final var atendenteNome = pessoas.get(estadia.atendenteId());

        model.addRow(new Object[] {
            estadia.id(),
            suiteNumero == null ? estadia.suiteId() : suiteNumero,
            clienteNome == null ? estadia.clienteId() : clienteNome,
            atendenteNome == null ? estadia.atendenteId() : atendenteNome,
            estadia.entrada(),
            estadia.saida(),
            estadia.dias(),
            estadia.valorTotal(),
            estadia.situacao(LocalDate.now())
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
      final var estadia = estadiaController.findById(id)
          .orElseThrow(() -> new IllegalArgumentException("Estadia não encontrada."));
      final var editPanel = new EstadiaEditPanel(
          estadiaController, suiteController, pessoaController, estadia);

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
      final var addPanel =
          new EstadiaAddPanel(estadiaController, suiteController, pessoaController);

      rootPane.setGlassPane(addPanel);
      addPanel.setVisible(true);
    }
  }
}
