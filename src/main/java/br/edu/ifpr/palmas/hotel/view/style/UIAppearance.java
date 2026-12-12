package br.edu.ifpr.palmas.hotel.view.style;

import com.formdev.flatlaf.FlatLaf;

/**
 * <h2>{@link UIAppearance}</h2>
 *
 * Inicializa o estilo da aplicação, registrando as fontes e aplicando o tema padrão.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see Themes
 * @see Fonts
 */
public final class UIAppearance
{
  public static void initialize()
  {
    FlatLaf.registerCustomDefaultsSource("themes");
    Fonts.registerFonts();
    Themes.applyDefaultTheme();
  }
}
