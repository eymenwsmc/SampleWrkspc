package net.lax1dude.eaglercraft;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.src.GuiButton;
import net.minecraft.src.GuiScreen;
import net.minecraft.src.GuiSlot;
import net.minecraft.src.GuiTextField;

/**
 * Kısaca:
 * - initGui() çağrılmadan önce saveState(...) ile GUI'nin önemli durumlarını kaydeder.
 * - initGui() çağrısından sonra restoreState(...) ile yeni oluşturulan bileşenlere bu durumları geri yükler.
 *
 * Not: Reflection kullanır; MCP / obfuscation farklı isimlerde alanlar çıkarırsa debug gerekebilir.
 */
public class GuiStateManager {

    private static class TextFieldState {
        String text;
        int cursorPos;
        int selectionEnd;
        boolean focused;
    }
    private static class SlotState {
        float amountScrolled;
    }
    private static class ButtonState {
        boolean enabled;
        boolean visible;
        String displayString;
    }

    /**
     * Kaydet: ekran içindeki textfield, slot ve button-list durumlarını yakalar.
     */
    public static Map<String,Object> saveState(GuiScreen screen) {
        Map<String,Object> state = new HashMap<>();
        for (Field f : getAllFields(screen.getClass())) {
            try {
                f.setAccessible(true);
                Object val = f.get(screen);
                if (val == null) continue;

                // Tekil GuiTextField alanları (çoğunlukla özel alanlarda bulunur)
                if (val instanceof GuiTextField) {
                    GuiTextField tf = (GuiTextField) val;
                    TextFieldState s = new TextFieldState();
                    s.text = tf.getText();
                    s.cursorPos = tf.getCursorPosition();
                    s.selectionEnd = tf.getSelectionEnd();
                    s.focused = tf.isFocused();
                    state.put("TF$" + f.getName(), s);
                }

                // GuiSlot (liste) tipi alanlar - amountScrolled korunur
                else if (val instanceof GuiSlot) {
                    try {
                        GuiSlot slot = (GuiSlot) val;
                        Field amount = GuiSlot.class.getDeclaredField("amountScrolled");
                        amount.setAccessible(true);
                        SlotState ss = new SlotState();
                        ss.amountScrolled = amount.getFloat(slot);
                        state.put("SLOT$" + f.getName(), ss);
                    } catch (NoSuchFieldException nsf) {
                        // bazı sürümlerde farklı isim olabilir; yoksay
                    }
                }

                // button list (List<GuiButton>) tipinde alanlar
                else if (val instanceof List) {
                    List<?> list = (List<?>) val;
                    if (!list.isEmpty() && list.get(0) instanceof GuiButton) {
                        @SuppressWarnings("unchecked")
                        List<GuiButton> buttons = (List<GuiButton>) list;
                        Map<Integer, ButtonState> map = new HashMap<>();
                        for (GuiButton b : buttons) {
                            ButtonState bs = new ButtonState();
                            bs.enabled = b.enabled;
                            bs.displayString = b.displayString;
                            map.put(b.id, bs); // id ile eşleştiriyoruz
                        }
                        state.put("BTN$" + f.getName(), map);
                    }
                }

                // Basit primitif / sayısal alanlarda heuristic isim kontrolü (scroll/offset/start/pos vb.)
                else {
                    String lower = f.getName().toLowerCase();
                    if ((lower.contains("scroll") || lower.contains("offset") || lower.contains("start") ||
                         lower.contains("index") || lower.contains("position") || lower.contains("y")) &&
                        (f.getType().isPrimitive() || Number.class.isAssignableFrom(f.getType()))) {
                        // boxed haliyle sakla
                        state.put("PRIM$" + f.getName(), f.get(screen));
                    }
                }
            } catch (IllegalAccessException e) {
                // ignore
            }
        }
        return state;
    }

    /**
     * Geri yükle: initGui() çağrısından sonra yeni alanlara kaydedilen değerleri uygular.
     */
    @SuppressWarnings("unchecked")
    public static void restoreState(GuiScreen screen, Map<String,Object> state) {
        if (state == null || state.isEmpty()) return;
        for (Field f : getAllFields(screen.getClass())) {
            try {
                f.setAccessible(true);
                Object val = f.get(screen);
                if (val == null) continue;

                // TextField
                if (val instanceof GuiTextField && state.containsKey("TF$" + f.getName())) {
                    TextFieldState s = (TextFieldState) state.get("TF$" + f.getName());
                    GuiTextField tf = (GuiTextField) val;
                    tf.setText(s.text != null ? s.text : "");
                    tf.setCursorPosition(s.cursorPos);
                    tf.setSelectionPos(s.selectionEnd);
                    tf.setFocused(s.focused);
                }

                // GuiSlot
                else if (val instanceof GuiSlot && state.containsKey("SLOT$" + f.getName())) {
                    SlotState ss = (SlotState) state.get("SLOT$" + f.getName());
                    GuiSlot slot = (GuiSlot) val;
                    try {
                        Field amount = GuiSlot.class.getDeclaredField("amountScrolled");
                        amount.setAccessible(true);
                        amount.setFloat(slot, ss.amountScrolled);
                    } catch (NoSuchFieldException nsf) {
                        // ignore
                    }
                }

                // Button list restore (eşleştirme id'ye göre)
                else if (val instanceof List && state.containsKey("BTN$" + f.getName())) {
                    Object o = state.get("BTN$" + f.getName());
                    if (o instanceof Map) {
                        Map<Integer, ButtonState> saved = (Map<Integer, ButtonState>) o;
                        List<?> list = (List<?>) val;
                        for (Object item : list) {
                            if (item instanceof GuiButton) {
                                GuiButton b = (GuiButton) item;
                                ButtonState bs = saved.get(b.id);
                                if (bs != null) {
                                    b.enabled = bs.enabled;
                                    b.displayString = bs.displayString;
                                }
                            }
                        }
                    }
                }

                // Primitif heuristic restore
                else if (state.containsKey("PRIM$" + f.getName())) {
                    Object savedVal = state.get("PRIM$" + f.getName());
                    if (savedVal != null) {
                        setPrimitiveField(f, screen, savedVal);
                    }
                }

            } catch (Exception e) {
                // ignore; reflection güvenliğini bozmamak için hata bastırıyoruz
            }
        }
    }

    private static void setPrimitiveField(Field f, Object instance, Object value) throws IllegalAccessException {
        Class<?> t = f.getType();
        if (t == int.class) f.setInt(instance, ((Number) value).intValue());
        else if (t == float.class) f.setFloat(instance, ((Number) value).floatValue());
        else if (t == double.class) f.setDouble(instance, ((Number) value).doubleValue());
        else if (t == long.class) f.setLong(instance, ((Number) value).longValue());
        else if (t == short.class) f.setShort(instance, ((Number) value).shortValue());
        else if (t == byte.class) f.setByte(instance, ((Number) value).byteValue());
        else if (t == boolean.class) f.setBoolean(instance, (Boolean) value);
        else f.set(instance, value); // boxed veya String
    }

    private static List<Field> getAllFields(Class<?> cls) {
        List<Field> fields = new ArrayList<>();
        Class<?> c = cls;
        while (c != null && c != Object.class) {
            Field[] arr = c.getDeclaredFields();
            for (Field f : arr) fields.add(f);
            c = c.getSuperclass();
        }
        return fields;
    }
}
