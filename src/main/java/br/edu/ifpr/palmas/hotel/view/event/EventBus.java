package br.edu.ifpr.palmas.hotel.view.event;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * <h2>{@link EventBus}</h2>
 *
 * Registra listeners por {@link EventType} e publica eventos para os callbacks inscritos.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see EventType
 */
public final class EventBus
{
  public static final record Event<T>(T data)
  {
  }

  private static final Map<EventType, List<Consumer<Event<?>>>> LISTENERS =
      new EnumMap<>(EventType.class);

  public static <T> void publish(final EventType type, final T data)
  {
    final var consumers = LISTENERS.get(type);

    if (consumers != null)
    {
      for (final var consumer : List.copyOf(consumers))
      {
        consumer.accept(new Event<T>(data));
      }
    }
  }

  public static void subscribe(final EventType type, final Consumer<Event<?>> action)
  {
    LISTENERS.computeIfAbsent(type, key -> new ArrayList<>()).add(action);
  }

  public static void unsubscribe(final EventType type, final Consumer<Event<?>> action)
  {
    final var consumers = LISTENERS.get(type);

    if (consumers != null)
    {
      consumers.remove(action);
    }
  }
}
