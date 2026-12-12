package br.edu.ifpr.palmas.hotel.view.screens.pessoa;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.FlatClientProperties;

import br.edu.ifpr.palmas.hotel.controller.PessoaController;
import br.edu.ifpr.palmas.hotel.domain.pessoa.Pessoa;
import br.edu.ifpr.palmas.hotel.domain.pessoa.TipoPessoa;
import br.edu.ifpr.palmas.hotel.domain.pessoa.Turno;
import br.edu.ifpr.palmas.hotel.view.dialog.DialogBox;
import br.edu.ifpr.palmas.hotel.view.event.EventBus;
import br.edu.ifpr.palmas.hotel.view.event.EventType;

/**
 * <h2>{@link PessoaEditPanel}</h2>
 *
 * Formulário de edição de uma pessoa, exibido sobre a tela atual. Os campos específicos de cliente
 * ou atendente são habilitados conforme o tipo selecionado.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class PessoaEditPanel extends JPanel
{
  private final PessoaController controller;
  private final long id;
  private final boolean ativo;
  private final JTextField nomeField = new JTextField();
  private final JTextField cpfField = new JTextField();
  private final JComboBox<TipoPessoa> tipoCombo = new JComboBox<>(TipoPessoa.values());
  private final JTextField telefoneField = new JTextField();
  private final JTextField placaField = new JTextField();
  private final JTextField matriculaField = new JTextField();
  private final JComboBox<Turno> turnoCombo = new JComboBox<>(Turno.values());

  public PessoaEditPanel(final PessoaController controller, final Pessoa pessoa)
  {
    this.controller = controller;
    id = pessoa.id();
    ativo = pessoa.ativo();

    putClientProperty(FlatClientProperties.STYLE_CLASS, "EditScreen");
    setLayout(new BorderLayout());

    nomeField.setText(pessoa.nome());
    cpfField.setText(pessoa.cpf());
    tipoCombo.setSelectedItem(pessoa.tipo());
    telefoneField.setText(text(pessoa.telefone()));
    placaField.setText(text(pessoa.placaVeiculo()));
    matriculaField.setText(text(pessoa.matricula()));
    turnoCombo.setSelectedItem(pessoa.turno());
    tipoCombo.addActionListener(e -> updateFields());

    final var buttonBack = new JButton("Voltar");
    final var buttonUpdate = new JButton("Atualizar");
    final var buttonToggle = new JButton(ativo ? "Desativar" : "Ativar");

    buttonToggle.putClientProperty(FlatClientProperties.STYLE_CLASS,
        ativo ? "DangerButton" : "AddButton");

    final var formPanel = new JPanel(new GridBagLayout());
    final var formWrapper = new JPanel();

    formPanel.setOpaque(false);
    formPanel.setMaximumSize(new Dimension(640, Integer.MAX_VALUE));
    formPanel.setPreferredSize(new Dimension(640, 0));
    addField(formPanel, 0, "Nome", nomeField);
    addField(formPanel, 1, "CPF", cpfField);
    addField(formPanel, 2, "Tipo", tipoCombo);
    addField(formPanel, 3, "Telefone", telefoneField);
    addField(formPanel, 4, "Placa do veículo", placaField);
    addField(formPanel, 5, "Matrícula", matriculaField);
    addField(formPanel, 6, "Turno", turnoCombo);
    addFiller(formPanel, 7);

    formWrapper.setOpaque(false);
    formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.X_AXIS));
    formWrapper.setBorder(new EmptyBorder(8, 0, 24, 0));
    formWrapper.add(Box.createHorizontalGlue());
    formWrapper.add(formPanel);
    formWrapper.add(Box.createHorizontalGlue());

    add(buttonRow(buttonBack, buttonUpdate, buttonToggle), BorderLayout.NORTH);
    add(formWrapper, BorderLayout.CENTER);

    buttonBack.addActionListener(e -> close());
    buttonUpdate.addActionListener(e -> update());
    buttonToggle.addActionListener(e -> toggleAtivo());

    updateFields();
  }

  private void updateFields()
  {
    final var cliente = tipoCombo.getSelectedItem() == TipoPessoa.CLIENTE;

    placaField.setEnabled(cliente);
    matriculaField.setEnabled(!cliente);
    turnoCombo.setEnabled(!cliente);
    setDisabledStyle(placaField, !cliente);
    setDisabledStyle(matriculaField, cliente);
  }

  private void update()
  {
    try
    {
      final var tipo = (TipoPessoa) tipoCombo.getSelectedItem();
      final var cliente = tipo == TipoPessoa.CLIENTE;
      final var atualizada = new Pessoa(
          id,
          tipo,
          nomeField.getText(),
          cpfField.getText(),
          telefoneField.getText(),
          cliente ? placaField.getText() : null,
          cliente ? null : matriculaField.getText(),
          cliente ? null : (Turno) turnoCombo.getSelectedItem(),
          ativo);

      controller.update(atualizada);
      DialogBox.messageInfo("Pessoa atualizada com sucesso.");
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

  private void toggleAtivo()
  {
    if (ativo && !DialogBox.confirmWarning(
        "Desativar esta pessoa? Estadias atuais e futuras de clientes serão canceladas."))
    {
      return;
    }

    try
    {
      if (ativo)
      {
        controller.deactivate(id);
      }
      else
      {
        controller.activate(id);
      }

      DialogBox.messageInfo(
          ativo ? "Pessoa desativada com sucesso." : "Pessoa ativada com sucesso.");
      close();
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
      EventBus.publish(EventType.SCREEN_PESSOA, null);
    }
  }

  private static String text(final String value)
  {
    return value == null ? "" : value;
  }

  private static void setDisabledStyle(final JTextField field, final boolean disabled)
  {
    field.putClientProperty(FlatClientProperties.STYLE_CLASS,
        disabled ? "EditFieldDisabled" : "EditField");
    SwingUtilities.updateComponentTreeUI(field);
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
    field.putClientProperty(FlatClientProperties.STYLE_CLASS,
        field instanceof JComboBox<?> ? "EditField EditCombo" : "EditField");
    field.setPreferredSize(new Dimension(0, 42));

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
