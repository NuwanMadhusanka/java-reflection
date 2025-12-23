# Java Reflection Method Discovery Demo

## Overview
This project demonstrates Java reflection concepts by validating getter and setter methods for data classes. It's designed as an educational tool to help understand how Java reflection can be used to inspect and validate class structures at runtime.

## Purpose
This code serves as a learning resource for:
- **Java Reflection API**: Understanding how to inspect classes, fields, and methods programmatically
- **Method Discovery**: Learning how to find and validate methods based on naming conventions
- **Class Introspection**: Exploring techniques to examine class hierarchies and field declarations

## What It Does
The `HotelTest` class validates that three domain classes (`Rate`, `Room`, and `Hotel`) follow standard JavaBean conventions by checking:

1. **Getter Methods**: Each field has a corresponding `getFieldName()` method that:
    - Returns the correct type matching the field
    - Takes no parameters

2. **Setter Methods**: Each field has a corresponding `setFieldName()` method that:
    - Accepts a single parameter of the field's type
    - Returns `void`

## Key Reflection Concepts Demonstrated

### 1. Field Discovery
```java
getAllDeclaredAndInheritedFields(Class<?> targetClass)
```
- Recursively retrieves all fields from a class and its parent classes
- Uses `getDeclaredFields()` to access fields at each level of inheritance

### 2. Method Discovery
```java
buildMethodNameToMethodMap(Class<?> targetClass)
```
- Uses `getMethods()` to retrieve all public methods
- Creates a map for efficient method lookup by name

### 3. Method Validation
- **Return Type Checking**: `getReturnType()` verifies methods return expected types
- **Parameter Inspection**: `getParameterCount()` and `getMethod(name, parameterTypes)` validate method signatures

### 4. Naming Convention Validation
- Automatically constructs expected method names (e.g., field `name` → getter `getName()`)
- Validates that actual methods match JavaBean naming patterns

## How to Use
Simply run the `main` method. The validation will:
- Throw `IllegalStateException` if any validation fails
- Complete silently if all classes follow proper conventions
```java
public static void main(String[] args) {
    validateGetters(Rate.class);
    validateSetters(Rate.class);
    
    validateGetters(Room.class);
    validateSetters(Room.class);
    
    validateGetters(Hotel.class);
    validateSetters(Hotel.class);
}
```

## Educational Value
This demo is ideal for:
- Learning Java reflection basics
- Understanding method introspection
- Practicing class validation techniques
- Exploring JavaBean conventions programmatically

## Note
This is a **demonstration project only**, created for educational purposes to illustrate Java reflection concepts. It's not intended for production use.