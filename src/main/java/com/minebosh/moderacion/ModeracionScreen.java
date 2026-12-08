package com.minebosh.moderacion;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import net.minecraft.class_5481;
import net.minecraft.class_640;

public class ModeracionScreen extends class_437 {
   // ===== Paleta navideña =====
   private static final int ROJO = 0xFFC0302F;
   private static final int ROJO_HOVER = 0xFFE04848;
   private static final int ROJO_BORDE = 0xFF5A1010;
   private static final int GRIS_INACTIVO = 0xFF5A5A5A;
   private static final int VERDE = 0xFF2E8B3E;
   private static final int VERDE_HOVER = 0xFF3FA34D;
   private static final int DORADO = 0xFFFFD700;
   private static final int BLANCO = 0xFFFFFFFF;
   private static final int GRIS_SUAVE = 0xFFBBBBBB;
   private static final int FONDO_PANEL = 0xCC0F2418;
   private static final int FONDO_REGISTRO = 0xCC3A0D12;
   private static final int FILA_PAR = 0x33000000;
   private static final int SEPARADOR = 0x40FFFFFF;
   private static final int COLOR_REGISTRO_ACCION = 0xFFE8E8E8;
   private static final int COLOR_REGISTRO_RESPUESTA = 0xFFA5F0B5;
   private static final int COLOR_SANCION = 0xFFFF6B6B;
   private static final int COLOR_HORA = 0xFF888888;
   private static final int COLOR_AVISO = 0xFFFFFF99;
   private static final int COLOR_SELECCION = 0xFF8BE28B;
   private static final int COLOR_DESPLEGABLE_FONDO = 0xE61A0A10;

   // ===== Layout y datos =====
   private static final String[] SERVIDORES = new String[]{"lobby", "survival", "skyblock"};
   private static final int ANCHO_BOTON = 64;
   private static final int ALTO = 20;
   private static final int MAX_MOTIVOS_VISIBLES = 10;
   private static final int REGISTRO_ANCHO = 220;
   private static final Path ARCHIVO_ESTADO = FabricLoader.getInstance().getConfigDir().resolve("moderacion-minebosh-tabs.properties");
   private static final Path ARCHIVO_HISTORIAL = FabricLoader.getInstance().getConfigDir().resolve("moderacion-minebosh-tabs-historial.log");
   private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

   // ===== Sprites navideños =====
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

   private Pestana pestanaActual;
   private int nivelActual;
   private int usuarioPaginaDummy;
   private int modModo = 0; // 0 = mute, 1 = /ban, 2 = /ipban (solo Mod)
   private boolean usarIp = false; // /ban o /ipban en Baneos y T-Mod

   private class_342 campoUsuario;
   private class_342 campoModalidad;
   private String ultimoUsuario = "";
   private String ultimaModalidad = "";
   private String ultimoNickMute = "";
   private String ultimoRazonMute = "";
   private String ultimoNickBan = "";
   private String ultimoRazonBan = "";

   private class_2561 mensaje;

   private Config.Motivo motivoMuteSel;
   private Config.Motivo motivoBanSel;
   private Config.Motivo motivoTModSel;
   private Config.Motivo motivoModSel;

   private class_4185 tabMutesBtn;
   private class_4185 tabBaneosBtn;
   private class_4185 tabTModBtn;
   private class_4185 tabModBtn;
   private class_4185 historialBtn;
   private class_4185 ssComandoBtn;
   private class_4185 logsBtn;
   private class_4185 motivoBtn;
   private class_4185 nivelBtn;
   private class_4185 ejecutarBtn;
   private class_4185 ipBtn;
   private class_4185 copiarMuteBtn;
   private class_4185 copiarBanBtn;
   private class_4185 serverBtn;

   private boolean servidoresAbierto;
   private boolean motivosAbierto;
   private int motivosScroll;

   private int panelX;
   private int panelAncho;
   private int panelTopY;
   private int panelBottomY;
   private int tituloY;
   private int tabsY;
   private int usuarioY;
   private int sugerenciasY;
   private int sugerenciasAncho;
   private int filasY0;
   private int comandoY;
   private int ejecutarY;
   private int accionesY;
   private int cerrarY;
   private int utilidadesLabelY;
   private int utilidadesY;
   private int mensajeY;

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

   // =====================================================================
   // Utilidades de dibujo
   // =====================================================================

   private static void dibujarSprite(class_332 context, String[] filas, int x, int y, int escala, IntUnaryOperator colorDe) {
      for (int fy = 0; fy < filas.length; ++fy) {
         String fila = filas[fy];
         for (int fx = 0; fx < fila.length(); ++fx) {
            int color = colorDe.applyAsInt(fila.charAt(fx));
            if (color != 0) {
               context.method_25294(x + fx * escala, y + fy * escala, x + (fx + 1) * escala, y + (fy + 1) * escala, color);
            }
         }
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

   private static void marcoNavidad(class_332 context, int x0, int y0, int x1, int y1) {
      for (int x = x0; x < x1; x += 4) {
         int xe = Math.min(x + 4, x1);
         int c = ((x / 4) % 2 == 0) ? ROJO : VERDE;
         context.method_25294(x, y0, xe, y0 + 2, c);
         context.method_25294(x, y1 - 2, xe, y1, c);
      }
      for (int y = y0; y < y1; y += 4) {
         int ye = Math.min(y + 4, y1);
         int c = ((y / 4) % 2 == 0) ? VERDE : ROJO;
         context.method_25294(x0, y, x0 + 2, ye, c);
         context.method_25294(x1 - 2, y, x1, ye, c);
      }
   }

   private void dibujarAmbienteNavidad(class_332 context) {
      long t = System.currentTimeMillis();
      context.method_25296(0, 0, this.field_22789, this.field_22790, 0xFF0B2A1A, 0xFF3A0D12);

      for (int i = 0; i + 1 < this.estrellas.length; i += 2) {
         double brillo = 0.5 + 0.5 * Math.sin((double) t / 500.0 + i);
         int alfa = 40 + (int) (brillo * 140.0);
         context.method_25294(this.estrellas[i], this.estrellas[i + 1], this.estrellas[i] + 1, this.estrellas[i + 1] + 1, (alfa << 24) | 0xFFFFFF);
      }

      int ancho = Math.max(1, this.field_22789);
      int alto = Math.max(1, this.field_22790);
      for (int i = 0; i < 60; ++i) {
         double vel = 0.010 + (i % 4) * 0.004;
         int y = (int) (((double) t * vel + i * 37) % alto);
         int x = (int) ((i * 53 + Math.round(Math.sin((double) t / 900.0 + i) * 6.0)) % ancho);
         if (x < 0) {
            x += ancho;
         }
         int tam = i % 3 == 0 ? 2 : 1;
         context.method_25294(x, y, x + tam, y + tam, 0xDDFFFFFF);
      }

      int limite = this.mostrarRegistro ? this.registroX + this.registroAncho + 8 : this.panelX + this.panelAncho + 12;
      int arbolX = this.field_22789 - 11 * 3 - 12;
      if (arbolX >= limite + 4) {
         dibujarSprite(context, SPRITE_ARBOL, arbolX, this.field_22790 - 10 * 3 - 12, 3, ModeracionScreen::colorArbol);
      }
   }

   // =====================================================================
   // Constructor y ciclo de vida
   // =====================================================================

   public ModeracionScreen() {
      super(class_2561.method_30163("Panel de Helper"));
      this.pestanaActual = Pestana.MUTES;
      this.nivelActual = 1;
      this.mensaje = class_2561.method_43473();
      this.servidoresAbierto = false;
      this.motivosAbierto = false;
      this.motivosScroll = 0;
      this.registroScroll = 0;
      this.registroAutoScroll = true;
      this.registroLineasCache = new ArrayList<>();
      this.registroColoresCache = new ArrayList<>();
      this.registroCacheTamano = -1;
      this.registroCacheAncho = -1;
      this.cargarEstado();
      RegistroModeracion.asegurarRegistro();
   }

   protected void method_25426() {
      this.panelAncho = 398;
      this.servidoresAbierto = false;
      this.motivosAbierto = false;

      Random azar = new Random(31L);
      this.estrellas = new int[120];
      for (int i = 0; i < this.estrellas.length; i += 2) {
         this.estrellas[i] = azar.nextInt(Math.max(1, this.field_22789));
         this.estrellas[i + 1] = azar.nextInt(Math.max(1, this.field_22790));
      }

      this.panelX = 20;
      this.panelTopY = 20;
      this.panelBottomY = this.field_22790 - 20;

      this.registroAncho = REGISTRO_ANCHO;
      int bordeDerechoPanel = this.panelX + this.panelAncho + 12;
      this.registroX = bordeDerechoPanel + 8;
      this.registroCajaTopY = this.panelTopY;
      this.registroCajaBottomY = this.panelBottomY;
      this.mostrarRegistro = this.registroX + this.registroAncho + 20 <= this.field_22789
         && this.registroCajaBottomY - this.registroCajaTopY >= 80;

      // ----- Pestañas -----
      this.tabsY = this.panelTopY + 12;
      this.tituloY = this.tabsY - 20;
      int cuarto = (this.panelAncho - 12) / 4;
      int paso = cuarto + 4;
      int ultimoAncho = this.panelAncho - paso * 3;

      this.tabMutesBtn = BotonNaranja.nuevo(class_2561.method_30163("Mutes"), (b) -> this.cambiarPestana(Pestana.MUTES))
         .dimensions(this.panelX, this.tabsY, cuarto, ALTO).build();
      this.tabBaneosBtn = BotonNaranja.nuevo(class_2561.method_30163("Baneos"), (b) -> this.cambiarPestana(Pestana.BANEOS))
         .dimensions(this.panelX + paso, this.tabsY, cuarto, ALTO).build();
      this.tabTModBtn = BotonNaranja.nuevo(class_2561.method_30163("T-Mod"), (b) -> this.cambiarPestana(Pestana.TMOD))
         .dimensions(this.panelX + paso * 2, this.tabsY, cuarto, ALTO).build();
      this.tabModBtn = BotonNaranja.nuevo(class_2561.method_30163("Mod"), (b) -> this.cambiarPestana(Pestana.MOD))
         .dimensions(this.panelX + paso * 3, this.tabsY, ultimoAncho, ALTO).build();
      this.method_37063(this.tabMutesBtn);
      this.method_37063(this.tabBaneosBtn);
      this.method_37063(this.tabTModBtn);
      this.method_37063(this.tabModBtn);

      // ----- Fila de usuario, modalidad y herramientas -----
      this.usuarioY = this.tabsY + ALTO + 8;
      int anchoBotonUsuario = 54;
      int anchoBotonesUsuario = anchoBotonUsuario * 3 + 8;
      int anchoModalidad = 90;
      int anchoUsuario = this.panelAncho - anchoBotonesUsuario - 4 - anchoModalidad - 4;

      this.campoUsuario = new class_342(this.field_22793, this.panelX, this.usuarioY, anchoUsuario, ALTO, class_2561.method_30163("Usuario"));
      this.campoUsuario.method_1880(32);
      this.campoUsuario.method_1887("Nombre del usuario");
      this.campoUsuario.method_1852(this.ultimoUsuario);
      this.campoUsuario.method_1863((texto) -> {
         this.ultimoUsuario = texto;
         this.guardarEstado();
      });
      this.method_37063(this.campoUsuario);

      this.campoModalidad = new class_342(this.field_22793, this.panelX + anchoUsuario + 4, this.usuarioY, anchoModalidad, ALTO, class_2561.method_30163("Modalidad"));
      this.campoModalidad.method_1880(32);
      this.campoModalidad.method_1887("Modalidad");
      this.campoModalidad.method_1852(this.ultimaModalidad);
      this.campoModalidad.method_1863((texto) -> {
         this.ultimaModalidad = texto;
         this.guardarEstado();
      });
      this.method_37063(this.campoModalidad);

      this.sugerenciasY = this.usuarioY + ALTO + 1;
      this.sugerenciasAncho = this.campoUsuario.method_25368();

      int xBotonesUsuario = this.panelX + this.panelAncho - anchoBotonesUsuario;
      this.historialBtn = BotonNaranja.nuevo(class_2561.method_30163("Historial"), (b) -> this.ejecutarHistorial())
         .dimensions(xBotonesUsuario, this.usuarioY, anchoBotonUsuario, ALTO).build();
      this.ssComandoBtn = BotonNaranja.nuevo(class_2561.method_30163("SS"), (b) -> this.ejecutarSS())
         .dimensions(xBotonesUsuario + anchoBotonUsuario + 4, this.usuarioY, anchoBotonUsuario, ALTO).build();
      this.logsBtn = BotonNaranja.nuevo(class_2561.method_30163("Logs"), (b) -> this.ejecutarLogs())
         .dimensions(xBotonesUsuario + (anchoBotonUsuario + 4) * 2, this.usuarioY, anchoBotonUsuario, ALTO).build();
      this.method_37063(this.historialBtn);
      this.method_37063(this.ssComandoBtn);
      this.method_37063(this.logsBtn);

      // ----- Selector de motivo, vista previa y ejecución -----
      this.filasY0 = this.usuarioY + ALTO + 8;
      this.motivoBtn = BotonNaranja.nuevo(class_2561.method_30163("Elige una razón ▾"), (b) -> {
         this.servidoresAbierto = false;
         this.motivosAbierto = !this.motivosAbierto;
         if (this.motivosAbierto) {
            this.centrarScrollEnSeleccion();
         }
      }).dimensions(this.panelX, this.filasY0, this.panelAncho, ALTO).build();
      this.method_37063(this.motivoBtn);

      this.comandoY = this.filasY0 + ALTO + 6;
      this.ejecutarY = this.comandoY + 16;

      this.nivelBtn = BotonNaranja.nuevo(class_2561.method_30163("Nivel: #" + this.nivelActual), (b) -> this.cambiarNivel())
         .dimensions(this.panelX, this.ejecutarY, 100, ALTO).build();
      this.method_37063(this.nivelBtn);

      int anchoIp = 110;
      this.ejecutarBtn = BotonNaranja.nuevo(class_2561.method_30163("Banear"), (b) -> this.ejecutarSeleccion())
         .dimensions(this.panelX + 104, this.ejecutarY, this.panelAncho - 104 - anchoIp - 4, ALTO).build();
      this.method_37063(this.ejecutarBtn);

      this.ipBtn = BotonNaranja.nuevo(class_2561.method_30163(this.textoTipoBan()), (b) -> this.alternarTipo())
         .dimensions(this.panelX + this.panelAncho - anchoIp, this.ejecutarY, anchoIp, ALTO).build();
      this.method_37063(this.ipBtn);

      // ----- Copiar mute y ban -----
      this.accionesY = this.ejecutarY + ALTO + 6;
      int mitadCopiar = (this.panelAncho - 4) / 2;
      this.copiarMuteBtn = BotonNaranja.nuevo(class_2561.method_30163("Copiar Último Mute"), (b) -> this.copiarUltimoMute())
         .dimensions(this.panelX, this.accionesY, mitadCopiar, ALTO).build();
      this.copiarBanBtn = BotonNaranja.nuevo(class_2561.method_30163("Copiar Último Ban"), (b) -> this.copiarUltimoBan())
         .dimensions(this.panelX + mitadCopiar + 4, this.accionesY, mitadCopiar, ALTO).build();
      this.method_37063(this.copiarMuteBtn);
      this.method_37063(this.copiarBanBtn);

      this.cerrarY = this.accionesY + ALTO + 4;
      class_4185 cerrarBtn = BotonNaranja.nuevo(class_2561.method_30163("Cerrar"), (b) -> this.method_25419())
         .dimensions(this.panelX, this.cerrarY, this.panelAncho, ALTO).build();
      this.method_37063(cerrarBtn);

      // ----- Utilidades -----
      this.utilidadesLabelY = this.cerrarY + ALTO + 6;
      this.utilidadesY = this.utilidadesLabelY + 10;
      int anchoUtil = (this.panelAncho - 20) / 6;
      int xUtil = this.panelX;

      class_4185 vanishBtn = BotonNaranja.nuevo(class_2561.method_30163("Vanish"), (b) -> this.enviar("vanish"))
         .dimensions(xUtil, this.utilidadesY, anchoUtil, ALTO).build();
      this.method_37063(vanishBtn);
      xUtil += anchoUtil + 4;

      class_4185 flyBtn = BotonNaranja.nuevo(class_2561.method_30163("Fly"), (b) -> this.enviar("fly"))
         .dimensions(xUtil, this.utilidadesY, anchoUtil, ALTO).build();
      this.method_37063(flyBtn);
      xUtil += anchoUtil + 4;

      class_4185 velSueloBtn = BotonNaranja.nuevo(class_2561.method_30163("Vel. Suelo"), (b) -> this.enviar("flyspeed walk 10"))
         .dimensions(xUtil, this.utilidadesY, anchoUtil, ALTO).build();
      this.method_37063(velSueloBtn);
      xUtil += anchoUtil + 4;

      class_4185 velVueloBtn = BotonNaranja.nuevo(class_2561.method_30163("Vel. Vuelo"), (b) -> this.enviar("flyspeed fly 4"))
         .dimensions(xUtil, this.utilidadesY, anchoUtil, ALTO).build();
      this.method_37063(velVueloBtn);
      xUtil += anchoUtil + 4;

      class_4185 alertsBtn = BotonNaranja.nuevo(class_2561.method_30163("Alertas"), (b) -> this.enviar("alerts"))
         .dimensions(xUtil, this.utilidadesY, anchoUtil, ALTO).build();
      this.method_37063(alertsBtn);
      xUtil += anchoUtil + 4;

      this.serverBtn = BotonNaranja.nuevo(class_2561.method_30163("Server ▾"), (b) -> {
         this.motivosAbierto = false;
         this.servidoresAbierto = !this.servidoresAbierto;
      }).dimensions(xUtil, this.utilidadesY, this.panelX + this.panelAncho - xUtil, ALTO).build();
      this.method_37063(this.serverBtn);

      this.mensajeY = this.utilidadesY + ALTO + 14;

      // ----- Registro lateral -----
      if (this.mostrarRegistro) {
         int anchoLimpiar = 50;
         class_4185 limpiarBtn = BotonNaranja.nuevo(class_2561.method_30163("Limpiar"), (b) -> {
            RegistroModeracion.limpiar();
            this.registroCacheTamano = -1;
            this.registroScroll = 0;
            this.registroAutoScroll = true;
         }).dimensions(this.registroX + this.registroAncho - anchoLimpiar - 4, this.registroCajaTopY + 2, anchoLimpiar, 12).build();
         this.method_37063(limpiarBtn);
         this.registroContenidoY0 = this.registroCajaTopY + 16;
         this.registroContenidoY1 = this.registroCajaBottomY - 6;
         this.registroCacheTamano = -1;
      }

      this.actualizarEtiquetasSancion();
      this.construirFilas();
   }

   // =====================================================================
   // Pestañas, tipo y motivos
   // =====================================================================

   private void cambiarPestana(Pestana pestana) {
      if (this.pestanaActual != pestana) {
         this.motivosAbierto = false;
         this.motivosScroll = 0;
         this.pestanaActual = pestana;
         this.logsBtn.field_22764 = true;
         this.actualizarEtiquetasSancion();
         this.guardarEstado();
         this.construirFilas();
      }
   }

   private boolean esMuteActual() {
      return this.pestanaActual == Pestana.MUTES || (this.pestanaActual == Pestana.MOD && this.modModo == 0);
   }

   private boolean porIpActual() {
      return this.pestanaActual == Pestana.MOD ? this.modModo == 2 : this.usarIp;
   }

   private String textoTipoBan() {
      if (this.pestanaActual == Pestana.MOD) {
         switch (this.modModo) {
            case 0: return "Tipo: Mute";
            case 1: return "Tipo: /ban";
            default: return "Tipo: /ipban";
         }
      }
      return this.usarIp ? "Tipo: /ipban" : "Tipo: /ban";
   }

   private void alternarTipo() {
      if (this.pestanaActual == Pestana.MOD) {
         this.modModo = (this.modModo + 1) % 3;
         this.motivoModSel = null; // cada modo usa listas distintas
      } else if (this.pestanaActual != Pestana.MUTES) {
         this.usarIp = !this.usarIp;
      }
      this.actualizarEtiquetasSancion();
      this.construirFilas();
   }

   private void actualizarEtiquetasSancion() {
      this.ejecutarBtn.method_25355(class_2561.method_30163(this.esMuteActual() ? "Mutear" : "Banear"));
      this.nivelBtn.field_22764 = true;
      this.ejecutarBtn.field_22764 = true;
      this.ipBtn.method_25355(class_2561.method_30163(this.textoTipoBan()));
      this.ipBtn.field_22764 = this.pestanaActual != Pestana.MUTES;
   }

   private Config.Motivo[] motivosActuales() {
      switch (this.pestanaActual) {
         case MUTES: return Config.MOTIVOS_MUTE;
         case TMOD: return Config.MOTIVOS_TMOD_BAN;
         case MOD: return this.modModo == 0 ? Config.MOTIVOS_MUTE : Config.MOTIVOS_MOD_BAN;
         default: return Config.MOTIVOS_BAN;
      }
   }

   private Config.Motivo motivoSeleccionado() {
      switch (this.pestanaActual) {
         case MUTES: return this.motivoMuteSel;
         case TMOD: return this.motivoTModSel;
         case MOD: return this.motivoModSel;
         default: return this.motivoBanSel;
      }
   }

   private void seleccionarMotivo(Config.Motivo motivo) {
      switch (this.pestanaActual) {
         case MUTES: this.motivoMuteSel = motivo; break;
         case TMOD: this.motivoTModSel = motivo; break;
         case MOD: this.motivoModSel = motivo; break;
         default: this.motivoBanSel = motivo; break;
      }
      this.motivosAbierto = false;
      this.construirFilas();
   }

   private void construirFilas() {
      Config.Motivo sel = this.motivoSeleccionado();
      String etiqueta = sel == null
         ? "Elige una razón ▾"
         : sel.nombre() + "  (" + sel.tiempo(this.nivelActual) + ") ▾";
      this.motivoBtn.method_25355(class_2561.method_30163(etiqueta));
      this.motivoBtn.setSeleccionado(sel != null);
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
      }
      String usuario = this.campoUsuario.method_1882().trim();
      if (usuario.isEmpty()) {
         usuario = "<usuario>";
      }
      return this.esMuteActual()
         ? Config.comandoMute(usuario, motivo, this.nivelActual)
         : Config.comandoBan(usuario, motivo, this.nivelActual, this.porIpActual());
   }

   // =====================================================================
   // Ejecución de sanciones y utilidades
   // =====================================================================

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
      if (usuario == null) {
         return;
      }
      String razon = motivo.nombre() + " #" + nivel;
      if (this.esMuteActual()) {
         this.ultimoNickMute = usuario;
         this.ultimoRazonMute = razon;
         this.guardarEstado();
         this.enviar(Config.comandoMute(usuario, motivo, nivel));
      } else {
         this.ultimoNickBan = usuario;
         this.ultimoRazonBan = razon;
         this.guardarEstado();
         this.enviar(Config.comandoBan(usuario, motivo, nivel, this.porIpActual()));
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

   private void copiarUltimoMute() {
      if (this.ultimoNickMute.isEmpty()) {
         this.avisar("Todavía no hay ningún mute para copiar.");
         return;
      }
      this.copiarTexto(Config.textoCopiable(this.ultimoNickMute, this.ultimoRazonMute, this.campoModalidad.method_1882().trim()));
   }

   private void copiarUltimoBan() {
      if (this.ultimoNickBan.isEmpty()) {
         this.avisar("Todavía no hay ningún ban para copiar.");
         return;
      }
      this.copiarTexto(Config.textoCopiable(this.ultimoNickBan, this.ultimoRazonBan, this.campoModalidad.method_1882().trim()));
   }

   private void copiarTexto(String texto) {
      class_310.method_1551().field_1774.method_1455(texto);
      this.avisar("Copiado al portapapeles.");
   }

   private String usuarioActual() {
      String usuario = this.campoUsuario.method_1882().trim();
      if (usuario.isEmpty()) {
         this.avisar("Escribe primero el usuario.");
         return null;
      }
      this.ultimoUsuario = usuario;
      this.guardarEstado();
      return usuario;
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

   private void avisar(String texto) {
      this.mensaje = class_2561.method_30163(texto);
   }

   // =====================================================================
   // Autocompletado de nombres
   // =====================================================================

   private List<String> coincidenciasNombres() {
      List<String> resultado = new ArrayList<>();
      if (this.campoUsuario == null) {
         return resultado;
      }
      String texto = this.campoUsuario.method_1882();
      if (texto.isEmpty()) {
         return resultado;
      }
      class_310 client = class_310.method_1551();
      if (client.method_1562() == null) {
         return resultado;
      }
      String minuscula = texto.toLowerCase(Locale.ROOT);
      for (class_640 entrada : client.method_1562().method_2880()) {
         String nombre = entrada.method_2966().getName();
         if (nombre.toLowerCase(Locale.ROOT).startsWith(minuscula) && !nombre.equalsIgnoreCase(texto)) {
            resultado.add(nombre);
         }
      }
      resultado.sort(String.CASE_INSENSITIVE_ORDER);
      return resultado;
   }

   private String sugerenciaInline(String texto) {
      if (texto.isEmpty()) {
         return "Nombre del usuario";
      }
      List<String> coincidencias = this.coincidenciasNombres();
      return !coincidencias.isEmpty() ? coincidencias.get(0).substring(texto.length()) : "";
   }

   private void renderizarSugerencias(class_332 context, int mouseX, int mouseY) {
      if (this.campoUsuario != null && this.campoUsuario.field_22764 && this.campoUsuario.method_25370()) {
         List<String> sugerencias = this.coincidenciasNombres();
         int n = Math.min(sugerencias.size(), 6);
         if (n == 0) {
            return;
         }
         int x0 = this.panelX;
         int x1 = this.panelX + this.sugerenciasAncho;
         int y0 = this.sugerenciasY;
         int y1 = this.sugerenciasY + n * 12;
         context.method_25294(x0 - 1, y0 - 1, x1 + 1, y1 + 1, ROJO);
         context.method_25294(x0, y0, x1, y1, COLOR_DESPLEGABLE_FONDO);
         for (int i = 0; i < n; ++i) {
            int y = y0 + i * 12;
            boolean encima = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 12;
            if (encima) {
               context.method_25294(x0, y, x1, y + 12, 0x66FFFFFF);
            }
            context.method_27535(this.field_22793, class_2561.method_30163(sugerencias.get(i)), x0 + 4, y + 2, i == 0 ? COLOR_SELECCION : BLANCO);
         }
      }
   }

   // =====================================================================
   // Desplegables
   // =====================================================================

   private List<String> opcionesServidor() {
      List<String> opciones = new ArrayList<>();
      opciones.add("Ver lista");
      for (String servidor : SERVIDORES) {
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
      return arriba >= 4 ? arriba : this.utilidadesY + ALTO + 2;
   }

   private void renderizarDesplegableServidores(class_332 context, int mouseX, int mouseY) {
      if (!this.servidoresAbierto) {
         return;
      }
      List<String> opciones = this.opcionesServidor();
      int x1 = this.panelX + this.panelAncho;
      int x0 = x1 - this.servidoresAncho();
      int y0 = this.servidoresY0(opciones.size());
      int y1 = y0 + opciones.size() * 14;
      context.method_25294(x0 - 1, y0 - 1, x1 + 1, y1 + 1, ROJO);
      context.method_25294(x0, y0, x1, y1, COLOR_DESPLEGABLE_FONDO);
      for (int i = 0; i < opciones.size(); ++i) {
         int y = y0 + i * 14;
         boolean encima = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 14;
         if (encima) {
            context.method_25294(x0, y, x1, y + 14, 0x66FFFFFF);
         }
         context.method_27535(this.field_22793, class_2561.method_30163(opciones.get(i)), x0 + 4, y + 3, i == 0 ? COLOR_SELECCION : BLANCO);
      }
   }

   private int motivosY0() {
      return this.filasY0 + ALTO + 1;
   }

   private int motivosVisibles(int total) {
      int disponible = (this.panelBottomY - 4 - this.motivosY0()) / 16;
      return Math.max(1, Math.min(total, Math.min(MAX_MOTIVOS_VISIBLES, disponible)));
   }

   private void centrarScrollEnSeleccion() {
      Config.Motivo[] motivos = this.motivosActuales();
      Config.Motivo sel = this.motivoSeleccionado();
      int visibles = this.motivosVisibles(motivos.length);
      int idx = 0;
      for (int i = 0; i < motivos.length; ++i) {
         if (motivos[i] == sel) {
            idx = i;
            break;
         }
      }
      this.motivosScroll = Math.max(0, Math.min(motivos.length - visibles, idx - visibles / 2));
   }

   private void renderizarDesplegableMotivos(class_332 context, int mouseX, int mouseY) {
      if (!this.motivosAbierto) {
         return;
      }
      Config.Motivo[] motivos = this.motivosActuales();
      Config.Motivo sel = this.motivoSeleccionado();
      int visibles = this.motivosVisibles(motivos.length);
      this.motivosScroll = Math.max(0, Math.min(motivos.length - visibles, this.motivosScroll));
      int x0 = this.panelX;
      int x1 = this.panelX + this.panelAncho;
      int y0 = this.motivosY0();
      int y1 = y0 + visibles * 16;
      context.method_25294(x0 - 1, y0 - 1, x1 + 1, y1 + 1, ROJO);
      context.method_25294(x0, y0, x1, y1, COLOR_DESPLEGABLE_FONDO);

      for (int i = 0; i < visibles; ++i) {
         int idx = this.motivosScroll + i;
         Config.Motivo motivo = motivos[idx];
         int y = y0 + i * 16;
         boolean encima = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 16;
         if (encima) {
            context.method_25294(x0, y, x1, y + 16, 0x66FFFFFF);
         }
         String texto = motivo.nombre() + "  (" + motivo.tiempo(this.nivelActual) + ")";
         texto = this.field_22793.method_27523(texto, this.panelAncho - 14);
         context.method_27535(this.field_22793, class_2561.method_30163(texto), x0 + 4, y + 4, motivo == sel ? COLOR_SELECCION : BLANCO);
      }

      if (motivos.length > visibles) {
         int altoTotal = y1 - y0;
         int altoBarra = Math.max(10, altoTotal * visibles / motivos.length);
         int recorrido = altoTotal - altoBarra;
         int yBarra = y0 + recorrido * this.motivosScroll / (motivos.length - visibles);
         context.method_25294(x1 - 4, yBarra, x1 - 1, yBarra + altoBarra, ROJO);
      }
   }

   // =====================================================================
   // Entrada: teclado, ratón, scroll
   // =====================================================================

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256 && this.motivosAbierto) {
         this.motivosAbierto = false;
         return true;
      }
      if (keyCode == 256 && this.servidoresAbierto) {
         this.servidoresAbierto = false;
         return true;
      }
      if (keyCode == 258 && this.campoUsuario != null && this.campoUsuario.field_22764 && this.campoUsuario.method_25370()) {
         List<String> coincidencias = this.coincidenciasNombres();
         if (!coincidencias.isEmpty()) {
            this.campoUsuario.method_1852(coincidencias.get(0));
            return true;
         }
      }
      return super.method_25404(keyCode, scanCode, modifiers);
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      if (this.motivosAbierto) {
         Config.Motivo[] motivos = this.motivosActuales();
         int visibles = this.motivosVisibles(motivos.length);
         int x0 = this.panelX;
         int x1 = this.panelX + this.panelAncho;
         int y0 = this.motivosY0();
         int y1 = y0 + visibles * 16;
         if (button == 0 && mouseX >= x0 && mouseX < x1 && mouseY >= y0 && mouseY < y1) {
            int indice = this.motivosScroll + (int) ((mouseY - y0) / 16.0);
            if (indice >= 0 && indice < motivos.length) {
               this.seleccionarMotivo(motivos[indice]);
               return true;
            }
         }
         boolean sobreBoton = mouseX >= this.panelX && mouseX < this.panelX + this.panelAncho
            && mouseY >= this.filasY0 && mouseY < this.filasY0 + ALTO;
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
         if (button == 0 && mouseX >= x0 && mouseX < x1 && mouseY >= y0) {
            int indice = (int) ((mouseY - y0) / 14.0);
            if (indice >= 0 && indice < opciones.size()) {
               this.servidoresAbierto = false;
               if (indice == 0) {
                  this.enviar("server");
               } else {
                  this.enviar("server " + opciones.get(indice));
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
         for (int i = 0; i < n; ++i) {
            int y = this.sugerenciasY + i * 12;
            if (mouseX >= this.panelX && mouseX < this.panelX + this.sugerenciasAncho && mouseY >= y && mouseY < y + 12) {
               this.campoUsuario.method_1852(sugerencias.get(i));
               return true;
            }
         }
      }

      return super.method_25402(mouseX, mouseY, button);
   }

   public boolean method_25401(double mouseX, double mouseY, double amount) {
      if (this.motivosAbierto) {
         int total = this.motivosActuales().length;
         int visibles = this.motivosVisibles(total);
         this.motivosScroll = Math.max(0, Math.min(total - visibles, this.motivosScroll - (int) Math.signum(amount)));
         return true;
      }
      if (this.mostrarRegistro && mouseX >= this.registroX && mouseX <= this.registroX + this.registroAncho
         && mouseY >= this.registroContenidoY0 && mouseY <= this.registroContenidoY1) {
         int scrollMax = this.calcularScrollMaximo();
         this.registroScroll = (int) Math.max(0.0, Math.min(scrollMax, this.registroScroll - amount * 12.0));
         this.registroAutoScroll = this.registroScroll >= scrollMax;
         return true;
      }
      return super.method_25401(mouseX, mouseY, amount);
   }

   public boolean method_25421() {
      return false;
   }

   // =====================================================================
   // Estado persistente
   // =====================================================================

   private void cargarEstado() {
      Properties props = new Properties();
      if (Files.exists(ARCHIVO_ESTADO)) {
         try (InputStream in = Files.newInputStream(ARCHIVO_ESTADO)) {
            props.load(in);
         } catch (IOException e) {
            // Si no se puede leer, se usan valores por defecto
         }
      }

      this.ultimoUsuario = props.getProperty("ultimoUsuario", "");
      this.ultimaModalidad = props.getProperty("ultimaModalidad", "");
      this.ultimoNickMute = props.getProperty("ultimoNickMute", "");
      this.ultimoRazonMute = props.getProperty("ultimoRazonMute", "");
      this.ultimoNickBan = props.getProperty("ultimoNickBan", "");
      this.ultimoRazonBan = props.getProperty("ultimoRazonBan", "");

      try {
         this.pestanaActual = Pestana.valueOf(props.getProperty("ultimaPestana", "MUTES"));
      } catch (IllegalArgumentException e) {
         this.pestanaActual = Pestana.MUTES;
      }
   }

   private void guardarEstado() {
      Properties props = new Properties();
      props.setProperty("ultimoUsuario", this.ultimoUsuario);
      props.setProperty("ultimaModalidad", this.ultimaModalidad);
      props.setProperty("ultimoNickMute", this.ultimoNickMute);
      props.setProperty("ultimoRazonMute", this.ultimoRazonMute);
      props.setProperty("ultimoNickBan", this.ultimoNickBan);
      props.setProperty("ultimoRazonBan", this.ultimoRazonBan);
      props.setProperty("ultimaPestana", this.pestanaActual.name());

      try {
         Files.createDirectories(ARCHIVO_ESTADO.getParent());
         try (OutputStream out = Files.newOutputStream(ARCHIVO_ESTADO)) {
            props.store(out, "Estado del panel de moderación Minebosh");
         }
      } catch (IOException e) {
         // No se pudo guardar; el panel sigue funcionando
      }
   }

   private void registrarHistorial(String tipo, String contenido) {
      String linea = "[" + LocalDateTime.now().format(FORMATO_FECHA) + "] " + tipo + ": " + contenido;
      try {
         Files.createDirectories(ARCHIVO_HISTORIAL.getParent());
         Files.writeString(ARCHIVO_HISTORIAL, linea + System.lineSeparator(), StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (IOException e) {
         // Si falla el historial, no se interrumpe la acción
      }
   }

   // =====================================================================
   // Registro lateral
   // =====================================================================

   private void actualizarCacheRegistro() {
      List<RegistroModeracion.Entrada> entradas = RegistroModeracion.copia();
      int anchoContenido = this.registroAncho - 4;
      if (entradas.size() == this.registroCacheTamano && anchoContenido == this.registroCacheAncho) {
         return;
      }
      this.registroCacheTamano = entradas.size();
      this.registroCacheAncho = anchoContenido;
      this.registroLineasCache.clear();
      this.registroColoresCache.clear();

      for (RegistroModeracion.Entrada entrada : entradas) {
         int color = entrada.tipo() == RegistroModeracion.Tipo.RESPUESTA ? COLOR_REGISTRO_RESPUESTA : COLOR_REGISTRO_ACCION;
         String textoCompleto = "[" + entrada.hora() + "] " + entrada.texto();
         String comando = entrada.texto();
         boolean esLogs = comando.startsWith("/logs ") || comando.equals("/logs");
         boolean esHist = comando.startsWith("/hist ") || comando.equals("/hist");
         boolean esSancion = comando.toLowerCase(Locale.ROOT).contains("fue baneado por");

         class_5250 texto = class_2561.method_43470(textoCompleto);
         if (esSancion) {
            texto.method_10862(class_2583.field_24360.method_10982(true).method_10977(class_124.field_1060));
            color = COLOR_SANCION;
         } else if (esLogs) {
            texto.method_10862(class_2583.field_24360.method_10982(true).method_10977(class_124.field_1061));
            color = class_124.field_1061.method_532();
         } else if (esHist) {
            texto.method_10862(class_2583.field_24360.method_10982(true).method_10977(class_124.field_1060));
            color = class_124.field_1060.method_532();
         }

         for (class_5481 linea : this.field_22793.method_1728(texto, anchoContenido)) {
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

   private int calcularScrollMaximo() {
      int alturaTotal = this.registroLineasCache.size() * 10;
      int alturaVisible = Math.max(0, this.registroContenidoY1 - this.registroContenidoY0);
      return Math.max(0, alturaTotal - alturaVisible);
   }

   private void renderizarRegistro(class_332 context) {
      int tituloRegistroY = this.registroCajaTopY + 4;
      context.method_27535(this.field_22793, class_2561.method_30163("✦ Registro"), this.registroX, tituloRegistroY, DORADO);
      this.actualizarCacheRegistro();

      if (this.registroLineasCache.isEmpty()) {
         context.method_27535(this.field_22793, class_2561.method_30163("Sin actividad todavía."), this.registroX, this.registroContenidoY0 + 2, GRIS_SUAVE);
         return;
      }

      context.method_44379(this.registroX - 8, this.registroContenidoY0, this.registroX + this.registroAncho + 8, this.registroContenidoY1);
      int alturaTotal = this.registroLineasCache.size() * 10;
      int alturaVisible = this.registroContenidoY1 - this.registroContenidoY0;
      int y = this.registroContenidoY0 - this.registroScroll + Math.max(0, alturaVisible - alturaTotal);

      for (int i = 0; i < this.registroLineasCache.size(); ++i) {
         if (y >= this.registroContenidoY0 - 10 && y <= this.registroContenidoY1) {
            context.method_35720(this.field_22793, this.registroLineasCache.get(i), this.registroX, y, this.registroColoresCache.get(i));
         }
         y += 10;
      }

      context.method_44380();
      if (!this.registroAutoScroll) {
         context.method_27535(this.field_22793, class_2561.method_30163("▼ hay mensajes nuevos, baja con la rueda"), this.registroX, this.registroContenidoY1 - 9, GRIS_SUAVE);
      }
   }

   // =====================================================================
   // Render principal
   // =====================================================================

   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      if (!Config.licenciaValida()) {
         class_310.method_1551().method_1507(null);
         return;
      }

      this.method_25420(context);
      this.dibujarAmbienteNavidad(context);

      if (this.campoUsuario.field_22764) {
         this.campoUsuario.method_1887(this.sugerenciaInline(this.campoUsuario.method_1882()));
      }

      // Fondo del panel principal
      context.method_25294(this.panelX - 12, this.panelTopY, this.panelX + this.panelAncho + 12, this.panelBottomY, FONDO_PANEL);

      // Separador antes de utilidades
      context.method_25294(this.panelX, this.utilidadesLabelY - 2, this.panelX + this.panelAncho, this.utilidadesLabelY - 1, SEPARADOR);

      // Fondo del registro
      if (this.mostrarRegistro) {
         context.method_25294(this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaBottomY, FONDO_REGISTRO);
      }

      super.method_25394(context, mouseX, mouseY, delta);

      // Marcos navideños
      marcoNavidad(context, this.panelX - 12, this.panelTopY, this.panelX + this.panelAncho + 12, this.panelBottomY);
      if (this.mostrarRegistro) {
         marcoNavidad(context, this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaBottomY);
      }

      // Título
      class_2561 titulo = class_2561.method_30163("✦ " + this.field_22785.getString() + " ✦");
      int centroTitulo = this.panelX + this.panelAncho / 2;
      context.method_27534(this.field_22793, titulo, centroTitulo, this.tituloY - 10, DORADO);

      // Barra bajo la pestaña activa
      int cuarto = (this.panelAncho - 12) / 4;
      int paso = cuarto + 4;
      int indice = this.pestanaActual.ordinal();
      int barraX = this.panelX + paso * indice;
      int barraAncho = indice == 3 ? this.panelAncho - paso * 3 : cuarto;
      int barraY = this.tabsY + ALTO + 1;
      context.method_25294(barraX, barraY, barraX + barraAncho, barraY + 2, ROJO);

      // Vista previa del comando
      Config.Motivo motivoSel = this.motivoSeleccionado();
      String vista = this.field_22793.method_27523(this.textoVistaPrevia(), this.panelAncho);
      context.method_27534(this.field_22793, class_2561.method_30163(vista), this.panelX + this.panelAncho / 2, this.comandoY + 2,
         motivoSel == null ? GRIS_SUAVE : COLOR_SELECCION);

      // Utilidades
      context.method_27534(this.field_22793, class_2561.method_30163("✦ Utilidades ✦"), this.panelX + this.panelAncho / 2, this.utilidadesLabelY - 9, GRIS_SUAVE);

      // Mensaje de estado
      if (!this.mensaje.getString().isEmpty()) {
         context.method_27534(this.field_22793, this.mensaje, this.panelX + this.panelAncho / 2, this.mensajeY, COLOR_AVISO);
      }

      if (this.mostrarRegistro) {
         this.renderizarRegistro(context);
      }

      this.renderizarSugerencias(context, mouseX, mouseY);
      this.renderizarDesplegableMotivos(context, mouseX, mouseY);
      this.renderizarDesplegableServidores(context, mouseX, mouseY);
   }

   // =====================================================================
   // Tipos internos
   // =====================================================================

   private static final class BotonNaranja extends class_4185 {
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
            fondo = GRIS_INACTIVO;
         } else if (this.seleccionado) {
            fondo = this.method_49606() ? VERDE_HOVER : VERDE;
         } else {
            fondo = this.method_49606() ? ROJO_HOVER : ROJO;
         }
         int borde = this.seleccionado ? DORADO : ROJO_BORDE;

         context.method_25294(x, y, x + w, y + h, borde);
         context.method_25294(x + 1, y + 1, x + w - 1, y + h - 1, fondo);
         context.method_25294(x + 1, y + 1, x + w - 1, y + 2, 0x66FFFFFF);

         class_327 tr = class_310.method_1551().field_1772;
         class_5481 texto = this.method_25369().method_30937();
         int anchoTexto = tr.method_30880(texto);
         float escala = anchoTexto > w - 6 ? (float) (w - 6) / (float) anchoTexto : 1.0F;
         float anchoFinal = (float) anchoTexto * escala;
         float tx = (float) x + ((float) w - anchoFinal) / 2.0F;
         float ty = (float) y + ((float) h - 8.0F * escala) / 2.0F;

         context.method_51448().method_22903();
         context.method_51448().method_46416(tx, ty, 0.0F);
         context.method_51448().method_22905(escala, escala, 1.0F);
         for (int dx = -1; dx <= 1; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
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
      TMOD,
      MOD
   }

   private static final class RegistroModeracion {
      private static final int MAX_ENTRADAS = 400;
      private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
      private static final List<Entrada> ENTRADAS = Collections.synchronizedList(new ArrayList<>());
      private static boolean registrado = false;

      static void asegurarRegistro() {
         if (registrado) {
            return;
         }
         registrado = true;
         ClientSendMessageEvents.COMMAND.register((comando) -> {
            if (comando != null && !comando.isBlank()) {
               agregar(Tipo.ACCION, "/" + comando);
            }
         });
         ClientReceiveMessageEvents.GAME.register((mensaje, overlay) -> {
            if (!overlay && mensaje != null) {
               String texto = mensaje.getString();
               if (texto != null && !texto.isBlank()) {
                  agregar(Tipo.RESPUESTA, texto);
               }
            }
         });
      }

      private static void agregar(Tipo tipo, String texto) {
         Entrada entrada = new Entrada(LocalTime.now().format(FORMATO_HORA), tipo, texto);
         synchronized (ENTRADAS) {
            ENTRADAS.add(entrada);
            while (ENTRADAS.size() > MAX_ENTRADAS) {
               ENTRADAS.remove(0);
            }
         }
      }

      static List<Entrada> copia() {
         synchronized (ENTRADAS) {
            return new ArrayList<>(ENTRADAS);
         }
      }

      static void limpiar() {
         synchronized (ENTRADAS) {
            ENTRADAS.clear();
         }
      }

      private static enum Tipo {
         ACCION,
         RESPUESTA
      }

      private static record Entrada(String hora, Tipo tipo, String texto) {
      }
   }
}
