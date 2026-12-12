package br.edu.ifpr.palmas.hotel.view.event;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EventBusTest
{
  @DisplayName("publish entrega o evento ao listener inscrito")
  @Test
  void publishDeliversEventToSubscriber()
  {
    final var received = new ArrayList<String>();
    final Consumer<EventBus.Event<?>> listener = event -> received.add((String) event.data());

    EventBus.subscribe(EventType.SCREEN_NEXT, listener);
    EventBus.publish(EventType.SCREEN_NEXT, "próxima");

    assertEquals(List.of("próxima"), received);

    EventBus.unsubscribe(EventType.SCREEN_NEXT, listener);
  }

  @DisplayName("unsubscribe remove o listener")
  @Test
  void unsubscribeRemovesListener()
  {
    final var received = new ArrayList<String>();
    final Consumer<EventBus.Event<?>> listener = event -> received.add((String) event.data());

    EventBus.subscribe(EventType.SCREEN_NEXT, listener);
    EventBus.unsubscribe(EventType.SCREEN_NEXT, listener);
    EventBus.publish(EventType.SCREEN_NEXT, "próxima");

    assertTrue(received.isEmpty());
  }

  @DisplayName("publish sem listener não lança exceção")
  @Test
  void publishWithoutListenerDoesNotThrow()
  {
    assertDoesNotThrow(() -> EventBus.publish(EventType.SCREEN_PREVIOUS, null));
  }
}
