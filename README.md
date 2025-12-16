# Java Reflection JSON Writer

A custom JSON serialization implementation using Java Reflection API to convert Java objects into formatted JSON strings.

## Overview

This project demonstrates the practical application of Java Reflection concepts to dynamically inspect and serialize objects at runtime without prior knowledge of their structure.

## Java Reflection Concepts Used

### 1. **Field Discovery**
```java
Field[] fields = obj.getClass().getDeclaredFields();
```
- Retrieves all declared fields (public, private, protected) from an object's class
- Enables dynamic discovery of object structure at runtime

### 2. **Access Control Modification**
```java
field.setAccessible(true);
```
- Bypasses Java's access control checks
- Allows reading private fields that would normally be inaccessible
- Essential for serializing encapsulated data

### 3. **Synthetic Field Filtering**
```java
if (field.isSynthetic()) {
    continue;
}
```
- Identifies compiler-generated fields (e.g., for inner classes, lambda expressions)
- Prevents serialization of internal implementation details

### 4. **Type Introspection**
```java
field.getType().isPrimitive()
field.getType().equals(String.class)
field.getType().isArray()
```
- Determines the type of fields at runtime
- Enables different serialization strategies based on type

### 5. **Dynamic Field Value Retrieval**
```java
field.get(obj)
```
- Retrieves the value of a field from an object instance
- Works with any field type through reflection

### 6. **Array Reflection**
```java
Array.getLength(array)
Array.get(array, index)
array.getClass().getComponentType()
```
- Dynamically handles arrays of unknown size and type
- Retrieves array elements and component types at runtime

## Features

- **Recursive Object Serialization**: Handles nested objects of any depth
- **Array Support**: Serializes arrays of primitives, Strings, and complex objects
- **Pretty Printing**: Generates human-readable JSON with proper indentation
- **Type Safety**: Properly formats primitives, floating-point numbers, and strings
- **Primitive Type Handling**: Supports all Java primitive types (int, long, float, double, boolean, short)

## Example Usage
```java
Room room1 = new Room("R01", "Deluxe Room", new String[]{"R01_D1", "R01_D2"});
Room room2 = new Room("R02", "Superior Room", new String[]{"R02_S1", "R02_S2"});
Hotel hotel = new Hotel("Hilton Colombo", "H01", new Room[]{room1, room2});

String json = convertObjectToJson(hotel, 0);
System.out.println(json);
```

### Output
```json
{
	"name":"Hilton Colombo",
	"id":"H01",
	"rooms":[
		{
			"roomId":"R01",
			"roomType":"Deluxe Room",
			"devices":[
				"R01_D1",
				"R01_D2"
			]
		},
		{
			"roomId":"R02",
			"roomType":"Superior Room",
			"devices":[
				"R02_S1",
				"R02_S2"
			]
		}
	]
}
```

## Key Methods

- **`convertObjectToJson(Object obj, int indentLevel)`**: Main serialization method that converts any object to JSON
- **`convertArrayToJson(Object array, int indentLevel)`**: Handles array serialization with proper formatting
- **`formatPrimitiveValue(Object value, Class<?> type)`**: Formats primitive values according to JSON standards
- **`formatAsJsonString(String text)`**: Wraps strings in double quotes
- **`generateIndent(int indentLevel)`**: Creates indentation for pretty printing

## Limitations

- Does not handle circular references
- Does not support Java Collections (List, Set, Map) - only arrays
- Limited to fields accessible through reflection
- No custom serialization annotations support
- Floating-point numbers are formatted to 2 decimal places

## Learning Objectives

This project is ideal for understanding:
- How reflection works in Java
- Runtime type inspection and introspection
- Dynamic object manipulation
- Building serialization frameworks
- Meta-programming concepts in Java

## Requirements

- Java 8 or higher
- DTO classes: `Hotel` and `Room`

## Exception Handling

The code throws `IllegalAccessException` which must be handled by the caller. This occurs if field access is restricted despite using `setAccessible(true)`.