package br.edu.ifpr.palmas.hotel.infrastructure.logging;

/**
 * <h2>{@link Log}</h2>
 *
 * Cria os loggers {@link System.Logger} das classes da aplicação, evitando repetir
 * {@code .class.getName()} em cada chamada.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class Log
{
  private Log()
  {}

  public static System.Logger of(final Class<?> type)
  {
    return System.getLogger(type.getName());
  }
}
