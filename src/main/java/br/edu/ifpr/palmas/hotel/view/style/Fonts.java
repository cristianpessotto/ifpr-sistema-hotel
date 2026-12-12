package br.edu.ifpr.palmas.hotel.view.style;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.lang.System.Logger.Level;
import java.util.List;

import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ClasspathResources;
import br.edu.ifpr.palmas.hotel.infrastructure.logging.Log;

/**
 * <h2>{@link Fonts}</h2>
 *
 * Registra as fontes TTF no ambiente gráfico usadas pelo programa.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class Fonts
{
  private static final System.Logger LOG = Log.of(Fonts.class);
  private static final List<String> TTF_FONTS = List.of(
      "outfit-regular.ttf",
      "tektur-regular.ttf");

  public static void registerFonts()
  {
    final var environment = GraphicsEnvironment.getLocalGraphicsEnvironment();

    for (final var font : TTF_FONTS)
    {
      try (var stream = ClasspathResources.stream("/fonts/" + font))
      {
        if (!environment.registerFont(Font.createFont(Font.TRUETYPE_FONT, stream)))
        {
          // registerFont retorna false quando a fonte já é conhecida pela JVM.
          LOG.log(Level.DEBUG, "A fonte já estava registrada: " + font);
        }
      }
      catch (final IllegalArgumentException | FontFormatException | IOException e)
      {
        LOG.log(Level.WARNING, "Não foi possível carregar a fonte: " + font, e);
      }
    }
  }
}
