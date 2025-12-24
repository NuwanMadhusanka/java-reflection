# Java Reflection & Annotations Learning Project

This project demonstrates core Java reflection and annotations concepts through a practical permissions checking system. It's designed as a learning resource to understand how annotations work with reflection to create powerful, declarative programming patterns.

## 🎯 Learning Objectives

- Understanding custom annotations creation and usage
- Working with Java reflection API
- Implementing annotation-based permission systems
- Using `@Repeatable` annotations
- Method and class-level annotation processing

## 📚 Core Concepts Covered

### 1. Custom Annotations

The project defines three main annotations in `Annotations.java`:

#### `@Permissions` - Class-level Permission Definition
```java
@Target(ElementType.TYPE)
@Repeatable(PermissionsContainer.class)
public @interface Permissions {
    Role role();
    OperationType[] allowed();
}
```

**Key Concepts:**
- `@Target(ElementType.TYPE)`: Can only be applied to classes
- `@Repeatable`: Allows multiple `@Permissions` annotations on the same class
- Custom annotation parameters: `role()` and `allowed()`

#### `@MethodOperations` - Method-level Operation Requirements
```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface MethodOperations {
    OperationType[] value();
}
```

**Key Concepts:**
- `@Retention(RetentionPolicy.RUNTIME)`: Annotation available at runtime for reflection
- `@Target(ElementType.METHOD)`: Can only be applied to methods
- `value()` parameter: Default parameter accessible without naming

#### `@PermissionsContainer` - Container for Repeatable Annotations
```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface PermissionsContainer {
    Permissions[] value();
}
```

**Key Concepts:**
- Required for `@Repeatable` functionality
- Contains array of the repeatable annotation type

### 2. Reflection API Usage

The `PermissionsChecker` class demonstrates several reflection techniques:

#### Accessing Class Annotations
```java
static Permissions[] extractClassPermissionAnnotations(Object targetObject) {
    return targetObject.getClass().getAnnotationsByType(Permissions.class);
}
```

**Concepts Demonstrated:**
- `getClass()`: Getting Class object from instance
- `getAnnotationsByType()`: Retrieving repeatable annotations

#### Accessing Method Annotations
```java
static MethodOperations extractMethodOperationAnnotations(Method targetMethod) {
    return targetMethod.getAnnotation(MethodOperations.class);
}
```

**Concepts Demonstrated:**
- `getAnnotation()`: Retrieving single annotation from method

#### Field Access via Reflection
```java
private static User extractLoggedInUser(Object targetObject) throws NoSuchFieldException, IllegalAccessException {
    Class<?> targetClass = targetObject.getClass();
    Field userField = targetClass.getDeclaredField("user");
    userField.setAccessible(true);
    return (User) userField.get(targetObject);
}
```

**Concepts Demonstrated:**
- `getDeclaredField()`: Accessing private fields
- `setAccessible(true)`: Bypassing access modifiers
- `get()`: Retrieving field value

#### Method Resolution
```java
private static Method resolveTargetMethod(Object targetObject, String targetMethodName) {
    return Arrays.stream(targetObject.getClass().getDeclaredMethods())
            .filter(method -> method.getName().equals(targetMethodName))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Method not found"));
}
```

**Concepts Demonstrated:**
- `getDeclaredMethods()`: Getting all methods from class
- Stream API with reflection
- Method name matching

## 🏗️ Project Structure

```
src/main/java/
├── Application.java              # Demo application with test scenarios
├── PermissionsChecker.java       # Core reflection-based permission validator
└── internal/
    ├── Annotations.java          # Custom annotation definitions
    ├── User.java                 # User entity
    ├── Role.java                 # User roles enum
    ├── OperationType.java        # Operation types enum
    └── PermissionException.java  # Custom exception
```

## 🚀 How It Works

### Step 1: Annotation Declaration
Classes are annotated with multiple `@Permissions` to define role-based access:

```java
@Permissions(role = Role.MANAGER, allowed = {OperationType.READ, OperationType.WRITE})
@Permissions(role = Role.CLERK, allowed = {OperationType.READ})
@Permissions(role = Role.ADMINISTRATOR, allowed = {OperationType.READ, OperationType.WRITE, OperationType.DELETE})
public class Application {
    // ...
}
```

### Step 2: Method Operation Requirements
Methods specify required operations using `@MethodOperations`:

```java
@MethodOperations({OperationType.READ, OperationType.WRITE})
public void readAndWriteData() {
    System.out.println("Reading and writing data...");
}
```

### Step 3: Runtime Permission Validation
The `PermissionsChecker` uses reflection to:

1. **Extract user** from the calling object via reflection
2. **Resolve target method** by name using reflection
3. **Read class annotations** to get permission definitions
4. **Read method annotations** to get required operations
5. **Compare permissions** and throw exception if unauthorized

## 🔍 Key Learning Points

### Annotation Processing Flow
1. **Compile Time**: Annotations are embedded in bytecode
2. **Runtime**: Reflection API reads annotations from bytecode
3. **Processing**: Custom logic interprets annotation values
4. **Action**: Business logic executes based on annotation data

### Reflection Performance Considerations
- Reflection is slower than direct method calls
- Cache `Method` and `Field` objects when possible
- Use reflection judiciously in performance-critical code

### Security Implications
- `setAccessible(true)` bypasses Java access controls
- Be cautious when accessing private fields/methods
- Validate inputs when using reflection with user data

## 🏃‍♂️ Running the Project

```bash
# Compile the project
javac -cp src/main/java src/main/java/*.java src/main/java/internal/*.java

# Run the demo application
java -cp src/main/java Application
```

## 📖 Expected Output

The application tests different user roles against various operations:

```
=== PermissionsChecker Test Application ===

--- Testing permissions for Clerk ---
✓ READ - ALLOWED
✗ WRITE - DENIED: User does not have the right permissions for the operation
✗ DELETE - DENIED: User does not have the right permissions for the operation
✗ READ + WRITE - DENIED: User does not have the right permissions for the operation

--- Testing permissions for Manager ---
✓ READ - ALLOWED
✓ WRITE - ALLOWED
✗ DELETE - DENIED: User does not have the right permissions for the operation
✓ READ + WRITE - ALLOWED

--- Testing permissions for Administrator ---
✓ READ - ALLOWED
✓ WRITE - ALLOWED
✓ DELETE - ALLOWED
✓ READ + WRITE - ALLOWED

--- Testing permissions for CEO (no permissions defined) ---
✗ READ - DENIED: User does not have the right permissions for the operation
✗ WRITE - DENIED: User does not have the right permissions for the operation
✗ DELETE - DENIED: User does not have the right permissions for the operation
✗ READ + WRITE - DENIED: User does not have the right permissions for the operation
```

## 🎓 Advanced Concepts Demonstrated

- **Repeatable Annotations**: Multiple `@Permissions` on single class
- **Annotation Inheritance**: How annotations behave with class hierarchies
- **Runtime Annotation Processing**: Reading annotations during execution
- **Reflection Security**: Accessing private members safely
- **Exception Handling**: Proper error handling with reflection operations

## 💡 Real-World Applications

This pattern is commonly used in:
- **Spring Security**: `@PreAuthorize`, `@Secured` annotations
- **JAX-RS**: `@RolesAllowed` for REST endpoint security
- **JPA**: `@Entity`, `@Column` for ORM mapping
- **Testing Frameworks**: `@Test`, `@BeforeEach` annotations
- **Dependency Injection**: `@Autowired`, `@Inject` annotations

## 🔗 Further Learning

To deepen your understanding:
1. Explore Spring Framework's annotation processing
2. Study how JUnit uses reflection for test discovery
3. Learn about annotation processors (compile-time processing)
4. Investigate bytecode manipulation libraries like ASM or Javassist

---

*This project serves as a practical introduction to Java's powerful reflection and annotation capabilities. Experiment with the code, modify the annotations, and observe how the behavior changes!*