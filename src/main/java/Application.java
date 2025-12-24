import internal.*;

import static internal.Annotations.*;

/**
 * Test application to demonstrate the PermissionsChecker functionality
 */
@Permissions(role = Role.MANAGER, allowed = {OperationType.READ, OperationType.WRITE})
@Permissions(role = Role.CLERK, allowed = {OperationType.READ})
@Permissions(role = Role.ADMINISTRATOR, allowed = {OperationType.READ, OperationType.WRITE, OperationType.DELETE})
public class Application {

    private User user;

    public Application(User user) {
        this.user = user;
    }

    @MethodOperations({OperationType.READ})
    public void readData() {
        System.out.println("Reading data...");
    }

    @MethodOperations({OperationType.WRITE})
    public void writeData() {
        System.out.println("Writing data...");
    }

    @MethodOperations({OperationType.DELETE})
    public void deleteData() {
        System.out.println("Deleting data...");
    }

    @MethodOperations({OperationType.READ, OperationType.WRITE})
    public void readAndWriteData() {
        System.out.println("Reading and writing data...");
    }

    public static void main(String[] args) {
        System.out.println("=== PermissionsChecker Test Application ===\n");

        // Test users with different roles
        User clerk = new User("John Clerk", Role.CLERK);
        User manager = new User("Jane Manager", Role.MANAGER);
        User admin = new User("Bob Admin", Role.ADMINISTRATOR);
        User ceo = new User("Alice CEO", Role.CEO);

        // Test scenarios
        testPermissions(clerk, "Clerk");
        testPermissions(manager, "Manager");
        testPermissions(admin, "Administrator");
        testPermissions(ceo, "CEO (no permissions defined)");
    }

    private static void testPermissions(User user, String userType) {
        System.out.println("--- Testing permissions for " + userType + " ---");
        Application app = new Application(user);

        // Test read operation
        testOperation(app, "readData", "READ");

        // Test write operation
        testOperation(app, "writeData", "WRITE");

        // Test delete operation
        testOperation(app, "deleteData", "DELETE");

        // Test combined operations
        testOperation(app, "readAndWriteData", "READ + WRITE");

        System.out.println();
    }

    private static void testOperation(Application app, String methodName, String operationDescription) {
        try {
            PermissionsChecker.validateUserPermissions(app, methodName);
            System.out.println("✓ " + operationDescription + " - ALLOWED");

            // Actually call the method if permission check passed
            switch (methodName) {
                case "readData":
                    app.readData();
                    break;
                case "writeData":
                    app.writeData();
                    break;
                case "deleteData":
                    app.deleteData();
                    break;
                case "readAndWriteData":
                    app.readAndWriteData();
                    break;
            }

        } catch (PermissionException e) {
            System.out.println("✗ " + operationDescription + " - DENIED: " + e.getMessage());
        } catch (Throwable e) {
            System.out.println("✗ " + operationDescription + " - ERROR: " + e.getMessage());
        }
    }
}