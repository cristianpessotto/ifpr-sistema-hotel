package br.edu.ifpr.palmas.hotel.view.event;

import java.lang.System.Logger.Level;
import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import br.edu.ifpr.palmas.hotel.infrastructure.logging.Log;

/**
 * <h2>{@link EDT}</h2>
 *
 * Executa ações na thread de eventos do Swing, de forma síncrona ou assíncrona. Falhas em
 * {@link #invokeAndWait(Runnable)} são registradas no log e não relançadas.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class EDT
{
  private static final System.Logger LOG = Log.of(EDT.class);

  public static void invokeAndWait(final Runnable action)
  {
    if (SwingUtilities.isEventDispatchThread())
    {
      action.run();
      return;
    }

    try
    {
      SwingUtilities.invokeAndWait(action);
    }
    catch (final InvocationTargetException e)
    {
      LOG.log(Level.WARNING, "Falha ao executar ação na EDT", e.getCause());
    }
    catch (final InterruptedException _)
    {
      Thread.currentThread().interrupt();
    }
  }

  public static void invokeLater(final Runnable action)
  {
    SwingUtilities.invokeLater(action);
  }
}
