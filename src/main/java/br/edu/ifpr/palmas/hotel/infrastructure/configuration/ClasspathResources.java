package br.edu.ifpr.palmas.hotel.infrastructure.configuration;

import java.io.InputStream;
import java.net.URL;

/**
 * <h2>{@link ClasspathResources}</h2>
 *
 * Localiza recursos do classpath, como fontes, imagens e temas.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class ClasspathResources
{
  public static InputStream stream(final String path)
  {
    final var stream = ClasspathResources.class.getResourceAsStream(path);
    if (stream == null)
    {
      throw new IllegalArgumentException("Recurso não encontrado no projeto: " + path);
    }
    return stream;
  }

  public static URL url(final String path)
  {
    final var url = ClasspathResources.class.getResource(path);
    if (url == null)
    {
      throw new IllegalArgumentException("Recurso não encontrado no projeto: " + path);
    }
    return url;
  }
}
