package br.edu.ifpr.palmas.hotel.view.style;

import java.lang.System.Logger.Level;

import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;

import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties.Property;
import br.edu.ifpr.palmas.hotel.infrastructure.logging.Log;
import br.edu.ifpr.palmas.hotel.view.event.EDT;
import br.edu.ifpr.palmas.hotel.view.style.themes.CatppuccinLatteTheme;
import br.edu.ifpr.palmas.hotel.view.style.themes.CatppuccinMochaTheme;

/**
 * <h2>{@link Themes}</h2>
 *
 * Aplica estilos FlatLaf.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see CatppuccinLatteTheme tema claro
 * @see CatppuccinMochaTheme tema escuro
 */
public final class Themes
{
  private static final LookAndFeel DARK = new CatppuccinMochaTheme();
  private static final LookAndFeel LIGHT = new CatppuccinLatteTheme();
  private static final System.Logger LOG = Log.of(Themes.class);

  public static void applyDefaultTheme()
  {
    final var defaultTheme = "dark".equalsIgnoreCase(
        ConfigProperties.get(Property.APPLICATION_THEME)) ? DARK : LIGHT;

    EDT.invokeAndWait(() -> applyTheme(defaultTheme));
  }

  public static void toggleTheme()
  {
    EDT.invokeLater(() -> {
      FlatAnimatedLafChange.showSnapshot();
      applyTheme(FlatLaf.isLafDark() ? LIGHT : DARK);
      FlatAnimatedLafChange.hideSnapshotWithAnimation();
    });
  }

  private static void applySystemFallback()
  {
    try
    {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    }
    catch (final Exception e)
    {
      LOG.log(Level.WARNING, "Não foi possível aplicar nenhum tema", e);
    }
  }

  private static void applyTheme(final LookAndFeel lookAndFeel)
  {
    try
    {
      UIManager.setLookAndFeel(lookAndFeel);
    }
    catch (final UnsupportedLookAndFeelException e)
    {
      LOG.log(Level.WARNING, "Não foi possível aplicar o tema; usando o tema do sistema", e);
      applySystemFallback();
    }

    FlatLaf.updateUI();
  }
}
