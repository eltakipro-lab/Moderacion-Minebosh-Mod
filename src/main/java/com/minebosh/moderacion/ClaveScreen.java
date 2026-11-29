package com.minebosh.moderacion;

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
   private static final int NEGRO = -16777216;
   private static final int NARANJA = -34304;
   private static final int NARANJA_CLARO = -26086;
   private static final int NARANJA_OSCURO = -7718400;
   private static final int NARANJA_ROJIZO = -45824;
   private static final int VERDE_TALLO = -12879330;
   private static final int PANEL_ANCHO = 260;
   private static final int PANEL_ALTO = 140;
   private static final String[] CALABAZA = new String[]{
      "....SS.....", "...OSSOO...", ".OOOOOOOOO.", "OOOOOOOOOOO",
      "OOKOOOOOKOO", "OKKKOOOKKKO", "OOOOOOOOOOO", "OKOKKKKKOKO",
      ".OKKOKOKKO.", "..OOOOOOO.."
   };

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
      int cx = this.width / 2;
      this.panelX = cx - 130;
      this.panelY = this.height / 2 - 70;

      this.campo = new TextFieldWidget(this.textRenderer, cx - 100, this.panelY + 62, 200, 20, Text.literal("Clave"));
      this.campo.setMaxLength(64);
      this.campo.setRenderTextProvider((texto, inicio) ->
            OrderedText.styledForwardsVisitedString("*".repeat(texto.length()), Style.EMPTY.withColor(16751130)));
      this.addDrawableChild(this.campo);
      this.setInitialFocus(this.campo);

      this.botonEntrar = ButtonWidget.builder(textoBoton("Entrar"), b -> this.comprobar())
            .dimensions(cx - 100, this.panelY + 90, 98, 20)
            .build();
      this.addDrawableChild(this.botonEntrar);

      this.addDrawableChild(ButtonWidget.builder(textoBoton("Cancelar"), b -> this.close())
            .dimensions(cx + 2, this.panelY + 90, 98, 20)
            .build());

      this.ultimoMs = System.currentTimeMillis();
      this.actualizarBloqueo();
   }

   private static Text textoBoton(String texto) {
      return Text.literal(texto).styled(s -> s.withColor(16751130).withBold(true));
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
         if (Config.nivelPara(this.campo.getText()) != Config.Nivel.NINGUNO) {
            intentosFallidos = 0;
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

   private static int mezclar(int a, int b, float t) {
      int r = (int)((float)(a >> 16 & 255) * (1.0F - t) + (float)(b >> 16 & 255) * t);
      int g = (int)((float)(a >> 8 & 255) * (1.0F - t) + (float)(b >> 8 & 255) * t);
      int bl = (int)((float)(a & 255) * (1.0F - t) + (float)(b & 255) * t);
      return -16777216 | r << 16 | g << 8 | bl;
   }

   private void dibujarMarco(DrawContext c, int x, int y, int w, int h, int grosor, int color) {
      c.fill(x, y, x + w, y + grosor, color);
      c.fill(x, y + h - grosor, x + w, y + h, color);
      c.fill(x, y, x + grosor, y + h, color);
      c.fill(x + w - grosor, y, x + w, y + h, color);
   }

   private void dibujarCalabaza(DrawContext c, int x, int y, int p) {
      for (int fila = 0; fila < CALABAZA.length; ++fila) {
         String linea = CALABAZA[fila];

         for (int col = 0; col < linea.length(); ++col) {
            char ch = linea.charAt(col);
            int color;
            if (ch == 'O') {
               color = NARANJA;
            } else if (ch == 'S') {
               color = VERDE_TALLO;
            } else {
               if (ch != 'K') {
                  continue;
               }
               color = NEGRO;
            }

            c.fill(x + col * p, y + fila * p, x + (col + 1) * p, y + (fila + 1) * p, color);
         }
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      this.actualizarBloqueo();
      int cx = this.width / 2;
      context.fillGradient(0, 0, this.width, this.height, -16777216, -14020608);
      float pulso = (float)((Math.sin((double)System.currentTimeMillis() / 450.0) + 1.0) / 2.0);
      int colorBorde = mezclar(NARANJA_OSCURO, NARANJA_CLARO, pulso);
      context.fill(this.panelX, this.panelY, this.panelX + PANEL_ANCHO, this.panelY + PANEL_ALTO, NEGRO);
      this.dibujarMarco(context, this.panelX, this.panelY, PANEL_ANCHO, PANEL_ALTO, 2, colorBorde);
      this.dibujarMarco(context, this.panelX + 5, this.panelY + 5, 250, 130, 1, NARANJA_OSCURO);

      int p = 3;
      int anchoCalabaza = CALABAZA[0].length() * p;
      this.dibujarCalabaza(context, this.panelX + 14, this.panelY + 12, p);
      this.dibujarCalabaza(context, this.panelX + PANEL_ANCHO - 14 - anchoCalabaza, this.panelY + 12, p);

      Text titulo = Text.literal("PANEL DE MODERACIÓN").formatted(Formatting.BOLD);
      context.drawCenteredTextWithShadow(this.textRenderer, titulo, cx, this.panelY + 16, NARANJA_CLARO);
      context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("- Solo para el staff -"), cx, this.panelY + 30, -3381760);
      context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Introduce la clave"), cx, this.panelY + 48, NARANJA);

      if (restanteMs > 0L) {
         long seg = (restanteMs + 999L) / 1000L;
         String tiempo = String.format("%d:%02d", seg / 60L, seg % 60L);
         context.drawCenteredTextWithShadow(
               this.textRenderer,
               Text.literal("Demasiados intentos. Espera " + tiempo).formatted(Formatting.BOLD),
               cx, this.panelY + 118, NARANJA_ROJIZO
         );
      } else if (this.error) {
         int quedan = MAX_INTENTOS - intentosFallidos;
         context.drawCenteredTextWithShadow(
               this.textRenderer,
               Text.literal("Clave incorrecta (intentos restantes: " + quedan + ")"),
               cx, this.panelY + 118, NARANJA_ROJIZO
         );
      }

      super.render(context, mouseX, mouseY, delta);
   }
}
