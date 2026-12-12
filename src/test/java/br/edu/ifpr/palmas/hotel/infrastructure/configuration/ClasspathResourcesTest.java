package br.edu.ifpr.palmas.hotel.infrastructure.configuration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClasspathResourcesTest
{
  @DisplayName("url encontra um recurso existente")
  @Test
  void urlFindsExistingResource()
  {
    assertNotNull(ClasspathResources.url("/images/logo-aurora.png"));
  }

  @DisplayName("stream encontra um recurso existente")
  @Test
  void streamFindsExistingResource() throws Exception
  {
    try (var stream = ClasspathResources.stream("/fonts/outfit-regular.ttf"))
    {
      assertNotNull(stream);
    }
  }

  @DisplayName("url lança exceção para recurso inexistente")
  @Test
  void urlThrowsForMissingResource()
  {
    assertThrows(IllegalArgumentException.class,
        () -> ClasspathResources.url("/images/nao-existe.png"));
  }

  @DisplayName("stream lança exceção para recurso inexistente")
  @Test
  void streamThrowsForMissingResource()
  {
    assertThrows(IllegalArgumentException.class,
        () -> ClasspathResources.stream("/images/nao-existe.png"));
  }
}
