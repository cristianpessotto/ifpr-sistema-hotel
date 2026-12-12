package br.edu.ifpr.palmas.hotel.view.layout;

import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.FlatClientProperties;

import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties.Property;
import br.edu.ifpr.palmas.hotel.view.event.EventBus;
import br.edu.ifpr.palmas.hotel.view.event.EventType;

/**
 * <h2>{@link NavigationPanel}</h2>
 *
 * Barra com os botões de navegação entre as telas de {@link ScreenPanel}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class NavigationPanel extends JPanel
{
  private static final String ACTIVE_STYLE_CLASS = "NavButtonActive";
  private static final String STYLE_CLASS = "NavButton";
  private static final int SIDE_MARGIN = 40;
  private static final int BUTTON_HEIGHT = 58;

  private final JButton buttonPessoa;
  private final JButton buttonEstadia;
  private final JButton buttonSuite;

  public NavigationPanel()
  {
    putClientProperty(FlatClientProperties.STYLE_CLASS, "NavPanel");

    buttonPessoa = newButton("Pessoas", EventType.SCREEN_PESSOA);
    buttonEstadia = newButton("Estadias", EventType.SCREEN_ESTADIA);
    buttonSuite = newButton("Suítes", EventType.SCREEN_SUITE);

    final var maxWidth =
        ConfigProperties.getInt(Property.APPLICATION_WIDTH, 800) - SIDE_MARGIN * 2;
    final var buttons = new JPanel(new GridLayout(1, 3, 16, 0));

    buttons.add(buttonPessoa);
    buttons.add(buttonEstadia);
    buttons.add(buttonSuite);
    buttons.setOpaque(false);
    buttons.setMaximumSize(new Dimension(maxWidth, BUTTON_HEIGHT));
    buttons.setPreferredSize(new Dimension(maxWidth, BUTTON_HEIGHT));
    buttons.setMinimumSize(new Dimension(0, BUTTON_HEIGHT));

    setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
    setBorder(new EmptyBorder(16, 0, 16, 0));

    add(Box.createHorizontalGlue());
    add(buttons);
    add(Box.createHorizontalGlue());

    EventBus.subscribe(EventType.SCREEN_PESSOA, e -> select(buttonPessoa));
    EventBus.subscribe(EventType.SCREEN_ESTADIA, e -> select(buttonEstadia));
    EventBus.subscribe(EventType.SCREEN_SUITE, e -> select(buttonSuite));

    select(buttonPessoa);
  }

  private void select(final JButton active)
  {
    for (final var button : new JButton[] {buttonPessoa, buttonEstadia, buttonSuite})
    {
      button.putClientProperty(FlatClientProperties.STYLE_CLASS,
          button == active ? STYLE_CLASS + " " + ACTIVE_STYLE_CLASS : STYLE_CLASS);
      SwingUtilities.updateComponentTreeUI(button);
    }
  }

  private static JButton newButton(final String text, final EventType eventType)
  {
    var button = new JButton(text);

    button.addActionListener(e -> EventBus.publish(eventType, null));

    return button;
  }
}
