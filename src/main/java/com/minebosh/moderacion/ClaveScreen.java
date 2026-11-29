package com.minebosh.moderacion;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5481;

public class ClaveScreen extends class_437 {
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
   private static final String[] CALABAZA = new String[]{"....SS.....", "...OSSOO...", ".OOOOOOOOO.", "OOOOOOOOOOO", "OOKOOOOOKOO", "OKKKOOOKKKO", "OOOOOOOOOOO", "OKOKKKKKOKO", ".OKKOKOKKO.", "..OOOOOOO.."};
   private class_342 campo;
   private class_4185 botonEntrar;
   private boolean error = false;
   private long ultimoMs;
   private int panelX;
   private int panelY;

   public ClaveScreen() {
      super(class_2561.method_43470("PANEL DE MODERACIÓN"));
   }

   protected void method_25426() {
      int cx = this.field_22789 / 2;
      this.panelX = cx - 130;
      this.panelY = this.field_22790 / 2 - 70;
      this.campo = new class_342(this.field_22793, cx - 100, this.panelY + 62, 200, 20, class_2561.method_43470("Clave"));
      this.campo.method_1880(64);
      this.campo.method_1854((texto, inicio) -> class_5481.method_30747("*".repeat(texto.length()), class_2583.field_24360.method_36139(16751130)));
      this.method_37063(this.campo);
      this.method_48265(this.campo);
      this.botonEntrar = class_4185.method_46430(textoBoton("Entrar"), (b) -> this.comprobar()).method_46434(cx - 100, this.panelY + 90, 98, 20).method_46431();
      this.method_37063(this.botonEntrar);
      this.method_37063(class_4185.method_46430(textoBoton("Cancelar"), (b) -> this.method_25419()).method_46434(cx + 2, this.panelY + 90, 98, 20).method_46431());
      this.ultimoMs = System.currentTimeMillis();
      this.actualizarBloqueo();
   }

   private static class_2561 textoBoton(String texto) {
      return class_2561.method_43470(texto).method_27694((s) -> s.method_36139(16751130).method_10982(true));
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
      this.campo.method_1888(!bloqueado);
      this.botonEntrar.field_22763 = !bloqueado;
   }

   private void comprobar() {
      if (restanteMs <= 0L) {
         if (Config.claveCorrecta(this.campo.method_1882())) {
            intentosFallidos = 0;
            Config.desbloqueado = true;
            this.field_22787.method_1507(new ModeracionScreen());
         } else {
            this.error = true;
            this.campo.method_1852("");
            ++intentosFallidos;
            if (intentosFallidos >= 3) {
               intentosFallidos = 0;
               restanteMs = 300000L;
               this.ultimoMs = System.currentTimeMillis();
               this.actualizarBloqueo();
            }
         }

      }
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode != 257 && keyCode != 335) {
         return super.method_25404(keyCode, scanCode, modifiers);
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

   private void dibujarMarco(class_332 c, int x, int y, int w, int h, int grosor, int color) {
      c.method_25294(x, y, x + w, y + grosor, color);
      c.method_25294(x, y + h - grosor, x + w, y + h, color);
      c.method_25294(x, y, x + grosor, y + h, color);
      c.method_25294(x + w - grosor, y, x + w, y + h, color);
   }

   private void dibujarCalabaza(class_332 c, int x, int y, int p) {
      for(int fila = 0; fila < CALABAZA.length; ++fila) {
         String linea = CALABAZA[fila];

         for(int col = 0; col < linea.length(); ++col) {
            char ch = linea.charAt(col);
            int color;
            if (ch == 'O') {
               color = -34304;
            } else if (ch == 'S') {
               color = -12879330;
            } else {
               if (ch != 'K') {
                  continue;
               }

               color = -16777216;
            }

            c.method_25294(x + col * p, y + fila * p, x + (col + 1) * p, y + (fila + 1) * p, color);
         }
      }

   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      this.actualizarBloqueo();
      int cx = this.field_22789 / 2;
      context.method_25296(0, 0, this.field_22789, this.field_22790, -16777216, -14020608);
      float pulso = (float)((Math.sin((double)System.currentTimeMillis() / (double)450.0F) + (double)1.0F) / (double)2.0F);
      int colorBorde = mezclar(-7718400, -26086, pulso);
      context.method_25294(this.panelX, this.panelY, this.panelX + 260, this.panelY + 140, -16777216);
      this.dibujarMarco(context, this.panelX, this.panelY, 260, 140, 2, colorBorde);
      this.dibujarMarco(context, this.panelX + 5, this.panelY + 5, 250, 130, 1, -7718400);
      int p = 3;
      int anchoCalabaza = CALABAZA[0].length() * p;
      this.dibujarCalabaza(context, this.panelX + 14, this.panelY + 12, p);
      this.dibujarCalabaza(context, this.panelX + 260 - 14 - anchoCalabaza, this.panelY + 12, p);
      class_2561 titulo = class_2561.method_43470("PANEL DE MODERACIÓN").method_27692(class_124.field_1067);
      context.method_27534(this.field_22793, titulo, cx, this.panelY + 16, -26086);
      context.method_27534(this.field_22793, class_2561.method_43470("- Solo para el staff -"), cx, this.panelY + 30, -3381760);
      context.method_27534(this.field_22793, class_2561.method_43470("Introduce la clave"), cx, this.panelY + 48, -34304);
      if (restanteMs > 0L) {
         long seg = (restanteMs + 999L) / 1000L;
         String tiempo = String.format("%d:%02d", seg / 60L, seg % 60L);
         context.method_27534(this.field_22793, class_2561.method_43470("Demasiados intentos. Espera " + tiempo).method_27692(class_124.field_1067), cx, this.panelY + 118, -45824);
      } else if (this.error) {
         int quedan = 3 - intentosFallidos;
         context.method_27534(this.field_22793, class_2561.method_43470("Clave incorrecta (intentos restantes: " + quedan + ")"), cx, this.panelY + 118, -45824);
      }

      super.method_25394(context, mouseX, mouseY, delta);
   }
}
