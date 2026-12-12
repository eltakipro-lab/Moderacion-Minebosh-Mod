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
      new Motivo("Flood/Spam", "10m", "30m", "1h"),
      new Motivo("Insultos al servidor/Insultos al Staff", "1h", "6h", "1d"),
      new Motivo("Links Inapropiados", "3h", "1d", "3d"),
      new Motivo("Mal uso de helpop", "20m", "40m", "1h"),
      new Motivo("Toxicidad / Insultos", "15m", "1h", "6h")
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
      return
