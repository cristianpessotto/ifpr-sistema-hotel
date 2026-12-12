package br.edu.ifpr.palmas.hotel.view.screens.suite;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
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

import br.edu.ifpr.palmas.hotel.controller.SuiteController;
import br.edu.ifpr.palmas.hotel.domain.suite.CategoriaSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.SituacaoSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.Suite;
import br.edu.ifpr.palmas.hotel.view.dialog.DialogBox;
import br.edu.ifpr.palmas.hotel.view.event.EventBus;
import br.edu.ifpr.palmas.hotel.view.event.EventType;

/**
 * <h2>{@link SuiteAddPanel}</h2>
 *
 * Formulário de cadastro de uma suíte, exibido sobre a tela atual.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class SuiteAddPanel extends JPanel
{
  private final SuiteController controller;
  private final JTextField numeroField = new JTextField();
  private final JComboBox<CategoriaSuite> categoriaCombo =
      new JComboBox<>(CategoriaSuite.values());
  private final JComboBox<SituacaoSuite> situacaoCombo =
      new JComboBox<>(SituacaoSuite.values());
  private final JTextField valorDiariaField = new JTextField();

  public SuiteAddPanel(final SuiteController controller)
  {
    this.controller = controller;

    putClientProperty(FlatClientProperties.STYLE_CLASS, "EditScreen");
    setLayout(new BorderLayout());

    final var buttonBack = new JButton("Voltar");
    final var buttonAdd = new JButton("Adicionar");

    final var formPanel = new JPanel(new GridBagLayout());
    final var formWrapper = new JPanel();

    formPanel.setOpaque(false);
    formPanel.setMaximumSize(new Dimension(640, Integer.MAX_VALUE));
    formPanel.setPreferredSize(new Dimension(640, 0));
    addField(formPanel, 0, "Número", numeroField);
    addField(formPanel, 1, "Categoria", categoriaCombo);
    addField(formPanel, 2, "Situação", situacaoCombo);
    addField(formPanel, 3, "Valor da diária", valorDiariaField);
    addFiller(formPanel, 4);

    formWrapper.setOpaque(false);
    formWrapper.setLayout(new BoxLayout(formWrapper, BoxLayout.X_AXIS));
    formWrapper.setBorder(new EmptyBorder(8, 0, 24, 0));
    formWrapper.add(Box.createHorizontalGlue());
    formWrapper.add(formPanel);
    formWrapper.add(Box.createHorizontalGlue());

    add(buttonRow(buttonBack, buttonAdd), BorderLayout.NORTH);
    add(formWrapper, BorderLayout.CENTER);

    buttonBack.addActionListener(e -> close());
    buttonAdd.addActionListener(e -> add());
  }

  private void add()
  {
    try
    {
      controller.insert(new Suite(
          null,
          Integer.parseInt(numeroField.getText()),
          (CategoriaSuite) categoriaCombo.getSelectedItem(),
          new BigDecimal(valorDiariaField.getText().replace(",", ".")),
          (SituacaoSuite) situacaoCombo.getSelectedItem()));
      DialogBox.messageInfo("Suíte cadastrada com sucesso.");
      close();
    }
    catch (final NumberFormatException e)
    {
      DialogBox.messageWarning("Número e valor da diária devem ser numéricos.");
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

  private void close()
  {
    final var rootPane = SwingUtilities.getRootPane(this);

    if (rootPane != null)
    {
      rootPane.getGlassPane().setVisible(false);
      EventBus.publish(EventType.SCREEN_SUITE, null);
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
