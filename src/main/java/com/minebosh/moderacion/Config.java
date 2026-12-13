package com.minebosh.moderacion;

import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Config {
   public static final boolean INCLUIR_NIVEL_EN_MOTIVO = true;
   private static final String CLAVE_SAL = "a92f07e91184d2adb444bb94bbf5cf18";
   private static final String CLAVE_HASH = "9c66eed9ae55466d19b5ef09a06bbebc91ad67e06d87e93872278c6f06217f68";
   private static final int CLAVE_ITERACIONES = 200000;
   public static boolean desbloqueado = false;

   // ===== HELPER: mutes (también usados por T-Mod y Mod) =====
   public static final Motivo[] MOTIVOS_MUTE = new Motivo[]{
      new Motivo("Spam", "10m", "30m", "1h"),
      new Motivo("Flood", "10m", "30m", "1h"),
      new Motivo("Insultos al servidor", "1h", "6h", "1d"),
      new Motivo("Insultos al Staff", "1h", "6h", "1d"),
      new Motivo("Links Inapropiados", "3h", "1d", "3d"),
      new Motivo("Mentir al Staff", "15m", "1h", "6h"),
      new Motivo("Toxicidad", "15m", "1h", "6h"),
      new Motivo("Insultos", "15m", "1h", "6h")
   };

   // ===== HELPER: bans =====
   public static final Motivo[] MOTIVOS_BAN = new Motivo[]{
      new Motivo("Bug Abuse", "3d", "7d", "14d"),
      new Motivo("Alianza con Hacker", "3d", "5d", "7d")
   };

   // ===== T-MOD: bans (Helper-Bans + extras de T-Mod) =====
   public static final Motivo[] MOTIVOS_TMOD_BAN = new Motivo[]{
      new Motivo("Bug Abuse", "3d", "7d", "14d"),
      new Motivo("Alianza con Hacker", "3d", "5d", "7d"),
      new Motivo("Mentir al Staff", "7d", "14d", "30d"),
      new Motivo("Cheating Blatant", "30d", "30d", "30d"),
      new Motivo("Advertising", "30d", "30d", "30d")
   };

   // ===== MOD: bans (bans de T-Mod + extras de Mod) =====
   public static final Motivo[] MOTIVOS_MOD_BAN = new Motivo[]{
      new Motivo("Bug Abuse", "3d", "7d", "14d"),
      new Motivo("Alianza con Hacker", "3d", "5d", "7d"),
      new Motivo("Mentir al Staff", "7d", "14d", "30d"),
      new Motivo("Cheating Blatant", "30d", "30d", "30d"),
      new Motivo("Advertising", "30d", "30d", "30d"),
      new Motivo("Ban Evading", "custom", "custom", "custom"),
      new Motivo("Tpa Kill", "3d", "7d", "14d"),
      new Motivo("Truce", "1d", "3d", "7d"),
      new Motivo("Estafa", "20d", "20d", "20d")
   };

   // ===== MOD: mutes de Helper + bans de Mod =====
   public static final Motivo[] MOTIVOS_MOD_COMPLETO = unir(MOTIVOS_MUTE, MOTIVOS_MOD_BAN);

   private static Motivo[] unir(Motivo[] a, Motivo[] b) {
      Motivo[] r = new Motivo[a.length + b.length];
      System.arraycopy(a, 0, r, 0, a.length);
      System.arraycopy(b, 0, r, a.length, b.length);
      return r;
   }

   public static boolean licenciaValida() {
      return true;
   }

   public static boolean claveCorrecta(String intento) {
      if (intento == null) {
         return false;
      }
      try {
         byte[] sal = HexFormat.of().parseHex(CLAVE_SAL);
         PBEKeySpec spec = new PBEKeySpec(intento.toCharArray(), sal, CLAVE_ITERACIONES, 256);
         byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
         return MessageDigest.isEqual(hash, HexFormat.of().parseHex(CLAVE_HASH));
      } catch (Exception e) {
         return false;
      }
   }

   private static String formatearMotivo(Motivo motivo, int nivel) {
      return INCLUIR_NIVEL_EN_MOTIVO ? motivo.nombre() + " #" + nivel : motivo.nombre();
   }

   // /mute Nick Tiempo Motivo
   public static String comandoMute(String usuario, Motivo motivo, int nivel) {
      return "/mute " + usuario + " " + motivo.tiempo(nivel) + " " + formatearMotivo(motivo, nivel);
   }

   // /ban Nick Tiempo Motivo  o  /ipban Nick Tiempo Motivo
   public static String comandoBan(String usuario, Motivo motivo, int nivel, boolean porIp) {
      String cmd = porIp ? "/ipban " : "/ban ";
      return cmd + usuario + " " + motivo.tiempo(nivel) + " " + formatearMotivo(motivo, nivel);
   }

   // Texto para copiar (Mute y Ban)
   public static String textoCopiable(String nick, String razon, String modalidad) {
      return "Nick: " + nick + "\nMotivo: " + razon + "\nMod: " + modalidad + "\nPruebas: (no hay nada)";
   }

   public static record Motivo(String nombre, String t1, String t2, String t3) {
      public String tiempo(int nivel) {
         switch (nivel) {
            case 1 -> { return this.t1; }
            case 2 -> { return this.t2; }
            default -> { return this.t3; }
         }
      }
   }
}
