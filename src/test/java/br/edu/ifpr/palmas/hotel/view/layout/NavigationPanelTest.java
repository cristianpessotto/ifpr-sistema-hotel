package br.edu.ifpr.palmas.hotel.view.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.ifpr.palmas.hotel.view.event.EventBus;
import br.edu.ifpr.palmas.hotel.view.event.EventType;

class NavigationPanelTest
{
  @DisplayName("os botões publicam o evento da tela correspondente")
  @Test
  void buttonsPublishScreenEvents() throws Exception
  {
    SwingUtilities.invokeAndWait(() -> {
      final var types = List.of(EventType.SCREEN_PESSOA,
          EventType.SCREEN_ESTADIA,
          EventType.SCREEN_SUITE);
      final var received = new ArrayList<EventType>();
      final var listeners = new ArrayList<Consumer<EventBus.Event<?>>>();

      for (final var type : types)
      {
        final Consumer<EventBus.Event<?>> listener = event -> received.add(type);

        EventBus.subscribe(type, listener);
        listeners.add(listener);
      }

      final var panel = new NavigationPanel();

      assertTrue(click(panel, "Pessoas"));
      assertTrue(click(panel, "Estadias"));
      assertTrue(click(panel, "Suítes"));

      assertEquals(types, received);

      for (var index = 0; index < types.size(); index++)
      {
        EventBus.unsubscribe(types.get(index), listeners.get(index));
      }
    });
  }

  private static boolean click(final Container container, final String text)
  {
    for (final var component : container.getComponents())
    {
      if (component instanceof JButton button && button.getText().equals(text))
      {
        button.doClick();
        return true;
      }
      if (component instanceof Container child && click(child, text))
      {
        return true;
      }
    }

    return false;
  }
}
