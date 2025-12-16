import dto.Hotel;
import dto.Room;

import java.lang.reflect.Array;
import java.lang.reflect.Field;

public class JsonWriterMain {
    public static void main(String[] args) throws IllegalAccessException {
        Room room1 = new Room("R01", "Deluxe Room", new String[]{"R01_D1", "R01_D2"});
        Room room2 = new Room("R02", "Superior Room", new String[]{"R02_S1", "R02_S2"});
        Hotel hotel = new Hotel("Hilton Colombo", "H01", new Room[]{room1, room2});

        String json = convertObjectToJson(hotel, 0);
        System.out.println(json);
    }

    public static String convertObjectToJson(Object obj, int indentLevel) throws IllegalAccessException {
        Field[] fields = obj.getClass().getDeclaredFields();
        StringBuilder jsonBuilder = new StringBuilder();

        jsonBuilder.append(generateIndent(indentLevel));
        jsonBuilder.append("{");
        jsonBuilder.append("\n");

        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            field.setAccessible(true);

            if (field.isSynthetic()) {
                continue;
            }

            jsonBuilder.append(generateIndent(indentLevel + 1));
            jsonBuilder.append(formatAsJsonString(field.getName()));
            jsonBuilder.append(":");

            if (field.getType().isPrimitive()) {
                jsonBuilder.append(formatPrimitiveValue(field.get(obj), field.getType()));
            } else if (field.getType().equals(String.class)) {
                jsonBuilder.append(formatAsJsonString(field.get(obj).toString()));
            } else if (field.getType().isArray()) {
                jsonBuilder.append(convertArrayToJson(field.get(obj), indentLevel + 1));
            } else {
                jsonBuilder.append(convertObjectToJson(field.get(obj), indentLevel + 1));
            }

            if (i != fields.length - 1) {
                jsonBuilder.append(",");
            }
            jsonBuilder.append("\n");
        }

        jsonBuilder.append(generateIndent(indentLevel));
        jsonBuilder.append("}");
        return jsonBuilder.toString();
    }

    private static String convertArrayToJson(Object array, int indentLevel) throws IllegalAccessException {
        StringBuilder jsonBuilder = new StringBuilder();
        int arrayLength = Array.getLength(array);

        Class<?> elementType = array.getClass().getComponentType();

        jsonBuilder.append("[");
        jsonBuilder.append("\n");

        for (int i = 0; i < arrayLength; i++) {
            Object element = Array.get(array, i);

            if (elementType.isPrimitive()) {
                jsonBuilder.append(generateIndent(indentLevel + 1));
                jsonBuilder.append(formatPrimitiveValue(element, elementType));
            } else if (elementType.equals(String.class)) {
                jsonBuilder.append(generateIndent(indentLevel + 1));
                jsonBuilder.append(formatAsJsonString(element.toString()));
            } else {
                jsonBuilder.append(convertObjectToJson(element, indentLevel + 1));
            }

            if (i != arrayLength - 1) {
                jsonBuilder.append(",");
            }
            jsonBuilder.append("\n");
        }

        jsonBuilder.append(generateIndent(indentLevel));
        jsonBuilder.append("]");
        return jsonBuilder.toString();
    }

    private static String formatPrimitiveValue(Object value, Class<?> type) {
        if (type.equals(short.class) || type.equals(int.class) || type.equals(long.class) || type.equals(boolean.class)) {
            return value.toString();
        } else if (type.equals(float.class) || type.equals(double.class)) {
            return String.format("%.02f", value);
        }

        throw new RuntimeException(String.format("Type : %s is unsupported", type.getTypeName()));
    }

    private static String formatAsJsonString(String text) {
        return String.format("\"%s\"", text);
    }

    private static String generateIndent(int indentLevel) {
        StringBuilder indentBuilder = new StringBuilder();
        for (int i = 0; i < indentLevel; i++) {
            indentBuilder.append("\t");
        }
        return indentBuilder.toString();
    }
}