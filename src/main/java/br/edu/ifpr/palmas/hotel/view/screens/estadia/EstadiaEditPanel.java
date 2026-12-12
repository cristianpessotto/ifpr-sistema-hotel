package br.edu.ifpr.palmas.hotel.view.screens.estadia;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.format.DateTimeFormatter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.FlatClientProperties;

import br.edu.ifpr.palmas.hotel.controller.EstadiaController;
import br.edu.ifpr.palmas.hotel.controller.PessoaController;
import br.edu.ifpr.palmas.hotel.controller.SuiteController;
import br.edu.ifpr.palmas.hotel.domain.estadia.Estadia;
import br.edu.ifpr.palmas.hotel.domain.pessoa.Pessoa;
import br.edu.ifpr.palmas.hotel.domain.pessoa.TipoPessoa;
import br.edu.ifpr.palmas.hotel.domain.suite.Suite;
import br.edu.ifpr.palmas.hotel.view.components.EntityComboRenderer;
import br.edu.ifpr.palmas.hotel.view.dialog.DialogBox;
import br.edu.ifpr.palmas.hotel.view.event.EventBus;
import br.edu.ifpr.palmas.hotel.view.event.EventType;

/**
 * <h2>{@link EstadiaEditPanel}</h2>
 *
 * Formulário de edição de uma estadia, exibido sobre a tela atual.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class EstadiaEditPanel extends JPanel
{
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  private final EstadiaController controller;
  private final long id;
  private final JComboBox<Suite> suiteCombo = new JComboBox<>();
  private final JComboBox<Pessoa> clienteCombo = new JComboBox<>();
  private final JComboBox<Pessoa> atendenteCombo = new JComboBox<>();
  private final JTextField entradaField = new JTextField();
  private final JTextField saidaField = new JTextField();
  private final JCheckBox canceladaCheck = new JCheckBox();

  public EstadiaEditPanel(
      final EstadiaController controller,
      final SuiteController suiteController,
      final PessoaController pessoaController,
      final Estadia estadia)
  {
    this.controller = controller;
    id = estadia.id();

    putClientProperty(FlatClientProperties.STYLE_CLASS, "EditScreen");
    setLayout(new BorderLayout());

    loadOptions(suiteController, pessoaController);
    selectSuite(suiteCombo, estadia.suiteId());
    selectPessoa(clienteCombo, estadia.clienteId());
    selectPessoa(atendenteCombo, estadia.atendenteId());
    entradaField.setText(estadia.entrada().format(DATE));
    saidaField.setText(estadia.saida().format(DATE));
    canceladaCheck.setSelected(estadia.cancelada());

    final var buttonBack = new JButton("Voltar");
    final var buttonUpdate = new JButton("Atualizar");
    final var buttonDelete = new JButton("Excluir");

    buttonDelete.putClientProperty(FlatClientProperties.STYLE_CLASS, "DangerButton");

    final var formPanel = new JPanel(new GridBagLayout());
    final var formWrapper = new JPanel();

    formPanel.setOpaque(false);
    formPanel.setMaximumSize(new Dimension(640, Integer.MAX_VALUE));
    formPanel.setPreferredSize(new Dimension(640, 0));
    addField(formPanel, 0, "Suíte", suiteCombo);
    addField(formPanel, 1, "Cliente", clienteCombo);
    addField(formPanel, 2, "Atendente", atendenteCombo);
    addField(formPanel, 3, "Entrada", entradaField);
    addField(formPanel, 4, "Saída", saidaField);
    addField(formPanel, 5, "Cancelada", canceladaCheck);
    addFiller(formPanel, 6);

    formWrapper.setOpaque(false);
    formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.X_AXIS));
    formWrapper.setBorder(new EmptyBorder(8, 0, 24, 0));
    formWrapper.add(Box.createHorizontalGlue());
    formWrapper.add(formPanel);
    formWrapper.add(Box.createHorizontalGlue());

    add(buttonRow(buttonBack, buttonUpdate, buttonDelete), BorderLayout.NORTH);
    add(formWrapper, BorderLayout.CENTER);

    buttonBack.addActionListener(e -> close());
    buttonUpdate.addActionListener(e -> update());
    buttonDelete.addActionListener(e -> delete());
  }

  private void loadOptions(
      final SuiteController suiteController,
      final PessoaController pessoaController)
  {
    final var renderer = new EntityComboRenderer();

    suiteCombo.setRenderer(renderer);
    clienteCombo.setRenderer(renderer);
    atendenteCombo.setRenderer(renderer);

    try
    {
      for (final var suite : suiteController.findAll())
      {
        suiteCombo.addItem(suite);
      }

      for (final var cliente : pessoaController.findByTipo(TipoPessoa.CLIENTE))
      {
        clienteCombo.addItem(cliente);
      }

      for (final var atendente : pessoaController.findByTipo(TipoPessoa.ATENDENTE))
      {
        atendenteCombo.addItem(atendente);
      }
    }
    catch (final SQLException e)
    {
      DialogBox.messageError(e.getMessage());
    }
  }

  private void update()
  {
    try
    {
      final var suite = (Suite) suiteCombo.getSelectedItem();
      final var cliente = (Pessoa) clienteCombo.getSelectedItem();
      final var atendente = (Pessoa) atendenteCombo.getSelectedItem();

      if (suite == null || cliente == null || atendente == null)
      {
        throw new IllegalArgumentException("Selecione a suíte, o cliente e o atendente.");
      }

      controller.update(new Estadia(
          id,
          suite.id(),
          cliente.id(),
          atendente.id(),
          EstadiaDate.parse(entradaField.getText(), "A data de entrada"),
          EstadiaDate.parse(saidaField.getText(), "A data de saída"),
          null,
          canceladaCheck.isSelected()));
      DialogBox.messageInfo("Estadia atualizada com sucesso.");
      close();
    }
    catch (final IllegalArgumentException e)
    {
      DialogBox.messageWarning(e.getMessage());
    }
    catch (final SQLException e)
    {
      DialogBox.messageError(e.getMessage());
    }
  }

  private void delete()
  {
    if (JOptionPane.showConfirmDialog(this,
        "Excluir este registro?",
        "Excluir",
        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
    {
      return;
    }

    try
    {
      controller.deleteById(id);
      DialogBox.messageInfo("Estadia excluída com sucesso.");
      close();
    }
    catch (final SQLIntegrityConstraintViolationException e)
    {
      DialogBox.messageWarning(
          "Não é possível excluir: a estadia está vinculada a registros do sistema.");
    }
    catch (final SQLException e)
    {
      DialogBox.messageError(e.getMessage());
    }
  }

  private void close()
  {
    final var rootPane = SwingUtilities.getRootPane(this);

    if (rootPane != null)
    {
      rootPane.getGlassPane().setVisible(false);
      EventBus.publish(EventType.SCREEN_ESTADIA, null);
    }
  }

  private static void selectSuite(final JComboBox<Suite> combo, final long suiteId)
  {
    for (var index = 0; index < combo.getItemCount(); index++)
    {
      if (combo.getItemAt(index).id() == suiteId)
      {
        combo.setSelectedIndex(index);
        return;
      }
    }
  }

  private static void selectPessoa(final JComboBox<Pessoa> combo, final long pessoaId)
  {
    for (var index = 0; index < combo.getItemCount(); index++)
    {
      if (combo.getItemAt(index).id() == pessoaId)
      {
        combo.setSelectedIndex(index);
        return;
      }
    }
  }

  private static JPanel buttonRow(final JButton... buttons)
  {
    final var row = new JPanel(new GridLayout(1, buttons.length, 16, 0));

    row.setOpaque(false);
    row.setMaximumSize(new Dimension(640, 40));
    row.setPreferredSize(new Dimension(640, 40));

    for (final var button : buttons)
    {
      button.setPreferredSize(new Dimension(220, 40));
      row.add(button);
    }

    final var wrapper = new JPanel();

    wrapper.setOpaque(false);
    wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.X_AXIS));
    wrapper.setBorder(new EmptyBorder(16, 0, 16, 0));
    wrapper.add(Box.createHorizontalGlue());
    wrapper.add(row);
    wrapper.add(Box.createHorizontalGlue());

    return wrapper;
  }

  private static void addFiller(final JPanel panel, final int row)
  {
    final var constraints = new GridBagConstraints();

    constraints.gridy = row;
    constraints.weighty = 1d;
    panel.add(Box.createGlue(), constraints);
  }

  private static void addField(
      final JPanel panel,
      final int row,
      final String label,
      final JComponent field)
  {
    if (field instanceof JTextField || field instanceof JComboBox<?>)
    {
      field.setPreferredSize(new Dimension(0, 42));
      field.putClientProperty(FlatClientProperties.STYLE_CLASS,
          field instanceof JComboBox<?> ? "EditField EditCombo" : "EditField");
    }

    final var constraints = new GridBagConstraints();

    constraints.gridy = row;
    constraints.insets = new Insets(8, 8, 8, 8);
    constraints.anchor = GridBagConstraints.WEST;

    constraints.gridx = 0;
    panel.add(new JLabel(label), constraints);

    constraints.gridx = 1;
    constraints.weightx = 1d;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    panel.add(field, constraints);
  }
}
