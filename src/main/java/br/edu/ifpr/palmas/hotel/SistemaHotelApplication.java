package br.edu.ifpr.palmas.hotel;

import java.sql.SQLException;

import javax.swing.SwingUtilities;

import br.edu.ifpr.palmas.hotel.infrastructure.persistence.DatabaseConnection;
import br.edu.ifpr.palmas.hotel.view.UIStartup;
import br.edu.ifpr.palmas.hotel.view.dialog.DialogBox;
import br.edu.ifpr.palmas.hotel.view.style.UIAppearance;

/**
 * <h2>{@link SistemaHotelApplication}</h2>
 *
 * Entrypoint e bootstrap da aplicação: prepara o estilo e inicia a interface com base no teste de
 * conexão com o banco.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class SistemaHotelApplication
{
  public static void main(final String... args)
  {
    UIAppearance.initialize();

    if (tryConnect())
    {
      SwingUtilities.invokeLater(UIStartup::start);
    }
  }

  private static boolean tryConnect()
  {
    try (var _ = DatabaseConnection.open())
    {
      return true;
    }
    catch (final SQLException e)
    {
      DialogBox.messageError(e.getMessage());
      return DialogBox.confirmWarning("Você deseja continuar com a execução do programa?");
    }
  }
}
