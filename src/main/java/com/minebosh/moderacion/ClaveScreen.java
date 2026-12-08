package com.minebosh.moderacion;

import java.util.Random;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ClaveScreen extends Screen {
   private static final int MAX_INTENTOS = 3;
   private static final long BLOQUEO_MS = 300000L;
   private static int intentosFallidos = 0;
   private static long restanteMs = 0L;

   private static final int ROJO = 0xFFC0302F;
   private static final int VERDE = 0xFF2E8B3E;
   private static final int DORADO = 0xFFFFD700;
   private static final int FONDO_PANEL = 0xDD0F2418;
   private static final int PANEL_ANCHO = 280;
   private static final int PANEL_ALTO = 148;

   private static final String[] SPRITE_ARBOL = new String[]{
      ".....y.....",
      "....vvv....",
      "...vvovv...",
      "...vvvvvv..",
      "..vvyvvovv.",
      "..vvvvvvvv.",
      ".vvvovvvyvv",
      "vvvvvvvvvvv",
      "...ttt.....",
      "...ttt....."
   };

   private int[] estrellas = new int[0];
   private TextFieldWidget campo;
   private ButtonWidget botonEntrar;
   private boolean error = false;
   private long ultimoMs;
   private int panelX;
   private int panelY;

   public ClaveScreen() {
      super(Text.literal("PANEL DE MODERACIÓN"));
   }

   @Override
   protected void init() {
      Random azar = new Random(25L);
      this.estrellas = new int[100];
      for (int i = 0; i < this.estrellas.length; i += 2) {
         this.estrellas[i] = azar.nextInt(Math.max(1, this.width));
         this.estrellas[i + 1] = azar.nextInt(Math.max(1, this.height));
      }

      int cx = this.width / 2;
      this.panelX = cx - PANEL_ANCHO / 2;
      this.panelY = this.height / 2 - PANEL_ALTO / 2;
      this.campo = new TextFieldWidget(this.textRenderer, cx - 100, this.panelY + 66, 200, 20, Text.literal("Clave"));
      this.campo.setMaxLength(64);
      this.campo.setRenderTextProvider((texto, inicio) -> OrderedText.styledForwardsVisitedString("*".repeat(texto.length()), Style.EMPTY.withColor(0xFFD700)));
      this.addDrawableChild(this.campo);
      this.setInitialFocus(this.campo);
      this.botonEntrar = ButtonWidget.builder(textoBoton("Entrar"), (b) -> this.comprobar()).dimensions(cx - 100, this.panelY + 94, 98, 20).build();
      this.addDrawableChild(this.botonEntrar);
      this.addDrawableChild(ButtonWidget.builder(textoBoton("Cancelar"), (b) -> this.close()).dimensions(cx + 2, this.panelY + 94, 98, 20).build());
      this.ultimoMs = System.currentTimeMillis();
      this.actualizarBloqueo();
   }

   private static Text textoBoton(String texto) {
      return Text.literal(texto).styled((s) -> s.withColor(0xFFD700).withBold(true));
   }

   private void actualizarBloqueo() {
      long ahora = System.currentTimeMillis();
      if (restanteMs > 0L) {
         restanteMs -= ahora - this.ultimoMs;
         if (restanteMs <= 0L) {
            restanteMs = 0L;
            this.error = false;
         }
      }

      this.ultimoMs = ahora;
      boolean bloqueado = restanteMs > 0L;
      this.campo.setEditable(!bloqueado);
      this.botonEntrar.active = !bloqueado;
   }

   private void comprobar() {
      if (restanteMs <= 0L) {
         if (Config.claveCorrecta(this.campo.getText())) {
            intentosFallidos = 0;
            Config.desbloqueado = true;
            this.client.setScreen(new ModeracionScreen());
         } else {
            this.error = true;
            this.campo.setText("");
            ++intentosFallidos;
            if (intentosFallidos >= MAX_INTENTOS) {
               intentosFallidos = 0;
               restanteMs = BLOQUEO_MS;
               this.ultimoMs = System.currentTimeMillis();
               this.actualizarBloqueo();
            }
         }
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode != 257 && keyCode != 335) {
         return super.keyPressed(keyCode, scanCode, modifiers);
      } else {
         this.comprobar();
         return true;
      }
   }

   private static int colorArbol(int ch) {
      switch (ch) {
         case 'v': return 0xFF1E7B34;
         case 'o': return 0xFFE8483A;
         case 'y': return 0xFFFFD700;
         case 't': return 0xFF6B3E1E;
         default: return 0;
      }
   }

   private static void dibujarSprite(DrawContext c, String[] filas, int x, int y, int escala, IntUnaryOperator colorDe) {
      for (int fy = 0; fy < filas.length; ++fy) {
         String fila = filas[fy];
         for (int fx = 0; fx < fila.length(); ++fx) {
            int color = colorDe.applyAsInt(fila.charAt(fx));
            if (color != 0) {
               c.fill(x + fx * escala, y + fy * escala, x + (fx + 1) * escala, y + (fy + 1) * escala, color);
            }
         }
      }
   }

   private static void marcoNavidad(DrawContext c, int x0, int y0, int x1, int y1) {
      for (int x = x0; x < x1; x += 4) {
         int xe = Math.min(x + 4, x1);
         int color = ((x / 4) % 2 == 0) ? ROJO : VERDE;
         c.fill(x, y0, xe, y0 + 2, color);
         c.fill(x, y1 - 2, xe, y1, color);
      }
      for (int y = y0; y < y1; y += 4) {
         int ye = Math.min(y + 4, y1);
         int color = ((y / 4) % 2 == 0) ? VERDE : ROJO;
         c.fill(x0, y, x0 + 2, ye, color);
         c.fill(x1 - 2, y, x1, ye, color);
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      this.actualizarBloqueo();
      int cx = this.width / 2;
      long t = System.currentTimeMillis();

      context.fillGradient(0, 0, this.width, this.height, 0xFF0B2A1A, 0xFF3A0D12);

      for (int i = 0; i + 1 < this.estrellas.length; i += 2) {
         double brillo = 0.5 + 0.5 * Math.sin((double) t / 500.0 + i);
         int alfa = 40 + (int) (brillo * 140.0);
         context.fill(this.estrellas[i], this.estrellas[i + 1], this.estrellas[i] + 1, this.estrellas[i + 1] + 1, (alfa << 24) | 0xFFFFFF);
      }

      int ancho = Math.max(1, this.width);
      int alto = Math.max(1, this.height);
      for (int i = 0; i < 60; ++i) {
         double vel = 0.012 + (i % 4) * 0.004;
         int y = (int) (((double) t * vel + i * 37) % alto);
         int x = (int) ((i * 53 + Math.round(Math.sin((double) t / 900.0 + i) * 6.0)) % ancho);
         if (x < 0) {
            x += ancho;
         }
         int tam = i % 3 == 0 ? 2 : 1;
         context.fill(x, y, x + tam, y + tam, 0xDDFFFFFF);
      }

      context.fill(this.panelX, this.panelY, this.panelX + PANEL_ANCHO, this.panelY + PANEL_ALTO, FONDO_PANEL);
      marcoNavidad(context, this.panelX, this.panelY, this.panelX + PANEL_ANCHO, this.panelY + PANEL_ALTO);

      int escala = 3;
      int anchoArbol = SPRITE_ARBOL[0].length() * escala;
      dibujarSprite(context, SPRITE_ARBOL, this.panelX + 12, this.panelY + 12, escala, ClaveScreen::colorArbol);
      dibujarSprite(context, SPRITE_ARBOL, this.panelX + PANEL_ANCHO - 12 - anchoArbol, this.panelY + 12, escala, ClaveScreen::colorArbol);

      Text titulo = Text.literal("✦ PANEL NAVIDEÑO ✦").formatted(Formatting.BOLD);
      context.drawCenteredTextWithShadow(this.textRenderer, titulo, cx, this.panelY + 16, DORADO);
      context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("- Solo para el staff -"), cx, this.panelY + 32, 0xFFA5F0B5);
      context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Introduce la clave"), cx, this.panelY + 50, 0xFFFFFFFF);

      if (restanteMs > 0L) {
         long seg = (restanteMs + 999L) / 1000L;
         String tiempo = String.format("%d:%02d", seg / 60L, seg % 60L);
         context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Demasiados intentos. Espera " + tiempo).formatted(Formatting.BOLD), cx, this.panelY + 122, 0xFFFF6B6B);
      } else if (this.error) {
         int quedan = MAX_INTENTOS - intentosFallidos;
         context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Clave incorrecta (intentos restantes: " + quedan + ")"), cx, this.panelY + 122, 0xFFFF6B6B);
      }

      super.render(context, mouseX, mouseY, delta);
   }
}
