package com.minebosh.moderacion;

import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Config {
   public static final boolean INCLUIR_NIVEL_EN_MOTIVO = true;
   public static final boolean ESPACIOS_A_GUION_BAJO = false;
   public static final boolean ENVIAR_DIRECTO = true;
   private static final String CLAVE_SAL = "a92f07e91184d2adb444bb94bbf5cf18";
   private static final String CLAVE_HASH = "9c66eed9ae55466d19b5ef09a06bbebc91ad67e06d87e93872278c6f06217f68";
   private static final int CLAVE_ITERACIONES = 200000;
   public static boolean desbloqueado = false;
   public static final Motivo[] MOTIVOS_MUTE = new Motivo[]{new Motivo("Lenguaje Ofensivo", "2h", "6h", "1d"), new Motivo("Flood", "30m", "1h", "2h"), new Motivo("Insultos Al Servidor", "8h", "16h", "1d"), new Motivo("Falta de Respeto al Staff", "4h", "12h", "1d"), new Motivo("Nombrar servidores Externos", "30m", "1h", "2h"), new Motivo("Tradeos Externos", "2h", "6h", "15h")};
   public static final Motivo[] MOTIVOS_BAN = new Motivo[]{new Motivo("Evadir SS", "35d", "50d", "60d"), new Motivo("Hacks en SS", "35d", "50d", "60d"), new Motivo("Hacks Claros", "30d", "40d", "60d"), new Motivo("Estafa de Rankeo", "30d", "60d", "90d"), new Motivo("Modificaciones de Archivos", "30d", "40d", "60d"), new Motivo("Ventas Ilegales", "30d", "60d", "90d"), new Motivo("Amenaza de Robo de Cuentas", "30d", "60d", "120d"), new Motivo("Amenaza de Doxeo", "30d", "60d", "120d"), new Motivo("Hacks Admitidos", "20d", "30d", "40d"), new Motivo("Robo en Trade", "20d", "30d", "40d"), new Motivo("Complice de Hacker", "15d", "20d", "30d"), new Motivo("Estafa", "15d", "30d", "40d"), new Motivo("AutoClick en SS", "15d", "20d", "30d"), new Motivo("AutoClick Admitido", "10d", "15d", "20d"), new Motivo("Bug Abuse", "10d", "15d", "20d"), new Motivo("Acoso a Jugadores", "7d", "14d", "20d"), new Motivo("FarmKills", "7d", "20d", "30d"), new Motivo("TpaKill", "7d", "14d", "20d"), new Motivo("Evadir Mute", "3d", "10d", "20d"), new Motivo("Suplantar a un Staff", "3d", "5d", "10d"), new Motivo("Modificaciones Ilegales", "3d", "5d", "12d"), new Motivo("Uso de Multicuenta en Gens", "1d", "3d", "7d"), new Motivo("3vs1", "1h", "3h", "1d"), new Motivo("Uso de Multicuentas en Keyall", "1h", "3h", "1d")};

   public static boolean licenciaValida() {
      return true;
   }

   public static boolean claveCorrecta(String intento) {
      if (intento == null) {
         return false;
      } else {
         try {
            byte[] sal = HexFormat.of().parseHex("a92f07e91184d2adb444bb94bbf5cf18");
            PBEKeySpec spec = new PBEKeySpec(intento.toCharArray(), sal, 200000, 256);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(hash, HexFormat.of().parseHex("9c66eed9ae55466d19b5ef09a06bbebc91ad67e06d87e93872278c6f06217f68"));
         } catch (Exception var4) {
            return false;
         }
      }
   }

   private static String formatearMotivo(Motivo motivo, int nivel) {
      String nombre = motivo.nombre();
      return nombre + " #" + nivel;
   }

   public static String comandoMute(String usuario, Motivo motivo, int nivel) {
      String razon = formatearMotivo(motivo, nivel);
      String tiempo = motivo.tiempo(nivel);
      return "/ipmute " + usuario + " " + razon + " " + tiempo;
   }

   public static String comandoBan(String usuario, Motivo motivo, int nivel) {
      String razon = formatearMotivo(motivo, nivel);
      String tiempo = motivo.tiempo(nivel);
      return "/ipban " + usuario + " " + razon + " " + tiempo;
   }

   public static String textoCopiable(String usuario, Motivo motivo, int nivel, String tiempo) {
      return "Nick: " + usuario + "\nRazón: " + motivo.nombre() + " #" + nivel + "\nTiempo: " + tiempo;
   }

   public static record Motivo(String nombre, String t1, String t2, String t3) {
      public String tiempo(int nivel) {
         String var10000;
         switch (nivel) {
            case 1 -> var10000 = this.t1;
            case 2 -> var10000 = this.t2;
            default -> var10000 = this.t3;
         }

         return var10000;
      }
   }
}
