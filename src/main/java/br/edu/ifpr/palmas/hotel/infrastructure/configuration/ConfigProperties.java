package br.edu.ifpr.palmas.hotel.infrastructure.configuration;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * <h2>{@link ConfigPropertiesTest}</h2>
 *
 * Lê as propriedades de {@code application.properties} por meio do enum {@link Property}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class ConfigProperties
{
  public enum Property
  {
    APPLICATION_NAME("application.name"),
    APPLICATION_LOGO("application.logo"),
    APPLICATION_THEME("application.theme"),
    APPLICATION_WIDTH("application.width"),
    APPLICATION_HEIGHT("application.height"),
    DATABASE_URL("database.url"),
    DATABASE_USERNAME("database.username"),
    DATABASE_PASSWORD("database.password");

    public final String key;

    Property(final String key)
    {
      this.key = key;
    }
  }

  private static final String PROPERTIES_PATH = "/application.properties";
  private static final Properties PROPERTIES = load();

  public static String get(final Property property)
  {
    return PROPERTIES.getProperty(property.key);
  }

  public static String get(final Property property, final String defaultValue)
  {
    return PROPERTIES.getProperty(property.key, defaultValue);
  }

  public static int getInt(final Property property, final int defaultValue)
  {
    final var value = get(property);

    if (value == null || value.isBlank())
    {
      return defaultValue;
    }

    return Integer.parseInt(value);
  }

  private static Properties load()
  {
    final var properties = new Properties();

    try (var reader =
        new InputStreamReader(ClasspathResources.stream(PROPERTIES_PATH),
            StandardCharsets.UTF_8))
    {
      properties.load(reader);
    }
    catch (final IOException e)
    {
      throw new IllegalStateException("Não foi possível ler application.properties", e);
    }

    return properties;
  }
}
