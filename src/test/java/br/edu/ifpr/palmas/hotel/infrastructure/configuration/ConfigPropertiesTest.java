package br.edu.ifpr.palmas.hotel.infrastructure.configuration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties.Property;

class ConfigPropertiesTest
{
  @DisplayName("toda chave de Property existe no application.properties")
  @ParameterizedTest(name = "{0}")
  @EnumSource(Property.class)
  void everyKeyExistsInFile(Property property)
  {
    assertNotNull(ConfigProperties.get(property),
        () -> property.key + " não existe no arquivo de propriedades");
  }

  @DisplayName("chaves obrigatórias não estão vazias")
  @ParameterizedTest(name = "{0}")
  @EnumSource(value = Property.class, names = {"DATABASE_URL", "DATABASE_USERNAME"})
  void requiredKeysAreNotBlank(Property property)
  {
    var value = ConfigProperties.get(property);

    assertFalse(value == null || value.isBlank(),
        () -> property.key + " está vazia no arquivo de propriedades");
  }
}
