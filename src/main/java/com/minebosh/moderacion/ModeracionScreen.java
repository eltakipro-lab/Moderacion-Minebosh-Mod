package com.minebosh.moderacion;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Random;
import java.util.function.IntUnaryOperator;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_3532;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import net.minecraft.class_5481;
import net.minecraft.class_640;

public class ModeracionScreen extends class_437 {
   private static final String[] SERVIDORES = new String[]{"lobby", "survival", "skyblock"};
   private static final int ANCHO_ETIQUETA = 190;
   private static final int ANCHO_BOTON = 64;
   private static final int ALTO = 20;
   private static final int ESPACIO = 4;
   private static final int PADDING_PANEL = 12;
   private static final int MARGEN_PANTALLA = 20;
   private static final int FILAS_MIN = 4;
   private static final int FILAS_MAX = 25;
   private static final int ALTO_SUGERENCIA = 12;
   private static final int MAX_SUGERENCIAS = 6;
   private static final int ALTO_ITEM_DESPLEGABLE = 14;
   private static final int ALTO_ITEM_MOTIVO = 16;
   private static final int MAX_MOTIVOS_VISIBLES = 10;
   private static final int REGISTRO_ANCHO = 220;
   private static final int REGISTRO_TITULO_ALTO = 16;
   private static final int COLOR_TITULO = 16753920;
   private static final int COLOR_ACENTO = -29696;
   private static final int COLOR_ANTICHEAT_SUBTITULO = 5635925;
   private static final int COLOR_TEXTO = 16777215;
   private static final int COLOR_SUAVE = 11184810;
   private static final int COLOR_AVISO = 16777045;
   private static final int COLOR_FONDO_PANEL = -803468758;
   private static final int COLOR_FILA_PAR = 553618432;
   private static final int COLOR_SEPARADOR = 1090519039;
   private static final int COLOR_REGISTRO_ACCION = -8585314;
   private static final int COLOR_REGISTRO_RESPUESTA = -6240001;
   private static final int COLOR_SANCION_BAN = -11141291;
   private static final int COLOR_REGISTRO_HORA = -8355712;
   private static final int COLOR_LINEA = -29696;
   private static final Path ARCHIVO_ESTADO = FabricLoader.getInstance().getConfigDir().resolve("moderacion-minebosh-tabs.properties");
   private static final Path ARCHIVO_HISTORIAL = FabricLoader.getInstance().getConfigDir().resolve("moderacion-minebosh-tabs-historial.log");
   private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
   private static final String[] SPRITE_CALABAZA = new String[]{"....ggg.....", "..oooggooo..", ".oooooooooo.", "oooooooooooo", "ooyyooooyyoo", "ooyyooooyyoo", "oooooyyooooo", "ooyyyyyyyyoo", "ooyoyyyyoyoo", ".oooooooooo.", "..oooooooo.."};
   private static final String[] SPRITE_MURCIELAGO_ARRIBA = new String[]{"kk.....kk", "kkk.k.kkk", ".kkkkkkk.", "..kkkkk..", "...k.k..."};
   private static final String[] SPRITE_MURCIELAGO_ABAJO = new String[]{"....k....", ".kk.k.kk.", "kkkkkkkkk", ".kkkkkkk.", "..k...k.."};
   private static final String[] SPRITE_FANTASMA = new String[]{"...wwww...", "..wwwwww..", ".wwwwwwww.", ".wkkwwkkw.", ".wkkwwkkw.", ".wwwwwwww.", ".wwwkkwww.", ".wwwkkwww.", ".wwwwwwww.", ".ww.ww.ww.", "w.ww.ww.ww"};
   private int[] estrellas = new int[0];
   private static final String[] SPRITE_LAPIDA = new String[]{"..ssssss..", ".ssssssss.", "ssssddssss", "ssssddssss", "ssdddddsss", "ssssddssss", "ssssddssss", "ssssssssss", "ssssssssss", "ssssssssss", "gggggggggg"};
   private static final List<LineaAntiCheat> CONTENIDO_ANTICHEAT = List.of(titulo("Tipos de Alertas y su Validez para SS"), subtitulo("Actions (InvalidB)"), texto("Totalmente insegura."), texto("Prohibido llevar a SS solo por esta alerta."), separador(), subtitulo("Timer (mínimo 3 alertas)"), texto("Insegura por sí sola."), texto("Con 3 o más alertas es válida para SS."), separador(), subtitulo("Aim (mínimo 2 alertas)"), texto("Generalmente muy precisa."), texto("Altamente sospechosa de hacks."), texto("Con 2 alertas es válida."), separador(), subtitulo("Invalid A (mínimo 3 alertas)"), texto("Generalmente muy precisa."), texto("Altamente sospechosa de hacks."), texto("Con 3 alertas es válida."), texto("Solo aparece en los logs"), separador(), subtitulo("Range (mínimo 2 alertas)"), texto("No es 100% segura."), texto("Con 2 o más alertas es válida para SS."), separador(), subtitulo("Combat (InvalidC) (mínimo 2 alertas)"), texto("Insegura en varios casos."), texto("Válida con mínimo 2 alertas."), separador(), subtitulo("Clicking (Autoclicker B) (mínimo 1 alerta)"), texto("No se refiere al click normal."), texto("100% confiable."), texto("Con 1 alerta ya es válida para SS."), texto("Aunque en los logs sale como Autoclicker puede llegar a ser autoclicker o hacks."), texto("Cuando lleven por Clicking, preguntar: \"¿Admites uso de hacks o SS?\""), separador(), subtitulo("Autoclicker (mínimo 1 alerta) (Solo sale en logs)"), texto("No es 100% segura."), texto("Con 1 alerta ya es válida."), separador(), subtitulo("AutoSign (mínimo 2 alertas)"), texto("Aún no sabemos al 100% qué detecta exactamente."), texto("En los casos revisados, cuando se llevó a SS por esta alerta el usuario terminó baneado."), texto("Válida con mínimo 2 alertas."), separador(), subtitulo("TriggerBot (mínimo 2 alertas)"), texto("Medianamente segura cuando aparece."), texto("Puede indicar el uso de TriggerBot."), texto("Válida con mínimo 2 alertas."), separador(), subtitulo("AutomatedInventory (Solo combinadas)"), texto("Para llevar a revisión a un usuario por esta alerta SOLO podrá ser por alertas combinadas pero tendrán que tener un mínimo:"), texto("Tiene que tener mínimo 7 ALERTAS de este tipo y una de cualquier otro tipo válidas."), separador(), subtitulo("AutoTool (Solo combinadas)"), texto("Para llevar a revisión a un usuario por esta alerta SOLO podrá ser por alertas combinadas, pero tendrán que tener un mínimo:"), texto("Tiene que tener mínimo 5 ALERTAS de este tipo y una de cualquier otro tipo válidas."), separador(), subtitulo("AutoJumpReset (mínimo 3 alertas)"), texto("No es una alerta totalmente segura."), texto("Aun así, cuando aparece varias veces seguidas normalmente el usuario suele llevar alguna modificación."), texto("Válida con mínimo 3 alertas."), separador(), subtitulo("GroundSpoof"), texto("Totalmente insegura."), texto("Prohibido llevar a SS solo por esta alerta."), separador(), subtitulo("Inventory (mínimo 2 alertas)"), texto("Insegura, pero utilizable."), texto("Con 2 alertas es válida para SS."), separador(), subtitulo("Alertas Combinadas"), texto("Si un usuario activa:"), texto("1 alerta de un tipo"), texto("y 1 alerta de otro tipo distinto"), texto("También es válido llevarlo a SS por alertas combinadas."), texto("Excepto Actions."));
   private static final MensajeSS[] MENSAJES_SS = new MensajeSS[]{new MensajeSS("¿Admites uso de Hacks o prefiere SS? (60s) Si admite su baneo sera mucho menor.", "¿Admites uso de Hacks o prefiere SS? (60s) Si admite su baneo sera mucho menor."), new MensajeSS("30s", "30s"), new MensajeSS("10s", "10s"), new MensajeSS("9s", "9s"), new MensajeSS("8s", "8s"), new MensajeSS("7s", "7s"), new MensajeSS("6s", "6s"), new MensajeSS("5s", "5s"), new MensajeSS("4s", "4s"), new MensajeSS("3s", "3s"), new MensajeSS("2s", "2s"), new MensajeSS("1s", "1s"), new MensajeSS("0s", "0s"), new MensajeSS("Tienes 5 minutos para pasarme tu codigo de AnyDesk.com", "Tienes 5 minutos para pasarme tu codigo de AnyDesk.com"), new MensajeSS("Tiempo terminado", "Tu tiempo se termino.")};
   private Pestana pestanaActual;
   private int paginaMutes;
   private int paginaBaneos;
   private int paginaSS;
   private int filasPorPagina;
   private class_342 campoUsuario;
   private String ultimoUsuario;
   private String ultimoTextoMute;
   private String ultimoTextoBan;
   private class_2561 mensaje;
   private int nivelActual;
   private Config.Motivo motivoMuteSel;
   private Config.Motivo motivoBanSel;
   private class_4185 tabMutesBtn;
   private class_4185 tabBaneosBtn;
   private class_4185 tabSSBtn;
   private class_4185 tabAntiCheatBtn;
   private class_4185 anteriorBtn;
   private class_4185 siguienteBtn;
   private class_4185 logsBtn;
   private class_4185 copiarBanBtn;
   private class_4185 copiarMuteBtn;
   private class_4185 limpiarRegistroBtn;
   private class_4185 historialBtn;
   private class_4185 ssComandoBtn;
   private class_4185 nivelBtn;
   private class_4185 ejecutarBtn;
   private class_4185 serverBtn;
   private boolean servidoresAbierto;
   private boolean motivosAbierto;
   private int motivosScroll;
   private final List<class_5481> anticheatLineasCache;
   private final List<Integer> anticheatColoresCache;
   private final List<Boolean> anticheatSeparadorCache;
   private int anticheatCacheAncho;
   private int anticheatScroll;
   private final List<class_4185> filasBotones;
   private int panelX;
   private int panelAncho;
   private int tituloY;
   private int tabsY;
   private int usuarioY;
   private int filasY0;
   private int paginacionY;
   private int comandoY;
   private int ejecutarY;
   private int accionesY;
   private int utilidadesLabelY;
   private int utilidadesY;
   private int mensajeY;
   private int panelTopY;
   private int panelBottomY;
   private int sugerenciasY;
   private int sugerenciasAncho;
   private boolean mostrarRegistro;
   private int registroX;
   private int registroAncho;
   private int registroCajaTopY;
   private int registroCajaBottomY;
   private int registroContenidoY0;
   private int registroContenidoY1;
   private int registroScroll;
   private boolean registroAutoScroll;
   private final List<class_5481> registroLineasCache;
   private final List<Integer> registroColoresCache;
   private int registroCacheTamano;
   private int registroCacheAncho;

   private static int arcoiris(float desplazamiento) {
      float fase = (float)(System.currentTimeMillis() % 4000L) / 4000.0F;
      float matiz = (fase + desplazamiento) % 1.0F;
      if (matiz < 0.0F) {
         ++matiz;
      }

      return -16777216 | class_3532.method_15369(matiz, 0.85F, 1.0F);
   }

   private static int arcoirisAlfa(float desplazamiento, int alfa) {
      return alfa << 24 | arcoiris(desplazamiento) & 16777215;
   }

   private static void lineaSolida(class_332 context, int x0, int x1, int y, int grosor, int color) {
      context.method_25294(x0, y, x1, y + grosor, color);
   }

   private static void bordeArcoiris(class_332 context, int x0, int y0, int x1, int y1, int grosor, int alfa) {
      for(int x = x0; x < x1; x += 2) {
         int xe = Math.min(x + 2, x1);
         context.method_25294(x, y0, xe, y0 + grosor, arcoirisAlfa((float)(x + y0) / 300.0F, alfa));
         context.method_25294(x, y1 - grosor, xe, y1, arcoirisAlfa((float)(x + y1) / 300.0F, alfa));
      }

      for(int y = y0; y < y1; y += 2) {
         int ye = Math.min(y + 2, y1);
         context.method_25294(x0, y, x0 + grosor, ye, arcoirisAlfa((float)(x0 + y) / 300.0F, alfa));
         context.method_25294(x1 - grosor, y, x1, ye, arcoirisAlfa((float)(x1 + y) / 300.0F, alfa));
      }

   }

   private static void marcoArcoiris(class_332 context, int x0, int y0, int x1, int y1) {
      bordeArcoiris(context, x0 - 2, y0 - 2, x1 + 2, y1 + 2, 1, 64);
      bordeArcoiris(context, x0 - 1, y0 - 1, x1 + 1, y1 + 1, 1, 144);
      bordeArcoiris(context, x0, y0, x1, y1, 2, 255);
   }

   private static void dibujarSprite(class_332 context, String[] filas, int x, int y, int escala, IntUnaryOperator colorDe) {
      for(int fy = 0; fy < filas.length; ++fy) {
         String fila = filas[fy];

         for(int fx = 0; fx < fila.length(); ++fx) {
            int color = colorDe.applyAsInt(fila.charAt(fx));
            if (color != 0) {
               context.method_25294(x + fx * escala, y + fy * escala, x + (fx + 1) * escala, y + (fy + 1) * escala, color);
            }
         }
      }

   }

   private static void dibujarCalabaza(class_332 context, int x, int y, int escala, int desfase) {
      boolean parpadeo = (System.currentTimeMillis() / 250L + (long)desfase) % 2L == 0L;
      int ojos = parpadeo ? -8118 : -19712;
      dibujarSprite(context, SPRITE_CALABAZA, x, y, escala, (ch) -> {
         int var10000;
         switch (ch) {
            case 103 -> var10000 = -12606155;
            case 111 -> var10000 = -34304;
            case 121 -> var10000 = ojos;
            default -> var10000 = 0;
         }

         return var10000;
      });
   }

   private static void dibujarTelarana(class_332 context, int cx, int cy, int dx, int dy, int tam) {
      int color = -1711276033;

      for(int i = 0; i <= tam; ++i) {
         context.method_25294(cx + dx * i, cy, cx + dx * i + 1, cy + 1, color);
         context.method_25294(cx, cy + dy * i, cx + 1, cy + dy * i + 1, color);
         context.method_25294(cx + dx * i, cy + dy * i, cx + dx * i + 1, cy + dy * i + 1, color);
         context.method_25294(cx + dx * i, cy + dy * (i / 2), cx + dx * i + 1, cy + dy * (i / 2) + 1, color);
         context.method_25294(cx + dx * (i / 2), cy + dy * i, cx + dx * (i / 2) + 1, cy + dy * i + 1, color);
      }

      for(int r = tam / 3; r <= tam; r += tam / 3) {
         for(int grados = 0; grados <= 90; grados += 3) {
            double rad = Math.toRadians((double)grados);
            int px = cx + dx * (int)Math.round((double)r * Math.cos(rad));
            int py = cy + dy * (int)Math.round((double)r * Math.sin(rad));
            context.method_25294(px, py, px + 1, py + 1, color);
         }
      }

   }

   private static void dibujarArana(class_332 context, int x) {
      double t = (double)System.currentTimeMillis() / (double)700.0F;
      int largo = 14 + (int)Math.round((double)6.0F * Math.sin(t));
      context.method_25294(x, 0, x + 1, largo, -855638017);
      int pata = -7697782;
      context.method_25294(x - 5, largo + 1, x - 2, largo + 2, pata);
      context.method_25294(x - 4, largo + 3, x - 2, largo + 4, pata);
      context.method_25294(x + 3, largo + 1, x + 6, largo + 2, pata);
      context.method_25294(x + 3, largo + 3, x + 5, largo + 4, pata);
      context.method_25294(x - 2, largo, x + 3, largo + 5, -12961222);
      context.method_25294(x - 1, largo + 1, x, largo + 2, -57312);
      context.method_25294(x + 1, largo + 1, x + 2, largo + 2, -57312);
   }

   private static void dibujarLuna(class_332 context, int cx, int cy) {
      int radio = 11;

      for(int yy = -radio; yy <= radio; ++yy) {
         int ancho = (int)Math.sqrt((double)(radio * radio - yy * yy));
         context.method_25294(cx - ancho, cy + yy, cx + ancho, cy + yy + 1, -2896);
      }

      int crater = -1648496;
      context.method_25294(cx - 5, cy - 4, cx - 2, cy - 1, crater);
      context.method_25294(cx + 2, cy + 1, cx + 6, cy + 4, crater);
      context.method_25294(cx - 3, cy + 5, cx - 1, cy + 7, crater);
   }

   private void dibujarAmbienteHalloween(class_332 context) {
      long t = System.currentTimeMillis();
      context.method_25296(0, 0, this.field_22789, this.field_22790, -1875244194, -2130744832);

      for(int i = 0; i + 1 < this.estrellas.length; i += 2) {
         double brillo = (double)0.5F + (double)0.5F * Math.sin((double)t / (double)500.0F + (double)i);
         int alfa = 40 + (int)(brillo * (double)140.0F);
         context.method_25294(this.estrellas[i], this.estrellas[i + 1], this.estrellas[i] + 1, this.estrellas[i + 1] + 1, alfa << 24 | 16777215);
      }

      int limite = this.mostrarRegistro ? this.registroX + this.registroAncho + 8 : this.panelX + this.panelAncho + 12;
      int lunaX = this.field_22789 - 30;
      if (lunaX - 12 >= limite + 4) {
         dibujarLuna(context, lunaX, 30);
      }

      int fantasmaX = this.field_22789 - 52;
      if (fantasmaX >= limite + 4) {
         int fantasmaY = this.field_22790 - 70 + (int)Math.round((double)6.0F * Math.sin((double)t / (double)600.0F));
         dibujarSprite(context, SPRITE_FANTASMA, fantasmaX, fantasmaY, 3, (ch) -> {
            int var10000;
            switch (ch) {
               case 107 -> var10000 = -16777216;
               case 119 -> var10000 = -855638017;
               default -> var10000 = 0;
            }

            return var10000;
         });
      }

      for(int i = 0; i < 4; ++i) {
         double velocidad = 0.05 + (double)i * 0.015;
         int recorrido = this.field_22789 + 60;
         int x = (int)(((double)t * velocidad + (double)(i * 97)) % (double)recorrido) - 30;
         int y = 30 + i * (this.field_22790 / 5) + (int)Math.round((double)14.0F * Math.sin((double)t / (double)400.0F + (double)i * 1.7));
         boolean alasArriba = (t / 150L + (long)i) % 2L == 0L;
         dibujarSprite(context, alasArriba ? SPRITE_MURCIELAGO_ARRIBA : SPRITE_MURCIELAGO_ABAJO, x, y, 2, (ch) -> ch == 107 ? -16777216 : 0);
      }

      this.dibujarCementerio(context);
      this.dibujarNiebla(context, t);
      this.dibujarBrasas(context, t);
      this.dibujarOjos(context, t);
   }

   private static void dibujarHalo(class_332 context, int cx, int cy, int radio) {
      for(int r = radio; r > 0; r -= 3) {
         for(int yy = -r; yy <= r; ++yy) {
            int ancho = (int)Math.sqrt((double)(r * r - yy * yy));
            context.method_25294(cx - ancho, cy + yy, cx + ancho, cy + yy + 1, 352291840);
         }
      }

   }

   private void dibujarCementerio(class_332 context) {
      context.method_25294(0, this.field_22790 - 3, this.field_22789, this.field_22790, -15595496);
      int i = 0;

      for(int x = 10; x < this.field_22789 - 20; x += 56) {
         int y = this.field_22790 - 14;
         if (i % 3 == 1) {
            dibujarSprite(context, SPRITE_LAPIDA, x, y, 1, (ch) -> {
               int var10000;
               switch (ch) {
                  case 100 -> var10000 = -12961212;
                  case 103 -> var10000 = -13735128;
                  case 115 -> var10000 = -9539974;
                  default -> var10000 = 0;
               }

               return var10000;
            });
         } else {
            dibujarHalo(context, x + 6, y + 5, 12);
            dibujarCalabaza(context, x, y, 1, i);
         }

         ++i;
      }

   }

   private void dibujarNiebla(class_332 context, long t) {
      for(int i = 0; i < 4; ++i) {
         int ancho = 140 + i * 40;
         int x = (int)(t / (long)(30 + i * 12) % (long)(this.field_22789 + ancho)) - ancho;
         int y = this.field_22790 - 30 - i * 5;
         int alfa = 24 + i * 4;
         context.method_25296(x, y, x + ancho, y + 14, 16777215, alfa << 24 | 16777215);
      }

      context.method_25296(0, this.field_22790 - 22, this.field_22789, this.field_22790, 12099839, 1085841663);
   }

   private void dibujarBrasas(class_332 context, long t) {
      int ancho = Math.max(1, this.field_22789);

      for(int i = 0; i < 28; ++i) {
         double vel = 0.012 + (double)(i % 5) * 0.005;
         int y = this.field_22790 - (int)(((double)t * vel + (double)(i * 41)) % (double)Math.max(1, this.field_22790));
         int x = (i * 67 + (int)Math.round(Math.sin((double)t / (double)900.0F + (double)i) * (double)8.0F)) % ancho;
         if (x < 0) {
            x += ancho;
         }

         int alfa = 80 + (int)((double)100.0F * ((double)0.5F + (double)0.5F * Math.sin((double)t / (double)200.0F + (double)i)));
         int tam = i % 3 == 0 ? 2 : 1;
         context.method_25294(x, y, x + tam, y + tam, alfa << 24 | (i % 2 == 0 ? 16747520 : 16765514));
      }

   }

   private void dibujarOjos(class_332 context, long t) {
      int[] colores = new int[]{-57312, -8118, -11141291, -57312};

      for(int i = 0; i < 4; ++i) {
         if ((t / 400L + (long)(i * 7)) % 12L != 0L) {
            int y = this.field_22790 / 5 * (i + 1);
            context.method_25294(2, y, 4, y + 2, colores[i]);
            context.method_25294(6, y, 8, y + 2, colores[i]);
         }
      }

   }

   private static LineaAntiCheat titulo(String t) {
      return new LineaAntiCheat(t, ModeracionScreen.TipoLineaAntiCheat.TITULO);
   }

   private static LineaAntiCheat subtitulo(String t) {
      return new LineaAntiCheat(t, ModeracionScreen.TipoLineaAntiCheat.SUBTITULO);
   }

   private static LineaAntiCheat texto(String t) {
      return new LineaAntiCheat(t, ModeracionScreen.TipoLineaAntiCheat.TEXTO);
   }

   private static LineaAntiCheat separador() {
      return new LineaAntiCheat("", ModeracionScreen.TipoLineaAntiCheat.SEPARADOR);
   }

   public ModeracionScreen() {
      super(class_2561.method_30163("Moderación Minebosh"));
      this.pestanaActual = ModeracionScreen.Pestana.MUTES;
      this.paginaMutes = 0;
      this.paginaBaneos = 0;
      this.paginaSS = 0;
      this.filasPorPagina = 6;
      this.ultimoUsuario = "";
      this.ultimoTextoMute = "";
      this.ultimoTextoBan = "";
      this.mensaje = class_2561.method_43473();
      this.nivelActual = 1;
      this.motivoMuteSel = null;
      this.motivoBanSel = null;
      this.servidoresAbierto = false;
      this.motivosAbierto = false;
      this.motivosScroll = 0;
      this.anticheatLineasCache = new ArrayList();
      this.anticheatColoresCache = new ArrayList();
      this.anticheatSeparadorCache = new ArrayList();
      this.anticheatCacheAncho = -1;
      this.anticheatScroll = 0;
      this.filasBotones = new ArrayList();
      this.registroScroll = 0;
      this.registroAutoScroll = true;
      this.registroLineasCache = new ArrayList();
      this.registroColoresCache = new ArrayList();
      this.registroCacheTamano = -1;
      this.registroCacheAncho = -1;
      this.cargarEstado();
      ModeracionScreen.RegistroModeracion.asegurarRegistro();
   }

   protected void method_25426() {
      this.panelAncho = 398;
      this.servidoresAbierto = false;
      this.motivosAbierto = false;
      Random azar = new Random(31L);
      this.estrellas = new int[120];

      for(int i = 0; i < this.estrellas.length; i += 2) {
         this.estrellas[i] = azar.nextInt(Math.max(1, this.field_22789));
         this.estrellas[i + 1] = azar.nextInt(Math.max(1, this.field_22790));
      }

      this.panelX = 20;
      this.panelTopY = 20;
      this.panelBottomY = this.field_22790 - 20;
      this.registroAncho = 220;
      int bordeDerechoPanel = this.panelX + this.panelAncho + 12;
      this.registroX = bordeDerechoPanel + 8;
      this.registroCajaTopY = this.panelTopY;
      this.registroCajaBottomY = this.panelBottomY;
      this.mostrarRegistro = this.registroX + this.registroAncho + 20 <= this.field_22789 && this.registroCajaBottomY - this.registroCajaTopY >= 80;
      this.tabsY = this.panelTopY + 12;
      this.tituloY = this.tabsY - 20;
      int cuartoTab = (this.panelAncho - 12) / 4;
      int ultimoTabAncho = this.panelAncho - cuartoTab * 3 - 12;
      this.tabMutesBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Mutes"), (b) -> this.cambiarPestana(ModeracionScreen.Pestana.MUTES)).dimensions(this.panelX, this.tabsY, cuartoTab, 20).build();
      this.tabBaneosBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Baneos"), (b) -> this.cambiarPestana(ModeracionScreen.Pestana.BANEOS)).dimensions(this.panelX + cuartoTab + 4, this.tabsY, cuartoTab, 20).build();
      this.tabSSBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("SS"), (b) -> this.cambiarPestana(ModeracionScreen.Pestana.SS)).dimensions(this.panelX + (cuartoTab + 4) * 2, this.tabsY, cuartoTab, 20).build();
      this.tabAntiCheatBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("AntiCheat"), (b) -> this.cambiarPestana(ModeracionScreen.Pestana.ANTICHEAT)).dimensions(this.panelX + (cuartoTab + 4) * 3, this.tabsY, ultimoTabAncho, 20).build();
      this.method_37063(this.tabMutesBtn);
      this.method_37063(this.tabBaneosBtn);
      this.method_37063(this.tabSSBtn);
      this.method_37063(this.tabAntiCheatBtn);
      this.usuarioY = this.tabsY + 20 + 8;
      int anchoBotonUsuario = 54;
      int anchoBotonesUsuario = anchoBotonUsuario * 3 + 8;
      this.campoUsuario = new class_342(this.field_22793, this.panelX, this.usuarioY, this.panelAncho - anchoBotonesUsuario - 4, 20, class_2561.method_30163("Usuario"));
      this.campoUsuario.method_1880(32);
      this.campoUsuario.method_1887("Nombre del usuario");
      this.campoUsuario.method_1852(this.ultimoUsuario);
      this.campoUsuario.method_1863((texto) -> {
         this.ultimoUsuario = texto;
         this.guardarEstado();
      });
      this.method_37063(this.campoUsuario);
      this.sugerenciasY = this.usuarioY + 20 + 1;
      this.sugerenciasAncho = this.campoUsuario.method_25368();
      int xBotonesUsuario = this.panelX + this.panelAncho - anchoBotonesUsuario;
      this.historialBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Historial"), (b) -> this.ejecutarHistorial()).dimensions(xBotonesUsuario, this.usuarioY, anchoBotonUsuario, 20).build();
      this.method_37063(this.historialBtn);
      this.ssComandoBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("SS"), (b) -> this.ejecutarSS()).dimensions(xBotonesUsuario + anchoBotonUsuario + 4, this.usuarioY, anchoBotonUsuario, 20).build();
      this.method_37063(this.ssComandoBtn);
      this.campoUsuario.field_22764 = this.pestanaActual != ModeracionScreen.Pestana.ANTICHEAT;
      this.historialBtn.field_22764 = this.pestanaActual != ModeracionScreen.Pestana.ANTICHEAT;
      this.ssComandoBtn.field_22764 = this.pestanaActual != ModeracionScreen.Pestana.ANTICHEAT;
      this.logsBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Logs"), (b) -> this.ejecutarLogs()).dimensions(xBotonesUsuario + (anchoBotonUsuario + 4) * 2, this.usuarioY, anchoBotonUsuario, 20).build();
      this.logsBtn.field_22764 = this.pestanaActual == ModeracionScreen.Pestana.BANEOS;
      this.method_37063(this.logsBtn);
      this.filasY0 = this.usuarioY + 20 + 12;
      int reservaInferior = 164;
      int espacioParaFilas = this.panelBottomY - this.filasY0 - 4 - reservaInferior;
      int filasCalculadas = espacioParaFilas / 24;
      this.filasPorPagina = Math.max(4, Math.min(25, filasCalculadas));
      this.paginacionY = this.filasY0 + this.filasPorPagina * 24 + 4;
      this.comandoY = this.paginacionY + 20 + 8;
      this.ejecutarY = this.comandoY + 12 + 4;
      this.accionesY = this.ejecutarY + 20 + 12;
      this.anteriorBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("◀"), (b) -> this.cambiarPagina(-1)).dimensions(this.panelX, this.paginacionY, 40, 20).build();
      this.siguienteBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("▶"), (b) -> this.cambiarPagina(1)).dimensions(this.panelX + this.panelAncho - 40, this.paginacionY, 40, 20).build();
      this.method_37063(this.anteriorBtn);
      this.method_37063(this.siguienteBtn);
      int anchoNivel = 100;
      boolean pestanaSancion = this.pestanaActual == ModeracionScreen.Pestana.MUTES || this.pestanaActual == ModeracionScreen.Pestana.BANEOS;
      int var10001 = this.nivelActual;
      this.nivelBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Nivel: #" + var10001), (b) -> this.cambiarNivel()).dimensions(this.panelX, this.ejecutarY, anchoNivel, 20).build();
      this.nivelBtn.field_22764 = pestanaSancion;
      this.method_37063(this.nivelBtn);
      this.ejecutarBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163(this.pestanaActual == ModeracionScreen.Pestana.MUTES ? "Mutear" : "Banear"), (b) -> this.ejecutarSeleccion()).dimensions(this.panelX + anchoNivel + 4, this.ejecutarY, this.panelAncho - anchoNivel - 4, 20).build();
      this.ejecutarBtn.field_22764 = pestanaSancion;
      this.method_37063(this.ejecutarBtn);
      int anchoCopiar = this.panelAncho - 90 - 4;
      this.copiarBanBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Copiar Último Ban"), (b) -> this.copiarUltimoBan()).dimensions(this.panelX, this.accionesY, anchoCopiar, 20).build();
      this.copiarBanBtn.field_22764 = this.pestanaActual == ModeracionScreen.Pestana.BANEOS;
      this.method_37063(this.copiarBanBtn);
      this.copiarMuteBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Copiar Último Mute"), (b) -> this.copiarUltimoMute()).dimensions(this.panelX, this.accionesY, anchoCopiar, 20).build();
      this.copiarMuteBtn.field_22764 = this.pestanaActual == ModeracionScreen.Pestana.MUTES;
      this.method_37063(this.copiarMuteBtn);
      class_4185 cerrarBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Cerrar"), (b) -> this.method_25419()).dimensions(this.panelX + this.panelAncho - 90, this.accionesY, 90, 20).build();
      this.method_37063(cerrarBtn);
      this.utilidadesLabelY = this.accionesY + 20 + 12;
      this.utilidadesY = this.utilidadesLabelY + 10;
      int anchoUtil = (this.panelAncho - 20) / 6;
      int xUtil = this.panelX;
      class_4185 vanishBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Vanish"), (b) -> this.enviar("vanish")).dimensions(xUtil, this.utilidadesY, anchoUtil, 20).build();
      this.method_37063(vanishBtn);
      xUtil += anchoUtil + 4;
      class_4185 flyBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Fly"), (b) -> this.enviar("fly")).dimensions(xUtil, this.utilidadesY, anchoUtil, 20).build();
      this.method_37063(flyBtn);
      xUtil += anchoUtil + 4;
      class_4185 velSueloBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Vel. Suelo"), (b) -> this.enviar("flyspeed walk 10")).dimensions(xUtil, this.utilidadesY, anchoUtil, 20).build();
      this.method_37063(velSueloBtn);
      xUtil += anchoUtil + 4;
      class_4185 velVueloBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Vel. Vuelo"), (b) -> this.enviar("flyspeed fly 4")).dimensions(xUtil, this.utilidadesY, anchoUtil, 20).build();
      this.method_37063(velVueloBtn);
      xUtil += anchoUtil + 4;
      class_4185 alertsBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Alertas"), (b) -> this.enviar("alerts")).dimensions(xUtil, this.utilidadesY, anchoUtil, 20).build();
      this.method_37063(alertsBtn);
      xUtil += anchoUtil + 4;
      this.serverBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Server ▾"), (b) -> {
         this.motivosAbierto = false;
         this.servidoresAbierto = !this.servidoresAbierto;
      }).dimensions(xUtil, this.utilidadesY, this.panelX + this.panelAncho - xUtil, 20).build();
      this.method_37063(this.serverBtn);
      this.mensajeY = this.utilidadesY + 20 + 14;
      if (this.mostrarRegistro) {
         int anchoLimpiar = 50;
         this.limpiarRegistroBtn = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163("Limpiar"), (b) -> {
            ModeracionScreen.RegistroModeracion.limpiar();
            this.registroCacheTamano = -1;
            this.registroScroll = 0;
            this.registroAutoScroll = true;
         }).dimensions(this.registroX + this.registroAncho - anchoLimpiar - 4, this.registroCajaTopY + 2, anchoLimpiar, 12).build();
         this.method_37063(this.limpiarRegistroBtn);
         this.registroContenidoY0 = this.registroCajaTopY + 16;
         this.registroContenidoY1 = this.registroCajaBottomY - 6;
         this.registroCacheTamano = -1;
      }

      this.construirFilas();
      this.actualizarPaginacion();
   }

   private Config.Motivo[] motivosActuales() {
      return this.pestanaActual == ModeracionScreen.Pestana.MUTES ? Config.MOTIVOS_MUTE : Config.MOTIVOS_BAN;
   }

   private Config.Motivo motivoSeleccionado() {
      Config.Motivo var10000;
      switch (this.pestanaActual.ordinal()) {
         case 0 -> var10000 = this.motivoMuteSel;
         case 1 -> var10000 = this.motivoBanSel;
         default -> var10000 = null;
      }

      return var10000;
   }

   private int cantidadItemsActual() {
      return this.pestanaActual != ModeracionScreen.Pestana.SS ? 0 : MENSAJES_SS.length;
   }

   private int paginaActual() {
      int var10000;
      switch (this.pestanaActual.ordinal()) {
         case 0 -> var10000 = this.paginaMutes;
         case 1 -> var10000 = this.paginaBaneos;
         case 2 -> var10000 = this.paginaSS;
         case 3 -> var10000 = 0;
         default -> throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private void setPaginaActual(int pagina) {
      switch (this.pestanaActual.ordinal()) {
         case 0:
            this.paginaMutes = pagina;
            break;
         case 1:
            this.paginaBaneos = pagina;
            break;
         case 2:
            this.paginaSS = pagina;
         case 3:
      }

   }

   private int totalPaginas() {
      int total = this.cantidadItemsActual();
      return Math.max(1, (int)Math.ceil((double)total / (double)this.filasPorPagina));
   }

   private void cambiarPestana(Pestana pestana) {
      if (this.pestanaActual != pestana) {
         this.motivosAbierto = false;
         this.motivosScroll = 0;
         this.pestanaActual = pestana;
         this.logsBtn.field_22764 = pestana == ModeracionScreen.Pestana.BANEOS;
         this.copiarBanBtn.field_22764 = pestana == ModeracionScreen.Pestana.BANEOS;
         this.copiarMuteBtn.field_22764 = pestana == ModeracionScreen.Pestana.MUTES;
         this.campoUsuario.field_22764 = pestana != ModeracionScreen.Pestana.ANTICHEAT;
         this.historialBtn.field_22764 = pestana != ModeracionScreen.Pestana.ANTICHEAT;
         this.ssComandoBtn.field_22764 = pestana != ModeracionScreen.Pestana.ANTICHEAT;
         boolean pestanaSancion = pestana == ModeracionScreen.Pestana.MUTES || pestana == ModeracionScreen.Pestana.BANEOS;
         this.nivelBtn.field_22764 = pestanaSancion;
         this.ejecutarBtn.field_22764 = pestanaSancion;
         this.ejecutarBtn.method_25355(class_2561.method_30163(pestana == ModeracionScreen.Pestana.MUTES ? "Mutear" : "Banear"));
         this.guardarEstado();
         this.construirFilas();
         this.actualizarPaginacion();
      }
   }

   private void cambiarPagina(int delta) {
      int total = this.totalPaginas();
      int nueva = Math.floorMod(this.paginaActual() + delta, total);
      this.setPaginaActual(nueva);
      this.construirFilas();
      this.actualizarPaginacion();
   }

   private void actualizarPaginacion() {
      boolean multiPagina = this.totalPaginas() > 1;
      this.anteriorBtn.field_22764 = multiPagina;
      this.siguienteBtn.field_22764 = multiPagina;
   }

   private void construirFilas() {
      for(class_4185 boton : this.filasBotones) {
         this.method_37066(boton);
      }

      this.filasBotones.clear();
      if (this.pestanaActual != ModeracionScreen.Pestana.ANTICHEAT) {
         int pagina = this.paginaActual();
         int inicio = pagina * this.filasPorPagina;
         if (this.pestanaActual != ModeracionScreen.Pestana.SS) {
            Config.Motivo seleccionado = this.motivoSeleccionado();
            String etiqueta = seleccionado == null ? "Elige una razón ▾" : seleccionado.nombre() + "  (" + seleccionado.tiempo(this.nivelActual) + ") ▾";
            BotonNaranja boton = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163(etiqueta), (b) -> {
               this.servidoresAbierto = false;
               this.motivosAbierto = !this.motivosAbierto;
               if (this.motivosAbierto) {
                  this.centrarScrollEnSeleccion();
               }

            }).dimensions(this.panelX, this.filasY0, this.panelAncho, 20).build();
            boton.setSeleccionado(seleccionado != null);
            this.method_37063(boton);
            this.filasBotones.add(boton);
         } else {
            int fin = Math.min(inicio + this.filasPorPagina, MENSAJES_SS.length);

            for(int i = inicio; i < fin; ++i) {
               MensajeSS item = MENSAJES_SS[i];
               int fila = i - inicio;
               int y = this.filasY0 + fila * 24;
               class_4185 boton = ModeracionScreen.BotonNaranja.nuevo(class_2561.method_30163(item.etiqueta()), (b) -> this.ejecutarMensajeSS(item.texto())).dimensions(this.panelX, y, this.panelAncho, 20).build();
               this.method_37063(boton);
               this.filasBotones.add(boton);
            }

         }
      }
   }

   private void seleccionarMotivo(Config.Motivo motivo) {
      if (this.pestanaActual == ModeracionScreen.Pestana.MUTES) {
         this.motivoMuteSel = motivo;
      } else if (this.pestanaActual == ModeracionScreen.Pestana.BANEOS) {
         this.motivoBanSel = motivo;
      }

      this.motivosAbierto = false;
      this.construirFilas();
   }

   private void cambiarNivel() {
      this.nivelActual = this.nivelActual % 3 + 1;
      this.nivelBtn.method_25355(class_2561.method_30163("Nivel: #" + this.nivelActual));
      this.construirFilas();
   }

   private String textoVistaPrevia() {
      Config.Motivo motivo = this.motivoSeleccionado();
      if (motivo == null) {
         return "Elige una razón para ver el comando";
      } else {
         String usuario = this.campoUsuario.method_1882().trim();
         if (usuario.isEmpty()) {
            usuario = "<usuario>";
         }

         return this.pestanaActual == ModeracionScreen.Pestana.MUTES ? Config.comandoMute(usuario, motivo, this.nivelActual) : Config.comandoBan(usuario, motivo, this.nivelActual);
      }
   }

   private void ejecutarSeleccion() {
      Config.Motivo motivo = this.motivoSeleccionado();
      if (motivo == null) {
         this.avisar("Elige primero una razón.");
      } else if (this.usuarioActual() != null) {
         this.ejecutarAccion(motivo, this.nivelActual);
         this.mensaje = class_2561.method_43473();
      }
   }

   private void ejecutarAccion(Config.Motivo motivo, int nivel) {
      String usuario = this.usuarioActual();
      if (usuario != null) {
         String tiempo = motivo.tiempo(nivel);
         String texto = Config.textoCopiable(usuario, motivo, nivel, tiempo);
         if (this.pestanaActual == ModeracionScreen.Pestana.MUTES) {
            this.ultimoTextoMute = texto;
            this.guardarEstado();
            this.enviar(Config.comandoMute(usuario, motivo, nivel));
         } else {
            this.ultimoTextoBan = texto;
            this.guardarEstado();
            this.enviar(Config.comandoBan(usuario, motivo, nivel));
         }

      }
   }

   private void ejecutarHistorial() {
      String usuario = this.usuarioActual();
      if (usuario != null) {
         this.enviar("hist " + usuario);
      }
   }

   private void ejecutarSS() {
      String usuario = this.usuarioActual();
      if (usuario != null) {
         this.enviar("ss " + usuario);
      }
   }

   private void ejecutarLogs() {
      String usuario = this.usuarioActual();
      if (usuario != null) {
         this.enviar("logs " + usuario);
      }
   }

   private void ejecutarMensajeSS(String texto) {
      this.enviarMensaje(texto);
   }

   private void copiarUltimoBan() {
      this.copiarTexto(this.ultimoTextoBan, "ban");
   }

   private void copiarUltimoMute() {
      this.copiarTexto(this.ultimoTextoMute, "mute");
   }

   private void copiarTexto(String texto, String tipo) {
      if (texto.isEmpty()) {
         this.avisar("Todavía no hay ningún " + tipo + " para copiar.");
      } else {
         class_310.method_1551().field_1774.method_1455(texto);
         this.avisar("Copiado al portapapeles.");
      }
   }

   private String usuarioActual() {
      String usuario = this.campoUsuario.method_1882().trim();
      if (usuario.isEmpty()) {
         this.avisar("Escribe primero el usuario.");
         return null;
      } else {
         this.ultimoUsuario = usuario;
         this.guardarEstado();
         return usuario;
      }
   }

   private void enviar(String comando) {
      if (comando.startsWith("/")) {
         comando = comando.substring(1);
      }

      this.registrarHistorial("Comando", "/" + comando);
      class_310 client = class_310.method_1551();
      if (client.field_1724 != null && client.field_1724.field_3944 != null) {
         client.field_1724.field_3944.method_45730(comando);
      }

   }

   private void enviarMensaje(String texto) {
      this.registrarHistorial("Mensaje SS", texto);
      class_310 client = class_310.method_1551();
      if (client.field_1724 != null && client.field_1724.field_3944 != null) {
         client.field_1724.field_3944.method_45729(texto);
      }

   }

   private void avisar(String texto) {
      this.mensaje = class_2561.method_30163(texto);
   }

   private List<String> coincidenciasNombres() {
      List<String> resultado = new ArrayList();
      if (this.campoUsuario == null) {
         return resultado;
      } else {
         String texto = this.campoUsuario.method_1882();
         if (texto.isEmpty()) {
            return resultado;
         } else {
            class_310 client = class_310.method_1551();
            if (client.method_1562() == null) {
               return resultado;
            } else {
               String minuscula = texto.toLowerCase(Locale.ROOT);

               for(class_640 entrada : client.method_1562().method_2880()) {
                  String nombre = entrada.method_2966().getName();
                  if (nombre.toLowerCase(Locale.ROOT).startsWith(minuscula) && !nombre.equalsIgnoreCase(texto)) {
                     resultado.add(nombre);
                  }
               }

               resultado.sort(String.CASE_INSENSITIVE_ORDER);
               return resultado;
            }
         }
      }
   }

   private String sugerenciaInline(String texto) {
      if (texto.isEmpty()) {
         return "Nombre del usuario";
      } else {
         List<String> coincidencias = this.coincidenciasNombres();
         return !coincidencias.isEmpty() ? ((String)coincidencias.get(0)).substring(texto.length()) : "";
      }
   }

   private void renderizarSugerencias(class_332 context, int mouseX, int mouseY) {
      if (this.campoUsuario != null && this.campoUsuario.field_22764 && this.campoUsuario.method_25370()) {
         List<String> sugerencias = this.coincidenciasNombres();
         int n = Math.min(sugerencias.size(), 6);
         if (n != 0) {
            int x0 = this.panelX;
            int x1 = this.panelX + this.sugerenciasAncho;
            int y0 = this.sugerenciasY;
            int y1 = this.sugerenciasY + n * 12;
            context.method_25294(x0 - 1, y0 - 1, x1 + 1, y1 + 1, -29696);
            context.method_25294(x0, y0, x1, y1, -267253736);

            for(int i = 0; i < n; ++i) {
               int y = y0 + i * 12;
               boolean encima = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 12;
               if (encima) {
                  context.method_25294(x0, y, x1, y + 12, 1442810880);
               }

               context.method_27535(this.field_22793, class_2561.method_30163((String)sugerencias.get(i)), x0 + 4, y + 2, i == 0 ? 5635925 : 16777215);
            }

         }
      }
   }

   private List<String> opcionesServidor() {
      List<String> opciones = new ArrayList();
      opciones.add("Ver lista");

      for(String servidor : SERVIDORES) {
         opciones.add(servidor);
      }

      return opciones;
   }

   private int servidoresAncho() {
      return Math.max(this.serverBtn.method_25368(), 110);
   }

   private int servidoresY0(int cantidad) {
      int alto = cantidad * 14;
      int arriba = this.utilidadesY - 2 - alto;
      return arriba >= 4 ? arriba : this.utilidadesY + 20 + 2;
   }

   private void renderizarDesplegableServidores(class_332 context, int mouseX, int mouseY) {
      if (this.servidoresAbierto) {
         List<String> opciones = this.opcionesServidor();
         int x1 = this.panelX + this.panelAncho;
         int x0 = x1 - this.servidoresAncho();
         int y0 = this.servidoresY0(opciones.size());
         int y1 = y0 + opciones.size() * 14;
         context.method_25294(x0 - 1, y0 - 1, x1 + 1, y1 + 1, -29696);
         context.method_25294(x0, y0, x1, y1, -267253736);

         for(int i = 0; i < opciones.size(); ++i) {
            int y = y0 + i * 14;
            boolean encima = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 14;
            if (encima) {
               context.method_25294(x0, y, x1, y + 14, 1442810880);
            }

            context.method_27535(this.field_22793, class_2561.method_30163((String)opciones.get(i)), x0 + 4, y + 3, i == 0 ? 5635925 : 16777215);
         }

      }
   }

   private boolean pestanaSancion() {
      return this.pestanaActual == ModeracionScreen.Pestana.MUTES || this.pestanaActual == ModeracionScreen.Pestana.BANEOS;
   }

   private int motivosY0() {
      return this.filasY0 + 20 + 1;
   }

   private int motivosVisibles(int total) {
      int disponible = (this.panelBottomY - 4 - this.motivosY0()) / 16;
      return Math.max(1, Math.min(total, Math.min(10, disponible)));
   }

   private void centrarScrollEnSeleccion() {
      Config.Motivo[] motivos = this.motivosActuales();
      Config.Motivo sel = this.motivoSeleccionado();
      int visibles = this.motivosVisibles(motivos.length);
      int idx = 0;

      for(int i = 0; i < motivos.length; ++i) {
         if (motivos[i] == sel) {
            idx = i;
            break;
         }
      }

      this.motivosScroll = Math.max(0, Math.min(motivos.length - visibles, idx - visibles / 2));
   }

   private void renderizarDesplegableMotivos(class_332 context, int mouseX, int mouseY) {
      if (this.motivosAbierto && this.pestanaSancion()) {
         Config.Motivo[] motivos = this.motivosActuales();
         Config.Motivo sel = this.motivoSeleccionado();
         int visibles = this.motivosVisibles(motivos.length);
         this.motivosScroll = Math.max(0, Math.min(motivos.length - visibles, this.motivosScroll));
         int x0 = this.panelX;
         int x1 = this.panelX + this.panelAncho;
         int y0 = this.motivosY0();
         int y1 = y0 + visibles * 16;
         context.method_25294(x0 - 1, y0 - 1, x1 + 1, y1 + 1, -29696);
         context.method_25294(x0, y0, x1, y1, -267253736);

         for(int i = 0; i < visibles; ++i) {
            int idx = this.motivosScroll + i;
            Config.Motivo motivo = motivos[idx];
            int y = y0 + i * 16;
            boolean encima = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 16;
            if (encima) {
               context.method_25294(x0, y, x1, y + 16, 1442810880);
            }

            String var10000 = motivo.nombre();
            String texto = var10000 + "  (" + motivo.tiempo(this.nivelActual) + ")";
            texto = this.field_22793.method_27523(texto, this.panelAncho - 14);
            context.method_27535(this.field_22793, class_2561.method_30163(texto), x0 + 4, y + 4, motivo == sel ? 5635925 : 16777215);
         }

         if (motivos.length > visibles) {
            int altoTotal = y1 - y0;
            int altoBarra = Math.max(10, altoTotal * visibles / motivos.length);
            int recorrido = altoTotal - altoBarra;
            int yBarra = y0 + recorrido * this.motivosScroll / (motivos.length - visibles);
            context.method_25294(x1 - 4, yBarra, x1 - 1, yBarra + altoBarra, -29696);
         }

      }
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256 && this.motivosAbierto) {
         this.motivosAbierto = false;
         return true;
      } else if (keyCode == 256 && this.servidoresAbierto) {
         this.servidoresAbierto = false;
         return true;
      } else {
         if (keyCode == 258 && this.campoUsuario != null && this.campoUsuario.field_22764 && this.campoUsuario.method_25370()) {
            List<String> coincidencias = this.coincidenciasNombres();
            if (!coincidencias.isEmpty()) {
               this.campoUsuario.method_1852((String)coincidencias.get(0));
               return true;
            }
         }

         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (this.motivosAbierto && this.pestanaSancion()) {
         Config.Motivo[] motivos = this.motivosActuales();
         int visibles = this.motivosVisibles(motivos.length);
         int x0 = this.panelX;
         int x1 = this.panelX + this.panelAncho;
         int y0 = this.motivosY0();
         int y1 = y0 + visibles * 16;
         if (button == 0 && mouseX >= (double)x0 && mouseX < (double)x1 && mouseY >= (double)y0 && mouseY < (double)y1) {
            int indice = this.motivosScroll + (int)((mouseY - (double)y0) / (double)16.0F);
            if (indice >= 0 && indice < motivos.length) {
               this.seleccionarMotivo(motivos[indice]);
               return true;
            }
         }

         boolean sobreBoton = mouseX >= (double)this.panelX && mouseX < (double)(this.panelX + this.panelAncho) && mouseY >= (double)this.filasY0 && mouseY < (double)(this.filasY0 + 20);
         if (!sobreBoton) {
            this.motivosAbierto = false;
            return true;
         }
      }

      if (this.servidoresAbierto) {
         List<String> opciones = this.opcionesServidor();
         int x1 = this.panelX + this.panelAncho;
         int x0 = x1 - this.servidoresAncho();
         int y0 = this.servidoresY0(opciones.size());
         if (button == 0 && mouseX >= (double)x0 && mouseX < (double)x1 && mouseY >= (double)y0) {
            int indice = (int)((mouseY - (double)y0) / (double)14.0F);
            if (indice >= 0 && indice < opciones.size()) {
               this.servidoresAbierto = false;
               if (indice == 0) {
                  this.enviar("server");
               } else {
                  Object var10001 = opciones.get(indice);
                  this.enviar("server " + (String)var10001);
               }

               return true;
            }
         }

         if (!this.serverBtn.method_25405(mouseX, mouseY)) {
            this.servidoresAbierto = false;
         }
      }

      if (button == 0 && this.campoUsuario != null && this.campoUsuario.field_22764 && this.campoUsuario.method_25370()) {
         List<String> sugerencias = this.coincidenciasNombres();
         int n = Math.min(sugerencias.size(), 6);

         for(int i = 0; i < n; ++i) {
            int y = this.sugerenciasY + i * 12;
            if (mouseX >= (double)this.panelX && mouseX < (double)(this.panelX + this.sugerenciasAncho) && mouseY >= (double)y && mouseY < (double)(y + 12)) {
               this.campoUsuario.method_1852((String)sugerencias.get(i));
               return true;
            }
         }
      }

      return super.method_25402(mouseX, mouseY, button);
   }

   private void cargarEstado() {
      Properties props = new Properties();
      if (Files.exists(ARCHIVO_ESTADO, new LinkOption[0])) {
         try {
            InputStream in = Files.newInputStream(ARCHIVO_ESTADO);

            try {
               props.load(in);
            } catch (Throwable var7) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (in != null) {
               in.close();
            }
         } catch (IOException var8) {
         }
      }

      this.ultimoUsuario = props.getProperty("ultimoUsuario", "");
      this.ultimoTextoBan = props.getProperty("ultimoTextoBan", "");
      this.ultimoTextoMute = props.getProperty("ultimoTextoMute", "");

      try {
         this.pestanaActual = ModeracionScreen.Pestana.valueOf(props.getProperty("ultimaPestana", "MUTES"));
      } catch (IllegalArgumentException var5) {
         this.pestanaActual = ModeracionScreen.Pestana.MUTES;
      }

   }

   private void guardarEstado() {
      Properties props = new Properties();
      props.setProperty("ultimoUsuario", this.ultimoUsuario);
      props.setProperty("ultimoTextoBan", this.ultimoTextoBan);
      props.setProperty("ultimoTextoMute", this.ultimoTextoMute);
      props.setProperty("ultimaPestana", this.pestanaActual.name());

      try {
         Files.createDirectories(ARCHIVO_ESTADO.getParent());
         OutputStream out = Files.newOutputStream(ARCHIVO_ESTADO);

         try {
            props.store(out, "Estado del panel de moderación Minebosh");
         } catch (Throwable var6) {
            if (out != null) {
               try {
                  out.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (out != null) {
            out.close();
         }
      } catch (IOException var7) {
      }

   }

   private void registrarHistorial(String tipo, String contenido) {
      String linea = "[" + LocalDateTime.now().format(FORMATO_FECHA) + "] " + tipo + ": " + contenido;

      try {
         Files.createDirectories(ARCHIVO_HISTORIAL.getParent());
         Files.writeString(ARCHIVO_HISTORIAL, linea + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (IOException var5) {
      }

   }

   private void actualizarCacheRegistro() {
      List<RegistroModeracion.Entrada> entradas = ModeracionScreen.RegistroModeracion.copia();
      int anchoContenido = this.registroAncho - 4;
      if (entradas.size() != this.registroCacheTamano || anchoContenido != this.registroCacheAncho) {
         this.registroCacheTamano = entradas.size();
         this.registroCacheAncho = anchoContenido;
         this.registroLineasCache.clear();
         this.registroColoresCache.clear();

         for(RegistroModeracion.Entrada entrada : entradas) {
            int color = entrada.tipo() == ModeracionScreen.RegistroModeracion.Tipo.RESPUESTA ? -6240001 : -8585314;
            String var10000 = entrada.hora();
            String textoCompleto = "[" + var10000 + "] " + entrada.texto();
            String comando = entrada.texto();
            boolean esLogs = comando.startsWith("/logs ") || comando.equals("/logs");
            boolean esHist = comando.startsWith("/hist ") || comando.equals("/hist");
            boolean esSancionBan = comando.toLowerCase(Locale.ROOT).contains("fue baneado por");
            class_5250 texto = class_2561.method_43470(textoCompleto);
            if (esSancionBan) {
               texto.method_10862(class_2583.field_24360.method_10982(true).method_10977(class_124.field_1060));
               color = -11141291;
            } else if (esLogs) {
               texto.method_10862(class_2583.field_24360.method_10982(true).method_10977(class_124.field_1061));
               color = class_124.field_1061.method_532();
            } else if (esHist) {
               texto.method_10862(class_2583.field_24360.method_10982(true).method_10977(class_124.field_1060));
               color = class_124.field_1060.method_532();
            }

            for(class_5481 linea : this.field_22793.method_1728(texto, anchoContenido)) {
               this.registroLineasCache.add(linea);
               this.registroColoresCache.add(color);
            }
         }

         if (this.registroAutoScroll) {
            this.registroScroll = this.calcularScrollMaximo();
         } else {
            this.registroScroll = Math.min(this.registroScroll, this.calcularScrollMaximo());
         }

      }
   }

   private int calcularScrollMaximo() {
      int alturaTotal = this.registroLineasCache.size() * 10;
      int alturaVisible = Math.max(0, this.registroContenidoY1 - this.registroContenidoY0);
      return Math.max(0, alturaTotal - alturaVisible);
   }

   public boolean method_25401(double mouseX, double mouseY, double amount) {
      if (this.motivosAbierto && this.pestanaSancion()) {
         int total = this.motivosActuales().length;
         int visibles = this.motivosVisibles(total);
         this.motivosScroll = Math.max(0, Math.min(total - visibles, this.motivosScroll - (int)Math.signum(amount)));
         return true;
      } else if (this.mostrarRegistro && mouseX >= (double)this.registroX && mouseX <= (double)(this.registroX + this.registroAncho) && mouseY >= (double)this.registroContenidoY0 && mouseY <= (double)this.registroContenidoY1) {
         int scrollMax = this.calcularScrollMaximo();
         this.registroScroll = (int)Math.max((double)0.0F, Math.min((double)scrollMax, (double)this.registroScroll - amount * (double)12.0F));
         this.registroAutoScroll = this.registroScroll >= scrollMax;
         return true;
      } else if (this.pestanaActual == ModeracionScreen.Pestana.ANTICHEAT && mouseX >= (double)this.panelX && mouseX <= (double)(this.panelX + this.panelAncho) && mouseY >= (double)(this.filasY0 - 4) && mouseY <= (double)(this.paginacionY - 4)) {
         int scrollMax = this.calcularScrollMaximoAntiCheat();
         this.anticheatScroll = (int)Math.max((double)0.0F, Math.min((double)scrollMax, (double)this.anticheatScroll - amount * (double)12.0F));
         return true;
      } else {
         return super.method_25401(mouseX, mouseY, amount);
      }
   }

   private int calcularScrollMaximoAntiCheat() {
      this.actualizarCacheAntiCheat();
      int alturaTotal = 0;

      for(boolean separador : this.anticheatSeparadorCache) {
         alturaTotal += separador ? 6 : 10;
      }

      int alturaVisible = Math.max(0, this.paginacionY - 4 - (this.filasY0 - 4));
      return Math.max(0, alturaTotal - alturaVisible);
   }

   private void actualizarCacheAntiCheat() {
      if (this.anticheatCacheAncho != this.panelAncho) {
         this.anticheatCacheAncho = this.panelAncho;
         this.anticheatLineasCache.clear();
         this.anticheatColoresCache.clear();
         this.anticheatSeparadorCache.clear();

         for(LineaAntiCheat linea : CONTENIDO_ANTICHEAT) {
            if (linea.tipo() == ModeracionScreen.TipoLineaAntiCheat.SEPARADOR) {
               this.anticheatLineasCache.add((Object)null);
               this.anticheatColoresCache.add(1090519039);
               this.anticheatSeparadorCache.add(true);
            } else {
               int var10000;
               switch (linea.tipo().ordinal()) {
                  case 0 -> var10000 = 16753920;
                  case 1 -> var10000 = 5635925;
                  default -> var10000 = 16777215;
               }

               int color = var10000;
               String prefijo = linea.tipo() == ModeracionScreen.TipoLineaAntiCheat.TEXTO ? "• " : "";
               class_5250 texto = class_2561.method_43470(prefijo + linea.texto());
               if (linea.tipo() == ModeracionScreen.TipoLineaAntiCheat.TITULO || linea.tipo() == ModeracionScreen.TipoLineaAntiCheat.SUBTITULO) {
                  texto.method_10862(class_2583.field_24360.method_10982(true));
               }

               for(class_5481 envuelta : this.field_22793.method_1728(texto, this.panelAncho)) {
                  this.anticheatLineasCache.add(envuelta);
                  this.anticheatColoresCache.add(color);
                  this.anticheatSeparadorCache.add(false);
               }
            }
         }

      }
   }

   private void renderizarAntiCheat(class_332 context) {
      this.actualizarCacheAntiCheat();
      int y0 = this.filasY0 - 4;
      int y1 = this.paginacionY - 4;
      if (this.anticheatLineasCache.isEmpty()) {
         context.method_27535(this.field_22793, class_2561.method_30163("Sin contenido."), this.panelX, y0, 11184810);
      } else {
         int scrollMax = this.calcularScrollMaximoAntiCheat();
         this.anticheatScroll = Math.max(0, Math.min(this.anticheatScroll, scrollMax));
         context.method_44379(this.panelX - 4, y0, this.panelX + this.panelAncho + 4, y1);
         int y = y0 - this.anticheatScroll;

         for(int i = 0; i < this.anticheatLineasCache.size(); ++i) {
            boolean separador = (Boolean)this.anticheatSeparadorCache.get(i);
            int alto = separador ? 6 : 10;
            if (y + alto >= y0 && y <= y1) {
               if (separador) {
                  lineaSolida(context, this.panelX, this.panelX + this.panelAncho, y + 2, 1, -2130736128);
               } else {
                  context.method_35720(this.field_22793, (class_5481)this.anticheatLineasCache.get(i), this.panelX, y, (Integer)this.anticheatColoresCache.get(i));
               }
            }

            y += alto;
         }

         context.method_44380();
         if (scrollMax > 0) {
            context.method_27535(this.field_22793, class_2561.method_30163("▼ desplázate con la rueda"), this.panelX, y1 - 9, -8355712);
         }

      }
   }

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      if (!Config.licenciaValida()) {
         class_310.method_1551().method_1507((class_437)null);
      } else {
         this.method_25420(context);
         this.dibujarAmbienteHalloween(context);
         if (this.campoUsuario.field_22764) {
            this.campoUsuario.method_1887(this.sugerenciaInline(this.campoUsuario.method_1882()));
         }

         context.method_25294(this.panelX - 12, this.panelTopY, this.panelX + this.panelAncho + 12, this.panelBottomY, -803468758);
         int cantidadFondo = this.cantidadItemsActual();
         int paginaFondo = this.paginaActual();
         int inicioFondo = paginaFondo * this.filasPorPagina;
         int finFondo = Math.min(inicioFondo + this.filasPorPagina, cantidadFondo);

         for(int i = inicioFondo; i < finFondo; ++i) {
            int fila = i - inicioFondo;
            if (fila % 2 == 0) {
               int y = this.filasY0 + fila * 24 - 1;
               context.method_25294(this.panelX - 4, y, this.panelX + this.panelAncho + 4, y + 20 + 2, 553618432);
            }
         }

         lineaSolida(context, this.panelX, this.panelX + this.panelAncho, this.utilidadesLabelY - 2, 1, -2130736128);
         if (this.mostrarRegistro) {
            context.method_25294(this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaBottomY, -803468758);
            context.method_25294(this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaTopY + 16 - 2, 587202559);
         }

         dibujarTelarana(context, this.panelX - 12 + 1, this.panelTopY + 1, 1, 1, 24);
         int esquinaDerecha = this.mostrarRegistro ? this.registroX + this.registroAncho + 8 : this.panelX + this.panelAncho + 12;
         dibujarTelarana(context, esquinaDerecha - 1, this.panelTopY + 1, -1, 1, 24);
         super.method_25394(context, mouseX, mouseY, delta);
         marcoArcoiris(context, this.panelX - 12, this.panelTopY, this.panelX + this.panelAncho + 12, this.panelBottomY);
         if (this.mostrarRegistro) {
            marcoArcoiris(context, this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaBottomY);
            lineaSolida(context, this.registroX - 8, this.registroX + this.registroAncho + 8, this.registroCajaTopY + 16 - 2, 1, -2130736128);
         }

         class_2561 tituloHalloween = class_2561.method_30163("☠ " + this.field_22785.getString() + " ☠");
         int centroTitulo = this.panelX + this.panelAncho / 2;
         int anchoTitulo = this.field_22793.method_27525(tituloHalloween);
         context.method_27534(this.field_22793, tituloHalloween, centroTitulo, this.tituloY - 10, 16753920);
         dibujarHalo(context, centroTitulo - anchoTitulo / 2 - 18 + 6, 9, 14);
         dibujarHalo(context, centroTitulo + anchoTitulo / 2 + 6 + 6, 9, 14);
         dibujarCalabaza(context, centroTitulo - anchoTitulo / 2 - 18, 4, 1, 0);
         dibujarCalabaza(context, centroTitulo + anchoTitulo / 2 + 6, 4, 1, 1);
         dibujarArana(context, this.panelX + this.panelAncho - 6);
         if (this.mostrarRegistro) {
            dibujarArana(context, this.registroX + 100);
         }

         int cuartoTab = (this.panelAncho - 12) / 4;
         int ultimoTabAncho = this.panelAncho - cuartoTab * 3 - 12;
         int barraY = this.tabsY + 20 + 1;
         int barraX;
         int barraAncho;
         switch (this.pestanaActual.ordinal()) {
            case 0:
               barraX = this.panelX;
               barraAncho = cuartoTab;
               break;
            case 1:
               barraX = this.panelX + cuartoTab + 4;
               barraAncho = cuartoTab;
               break;
            case 2:
               barraX = this.panelX + (cuartoTab + 4) * 2;
               barraAncho = cuartoTab;
               break;
            default:
               barraX = this.panelX + (cuartoTab + 4) * 3;
               barraAncho = ultimoTabAncho;
         }

         lineaSolida(context, barraX, barraX + barraAncho, barraY, 2, -29696);
         if (this.pestanaActual == ModeracionScreen.Pestana.SS) {
            context.method_27535(this.field_22793, class_2561.method_30163("Mensajes SS"), this.panelX, this.filasY0 - 11, 11184810);
         } else if (this.pestanaActual == ModeracionScreen.Pestana.ANTICHEAT) {
            this.renderizarAntiCheat(context);
         } else {
            Config.Motivo motivoSel = this.motivoSeleccionado();
            String vista = this.field_22793.method_27523(this.textoVistaPrevia(), this.panelAncho);
            context.method_27534(this.field_22793, class_2561.method_30163(vista), this.panelX + this.panelAncho / 2, this.comandoY + 2, motivoSel == null ? 11184810 : 5635925);
         }

         if (this.totalPaginas() > 1) {
            int var10000 = this.paginaActual() + 1;
            String texto = "Página " + var10000 + "/" + this.totalPaginas();
            context.method_27534(this.field_22793, class_2561.method_30163(texto), this.panelX + this.panelAncho / 2, this.paginacionY + 6, 11184810);
         }

         context.method_27534(this.field_22793, class_2561.method_30163("☠ Utilidades ☠"), this.panelX + this.panelAncho / 2, this.utilidadesLabelY - 9, 11184810);
         if (!this.mensaje.getString().isEmpty()) {
            context.method_27534(this.field_22793, this.mensaje, this.panelX + this.panelAncho / 2, this.mensajeY, 16777045);
         }

         if (this.mostrarRegistro) {
            this.renderizarRegistro(context);
         }

         this.renderizarSugerencias(context, mouseX, mouseY);
         this.renderizarDesplegableMotivos(context, mouseX, mouseY);
         this.renderizarDesplegableServidores(context, mouseX, mouseY);
      }
   }

   private void renderizarRegistro(class_332 context) {
      int tituloY = this.registroCajaTopY + 4;
      context.method_27535(this.field_22793, class_2561.method_30163("☠ Registro"), this.registroX, tituloY, -29696);
      this.actualizarCacheRegistro();
      if (this.registroLineasCache.isEmpty()) {
         context.method_27535(this.field_22793, class_2561.method_30163("Sin actividad todavía."), this.registroX, this.registroContenidoY0 + 2, 11184810);
      } else {
         context.method_44379(this.registroX - 8, this.registroContenidoY0, this.registroX + this.registroAncho + 8, this.registroContenidoY1);
         int alturaTotal = this.registroLineasCache.size() * 10;
         int alturaVisible = this.registroContenidoY1 - this.registroContenidoY0;
         int y = this.registroContenidoY0 - this.registroScroll + Math.max(0, alturaVisible - alturaTotal);

         for(int i = 0; i < this.registroLineasCache.size(); ++i) {
            if (y >= this.registroContenidoY0 - 10 && y <= this.registroContenidoY1) {
               context.method_35720(this.field_22793, (class_5481)this.registroLineasCache.get(i), this.registroX, y, (Integer)this.registroColoresCache.get(i));
            }

            y += 10;
         }

         context.method_44380();
         if (!this.registroAutoScroll) {
            context.method_27535(this.field_22793, class_2561.method_30163("▼ hay mensajes nuevos, baja con la rueda"), this.registroX, this.registroContenidoY1 - 9, -8355712);
         }

      }
   }

   public boolean method_25421() {
      return false;
   }

   private static final class BotonNaranja extends class_4185 {
      private static final int NARANJA = -29696;
      private static final int NARANJA_HOVER = -19641;
      private static final int NARANJA_BORDE = -5021952;
      private static final int NARANJA_INACTIVO = -6653105;
      private static final int VERDE = -11149995;
      private static final int VERDE_HOVER = -8585314;
      private boolean seleccionado = false;

      private BotonNaranja(int x, int y, int ancho, int alto, class_2561 texto, class_4185.class_4241 accion) {
         super(x, y, ancho, alto, texto, accion, field_40754);
      }

      void setSeleccionado(boolean valor) {
         this.seleccionado = valor;
      }

      static Constructor nuevo(class_2561 texto, class_4185.class_4241 accion) {
         return new Constructor(texto, accion);
      }

      public void method_48579(class_332 context, int mouseX, int mouseY, float delta) {
         int x = this.method_46426();
         int y = this.method_46427();
         int w = this.method_25368();
         int h = this.method_25364();
         int fondo;
         if (!this.field_22763) {
            fondo = -6653105;
         } else if (this.seleccionado) {
            fondo = this.method_49606() ? -8585314 : -11149995;
         } else {
            fondo = this.method_49606() ? -19641 : -29696;
         }

         int borde = this.seleccionado ? -1 : -5021952;
         context.method_25294(x, y, x + w, y + h, borde);
         context.method_25294(x + 1, y + 1, x + w - 1, y + h - 1, fondo);
         context.method_25294(x + 1, y + 1, x + w - 1, y + 2, 1442840575);
         class_327 tr = class_310.method_1551().field_1772;
         class_5481 texto = this.method_25369().method_30937();
         int anchoTexto = tr.method_30880(texto);
         float escala = anchoTexto > w - 6 ? (float)(w - 6) / (float)anchoTexto : 1.0F;
         float anchoFinal = (float)anchoTexto * escala;
         float tx = (float)x + ((float)w - anchoFinal) / 2.0F;
         float ty = (float)y + ((float)h - 8.0F * escala) / 2.0F;
         context.method_51448().method_22903();
         context.method_51448().method_46416(tx, ty, 0.0F);
         context.method_51448().method_22905(escala, escala, 1.0F);

         for(int dx = -1; dx <= 1; ++dx) {
            for(int dy = -1; dy <= 1; ++dy) {
               if (dx != 0 || dy != 0) {
                  context.method_51430(tr, texto, dx, dy, -1, false);
               }
            }
         }

         context.method_51430(tr, texto, 0, 0, -16777216, false);
         context.method_51448().method_22909();
      }

      static final class Constructor {
         private final class_2561 texto;
         private final class_4185.class_4241 accion;
         private int x;
         private int y;
         private int ancho = 150;
         private int alto = 20;

         private Constructor(class_2561 texto, class_4185.class_4241 accion) {
            this.texto = texto;
            this.accion = accion;
         }

         Constructor dimensions(int x, int y, int ancho, int alto) {
            this.x = x;
            this.y = y;
            this.ancho = ancho;
            this.alto = alto;
            return this;
         }

         BotonNaranja build() {
            return new BotonNaranja(this.x, this.y, this.ancho, this.alto, this.texto, this.accion);
         }
      }
   }

   private static enum Pestana {
      MUTES,
      BANEOS,
      SS,
      ANTICHEAT;

      // $FF: synthetic method
      private static Pestana[] $values() {
         return new Pestana[]{MUTES, BANEOS, SS, ANTICHEAT};
      }
   }

   private static enum TipoLineaAntiCheat {
      TITULO,
      SUBTITULO,
      TEXTO,
      SEPARADOR;

      // $FF: synthetic method
      private static TipoLineaAntiCheat[] $values() {
         return new TipoLineaAntiCheat[]{TITULO, SUBTITULO, TEXTO, SEPARADOR};
      }
   }

   private static record LineaAntiCheat(String texto, TipoLineaAntiCheat tipo) {
   }

   private static record MensajeSS(String etiqueta, String texto) {
   }

   private static final class RegistroModeracion {
      private static final int MAX_ENTRADAS = 400;
      private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
      private static final List<Entrada> ENTRADAS = Collections.synchronizedList(new ArrayList());
      private static boolean registrado = false;

      static void asegurarRegistro() {
         if (!registrado) {
            registrado = true;
            ClientSendMessageEvents.COMMAND.register((ClientSendMessageEvents.Command)(comando) -> {
               if (comando != null && !comando.isBlank()) {
                  agregar(ModeracionScreen.RegistroModeracion.Tipo.ACCION, "/" + comando);
               }
            });
            ClientReceiveMessageEvents.GAME.register((ClientReceiveMessageEvents.Game)(mensaje, overlay) -> {
               if (!overlay && mensaje != null) {
                  String texto = mensaje.getString();
                  if (texto != null && !texto.isBlank()) {
                     agregar(ModeracionScreen.RegistroModeracion.Tipo.RESPUESTA, texto);
                  }
               }
            });
         }
      }

      private static void agregar(Tipo tipo, String texto) {
         Entrada entrada = new Entrada(LocalTime.now().format(FORMATO_HORA), tipo, texto);
         synchronized(ENTRADAS) {
            ENTRADAS.add(entrada);

            while(ENTRADAS.size() > 400) {
               ENTRADAS.remove(0);
            }

         }
      }

      static List<Entrada> copia() {
         synchronized(ENTRADAS) {
            return new ArrayList(ENTRADAS);
         }
      }

      static void limpiar() {
         synchronized(ENTRADAS) {
            ENTRADAS.clear();
         }
      }

      private static enum Tipo {
         ACCION,
         RESPUESTA;

         // $FF: synthetic method
         private static Tipo[] $values() {
            return new Tipo[]{ACCION, RESPUESTA};
         }
      }

      private static record Entrada(String hora, Tipo tipo, String texto) {
      }
   }
}
