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
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ModeracionScreen extends Screen {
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
   private static final int COLOR_REGISTRO_ACCION = 0xFFE8E8E8;
   private static final int COLOR_REGISTRO_RESPUESTA = 0xFFA5F0B5;
   private static final int COLOR_SANCION = 0xFFFF6B6B;
   private static final int COLOR_AVISO = 0xFFFFFF99;
   private static final int COLOR_SELECCION = 0xFF8BE28B;
   private static final int COLOR_DESPLEGABLE_FONDO = 0xE61A0A10;
   private static final int EFECTO_HOVER = 0x66FFFFFF;

   // ===== Layout y datos =====
   private static final int ALTO = 20;
   private static final int MAX_MOTIVOS_VISIBLES = 10;
   private static final int REGISTRO_ANCHO = 220;
   private static final int[] NIVELES_OPACIDAD = {100, 75, 50};
   private static final Path ARCHIVO_ESTADO = FabricLoader.getInstance().getConfigDir().resolve("moderacion-minebosh-tabs.properties");
   private static final Path ARCHIVO_HISTORIAL = FabricLoader.getInstance().getConfigDir().resolve("moderacion-minebosh-tabs-historial.log");
   private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

   private static final String[] SPRITE_ARBOL = {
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

   // ===== Estado de la pantalla =====
   private enum Rol { NINGUNO, HELPER, TMOD, MOD }
   private enum Pestana { MUTES, BANEOS, TMOD, MOD }

   private Rol rolActual = Rol.NINGUNO;
   private Pestana pestanaActual = Pestana.MUTES;
   private int nivelActual = 1;
   private boolean usarIp = false;   // Baneos, T-Mod y Mod: /ban o /ipban
   private int nivelOpacidad = 0;    // índice en NIVELES_OPACIDAD

   private final List<ClickableWidget> controles = new ArrayList<>();

   private TextFieldWidget campoUsuario;
   private TextFieldWidget campoModalidad;
   private TextFieldWidget campoTiempoCustom;
   private String ultimoUsuario = "";
   private String ultimaModalidad = "";
   private String ultimoTiempoCustom = "";
   private String ultimoNickMute = "";
   private String ultimoRazonMute = "";
   private String ultimoNickBan = "";
   private String ultimoRazonBan = "";

   private Text mensaje = Text.empty();

   private Config.Motivo motivoMuteSel;
   private Config.Motivo motivoBanSel;
   private Config.Motivo motivoTModSel;
   private Config.Motivo motivoModSel;

   private BotonNaranja btnHelper;
   private BotonNaranja btnTMod;
   private BotonNaranja btnMod;
   private BotonNaranja tabMutesBtn;
   private BotonNaranja tabBaneosBtn;
   private BotonNaranja motivoBtn;
   private BotonNaranja nivelBtn;
   private BotonNaranja ejecutarBtn;
   private BotonNaranja ipBtn;
   private BotonNaranja copiarMuteBtn;
   private BotonNaranja copiarBanBtn;
   private BotonNaranja transparenciaBtn;

   private boolean motivosAbierto;
   private int motivosScroll;

   // ===== Layout =====
   private int panelX;
   private int panelAncho = 398;
   private int panelTopY;
   private int panelBottomY;
   private int rolesY;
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

   // ===== Registro lateral =====
   private boolean mostrarRegistro;
   private int registroX;
   private int registroAncho = REGISTRO_ANCHO;
   private int registroCajaTopY;
   private int registroCajaBottomY;
   private int registroContenidoY0;
   private int registroContenidoY1;
   private int registroScroll;
   private boolean registroAutoScroll = true;
   private final List<OrderedText> registroLineasCache = new ArrayList<>();
   private final List<Integer> registroColoresCache = new ArrayList<>();
   private int registroCacheTamano = -1;
   private int registroCacheAncho = -1;

   // =====================================================================
   // Dibujo auxiliar
   // =====================================================================

   private static void dibujarSprite(DrawContext context, String[] filas, int x, int y, int escala, IntUnaryOperator colorDe) {
      for (int fy = 0; fy < filas.length; ++fy) {
         String fila = filas[fy];
         for (int fx = 0; fx < fila.length(); ++fx) {
            int color = colorDe.applyAsInt(fila.charAt(fx));
            if (color != 0) {
               context.fill(x + fx * escala, y + fy * escala, x + (fx + 1) * escala, y + (fy + 1) * escala, color);
            }
         }
      }
   }

   private static int colorArbol(int ch) {
      switch (ch) {
         case 'v': return 0xFF1E7B34;
         case 'o': return 0xFFE8483A;
         case 'y': return DORADO;
         case 't': return 0xFF6B3E1E;
         default: return 0;
      }
   }

   private static void marcoNavidad(DrawContext context, int x0, int y0, int x1, int y1) {
      for (int x = x0; x < x1; x += 4) {
         int xe = Math.min(x + 4, x1);
         int c = ((x / 4) % 2 == 0) ? ROJO : VERDE;
         context.fill(x, y0, xe, y0 + 2, c);
         context.fill(x, y1 - 2, xe, y1, c);
      }
      for (int y = y0; y < y1; y += 4) {
         int ye = Math.min(y + 4, y1);
         int c = ((y / 4) % 2 == 0) ? VERDE : ROJO;
         context.fill(x0, y, x0 + 2, ye, c);
         context.fill(x1 - 2, y, x1, ye, c);
      }
   }

   /** Aplica el porcentaje de opacidad elegido al color de fondo. */
   private int colorConOpacidad(int color) {
      int alfa = (color >>> 24) * NIVELES_OPACIDAD[this.nivelOpacidad] / 100;
      return (alfa << 24) | (color & 0x00FFFFFF);
   }

   /** Fondo, paneles y decoración. Se dibuja antes que los widgets. */
   private void dibujarFondo(DrawContext context) {
      long t = System.currentTimeMillis();

      for (int i = 0; i + 1 < this.estrellas.length; i += 2) {
         double brillo = 0.5 + 0.5 * Math.sin((double) t / 500.0 + i);
         int alfa = 40 + (int) (brillo * 140.0);
         context.fill(this.estrellas[i], this.estrellas[i + 1], this.estrellas[i] + 1, this.estrellas[i + 1] + 1, (alfa << 24) | 0xFFFFFF);
      }

      int ancho = Math.max(1, this.width);
      int alto = Math.max(1, this.height);
      for (int i = 0; i < 60; ++i) {
         double vel = 0.010 + (i % 4) * 0.004;
         int y = (int) (((double) t * vel + i * 37) % alto);
         int x = (int) ((i * 53 + Math.round(Math.sin((double) t / 900.0 + i) * 6.0)) % ancho);
         if (x < 0) {
            x += ancho;
         }
         int tam = i % 3 == 0 ? 2 : 1;
         context.fill(x, y, x + tam, y + tam, 0xDDFFFFFF);
      }

      int limite = this.mostrarRegistro ? this.registroX + this.registroAncho + 8 : this.panelX + this.panelAncho + 12;
      int arbolX = this.width - 11 * 3 - 12;
      if (arbolX >= limite + 4) {
         dibujarSprite(context, SPRITE_ARBOL, arbolX, this.height - 10 * 3 - 12, 3, ModeracionScreen::colorArbol);
      }

      // Paneles
      context.fill(this.panelX - 12, this.panelTopY, this.panelX + this.panelAncho + 12, this.panelBottomY, colorConOpacidad(FONDO_PANEL));
      if (this.mostrarRegistro) {
         context.fill(this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaBottomY, colorConOpacidad(FONDO_REGISTRO));
      }

      marcoNavidad(context, this.panelX - 12, this.panelTopY, this.panelX + this.panelAncho + 12, this.panelBottomY);
      if (this.mostrarRegistro) {
         marcoNavidad(context, this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaBottomY);
      }

      // Título
      Text titulo = Text.literal("✦ Panel MineSplash ✦");
      context.drawCenteredTextWithShadow(this.textRenderer, titulo, this.panelX + this.panelAncho / 2, this.panelTopY + 4, DORADO);
   }

   // =====================================================================
   // Constructor y ciclo de vida
   // =====================================================================

   public ModeracionScreen() {
      super(Text.literal("Panel MineSplash"));
      this.cargarEstado();
      RegistroModeracion.asegurarRegistro();
   }

   private <T extends ClickableWidget> T registrar(T widget) {
      this.addDrawableChild(widget);
      this.controles.add(widget);
      return widget;
   }

   @Override
   protected void init() {
      this.controles.clear();

      this.panelX = 20;
      this.panelTopY = 20;
      this.panelBottomY = this.height - 20;

      Random azar = new Random(31L);
      this.estrellas = new int[120];
      for (int i = 0; i < this.estrellas.length; i += 2) {
         this.estrellas[i] = azar.nextInt(Math.max(1, this.width));
         this.estrellas[i + 1] = azar.nextInt(Math.max(1, this.height));
      }

      this.registroX = this.panelX + this.panelAncho + 12 + 8;
      this.registroCajaTopY = this.panelTopY;
      this.registroCajaBottomY = this.panelBottomY;
      this.mostrarRegistro = this.registroX + this.registroAncho + 20 <= this.width
         && this.registroCajaBottomY - this.registroCajaTopY >= 80;

      // ----- Botones de rol (siempre visibles) -----
      this.rolesY = this.panelTopY + 18;
      int anchoRol = (this.panelAncho - 8) / 3;
      this.btnHelper = BotonNaranja.nuevo(Text.literal("HELPER"), b -> this.cambiarRol(Rol.HELPER))
         .dimensions(this.panelX, this.rolesY, anchoRol, ALTO).build();
      this.btnTMod = BotonNaranja.nuevo(Text.literal("T-MOD"), b -> this.cambiarRol(Rol.TMOD))
         .dimensions(this.panelX + anchoRol + 4, this.rolesY, anchoRol, ALTO).build();
      this.btnMod = BotonNaranja.nuevo(Text.literal("MOD"), b -> this.cambiarRol(Rol.MOD))
         .dimensions(this.panelX + (anchoRol + 4) * 2, this.rolesY, this.panelAncho - (anchoRol + 4) * 2, ALTO).build();
      this.addDrawableChild(this.btnHelper);
      this.addDrawableChild(this.btnTMod);
      this.addDrawableChild(this.btnMod);

      // ----- Pestañas pequeñas (HELPER, T-MOD y MOD) -----
      this.tabsY = this.rolesY + ALTO + 6;
      int mitad = (this.panelAncho - 4) / 2;
      this.tabMutesBtn = registrar(BotonNaranja.nuevo(Text.literal("Mutes"), b -> this.cambiarPestana(Pestana.MUTES))
         .dimensions(this.panelX, this.tabsY, mitad, ALTO).build());
      this.tabBaneosBtn = registrar(BotonNaranja.nuevo(Text.literal("Baneos"), b -> {
            if (this.rolActual == Rol.TMOD) {
               this.cambiarPestana(Pestana.TMOD);
            } else if (this.rolActual == Rol.MOD) {
               this.cambiarPestana(Pestana.MOD);
            } else {
               this.cambiarPestana(Pestana.BANEOS);
            }
         })
         .dimensions(this.panelX + mitad + 4, this.tabsY, this.panelAncho - mitad - 4, ALTO).build());

      // ----- Fila de usuario, modalidad e historial -----
      this.usuarioY = this.tabsY + ALTO + 8;
      int anchoHistorial = 70;
      int anchoModalidad = 120;
      int anchoUsuario = this.panelAncho - anchoHistorial - 4 - anchoModalidad - 4;

      this.campoUsuario = registrar(new TextFieldWidget(this.textRenderer, this.panelX, this.usuarioY, anchoUsuario, ALTO, Text.literal("Usuario")));
      this.campoUsuario.setMaxLength(32);
      this.campoUsuario.setText(this.ultimoUsuario);
      this.campoUsuario.setChangedListener(texto -> {
         this.ultimoUsuario = texto;
         this.guardarEstado();
      });

      this.campoModalidad = registrar(new TextFieldWidget(this.textRenderer, this.panelX + anchoUsuario + 4, this.usuarioY, anchoModalidad, ALTO, Text.literal("Modalidad")));
      this.campoModalidad.setMaxLength(100);
      this.campoModalidad.setText(this.ultimaModalidad);
      this.campoModalidad.setChangedListener(texto -> {
         this.ultimaModalidad = texto;
         this.guardarEstado();
      });

      this.sugerenciasY = this.usuarioY + ALTO + 1;
      this.sugerenciasAncho = anchoUsuario;

      registrar(BotonNaranja.nuevo(Text.literal("Historial"), b -> this.ejecutarHistorial())
         .dimensions(this.panelX + this.panelAncho - anchoHistorial, this.usuarioY, anchoHistorial, ALTO).build());

      // ----- Selector de motivo, nivel y ejecución -----
      this.filasY0 = this.usuarioY + ALTO + 8;
      this.motivoBtn = registrar(BotonNaranja.nuevo(Text.literal("Elige una razón ▾"), b -> {
            this.motivosAbierto = !this.motivosAbierto;
            if (this.motivosAbierto) {
               this.centrarScrollEnSeleccion();
            }
         }).dimensions(this.panelX, this.filasY0, this.panelAncho, ALTO).build());

      this.comandoY = this.filasY0 + ALTO + 6;
      this.ejecutarY = this.comandoY + 16;

      this.nivelBtn = registrar(BotonNaranja.nuevo(Text.literal("Nivel: #" + this.nivelActual), b -> this.cambiarNivel())
         .dimensions(this.panelX, this.ejecutarY, 100, ALTO).build());

      this.campoTiempoCustom = registrar(new TextFieldWidget(this.textRenderer, this.panelX, this.ejecutarY, 100, ALTO, Text.literal("Tiempo")));
      this.campoTiempoCustom.setMaxLength(20);
      this.campoTiempoCustom.setText(this.ultimoTiempoCustom);
      this.campoTiempoCustom.setChangedListener(texto -> {
         this.ultimoTiempoCustom = texto;
         this.guardarEstado();
      });

      int anchoIp = 110;
      this.ejecutarBtn = registrar(BotonNaranja.nuevo(Text.literal("Banear"), b -> this.ejecutarSeleccion())
         .dimensions(this.panelX + 104, this.ejecutarY, this.panelAncho - 104 - anchoIp - 4, ALTO).build());

      this.ipBtn = registrar(BotonNaranja.nuevo(Text.literal(this.textoTipoBan()), b -> this.alternarTipo())
         .dimensions(this.panelX + this.panelAncho - anchoIp, this.ejecutarY, anchoIp, ALTO).build());

      // ----- Copiar mute y ban -----
      this.accionesY = this.ejecutarY + ALTO + 6;
      int mitadCopiar = (this.panelAncho - 4) / 2;
      this.copiarMuteBtn = registrar(BotonNaranja.nuevo(Text.literal("Copiar Último Mute"), b -> this.copiarUltimoMute())
         .dimensions(this.panelX, this.accionesY, mitadCopiar, ALTO).build());
      this.copiarBanBtn = registrar(BotonNaranja.nuevo(Text.literal("Copiar Último Ban"), b -> this.copiarUltimoBan())
         .dimensions(this.panelX + mitadCopiar + 4, this.accionesY, mitadCopiar, ALTO).build());

      // ----- Cerrar y opacidad -----
      this.cerrarY = this.accionesY + ALTO + 4;
      this.addDrawableChild(BotonNaranja.nuevo(Text.literal("Cerrar"), b -> this.close())
         .dimensions(this.panelX, this.cerrarY, this.panelAncho - 114, ALTO).build());
      this.transparenciaBtn = registrar(BotonNaranja.nuevo(Text.literal(this.textoOpacidad()), b -> this.alternarOpacidad())
         .dimensions(this.panelX + this.panelAncho - 110, this.cerrarY, 110, ALTO).build());

      // ----- Utilidades -----
      this.utilidadesLabelY = this.cerrarY + ALTO + 6;
      this.utilidadesY = this.utilidadesLabelY + 10;
      int anchoUtil = (this.panelAncho - 8) / 3;
      int xUtil = this.panelX;

      registrar(BotonNaranja.nuevo(Text.literal("Fly"), b -> this.enviar("fly"))
         .dimensions(xUtil, this.utilidadesY, anchoUtil, ALTO).build());
      xUtil += anchoUtil + 4;
      registrar(BotonNaranja.nuevo(Text.literal("Staff"), b -> this.enviar("staff"))
         .dimensions(xUtil, this.utilidadesY, anchoUtil, ALTO).build());
      xUtil += anchoUtil + 4;
      registrar(BotonNaranja.nuevo(Text.literal("Gamemode"), b -> this.enviar("staffgm"))
         .dimensions(xUtil, this.utilidadesY, this.panelX + this.panelAncho - xUtil, ALTO).build());

      this.mensajeY = this.utilidadesY + ALTO + 14;

      // ----- Registro lateral (siempre visible) -----
      if (this.mostrarRegistro) {
         int anchoLimpiar = 50;
         this.addDrawableChild(BotonNaranja.nuevo(Text.literal("Limpiar"), b -> {
               RegistroModeracion.limpiar();
               this.registroCacheTamano = -1;
               this.registroScroll = 0;
               this.registroAutoScroll = true;
            })
            .dimensions(this.registroX + this.registroAncho - anchoLimpiar - 4, this.registroCajaTopY + 2, anchoLimpiar, 12).build());
         this.registroContenidoY0 = this.registroCajaTopY + 16;
         this.registroContenidoY1 = this.registroCajaBottomY - 6;
         this.registroCacheTamano = -1;
      }

      this.actualizarRolesBotones();
      this.actualizarPestanasBotones();
      this.actualizarEtiquetasSancion();
      this.construirFilas();
      this.aplicarVisibilidad();
   }

   @Override
   public void close() {
      this.guardarEstado();
      super.close();
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   // =====================================================================
   // Roles y visibilidad
   // =====================================================================

   private void cambiarRol(Rol rol) {
      this.rolActual = rol;
      this.motivosAbierto = false;
      switch (rol) {
         case HELPER:
            if (this.pestanaActual != Pestana.MUTES && this.pestanaActual != Pestana.BANEOS) {
               this.pestanaActual = Pestana.MUTES;
            }
            break;
         case TMOD:
            if (this.pestanaActual != Pestana.MUTES && this.pestanaActual != Pestana.TMOD) {
               this.pestanaActual = Pestana.MUTES;
            }
            break;
         case MOD:
            if (this.pestanaActual != Pestana.MUTES && this.pestanaActual != Pestana.MOD) {
               this.pestanaActual = Pestana.MUTES;
            }
            break;
         default:
            break;
      }
      this.actualizarRolesBotones();
      this.actualizarPestanasBotones();
      this.actualizarEtiquetasSancion();
      this.construirFilas();
      this.aplicarVisibilidad();
      this.guardarEstado();
   }

   private void actualizarRolesBotones() {
      this.btnHelper.setSeleccionado(this.rolActual == Rol.HELPER);
      this.btnTMod.setSeleccionado(this.rolActual == Rol.TMOD);
      this.btnMod.setSeleccionado(this.rolActual == Rol.MOD);
   }

   private void actualizarPestanasBotones() {
      this.tabMutesBtn.setSeleccionado(this.pestanaActual == Pestana.MUTES);
      this.tabBaneosBtn.setSeleccionado(this.pestanaActual == Pestana.BANEOS
         || this.pestanaActual == Pestana.TMOD || this.pestanaActual == Pestana.MOD);
   }

   private boolean esTiempoCustom() {
      Config.Motivo sel = this.motivoSeleccionado();
      return sel != null && "custom".equalsIgnoreCase(sel.tiempo(this.nivelActual));
   }

   private void aplicarVisibilidad() {
      boolean hayRol = this.rolActual != Rol.NINGUNO;
      boolean conTipo = this.pestanaActual == Pestana.BANEOS
         || this.pestanaActual == Pestana.TMOD || this.pestanaActual == Pestana.MOD;
      boolean esCustom = this.esTiempoCustom();

      for (ClickableWidget w : this.controles) {
         w.visible = hayRol;
      }
      this.tabMutesBtn.visible = hayRol;
      this.tabBaneosBtn.visible = hayRol;
      this.ipBtn.visible = hayRol && conTipo;
      this.nivelBtn.visible = hayRol && !esCustom;
      this.campoTiempoCustom.visible = hayRol && esCustom;
   }

   // =====================================================================
   // Pestañas, tipo y motivos
   // =====================================================================

   private void cambiarPestana(Pestana pestana) {
      if (this.pestanaActual != pestana) {
         this.motivosAbierto = false;
         this.motivosScroll = 0;
         this.pestanaActual = pestana;
         this.actualizarPestanasBotones();
         this.actualizarEtiquetasSancion();
         this.aplicarVisibilidad();
         this.guardarEstado();
         this.construirFilas();
      }
   }

   /** Indica si el motivo dado se ejecuta como mute en la pestaña actual. */
   private boolean esMuteSeleccion(Config.Motivo motivo) {
      return this.pestanaActual == Pestana.MUTES;
   }

   private boolean esMuteActual() {
      return this.esMuteSeleccion(this.motivoSeleccionado());
   }

   private boolean porIpActual() {
      return this.usarIp && (this.pestanaActual == Pestana.BANEOS
         || this.pestanaActual == Pestana.TMOD || this.pestanaActual == Pestana.MOD);
   }

   private String textoTipoBan() {
      return this.usarIp ? "Tipo: /ipban" : "Tipo: /ban";
   }

   private void alternarTipo() {
      if (this.pestanaActual == Pestana.BANEOS
            || this.pestanaActual == Pestana.TMOD || this.pestanaActual == Pestana.MOD) {
         this.usarIp = !this.usarIp;
      }
      this.actualizarEtiquetasSancion();
      this.construirFilas();
      this.guardarEstado();
   }

   private void actualizarEtiquetasSancion() {
      this.ejecutarBtn.setMessage(Text.literal(this.esMuteActual() ? "Mutear" : "Banear"));
      this.ipBtn.setMessage(Text.literal(this.textoTipoBan()));
   }

   private Config.Motivo[] motivosActuales() {
      switch (this.pestanaActual) {
         case MUTES: return Config.MOTIVOS_MUTE;
         case BANEOS: return Config.MOTIVOS_BAN;
         case TMOD: return Config.MOTIVOS_TMOD_BAN;
         case MOD: return Config.MOTIVOS_MOD_BAN;
         default: return Config.MOTIVOS_MUTE;
      }
   }

   private Config.Motivo motivoSeleccionado() {
      switch (this.pestanaActual) {
         case MUTES: return this.motivoMuteSel;
         case BANEOS: return this.motivoBanSel;
         case TMOD: return this.motivoTModSel;
         case MOD: return this.motivoModSel;
         default: return null;
      }
   }

   private void seleccionarMotivo(Config.Motivo motivo) {
      switch (this.pestanaActual) {
         case MUTES: this.motivoMuteSel = motivo; break;
         case BANEOS: this.motivoBanSel = motivo; break;
         case TMOD: this.motivoTModSel = motivo; break;
         case MOD: this.motivoModSel = motivo; break;
         default: break;
      }
      this.motivosAbierto = false;
      this.actualizarEtiquetasSancion();
      this.construirFilas();
      this.aplicarVisibilidad();
   }

   private void construirFilas() {
      Config.Motivo sel = this.motivoSeleccionado();
      String etiqueta = sel == null ? "Elige una razón ▾" : sel.nombre() + "  (" + sel.tiempo(this.nivelActual) + ") ▾";
      this.motivoBtn.setMessage(Text.literal(etiqueta));
      this.motivoBtn.setSeleccionado(sel != null);
   }

   private void cambiarNivel() {
      this.nivelActual = this.nivelActual % 3 + 1;
      this.nivelBtn.setMessage(Text.literal("Nivel: #" + this.nivelActual));
      this.construirFilas();
      this.aplicarVisibilidad();
   }

   private String comandoConTiempoCustom(String comando) {
      if (!this.esTiempoCustom()) {
         return comando;
      }
      String tiempo = this.campoTiempoCustom.getText().trim();
      if (tiempo.isEmpty()) {
         tiempo = "<tiempo>";
      }
      return comando.replaceFirst(" custom ", " " + tiempo + " ");
   }

   private String textoVistaPrevia() {
      Config.Motivo motivo = this.motivoSeleccionado();
      if (motivo == null) {
         return "Elige una razón para ver el comando";
      }
      String usuario = this.campoUsuario.getText().trim();
      if (usuario.isEmpty()) {
         usuario = "<usuario>";
      }
      String cmd = this.esMuteSeleccion(motivo)
         ? Config.comandoMute(usuario, motivo, this.nivelActual)
         : Config.comandoBan(usuario, motivo, this.nivelActual, this.porIpActual());
      return this.comandoConTiempoCustom(cmd);
   }

   // =====================================================================
   // Opacidad
   // =====================================================================

   private String textoOpacidad() {
      return "Opacidad: " + NIVELES_OPACIDAD[this.nivelOpacidad] + "%";
   }

   private void alternarOpacidad() {
      this.nivelOpacidad = (this.nivelOpacidad + 1) % NIVELES_OPACIDAD.length;
      this.transparenciaBtn.setMessage(Text.literal(this.textoOpacidad()));
      this.guardarEstado();
   }

   // =====================================================================
   // Ejecución de sanciones y utilidades
   // =====================================================================

   private void ejecutarSeleccion() {
      Config.Motivo motivo = this.motivoSeleccionado();
      if (motivo == null) {
         this.avisar("Elige primero una razón.");
      } else if (this.esTiempoCustom() && this.campoTiempoCustom.getText().trim().isEmpty()) {
         this.avisar("Escribe primero el tiempo.");
      } else if (this.usuarioActual() != null) {
         this.ejecutarAccion(motivo, this.nivelActual);
         this.mensaje = Text.empty();
      }
   }

   private void ejecutarAccion(Config.Motivo motivo, int nivel) {
      String usuario = this.usuarioActual();
      if (usuario == null) {
         return;
      }
      String razon = motivo.nombre() + " #" + nivel;
      if (this.esMuteSeleccion(motivo)) {
         this.ultimoNickMute = usuario;
         this.ultimoRazonMute = razon;
         this.guardarEstado();
         this.enviar(this.comandoConTiempoCustom(Config.comandoMute(usuario, motivo, nivel)));
      } else {
         this.ultimoNickBan = usuario;
         this.ultimoRazonBan = razon;
         this.guardarEstado();
         this.enviar(this.comandoConTiempoCustom(Config.comandoBan(usuario, motivo, nivel, this.porIpActual())));
      }
   }

   private void ejecutarHistorial() {
      String usuario = this.usuarioActual();
      if (usuario != null) {
         this.enviar("hist " + usuario);
      }
   }

   private void copiarUltimoMute() {
      if (this.ultimoNickMute.isEmpty()) {
         this.avisar("Todavía no hay ningún mute para copiar.");
         return;
      }
      this.copiarTexto(Config.textoCopiable(this.ultimoNickMute, this.ultimoRazonMute, this.campoModalidad.getText().trim()));
   }

   private void copiarUltimoBan() {
      if (this.ultimoNickBan.isEmpty()) {
         this.avisar("Todavía no hay ningún ban para copiar.");
         return;
      }
      this.copiarTexto(Config.textoCopiable(this.ultimoNickBan, this.ultimoRazonBan, this.campoModalidad.getText().trim()));
   }

   private void copiarTexto(String texto) {
      MinecraftClient.getInstance().keyboard.setClipboard(texto);
      this.avisar("Copiado al portapapeles.");
   }

   private String usuarioActual() {
      String usuario = this.campoUsuario.getText().trim();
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
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.player != null && client.player.networkHandler != null) {
         client.player.networkHandler.sendChatCommand(comando);
      }
   }

   private void avisar(String texto) {
      this.mensaje = Text.literal(texto);
   }

   // =====================================================================
   // Autocompletado de nombres
   // =====================================================================

   private List<String> coincidenciasNombres() {
      List<String> resultado = new ArrayList<>();
      if (this.campoUsuario == null) {
         return resultado;
      }
      String texto = this.campoUsuario.getText();
      if (texto.isEmpty()) {
         return resultado;
      }
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.getNetworkHandler() == null) {
         return resultado;
      }
      String minuscula = texto.toLowerCase(Locale.ROOT);
      for (PlayerListEntry entrada : client.getNetworkHandler().getPlayerList()) {
         String nombre = entrada.getProfile().getName();
         if (nombre.toLowerCase(Locale.ROOT).startsWith(minuscula) && !nombre.equalsIgnoreCase(texto)) {
            resultado.add(nombre);
         }
      }
      resultado.sort(String.CASE_INSENSITIVE_ORDER);
      return resultado;
   }

   private void renderizarSugerencias(DrawContext context, int mouseX, int mouseY) {
      if (this.campoUsuario == null || !this.campoUsuario.isActive()) {
         return;
      }
      List<String> sugerencias = this.coincidenciasNombres();
      int n = Math.min(sugerencias.size(), 6);
      if (n == 0) {
         return;
      }
      int x0 = this.panelX;
      int x1 = this.panelX + this.sugerenciasAncho;
      int y0 = this.sugerenciasY;
      int y1 = this.sugerenciasY + n * 12;
      context.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, ROJO);
      context.fill(x0, y0, x1, y1, COLOR_DESPLEGABLE_FONDO);
      for (int i = 0; i < n; ++i) {
         int y = y0 + i * 12;
         if (mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 12) {
            context.fill(x0, y, x1, y + 12, EFECTO_HOVER);
         }
         context.drawTextWithShadow(this.textRenderer, Text.literal(sugerencias.get(i)), x0 + 4, y + 2, i == 0 ? COLOR_SELECCION : BLANCO);
      }
   }

   // =====================================================================
   // Desplegable de motivos
   // =====================================================================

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

   private void renderizarDesplegableMotivos(DrawContext context, int mouseX, int mouseY) {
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
      context.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, ROJO);
      context.fill(x0, y0, x1, y1, COLOR_DESPLEGABLE_FONDO);

      for (int i = 0; i < visibles; ++i) {
         Config.Motivo motivo = motivos[this.motivosScroll + i];
         int y = y0 + i * 16;
         if (mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 16) {
            context.fill(x0, y, x1, y + 16, EFECTO_HOVER);
         }
         String texto = motivo.nombre() + "  (" + motivo.tiempo(this.nivelActual) + ")";
         texto = this.textRenderer.trimToWidth(texto, this.panelAncho - 14);
         context.drawTextWithShadow(this.textRenderer, Text.literal(texto), x0 + 4, y + 4, motivo == sel ? COLOR_SELECCION : BLANCO);
      }

      if (motivos.length > visibles) {
         int altoTotal = y1 - y0;
         int altoBarra = Math.max(10, altoTotal * visibles / motivos.length);
         int recorrido = altoTotal - altoBarra;
         int yBarra = y0 + recorrido * this.motivosScroll / (motivos.length - visibles);
         context.fill(x1 - 4, yBarra, x1 - 1, yBarra + altoBarra, ROJO);
      }
   }

   // =====================================================================
   // Entrada: teclado, ratón, scroll
   // =====================================================================

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 256 && this.motivosAbierto) {
         this.motivosAbierto = false;
         return true;
      }
      if (keyCode == 258 && this.campoUsuario != null && this.campoUsuario.isActive()) {
         List<String> coincidencias = this.coincidenciasNombres();
         if (!coincidencias.isEmpty()) {
            this.campoUsuario.setText(coincidencias.get(0));
            return true;
         }
      }
      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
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

      if (button == 0 && this.campoUsuario != null && this.campoUsuario.isActive()) {
         List<String> sugerencias = this.coincidenciasNombres();
         int n = Math.min(sugerencias.size(), 6);
         for (int i = 0; i < n; ++i) {
            int y = this.sugerenciasY + i * 12;
            if (mouseX >= this.panelX && mouseX < this.panelX + this.sugerenciasAncho && mouseY >= y && mouseY < y + 12) {
               this.campoUsuario.setText(sugerencias.get(i));
               return true;
            }
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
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
      return super.mouseScrolled(mouseX, mouseY, amount);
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
            // Se usan valores por defecto
         }
      }
      this.ultimoUsuario = props.getProperty("ultimoUsuario", "");
      this.ultimaModalidad = props.getProperty("ultimaModalidad", "");
      this.ultimoTiempoCustom = props.getProperty("ultimoTiempoCustom", "");
      this.ultimoNickMute = props.getProperty("ultimoNickMute", "");
      this.ultimoRazonMute = props.getProperty("ultimoRazonMute", "");
      this.ultimoNickBan = props.getProperty("ultimoNickBan", "");
      this.ultimoRazonBan = props.getProperty("ultimoRazonBan", "");
      try {
         this.rolActual = Rol.valueOf(props.getProperty("ultimoRol", "NINGUNO"));
      } catch (IllegalArgumentException e) {
         this.rolActual = Rol.NINGUNO;
      }
      try {
         this.pestanaActual = Pestana.valueOf(props.getProperty("ultimaPestana", "MUTES"));
      } catch (IllegalArgumentException e) {
         this.pestanaActual = Pestana.MUTES;
      }
      try {
         int nivel = Integer.parseInt(props.getProperty("nivelOpacidad", "0"));
         this.nivelOpacidad = Math.max(0, Math.min(NIVELES_OPACIDAD.length - 1, nivel));
      } catch (NumberFormatException e) {
         this.nivelOpacidad = 0;
      }
      this.usarIp = Boolean.parseBoolean(props.getProperty("usarIp", "false"));
   }

   private void guardarEstado() {
      Properties props = new Properties();
      props.setProperty("ultimoUsuario", this.ultimoUsuario);
      props.setProperty("ultimaModalidad", this.ultimaModalidad);
      props.setProperty("ultimoTiempoCustom", this.ultimoTiempoCustom);
      props.setProperty("ultimoNickMute", this.ultimoNickMute);
      props.setProperty("ultimoRazonMute", this.ultimoRazonMute);
      props.setProperty("ultimoNickBan", this.ultimoNickBan);
      props.setProperty("ultimoRazonBan", this.ultimoRazonBan);
      props.setProperty("ultimoRol", this.rolActual.name());
      props.setProperty("ultimaPestana", this.pestanaActual.name());
      props.setProperty("nivelOpacidad", String.valueOf(this.nivelOpacidad));
      props.setProperty("usarIp", String.valueOf(this.usarIp));
      try {
         Files.createDirectories(ARCHIVO_ESTADO.getParent());
         try (OutputStream out = Files.newOutputStream(ARCHIVO_ESTADO)) {
            props.store(out, "Estado del panel MineSplash");
         }
      } catch (IOException e) {
         // El panel sigue funcionando sin guardar
      }
   }

   private void registrarHistorial(String tipo, String contenido) {
      String linea = "[" + LocalDateTime.now().format(FORMATO_FECHA) + "] " + tipo + ": " + contenido;
      try {
         Files.createDirectories(ARCHIVO_HISTORIAL.getParent());
         Files.writeString(ARCHIVO_HISTORIAL, linea + System.lineSeparator(), StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (IOException e) {
         // Si falla el historial, la acción sigue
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
         String comando = entrada.texto();
         boolean esLogs = comando.startsWith("/logs ") || comando.equals("/logs");
         boolean esHist = comando.startsWith("/hist ") || comando.equals("/hist");
         boolean esSancion = comando.toLowerCase(Locale.ROOT).contains("fue baneado por");

         MutableText texto = Text.literal("[" + entrada.hora() + "] " + entrada.texto());
         if (esSancion) {
            texto.setStyle(Style.EMPTY.withBold(true).withColor(Formatting.RED));
            color = COLOR_SANCION;
         } else if (esLogs) {
            texto.setStyle(Style.EMPTY.withBold(true).withColor(Formatting.YELLOW));
            color = Formatting.YELLOW.getColorValue();
         } else if (esHist) {
            texto.setStyle(Style.EMPTY.withBold(true).withColor(Formatting.RED));
            color = Formatting.RED.getColorValue();
         }

         for (OrderedText linea : this.textRenderer.wrapLines(texto, anchoContenido)) {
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

   private void renderizarRegistro(DrawContext context) {
      context.drawTextWithShadow(this.textRenderer, Text.literal("✦ Registro"), this.registroX, this.registroCajaTopY + 4, DORADO);
      this.actualizarCacheRegistro();

      if (this.registroLineasCache.isEmpty()) {
         context.drawTextWithShadow(this.textRenderer, Text.literal("Sin actividad todavía."), this.registroX, this.registroContenidoY0 + 2, GRIS_SUAVE);
         return;
      }

      context.enableScissor(this.registroX - 8, this.registroContenidoY0, this.registroX + this.registroAncho + 8, this.registroContenidoY1);
      int alturaTotal = this.registroLineasCache.size() * 10;
      int alturaVisible = this.registroContenidoY1 - this.registroContenidoY0;
      int y = this.registroContenidoY0 - this.registroScroll + Math.max(0, alturaVisible - alturaTotal);

      for (int i = 0; i < this.registroLineasCache.size(); ++i) {
         if (y >= this.registroContenidoY0 - 10 && y <= this.registroContenidoY1) {
            context.drawTextWithShadow(this.textRenderer, this.registroLineasCache.get(i), this.registroX, y, this.registroColoresCache.get(i));
         }
         y += 10;
      }
      context.disableScissor();

      if (!this.registroAutoScroll) {
         context.drawTextWithShadow(this.textRenderer, Text.literal("▼ hay mensajes nuevos, baja con la rueda"), this.registroX, this.registroContenidoY1 - 9, GRIS_SUAVE);
      }
   }

   // =====================================================================
   // Render
   // =====================================================================

   @Override
   public void renderBackground(DrawContext context) {
      // Sustituye el fondo por defecto de Screen, así no aparece el desenfoque.
      this.dibujarFondo(context);
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      // En 1.20.1 el fondo se pinta llamando a renderBackground antes de los widgets.
      this.renderBackground(context);
      super.render(context, mouseX, mouseY, delta);

      // Texto de ayuda solo cuando el campo está vacío
      this.campoUsuario.setSuggestion(this.campoUsuario.getText().isEmpty() ? "Nombre del usuario" : "");
      this.campoModalidad.setSuggestion(this.campoModalidad.getText().isEmpty() ? "Modalidad" : "");
      this.campoTiempoCustom.setSuggestion(this.campoTiempoCustom.getText().isEmpty() ? "Tiempo (ej: 30d)" : "");

      if (this.rolActual == Rol.NINGUNO) {
         int cx = this.panelX + this.panelAncho / 2;
         int cy = (this.panelTopY + this.panelBottomY) / 2 - 10;
         context.drawCenteredTextWithShadow(this.textRenderer,
            Text.literal("BIENVENIDO AL MOD DE MODERACION").formatted(Formatting.BOLD), cx, cy, DORADO);
         context.drawCenteredTextWithShadow(this.textRenderer,
            Text.literal("Hecho por _SrTakituya"), cx, cy + 16, GRIS_SUAVE);
      } else {
         // Vista previa del comando
         Config.Motivo motivoSel = this.motivoSeleccionado();
         String vista = this.textRenderer.trimToWidth(this.textoVistaPrevia(), this.panelAncho);
         context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(vista),
            this.panelX + this.panelAncho / 2, this.comandoY + 2, motivoSel == null ? GRIS_SUAVE : COLOR_SELECCION);

         // Etiqueta de utilidades
         context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("✦ Utilidades ✦"),
            this.panelX + this.panelAncho / 2, this.utilidadesLabelY - 9, GRIS_SUAVE);

         // Mensaje de estado
         if (!this.mensaje.getString().isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, this.mensaje,
               this.panelX + this.panelAncho / 2, this.mensajeY, COLOR_AVISO);
         }

         this.renderizarSugerencias(context, mouseX, mouseY);
         this.renderizarDesplegableMotivos(context, mouseX, mouseY);
      }

      if (this.mostrarRegistro) {
         this.renderizarRegistro(context);
      }
   }

   // =====================================================================
   // Botón con estilo navideño
   // =====================================================================

   private static final class BotonNaranja extends ButtonWidget {
      private boolean seleccionado = false;

      private BotonNaranja(int x, int y, int ancho, int alto, Text texto, PressAction accion) {
         super(x, y, ancho, alto, texto, accion, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
      }

      void setSeleccionado(boolean valor) {
         this.seleccionado = valor;
      }

      static Constructor nuevo(Text texto, PressAction accion) {
         return new Constructor(texto, accion);
      }

      @Override
      public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
         int x = this.getX();
         int y = this.getY();
         int w = this.getWidth();
         int h = this.getHeight();

         int fondo;
         if (!this.active) {
            fondo = GRIS_INACTIVO;
         } else if (this.seleccionado) {
            fondo = this.isHovered() ? VERDE_HOVER : VERDE;
         } else {
            fondo = this.isHovered() ? ROJO_HOVER : ROJO;
         }
         int borde = this.seleccionado ? DORADO : ROJO_BORDE;

         context.fill(x, y, x + w, y + h, borde);
         context.fill(x + 1, y + 1, x + w - 1, y + h - 1, fondo);
         context.fill(x + 1, y + 1, x + w - 1, y + 2, EFECTO_HOVER);

         TextRenderer tr = MinecraftClient.getInstance().textRenderer;
         OrderedText texto = this.getMessage().asOrderedText();
         int anchoTexto = tr.getWidth(texto);
         float escala = anchoTexto > w - 6 ? (float) (w - 6) / (float) anchoTexto : 1.0F;
         float anchoFinal = anchoTexto * escala;
         float tx = x + (w - anchoFinal) / 2.0F;
         float ty = y + (h - 8.0F * escala) / 2.0F;

         MatrixStack matrices = context.getMatrices();
         matrices.push();
         matrices.translate(tx, ty, 0.0F);
         matrices.scale(escala, escala, 1.0F);
         for (int dx = -1; dx <= 1; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
               if (dx != 0 || dy != 0) {
                  context.drawText(tr, texto, dx, dy, 0xFFFFFFFF, false);
               }
            }
         }
         context.drawText(tr, texto, 0, 0, 0xFF000000, false);
         matrices.pop();
      }

      static final class Constructor {
         private final Text texto;
         private final PressAction accion;
         private int x;
         private int y;
         private int ancho = 150;
         private int alto = 20;

         private Constructor(Text texto, PressAction accion) {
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

   // =====================================================================
   // Registro global de comandos y mensajes
   // =====================================================================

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
         ClientReceiveMessageEvents.GAME.register((mensaje, overlay) -> {
            if (!overlay && mensaje != null) {
               String texto = mensaje.getString();
               if (texto != null && !texto.isBlank() && texto.toUpperCase(Locale.ROOT).contains("CONSOLA")) {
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

      private enum Tipo {
         ACCION,
         RESPUESTA
      }

      private record Entrada(String hora, Tipo tipo, String texto) {
      }
   }
}
