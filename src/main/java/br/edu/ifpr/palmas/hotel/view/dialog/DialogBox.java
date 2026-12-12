package br.edu.ifpr.palmas.hotel.view.dialog;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JOptionPane;

import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties.Property;
import br.edu.ifpr.palmas.hotel.view.event.EDT;

/**
 * <h2>{@link DialogBox}</h2>
 *
 * Exibe caixas de diálogo como mensagens de informação, aviso, erro, campos de entrada e
 * confirmação.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class DialogBox
{
  private static final String TITLE =
      ConfigProperties.get(Property.APPLICATION_NAME, "Sistema Hotel");

  private DialogBox()
  {}

  public static String ask(final String message)
  {
    final var answer = new AtomicReference<String>();

    EDT.invokeAndWait(() -> answer.set(
        JOptionPane.showInputDialog(null, message, TITLE, JOptionPane.QUESTION_MESSAGE)));

    return answer.get();
  }

  public static boolean confirmError(final String message)
  {
    return confirm(message, JOptionPane.ERROR_MESSAGE);
  }

  public static boolean confirmInfo(final String message)
  {
    return confirm(message, JOptionPane.INFORMATION_MESSAGE);
  }

  public static boolean confirmWarning(final String message)
  {
    return confirm(message, JOptionPane.WARNING_MESSAGE);
  }

  public static void messageError(final String message)
  {
    message(message, JOptionPane.ERROR_MESSAGE);
  }

  public static void messageInfo(final String message)
  {
    message(message, JOptionPane.INFORMATION_MESSAGE);
  }

  public static void messageWarning(final String message)
  {
    message(message, JOptionPane.WARNING_MESSAGE);
  }

  private static boolean confirm(final String message, final int messageType)
  {
    final var confirmed = new AtomicBoolean();

    EDT.invokeAndWait(() -> confirmed.set(JOptionPane.showConfirmDialog(null,
        message,
        TITLE,
        JOptionPane.YES_NO_OPTION,
        messageType) == JOptionPane.YES_OPTION));

    return confirmed.get();
  }

  private static void message(final String message, final int messageType)
  {
    EDT.invokeAndWait(() -> JOptionPane.showMessageDialog(null, message, TITLE, messageType));
  }
}
