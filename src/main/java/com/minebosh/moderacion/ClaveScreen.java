package com.minebosh.moderacion;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ClaveScreen extends Screen {
   private static final int MAX_INTENTOS = 3;
   private static final long BLOQUEO_MS = 300_000L;
   private static int intentosFallidos = 0;
   private static long restanteMs = 0L;

   private static final int NEGRO = 0xFF000000;
   private static final int ROJO = 0xFFC0302F;
   private static final int ROJO_OSCURO = 0xFF5A1010;
   private static final int VERDE = 0xFF2E8B3E;
   private static final int DORADO = 0xFFFFD700;
   private static final int BLANCO = 0xFFFFFFFF;
   private static final int FONDO_PANEL = 0xEE0F2418;
   private static final int ROJO_ERROR = 0xFFFF6B6B;
   private static final int CONTORNO_TITULO = 0xFF3A0D12;

   private static final int PANEL_ANCHO = 260;
   private static final int PANEL_ALTO = 140;

   private TextFieldWidget campo;
   private ButtonWidget botonEntrar;
   private boolean error = false;
   private long ultimoMs;
   private int panelX;
   private int panelY;

   public ClaveScreen() {
      super(Text.literal("Panel de moderación"));
   }

   @Override
   protected void init() {
      int cx = this.width / 2;
      this.panelX = cx - PANEL_ANCHO / 2;
      this.panelY = this.height / 2 - PANEL_ALTO / 2;

      this.campo = new TextFieldWidget(this.textRenderer, cx - 100, this.panelY + 62, 200, 20, Text.literal("Clave"));
      this.campo.setMaxLength(64);
      this.campo.setRenderTextProvider((texto, inicio) ->
         Text.literal("*".repeat(texto.length())).setStyle(Style.EMPTY.withColor(0xFFFFAA3A)).asOrderedText());
      this.addDrawableChild(this.campo);
      this.setInitialFocus(this.campo);

      this.botonEntrar = crearBoton("Entrar", cx - 100, this.panelY + 90, 98, () -> this.comprobar());
      this.addDrawableChild(this.botonEntrar);
      this.addDrawableChild(crearBoton("Cancelar", cx + 2, this.panelY + 90, 98, () -> this.close()));

      this.ultimoMs = System.currentTimeMillis();
      this.actualizarBloqueo();
   }

   private static ButtonWidget crearBoton(String texto, int x, int y, int ancho, Runnable accion) {
      return ButtonWidget.builder(Text.literal(texto).styled(s -> s.withColor(0xFFFFAA3A).withBold(true)),
            b -> accion.run())
         .dimensions(x, y, ancho, 20)
         .build();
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
      if (restanteMs > 0L) {
         return;
      }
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

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 257 || keyCode == 335) {
         this.comprobar();
         return true;
      }
      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   private static int mezclar(int a, int b, float t) {
      int r = (int) ((a >> 16 & 255) * (1.0F - t) + (b >> 16 & 255) * t);
      int g = (int) ((a >> 8 & 255) * (1.0F - t) + (b >> 8 & 255) * t);
      int bl = (int) ((a & 255) * (1.0F - t) + (b & 255) * t);
      return NEGRO | r << 16 | g << 8 | bl;
   }

   private static void marco(DrawContext context, int x, int y, int w, int h, int grosor, int color) {
      context.fill(x, y, x + w, y + grosor, color);
      context.fill(x, y + h - grosor, x + w, y + h, color);
      context.fill(x, y, x + grosor, y + h, color);
      context.fill(x + w - grosor, y, x + w, y + h, color);
   }

   private static void marcoNavidad(DrawContext context, int x, int y, int w, int h, int grosor) {
      for (int i = 0; i < w; i += 4) {
         int c = (i / 4) % 2 == 0 ? ROJO : VERDE;
         context.fill(x + i, y, Math.min(x + i + 4, x + w), y + grosor, c);
         context.fill(x + i, y + h - grosor, Math.min(x + i + 4, x + w), y + h, c);
      }
      for (int i = 0; i < h; i += 4) {
         int c = (i / 4) % 2 == 0 ? VERDE : ROJO;
         context.fill(x, y + i, x + grosor, Math.min(y + i + 4, y + h), c);
         context.fill(x + w - grosor, y + i, x + w, Math.min(y + i + 4, y + h), c);
      }
   }

   /** Texto escalado con contorno oscuro para que se lea mejor sobre el panel. */
   private void dibujarTextoGrande(DrawContext context, Text texto, int cx, int y, float escala, int color) {
      TextRenderer tr = this.textRenderer;
      float ancho = tr.getWidth(texto) * escala;
      float x = cx - ancho / 2.0F;

      MatrixStack matrices = context.getMatrices();
      matrices.push();
      matrices.translate(x, y, 0.0F);
      matrices.scale(escala, escala, 1.0F);

      for (int dx = -1; dx <= 1; ++dx) {
         for (int dy = -1; dy <= 1; ++dy) {
            if (dx != 0 || dy != 0) {
               context.drawText(tr, texto, dx, dy, CONTORNO_TITULO, false);
            }
         }
      }
      context.drawText(tr, texto, 0, 0, color, false);

      matrices.pop();
   }

   @Override
   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
      // No llamamos a super: así no se aplica el desenfoque de 1.21.
      this.actualizarBloqueo();
      int cx = this.width / 2;

      context.fill(0, 0, this.width, this.height, 0xFF0B2A1A);
      context.fill(0, this.height / 2, this.width, this.height, 0xFF3A0D12);

      float pulso = (float) ((Math.sin(System.currentTimeMillis() / 450.0) + 1.0) / 2.0);
      context.fill(this.panelX, this.panelY, this.panelX + PANEL_ANCHO, this.panelY + PANEL_ALTO, FONDO_PANEL);
      marcoNavidad(context, this.panelX, this.panelY, PANEL_ANCHO, PANEL_ALTO, 2);
      marco(context, this.panelX + 5, this.panelY + 5, PANEL_ANCHO - 10, PANEL_ALTO - 10, 1, mezclar(ROJO_OSCURO, DORADO, pulso));

      dibujarTextoGrande(context,
         Text.literal("PANEL DE MODERACIÓN").formatted(Formatting.BOLD), cx, this.panelY + 10, 1.5F, DORADO);
      context.drawCenteredTextWithShadow(this.textRenderer,
         Text.literal("✦  ✦  ✦").formatted(Formatting.GOLD), cx, this.panelY + 32, DORADO);

      context.drawCenteredTextWithShadow(this.textRenderer,
         Text.literal("- Solo para el staff -"), cx, this.panelY + 44, 0xFFFF9999);
      context.drawCenteredTextWithShadow(this.textRenderer,
         Text.literal("Introduce la clave"), cx, this.panelY + 52, BLANCO);

      if (restanteMs > 0L) {
         long seg = (restanteMs + 999L) / 1000L;
         String tiempo = String.format("%d:%02d", seg / 60L, seg % 60L);
         context.drawCenteredTextWithShadow(this.textRenderer,
            Text.literal("Demasiados intentos. Espera " + tiempo), cx, this.panelY + 118, ROJO_ERROR);
      } else if (this.error) {
         int quedan = MAX_INTENTOS - intentosFallidos;
         context.drawCenteredTextWithShadow(this.textRenderer,
            Text.literal("Clave incorrecta (intentos restantes: " + quedan + ")"), cx, this.panelY + 118, ROJO_ERROR);
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      // En 1.20.1 el fondo no se dibuja solo: lo pintamos antes de los widgets.
      this.renderBackground(context, mouseX, mouseY, delta);
      super.render(context, mouseX, mouseY, delta);
   }
}
