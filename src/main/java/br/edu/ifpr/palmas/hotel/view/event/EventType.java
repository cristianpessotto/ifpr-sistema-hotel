package br.edu.ifpr.palmas.hotel.view.event;

/**
 * <h2>{@link EventType}</h2>
 *
 * Identifica os eventos publicados no {@link EventBus}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see EventBus
 */
public enum EventType
{
  SCREEN_PREVIOUS,
  SCREEN_NEXT,
  SCREEN_PESSOA,
  SCREEN_ESTADIA,
  SCREEN_SUITE
}
