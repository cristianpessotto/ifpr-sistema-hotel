package br.edu.ifpr.palmas.hotel.view.event;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EDTTest
{
  @DisplayName("invokeAndWait executa a ação na EDT")
  @Test
  void invokeAndWaitRunsOnEventDispatchThread()
  {
    var onEdt = new AtomicBoolean();

    EDT.invokeAndWait(() -> onEdt.set(SwingUtilities.isEventDispatchThread()));

    assertTrue(onEdt.get());
  }

  @DisplayName("invokeAndWait executa direto quando já está na EDT")
  @Test
  void invokeAndWaitRunsDirectlyOnEventDispatchThread() throws Exception
  {
    var executed = new AtomicBoolean();

    SwingUtilities.invokeAndWait(() -> EDT.invokeAndWait(() -> executed.set(true)));

    assertTrue(executed.get());
  }

  @DisplayName("invokeLater executa a ação na EDT")
  @Test
  void invokeLaterRunsOnEventDispatchThread() throws Exception
  {
    final var latch = new CountDownLatch(1);
    final var onEdt = new AtomicBoolean();

    EDT.invokeLater(() -> {
      onEdt.set(SwingUtilities.isEventDispatchThread());
      latch.countDown();
    });

    assertTrue(latch.await(2, TimeUnit.SECONDS));
    assertTrue(onEdt.get());
  }
}
