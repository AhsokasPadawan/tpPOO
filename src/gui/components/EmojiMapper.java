package gui.components;

import java.util.HashMap;
import java.util.Map;


public class EmojiMapper {
    private static final Map<String, String> CLAVE_A_EMOJI = new HashMap<>();

    static {
        CLAVE_A_EMOJI.put("rayo", "⚡");
        CLAVE_A_EMOJI.put("tornado", "🌩️");
        CLAVE_A_EMOJI.put("viento", "🌀");
        CLAVE_A_EMOJI.put("fuego", "🔥");
        CLAVE_A_EMOJI.put("estrella", "⭐");
        CLAVE_A_EMOJI.put("luna", "🌙");
        CLAVE_A_EMOJI.put("sol", "☀️");
        CLAVE_A_EMOJI.put("nieve", "❄️");
        CLAVE_A_EMOJI.put("corazon", "❤️");
        CLAVE_A_EMOJI.put("corona", "👑");
        CLAVE_A_EMOJI.put("trebol", "🍀");
        CLAVE_A_EMOJI.put("diamante", "💎");
        CLAVE_A_EMOJI.put("trofeo", "🏆");
        CLAVE_A_EMOJI.put("flor", "🌸");
        CLAVE_A_EMOJI.put("ola", "🌊");
    }


    public static String getEmoji(String clave) {
        return CLAVE_A_EMOJI.getOrDefault(clave, "🐎");
    }


    public static String[] getClaves() {
        return CLAVE_A_EMOJI.keySet().toArray(new String[0]);
    }
}
