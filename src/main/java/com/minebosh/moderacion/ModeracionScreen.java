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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.PlayerListEntry;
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
   private static final int SEPARADOR = 0x40FFFFFF;
   private static final int COLOR_REGISTRO_ACCION = 0xFFE8E8E8;
   private static final int COLOR_REGISTRO_RESPUESTA = 0xFFA5F0B5;
   private static final int COLOR_SANCION = 0xFFFF6B6B;
   private static final int COLOR_AVISO = 0xFFFFFF99;
   private static final int COLOR_SELECCION = 0xFF8BE28B;
   private static final int COLOR_DESPLEGABLE_FONDO = 0xE61A0A10;

   // ===== Listas de motivos por rol y subbotón =====
   private static final String[] MOTIVOS_HELPER_MUTE = new String[]{
      "Flood/Spam",
      "Insultos al servidor/Insultos al Staff",
      "Links Inapropiados",
      "Mal uso de helpop",
      "Toxicidad / Insultos"
   };
   private static final String[] MOTIVOS_HELPER_BAN = new String[]{
      "Bug Abuse",
      "Alianza con Hacker"
   };
   private static final String[] MOTIVOS_TMOD_BAN = new String[]{
      "Bug Abuse",
      "Alianza con Hacker",
      "Mentir al Staff",
      "Cheating Blatant",
      "Advertising"
   };
   private static final String[] MOTIVOS_MOD_BAN = new String[]{
      "Bug Abuse",
      "Alianza con Hacker",
      "Mentir al Staff",
      "Cheating Blatant",
      "Advertising",
      "Ban Evading",
      "Tpa Kill",
      "Truce",
      "Estafa"
   };

   // ===== Layout y datos =====
   private static final int ALTO = 20;
   private static final int ALTO_ROL = 24;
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

   private static final String[] SPRITE_REGALO = new String[]{
      "..y...y..",
      "...yyy...",
      "rrrrryrrr",
      "rrrrryrrr",
      "yyyyyyyyy",
      "rrrrryrrr",
      "rrrrryrrr",
      "rrrrrrrrr"
   };

   private int[] estrellas = new int[0];

   private Rol rolActual = null; // null = pantalla de bienvenida
   private boolean esBanSub = false; // false = Mute, true = Ban
   private int nivelActual = 1;
   private boolean usarIp = false;
   private float transparenciaFondo = 0.80F; // 0.15F .. 1.00F

   private TextFieldWidget campoUsuario;
   private TextFieldWidget campoModalidad;
   private String ultimoUsuario = "";
   private String ultimaModalidad = "";
   private String ultimoNickMute = "";
   private String ultimoRazonMute = "";
   private String ultimoNickBan = "";
   private String ultimoRazonBan = "";

   private Text mensaje = Text.empty();

   private Config.Motivo motivoMuteSel;
   private Config.Motivo motivoHelperBanSel;
   private Config.Motivo motivoTModBanSel;
   private Config.Motivo motivoModBanSel;

   private ButtonWidget rolHelperBtn;
   private ButtonWidget rolTModBtn;
   private ButtonWidget rolModBtn;
   private ButtonWidget subMuteBtn;
   private ButtonWidget subBanBtn;

   private ButtonWidget historialBtn;
   private ButtonWidget ssComandoBtn;
   private ButtonWidget logsBtn;
   private ButtonWidget motivoBtn;
   private ButtonWidget nivelBtn;
   private ButtonWidget ejecutarBtn;
   private ButtonWidget ipBtn;
   private ButtonWidget copiarMuteBtn;
   private ButtonWidget copiarBanBtn;

   private ButtonWidget vanishBtn;
   private ButtonWidget flyBtn;
   private ButtonWidget menosOpacidadBtn;
   private ButtonWidget masOpacidadBtn;

   private boolean motivosAbierto;
   private int motivosScroll;

   private int panelX;
   private int panelAncho;
   private int panelTopY;
   private int panelBottomY;
   private int tituloY;
   private int rolesY;
   private int subTabsY;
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
   private final List<OrderedText> registroLineasCache;
   private final List<Integer> registroColoresCache;
   private int registroCacheTamano;
   private int registroCacheAncho;

   // =====================================================================
   // Utilidades de dibujo
   // =====================================================================

   private static int conAlfa(int rgb, float alfa) {
      int a = Math.max(0, Math.min(255, Math.round(alfa * 255.0F)));
      return (a << 24) | (rgb & 0x00FFFFFF);
   }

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
         case 'y': return 0xFFFFD700;
         case 't': return 0xFF6B3E1E;
         default: return 0;
      }
   }

   private static int colorRegalo(int ch) {
      switch (ch) {
         case 'r': return 0xFFC0302F;
         case 'y': return 0xFFFFD700;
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

   private void dibujarAmbienteNavidad(DrawContext context) {
      long t = System.currentTimeMillis();
      context.fillGradient(0, 0, this.width, this.height, conAlfa(0x0B2A1A, this.transparenciaFondo), conAlfa(0x3A0D12, this.transparenciaFondo));

      // Guirnalda superior de luces
      for (int x = 12; x < this.width - 12; x += 18) {
         boolean par = ((x / 18) + (int) (t / 400L)) % 2 == 0;
         int colorLuz = par ? DORADO : (x % 36 == 0 ? VERDE_HOVER : ROJO_HOVER);
         context.fill(x, 3, x + 3, 6, colorLuz);
      }

      // Estrellas parpadeantes
      for (int i = 0; i + 1 < this.estrellas.length; i += 2) {
         double brillo = 0.5 + 0.5 * Math.sin((double) t / 500.0 + i);
         int alfa = 50 + (int) (brillo * 160.0);
         context.fill(this.estrellas[i], this.estrellas[i + 1], this.estrellas[i] + 1, this.estrellas[i + 1] + 1, (alfa << 24) | 0xFFFFFF);
      }

      // Nieve cayendo
      int ancho = Math.max(1, this.width);
      int alto = Math.max(1, this.height);
      for (int i = 0; i < 95; ++i) {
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
         int regaloX = arbolX - 9 * 3 - 6;
         if (regaloX >= limite + 4) {
            dibujarSprite(context, SPRITE_REGALO, regaloX, this.height - 8 * 3 - 12, 3, ModeracionScreen::colorRegalo);
         }
      }
   }

   // =====================================================================
   // Constructor y ciclo de vida
   // =====================================================================

   public ModeracionScreen() {
      super(Text.of("Panel de Moderación"));
      this.servidoresInit();
      this.registroLineasCache = new ArrayList<>();
      this.registroColoresCache = new ArrayList<>();
      this.registroCacheTamano = -1;
      this.registroCacheAncho = -1;
      this.cargarEstado();
      RegistroModeracion.asegurarRegistro();
   }

   private void servidoresInit() {
      this.motivosAbierto = false;
      this.motivosScroll = 0;
      this.registroScroll = 0;
      this.registroAutoScroll = true;
   }

   @Override
   protected void init() {
      this.panelAncho = 398;
      this.motivosAbierto = false;

      Random azar = new Random(31L);
      this.estrellas = new int[140];
      for (int i = 0; i < this.estrellas.length; i += 2) {
         this.estrellas[i] = azar.nextInt(Math.max(1, this.width));
         this.estrellas[i + 1] = azar.nextInt(Math.max(1, this.height));
      }

      this.panelX = 20;
      this.panelTopY = 20;
      this.panelBottomY = this.height - 20;

      this.registroAncho = REGISTRO_ANCHO;
      int bordeDerechoPanel = this.panelX + this.panelAncho + 12;
      this.registroX = bordeDerechoPanel + 8;
      this.registroCajaTopY = this.panelTopY;
      this.registroCajaBottomY = this.panelBottomY;
      this.mostrarRegistro = this.registroX + this.registroAncho + 20 <= this.width
         && this.registroCajaBottomY - this.registroCajaTopY >= 80;

      // ----- 3 Botones grandes de rol: Helper, T-Mod, Mod -----
      this.rolesY = this.panelTopY + 10;
      this.tituloY = this.panelTopY - 8;
      int tercio = (this.panelAncho - 8) / 3;
      int pasoRol = tercio + 4;
      int ultimoRolAncho = this.panelAncho - pasoRol * 2;

      this.rolHelperBtn = BotonNaranja.nuevo(Text.of("Helper"), (b) -> this.seleccionarRol(Rol.HELPER))
         .dimensions(this.panelX, this.rolesY, tercio, ALTO_ROL).build();
      this.rolTModBtn = BotonNaranja.nuevo(Text.of("T-Mod"), (b) -> this.seleccionarRol(Rol.TMOD))
         .dimensions(this.panelX + pasoRol, this.rolesY, tercio, ALTO_ROL).build();
      this.rolModBtn = BotonNaranja.nuevo(Text.of("Mod"), (b) -> this.seleccionarRol(Rol.MOD))
         .dimensions(this.panelX + pasoRol * 2, this.rolesY, ultimoRolAncho, ALTO_ROL).build();
      this.addDrawableChild(this.rolHelperBtn);
      this.addDrawableChild(this.rolTModBtn);
      this.addDrawableChild(this.rolModBtn);

      // ----- Subbotones: Mute y Ban -----
      this.subTabsY = this.rolesY + ALTO_ROL + 6;
      int mitadSub = (this.panelAncho - 4) / 2;
      this.subMuteBtn = BotonNaranja.nuevo(Text.of("Mute"), (b) -> this.seleccionarSubTab(false))
         .dimensions(this.panelX, this.subTabsY, mitadSub, ALTO).build();
      this.subBanBtn = BotonNaranja.nuevo(Text.of("Ban"), (b) -> this.seleccionarSubTab(true))
         .dimensions(this.panelX + mitadSub + 4, this.subTabsY, this.panelAncho - mitadSub - 4, ALTO).build();
      this.addDrawableChild(this.subMuteBtn);
      this.addDrawableChild(this.subBanBtn);

      // ----- Fila de usuario, modalidad y herramientas -----
      this.usuarioY = this.subTabsY + ALTO + 8;
      int anchoBotonUsuario = 54;
      int anchoBotonesUsuario = anchoBotonUsuario * 3 + 8;
      int anchoModalidad = 90;
      int anchoUsuario = this.panelAncho - anchoBotonesUsuario - 4 - anchoModalidad - 4;

      this.campoUsuario = new TextFieldWidget(this.textRenderer, this.panelX, this.usuarioY, anchoUsuario, ALTO, Text.of("Usuario"));
      this.campoUsuario.setMaxLength(32);
      this.campoUsuario.setSuggestion("Nombre del usuario");
      this.campoUsuario.setText(this.ultimoUsuario);
      this.campoUsuario.setChangedListener((texto) -> {
         this.ultimoUsuario = texto;
         this.guardarEstado();
      });
      this.addDrawableChild(this.campoUsuario);

      this.campoModalidad = new TextFieldWidget(this.textRenderer, this.panelX + anchoUsuario + 4, this.usuarioY, anchoModalidad, ALTO, Text.of("Modalidad"));
      this.campoModalidad.setMaxLength(32);
      this.campoModalidad.setSuggestion("Modalidad");
      this.campoModalidad.setText(this.ultimaModalidad);
      this.campoModalidad.setChangedListener((texto) -> {
         this.ultimaModalidad = texto;
         this.guardarEstado();
      });
      this.addDrawableChild(this.campoModalidad);

      this.sugerenciasY = this.usuarioY + ALTO + 1;
      this.sugerenciasAncho = this.campoUsuario.getWidth();

      int xBotonesUsuario = this.panelX + this.panelAncho - anchoBotonesUsuario;
      this.historialBtn = BotonNaranja.nuevo(Text.of("Historial"), (b) -> this.ejecutarHistorial())
         .dimensions(xBotonesUsuario, this.usuarioY, anchoBotonUsuario, ALTO).build();
      this.ssComandoBtn = BotonNaranja.nuevo(Text.of("SS"), (b) -> this.ejecutarSS())
         .dimensions(xBotonesUsuario + anchoBotonUsuario + 4, this.usuarioY, anchoBotonUsuario, ALTO).build();
      this.logsBtn = BotonNaranja.nuevo(Text.of("Logs"), (b) -> this.ejecutarLogs())
         .dimensions(xBotonesUsuario + (anchoBotonUsuario + 4) * 2, this.usuarioY, anchoBotonUsuario, ALTO).build();
      this.addDrawableChild(this.historialBtn);
      this.addDrawableChild(this.ssComandoBtn);
      this.addDrawableChild(this.logsBtn);

      // ----- Selector de motivo, vista previa y ejecución -----
      this.filasY0 = this.usuarioY + ALTO + 8;
      this.motivoBtn = BotonNaranja.nuevo(Text.of("Elige una razón ▾"), (b) -> {
         this.motivosAbierto = !this.motivosAbierto;
         if (this.motivosAbierto) {
            this.centrarScrollEnSeleccion();
         }
      }).dimensions(this.panelX, this.filasY0, this.panelAncho, ALTO).build();
      this.addDrawableChild(this.motivoBtn);

      this.comandoY = this.filasY0 + ALTO + 6;
      this.ejecutarY = this.comandoY + 16;

      this.nivelBtn = BotonNaranja.nuevo(Text.of("Nivel: #" + this.nivelActual), (b) -> this.cambiarNivel())
         .dimensions(this.panelX, this.ejecutarY, 100, ALTO).build();
      this.addDrawableChild(this.nivelBtn);

      int anchoIp = 110;
      this.ejecutarBtn = BotonNaranja.nuevo(Text.of("Banear"), (b) -> this.ejecutarSeleccion())
         .dimensions(this.panelX + 104, this.ejecutarY, this.panelAncho - 104 - anchoIp - 4, ALTO).build();
      this.addDrawableChild(this.ejecutarBtn);

      this.ipBtn = BotonNaranja.nuevo(Text.of(this.textoTipoBan()), (b) -> this.alternarTipo())
         .dimensions(this.panelX + this.panelAncho - anchoIp, this.ejecutarY, anchoIp, ALTO).build();
      this.addDrawableChild(this.ipBtn);

      // ----- Copiar mute y ban -----
      this.accionesY = this.ejecutarY + ALTO + 6;
      int mitadCopiar = (this.panelAncho - 4) / 2;
      this.copiarMuteBtn = BotonNaranja.nuevo(Text.of("Copiar Último Mute"), (b) -> this.copiarUltimoMute())
         .dimensions(this.panelX, this.accionesY, mitadCopiar, ALTO).build();
      this.copiarBanBtn = BotonNaranja.nuevo(Text.of("Copiar Último Ban"), (b) -> this.copiarUltimoBan())
         .dimensions(this.panelX + mitadCopiar + 4, this.accionesY, mitadCopiar, ALTO).build();
      this.addDrawableChild(this.copiarMuteBtn);
      this.addDrawableChild(this.copiarBanBtn);

      this.cerrarY = this.accionesY + ALTO + 4;
      ButtonWidget cerrarBtn = BotonNaranja.nuevo(Text.of("Cerrar"), (b) -> this.close())
         .dimensions(this.panelX, this.cerrarY, this.panelAncho, ALTO).build();
      this.addDrawableChild(cerrarBtn);

      // ----- Utilidades (Vanish, Fly, Transparencia - / +) -----
      this.utilidadesLabelY = this.cerrarY + ALTO + 6;
      this.utilidadesY = this.utilidadesLabelY + 10;
      int anchoBtn = 88;
      int anchoOpacidadBtn = 24;
      int xUtil = this.panelX;

      this.vanishBtn = BotonNaranja.nuevo(Text.of("Vanish"), (b) -> this.enviar("vanish"))
         .dimensions(xUtil, this.utilidadesY, anchoBtn, ALTO).build();
      this.addDrawableChild(this.vanishBtn);
      xUtil += anchoBtn + 4;

      this.flyBtn = BotonNaranja.nuevo(Text.of("Fly"), (b) -> this.enviar("fly"))
         .dimensions(xUtil, this.utilidadesY, anchoBtn, ALTO).build();
      this.addDrawableChild(this.flyBtn);

      int xMas = this.panelX + this.panelAncho - anchoOpacidadBtn;
      int xMenos = xMas - anchoOpacidadBtn - 4;
      this.menosOpacidadBtn = BotonNaranja.nuevo(Text.of("-"), (b) -> this.ajustarTransparencia(-0.10F))
         .dimensions(xMenos, this.utilidadesY, anchoOpacidadBtn, ALTO).build();
      this.masOpacidadBtn = BotonNaranja.nuevo(Text.of("+"), (b) -> this.ajustarTransparencia(0.10F))
         .dimensions(xMas, this.utilidadesY, anchoOpacidadBtn, ALTO).build();
      this.addDrawableChild(this.menosOpacidadBtn);
      this.addDrawableChild(this.masOpacidadBtn);

      this.mensajeY = this.utilidadesY + ALTO + 14;

      // ----- Registro lateral -----
      if (this.mostrarRegistro) {
         int anchoLimpiar = 50;
         ButtonWidget limpiarBtn = BotonNaranja.nuevo(Text.of("Limpiar"), (b) -> {
            RegistroModeracion.limpiar();
            this.registroCacheTamano = -1;
            this.registroScroll = 0;
            this.registroAutoScroll = true;
         }).dimensions(this.registroX + this.registroAncho - anchoLimpiar - 4, this.registroCajaTopY + 2, anchoLimpiar, 12).build();
         this.addDrawableChild(limpiarBtn);
         this.registroContenidoY0 = this.registroCajaTopY + 16;
         this.registroContenidoY1 = this.registroCajaBottomY - 6;
         this.registroCacheTamano = -1;
      }

      this.actualizarVisibilidadPorRol();
      this.actualizarEtiquetasSancion();
      this.construirFilas();
   }

   // =====================================================================
   // Roles, subbotones y motivos
   // =====================================================================

   private void seleccionarRol(Rol rol) {
      this.rolActual = rol;
      this.motivosAbierto = false;
      this.motivosScroll = 0;
      this.actualizarVisibilidadPorRol();
      this.actualizarEtiquetasSancion();
      this.construirFilas();
   }

   private void seleccionarSubTab(boolean esBan) {
      if (this.esBanSub != esBan) {
         this.esBanSub = esBan;
         this.motivosAbierto = false;
         this.motivosScroll = 0;
         this.actualizarEtiquetasSancion();
         this.construirFilas();
      }
   }

   private void ajustarTransparencia(float delta) {
      this.transparenciaFondo = Math.max(0.15F, Math.min(1.0F, this.transparenciaFondo + delta));
      this.guardarEstado();
   }

   private void actualizarVisibilidadPorRol() {
      boolean activo = this.rolActual != null;
      ((BotonNaranja) this.rolHelperBtn).setSeleccionado(this.rolActual == Rol.HELPER);
      ((BotonNaranja) this.rolTModBtn).setSeleccionado(this.rolActual == Rol.TMOD);
      ((BotonNaranja) this.rolModBtn).setSeleccionado(this.rolActual == Rol.MOD);

      this.subMuteBtn.visible = activo;
      this.subBanBtn.visible = activo;
      this.campoUsuario.visible = activo;
      this.campoModalidad.visible = activo;
      this.historialBtn.visible = activo;
      this.ssComandoBtn.visible = activo;
      this.logsBtn.visible = activo;
      this.motivoBtn.visible = activo;
      this.nivelBtn.visible = activo;
      this.ejecutarBtn.visible = activo;
      this.ipBtn.visible = activo && this.esBanSub;
      this.copiarMuteBtn.visible = activo;
      this.copiarBanBtn.visible = activo;
   }

   private boolean esMuteActual() {
      return !this.esBanSub;
   }

   private boolean porIpActual() {
      return this.esBanSub && this.usarIp;
   }

   private String textoTipoBan() {
      return this.usarIp ? "Tipo: /ipban" : "Tipo: /ban";
   }

   private void alternarTipo() {
      if (this.esBanSub) {
         this.usarIp = !this.usarIp;
      }
      this.actualizarEtiquetasSancion();
      this.construirFilas();
   }

   private void actualizarEtiquetasSancion() {
      ((BotonNaranja) this.subMuteBtn).setSeleccionado(!this.esBanSub);
      ((BotonNaranja) this.subBanBtn).setSeleccionado(this.esBanSub);
      this.ejecutarBtn.setMessage(Text.of(this.esMuteActual() ? "Mutear" : "Banear"));
      this.ipBtn.setMessage(Text.of(this.textoTipoBan()));
      this.ipBtn.visible = this.rolActual != null && this.esBanSub;
   }

   private static Config.Motivo[] filtrarMotivos(Config.Motivo[] origen, String[] permitidos) {
      List<Config.Motivo> lista = new ArrayList<>();
      for (String nombre : permitidos) {
         for (Config.Motivo m : origen) {
            if (m.nombre().equalsIgnoreCase(nombre)) {
               lista.add(m);
               break;
            }
         }
      }
      return lista.isEmpty() ? origen : lista.toArray(new Config.Motivo[0]);
   }

   private Config.Motivo[] motivosActuales() {
      if (!this.esBanSub) {
         return filtrarMotivos(Config.MOTIVOS_MUTE, MOTIVOS_HELPER_MUTE);
      }
      if (this.rolActual == Rol.HELPER) {
         return filtrarMotivos(Config.MOTIVOS_BAN, MOTIVOS_HELPER_BAN);
      }
      if (this.rolActual == Rol.TMOD) {
         return filtrarMotivos(Config.MOTIVOS_TMOD_BAN, MOTIVOS_TMOD_BAN);
      }
      return filtrarMotivos(Config.MOTIVOS_MOD_BAN, MOTIVOS_MOD_BAN);
   }

   private Config.Motivo motivoSeleccionado() {
      if (!this.esBanSub) {
         return this.motivoMuteSel;
      }
      if (this.rolActual == Rol.HELPER) {
         return this.motivoHelperBanSel;
      }
      if (this.rolActual == Rol.TMOD) {
         return this.motivoTModBanSel;
      }
      return this.motivoModBanSel;
   }

   private void seleccionarMotivo(Config.Motivo motivo) {
      if (!this.esBanSub) {
         this.motivoMuteSel = motivo;
      } else if (this.rolActual == Rol.HELPER) {
         this.motivoHelperBanSel = motivo;
      } else if (this.rolActual == Rol.TMOD) {
         this.motivoTModBanSel = motivo;
      } else {
         this.motivoModBanSel = motivo;
      }
      this.motivosAbierto = false;
      this.construirFilas();
   }

   private void construirFilas() {
      Config.Motivo sel = this.motivoSeleccionado();
      String etiqueta = sel == null
         ? "Elige una razón ▾"
         : sel.nombre() + "  (" + sel.tiempo(this.nivelActual) + ") ▾";
      this.motivoBtn.setMessage(Text.of(etiqueta));
      ((BotonNaranja) this.motivoBtn).setSeleccionado(sel != null);
   }

   private void cambiarNivel() {
      this.nivelActual = this.nivelActual % 3 + 1;
      this.nivelBtn.setMessage(Text.of("Nivel: #" + this.nivelActual));
      this.construirFilas();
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
         this.mensaje = Text.empty();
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
      this.mensaje = Text.of(texto);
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

   private String sugerenciaInline(String texto) {
      if (texto.isEmpty()) {
         return "Nombre del usuario";
      }
      List<String> coincidencias = this.coincidenciasNombres();
      return !coincidencias.isEmpty() ? coincidencias.get(0).substring(texto.length()) : "";
   }

   private void renderizarSugerencias(DrawContext context, int mouseX, int mouseY) {
      if (this.campoUsuario != null && this.campoUsuario.visible && this.campoUsuario.isFocused()) {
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
            boolean encima = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 12;
            if (encima) {
               context.fill(x0, y, x1, y + 12, 0x66FFFFFF);
            }
            context.drawTextWithShadow(this.textRenderer, Text.of(sugerencias.get(i)), x0 + 4, y + 2, i == 0 ? COLOR_SELECCION : BLANCO);
         }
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
      if (!this.motivosAbierto || this.rolActual == null) {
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
         int idx = this.motivosScroll + i;
         Config.Motivo motivo = motivos[idx];
         int y = y0 + i * 16;
         boolean encima = mouseX >= x0 && mouseX < x1 && mouseY >= y && mouseY < y + 16;
         if (encima) {
            context.fill(x0, y, x1, y + 16, 0x66FFFFFF);
         }
         String texto = motivo.nombre() + "  (" + motivo.tiempo(this.nivelActual) + ")";
         texto = this.textRenderer.trimToWidth(texto, this.panelAncho - 14);
         context.drawTextWithShadow(this.textRenderer, Text.of(texto), x0 + 4, y + 4, motivo == sel ? COLOR_SELECCION : BLANCO);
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
      if (keyCode == 258 && this.campoUsuario != null && this.campoUsuario.visible && this.campoUsuario.isFocused()) {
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
      if (this.motivosAbierto && this.rolActual != null) {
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

      if (button == 0 && this.campoUsuario != null && this.campoUsuario.visible && this.campoUsuario.isFocused()) {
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
      if (this.motivosAbierto && this.rolActual != null) {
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

   @Override
   public boolean shouldPause() {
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
         this.transparenciaFondo = Math.max(0.15F, Math.min(1.0F, Float.parseFloat(props.getProperty("transparenciaFondo", "0.80"))));
      } catch (NumberFormatException e) {
         this.transparenciaFondo = 0.80F;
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
      props.setProperty("transparenciaFondo", String.format(Locale.ROOT, "%.2f", this.transparenciaFondo));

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

         MutableText texto = Text.literal(textoCompleto);
         if (esSancion) {
            texto.setStyle(Style.EMPTY.withBold(true).withColor(Formatting.GOLD));
            color = COLOR_SANCION;
         } else if (esLogs) {
            texto.setStyle(Style.EMPTY.withBold(true).withColor(Formatting.RED));
            color = Formatting.RED.getColorValue();
         } else if (esHist) {
            texto.setStyle(Style.EMPTY.withBold(true).withColor(Formatting.GOLD));
            color = Formatting.GOLD.getColorValue();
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
      int tituloRegistroY = this.registroCajaTopY + 4;
      context.drawTextWithShadow(this.textRenderer, Text.of("✦ Registro"), this.registroX, tituloRegistroY, DORADO);
      this.actualizarCacheRegistro();

      if (this.registroLineasCache.isEmpty()) {
         context.drawTextWithShadow(this.textRenderer, Text.of("Sin actividad todavía."), this.registroX, this.registroContenidoY0 + 2, GRIS_SUAVE);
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
         context.drawTextWithShadow(this.textRenderer, Text.of("▼ hay mensajes nuevos, baja con la rueda"), this.registroX, this.registroContenidoY1 - 9, GRIS_SUAVE);
      }
   }

   // =====================================================================
   // Render principal
   // =====================================================================

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      if (!Config.licenciaValida()) {
         MinecraftClient.getInstance().setScreen(null);
         return;
      }

      this.renderBackground(context);
      this.dibujarAmbienteNavidad(context);

      if (this.campoUsuario.visible) {
         this.campoUsuario.setSuggestion(this.sugerenciaInline(this.campoUsuario.getText()));
      }

      // Fondo del panel principal y registro con transparencia ajustable
      context.fill(this.panelX - 12, this.panelTopY, this.panelX + this.panelAncho + 12, this.panelBottomY, conAlfa(0x0F2418, this.transparenciaFondo));
      context.fill(this.panelX, this.utilidadesLabelY - 2, this.panelX + this.panelAncho, this.utilidadesLabelY - 1, SEPARADOR);

      if (this.mostrarRegistro) {
         context.fill(this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaBottomY, conAlfa(0x3A0D12, this.transparenciaFondo));
      }

      super.render(context, mouseX, mouseY, delta);

      // Marcos navideños
      marcoNavidad(context, this.panelX - 12, this.panelTopY, this.panelX + this.panelAncho + 12, this.panelBottomY);
      if (this.mostrarRegistro) {
         marcoNavidad(context, this.registroX - 8, this.registroCajaTopY, this.registroX + this.registroAncho + 8, this.registroCajaBottomY);
      }

      // Título
      Text titulo = Text.of("✦ " + this.title.getString() + " ✦");
      int centroTitulo = this.panelX + this.panelAncho / 2;
      context.drawCenteredTextWithShadow(this.textRenderer, titulo, centroTitulo, this.tituloY - 4, DORADO);

      if (this.rolActual == null) {
         // Pantalla de bienvenida cuando no se ha seleccionado ningún rol
         int centroY = this.subTabsY + 55;
         context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("BIENVENIDO").formatted(Formatting.BOLD), centroTitulo, centroY, DORADO);
         context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Gracias por Utilizar mi Mod."), centroTitulo, centroY + 18, BLANCO);
         context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Hecho Por _SrTakituya"), centroTitulo, centroY + 44, COLOR_SELECCION);
      } else {
         // Vista previa del comando
         Config.Motivo motivoSel = this.motivoSeleccionado();
         String vista = this.textRenderer.trimToWidth(this.textoVistaPrevia(), this.panelAncho);
         context.drawCenteredTextWithShadow(this.textRenderer, Text.of(vista), centroTitulo, this.comandoY + 2,
            motivoSel == null ? GRIS_SUAVE : COLOR_SELECCION);
      }

      // Utilidades y porcentaje de fondo
      context.drawCenteredTextWithShadow(this.textRenderer, Text.of("✦ Utilidades ✦"), centroTitulo, this.utilidadesLabelY - 9, GRIS_SUAVE);
      int pct = Math.round(this.transparenciaFondo * 100.0F);
      context.drawCenteredTextWithShadow(this.textRenderer, Text.of("Fondo: " + pct + "%"), this.panelX + this.panelAncho - 88, this.utilidadesY + 6, GRIS_SUAVE);

      // Mensaje de estado
      if (!this.mensaje.getString().isEmpty()) {
         context.drawCenteredTextWithShadow(this.textRenderer, this.mensaje, centroTitulo, this.mensajeY, COLOR_AVISO);
      }

      if (this.mostrarRegistro) {
         this.renderizarRegistro(context);
      }

      this.renderizarSugerencias(context, mouseX, mouseY);
      this.renderizarDesplegableMotivos(context, mouseX, mouseY);
   }

   // =====================================================================
   // Tipos internos
   // =====================================================================

   private static final class BotonNaranja extends ButtonWidget {
      private boolean seleccionado = false;

      private BotonNaranja(int x, int y, int ancho, int alto, Text texto, ButtonWidget.PressAction accion) {
         super(x, y, ancho, alto, texto, accion, DEFAULT_NARRATION_SUPPLIER);
      }

      void setSeleccionado(boolean valor) {
         this.seleccionado = valor;
      }

      static Constructor nuevo(Text texto, ButtonWidget.PressAction accion) {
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
         context.fill(x + 1, y + 1, x + w - 1, y + 2, 0x66FFFFFF);

         TextRenderer tr = MinecraftClient.getInstance().textRenderer;
         OrderedText texto = this.getMessage().asOrderedText();
         int anchoTexto = tr.getWidth(texto);
         float escala = anchoTexto > w - 6 ? (float) (w - 6) / (float) anchoTexto : 1.0F;
         float anchoFinal = (float) anchoTexto * escala;
         float tx = (float) x + ((float) w - anchoFinal) / 2.0F;
         float ty = (float) y + ((float) h - 8.0F * escala) / 2.0F;

         context.getMatrices().push();
         context.getMatrices().translate(tx, ty, 0.0F);
         context.getMatrices().scale(escala, escala, 1.0F);
         for (int dx = -1; dx <= 1; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
               if (dx != 0 || dy != 0) {
                  context.drawText(tr, texto, dx, dy, -1, false);
               }
            }
         }
         context.drawText(tr, texto, 0, 0, -16777216, false);
         context.getMatrices().pop();
      }

      static final class Constructor {
         private final Text texto;
         private final ButtonWidget.PressAction accion;
         private int x;
         private int y;
         private int ancho = 150;
         private int alto = 20;

         private Constructor(Text texto, ButtonWidget.PressAction accion) {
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

   private static enum Rol {
      HELPER,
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
