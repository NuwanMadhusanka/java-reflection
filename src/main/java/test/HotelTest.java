package test;

import api.Hotel;
import api.Rate;
import api.Room;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

public class HotelTest {

    public static void main(String[] args) {
        validateGetters(Rate.class);
        validateSetters(Rate.class);

        validateGetters(Room.class);
        validateSetters(Room.class);

        validateGetters(Hotel.class);
        validateSetters(Hotel.class);
    }

    public static void validateGetters(Class<?> targetClass) {
        List<Field> allFields = getAllDeclaredAndInheritedFields(targetClass);

        Map<String, Method> methodNameMethodMap = buildMethodNameToMethodMap(targetClass);

        for (Field field : allFields) {
            String expectedGetterName = "get" + capitalizeFirstCharacter(field.getName());

            if (!methodNameMethodMap.containsKey(expectedGetterName)) {
                throw new IllegalStateException(
                        String.format("Field '%s' does not have a corresponding getter method", field.getName())
                );
            }

            Method getterMethod = methodNameMethodMap.get(expectedGetterName);

            if (!getterMethod.getReturnType().equals(field.getType())) {
                throw new IllegalStateException(
                        String.format(
                                "Getter method '%s' returns %s but expected %s",
                                getterMethod.getName(),
                                getterMethod.getReturnType().getTypeName(),
                                field.getType().getTypeName()
                        )
                );
            }

            if (getterMethod.getParameterCount() > 0) {
                throw new IllegalStateException(
                        String.format(
                                "Getter method '%s' should not accept parameters",
                                expectedGetterName
                        )
                );
            }
        }
    }

    public static void validateSetters(Class<?> targetClass) {
        List<Field> allFields = getAllDeclaredAndInheritedFields(targetClass);

        for (Field field : allFields) {
            String expectedSetterName = "set" + capitalizeFirstCharacter(field.getName());

            Method setterMethod;
            try {
                setterMethod = targetClass.getMethod(expectedSetterName, field.getType());
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException(
                        String.format("Setter method '%s' not found", expectedSetterName)
                );
            }

            if (!setterMethod.getReturnType().equals(void.class)) {
                throw new IllegalStateException(
                        String.format("Setter method '%s' must return void", expectedSetterName)
                );
            }
        }
    }

    private static Map<String, Method> buildMethodNameToMethodMap(Class<?> targetClass) {
        Method[] publicMethods = targetClass.getMethods();
        Map<String, Method> methodNameToMethodMap = new HashMap<>();

        for (Method method : publicMethods) {
            methodNameToMethodMap.put(method.getName(), method);
        }

        return methodNameToMethodMap;
    }

    private static String capitalizeFirstCharacter(String value) {
        return value.substring(0, 1).toUpperCase() + value.substring(1);
    }

    private static List<Field> getAllDeclaredAndInheritedFields(Class<?> targetClass) {
        if (targetClass == null || targetClass.equals(Object.class)) {
            return Collections.emptyList();
        }

        Field[] declaredFields = targetClass.getDeclaredFields();
        List<Field> parentClassFields = getAllDeclaredAndInheritedFields(targetClass.getSuperclass());

        List<Field> allFields = new ArrayList<>();
        allFields.addAll(Arrays.asList(declaredFields));
        allFields.addAll(parentClassFields);

        return allFields;
    }
}
