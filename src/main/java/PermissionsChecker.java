import java.util.*;
import java.lang.reflect.*;

import internal.*;

import static internal.Annotations.*;

public class PermissionsChecker {

    /**
     * Validates that the logged-in user has the necessary permissions to execute the specified method.
     * This method performs a comprehensive permission check by:
     * 1. Extracting the current user from the caller object
     * 2. Retrieving the target method and its required operations
     * 3. Getting all class-level permission definitions
     * 4. Comparing user's allowed operations with method's required operations
     *
     * @param targetObject     The object containing the user and method to be validated
     * @param targetMethodName The name of the method that requires permission validation
     * @throws PermissionException if the user lacks required permissions for any operation
     * @throws Throwable           if reflection operations fail or user field is not found
     */
    public static void validateUserPermissions(Object targetObject, String targetMethodName) throws Throwable {
        User currentUser = extractLoggedInUser(targetObject);
        Method targetMethod = resolveTargetMethod(targetObject, targetMethodName);
        Permissions[] classPermissionDefinitions = extractClassPermissionAnnotations(targetObject);
        MethodOperations requiredMethodOperations = extractMethodOperationAnnotations(targetMethod);

        OperationType[] requiredOperationTypes = requiredMethodOperations.value();

        List<OperationType> userAuthorizedOperations = determineUserAuthorizedOperations(classPermissionDefinitions, currentUser);

        for (OperationType requiredOperationType : requiredOperationTypes) {
            if (!userAuthorizedOperations.contains(requiredOperationType)) {
                throw new PermissionException();
            }
        }
    }

    /**
     * Determines all operation types that the specified user is authorized to perform based on their role.
     * This method searches through all permission definitions to find matching role-based permissions.
     *
     * @param permissionDefinitions Array of all permission annotations defined at the class level
     * @param targetUser            The user whose authorized operations need to be determined
     * @return List of OperationType values that the user is authorized to perform.
     * Returns an empty list if no permissions are found for the user's role.
     */
    static List<OperationType> determineUserAuthorizedOperations(Permissions[] permissionDefinitions, User targetUser) {
        Role userRole = targetUser.getRole();
        List<OperationType> authorizedOperationTypes = new ArrayList<>();
        for (Permissions permissionDefinition : permissionDefinitions) {
            if (userRole.equals(permissionDefinition.role())) {
                return Arrays.asList(permissionDefinition.allowed());
            }
        }

        return authorizedOperationTypes;
    }

    /**
     * Extracts all @Permissions annotations that are applied to the target object's class.
     * These annotations define the permission rules for different user roles.
     *
     * @param targetObject The object whose class annotations need to be extracted
     * @return Array of Permissions annotations found on the class, or empty array if none exist
     */
    static Permissions[] extractClassPermissionAnnotations(Object targetObject) {
        return targetObject.getClass().getAnnotationsByType(Permissions.class);
    }

    /**
     * Extracts the @MethodOperations annotation from the specified method.
     * This annotation defines what operations the method requires for execution.
     *
     * @param targetMethod The method from which to extract the MethodOperations annotation
     * @return The MethodOperations annotation containing the required operation types
     */
    static MethodOperations extractMethodOperationAnnotations(Method targetMethod) {
        return targetMethod.getAnnotation(MethodOperations.class);
    }

    /**
     * Extracts the User object representing the currently logged-in user from the target object.
     * This method uses reflection to access the private 'user' field in the target object.
     *
     * @param targetObject The object containing the user field
     * @return The User object representing the logged-in user
     * @throws NoSuchFieldException   if the 'user' field is not found in the target object
     * @throws IllegalAccessException if the 'user' field cannot be accessed
     * @throws IllegalStateException  if the 'user' field is not of type User
     */
    private static User extractLoggedInUser(Object targetObject) throws NoSuchFieldException, IllegalAccessException {
        Class<?> targetClass = targetObject.getClass();

        Field userField = targetClass.getDeclaredField("user");

        userField.setAccessible(true);

        if (!userField.getType().equals(User.class)) {
            throw new IllegalStateException("The caller object must have a user field of type User");
        }

        return (User) userField.get(targetObject);
    }

    /**
     * Resolves and returns the Method object corresponding to the specified method name in the target object's class.
     * This method searches through all declared methods to find a match by name.
     *
     * @param targetObject     The object whose class contains the method to be resolved
     * @param targetMethodName The name of the method to be resolved
     * @return The Method object corresponding to the specified method name
     * @throws IllegalStateException if no method with the specified name exists in the target object's class
     */
    private static Method resolveTargetMethod(Object targetObject, String targetMethodName) {
        return Arrays.stream(targetObject.getClass().getDeclaredMethods())
                .filter(method -> method.getName().equals(targetMethodName))
                .findFirst()
                .orElseThrow(()
                        -> new IllegalStateException(String.format("The passed method name :%s does not exist", targetMethodName)));
    }
}