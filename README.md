# CodeLibs CoreLib [![Java CI with Maven](https://github.com/codelibs/corelib/actions/workflows/maven.yml/badge.svg)](https://github.com/codelibs/corelib/actions/workflows/maven.yml) [![Maven Central](https://img.shields.io/maven-central/v/org.codelibs/corelib.svg)](https://central.sonatype.com/artifact/org.codelibs/corelib) [![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

A Java utility library shared by the CodeLibs projects.

## Features

### Core Utilities
- **Bean Manipulation** (`org.codelibs.core.beans`) - JavaBeans metadata handling, property access, and object conversion through `BeanDesc`
- **Type Conversion** (`org.codelibs.core.convert`) - Null-safe conversion between Java types, including primitives
- **Collections** (`org.codelibs.core.collection`) - Collection and array utilities, LRU and case-insensitive maps and sets
- **I/O Operations** (`org.codelibs.core.io`) - File handling, resource management, stream utilities, and traversal utilities for efficient resource processing
- **Reflection** (`org.codelibs.core.lang`) - Class loading, method/field access, type introspection utilities, and generics support
- **Exception Handling** (`org.codelibs.core.exception`) - Runtime exception wrappers for common checked exceptions with consistent error handling

### Additional Components
- **Text Processing** (`org.codelibs.core.text`) - JSON utilities, tokenization, decimal formatting, and text manipulation
- **Logging Abstraction** (`org.codelibs.core.log`) - Logging facade supporting JCL (Jakarta Commons Logging) and JUL (Java Util Logging)
- **Concurrent Utilities** (`org.codelibs.core.concurrent`) - Running tasks in the common `ForkJoinPool`
- **Crypto & Security** (`org.codelibs.core.crypto`, `org.codelibs.core.security`) - Cipher-based encryption and message digests
- **XML Processing** (`org.codelibs.core.xml`) - XML DOM utilities, SAX parser helpers, and schema validation support
- **SQL Utilities** (`org.codelibs.core.sql`) - JDBC helper methods for result sets, prepared statements, and connection management
- **Network & I/O** (`org.codelibs.core.net`, `org.codelibs.core.nio`) - URL utilities, UUID generation, MIME type detection, and NIO channel operations

## Getting Started

### Requirements
- Java 21 or later
- Optional: Commons Logging (see [Logging](#logging))

### Maven Dependency
```xml
<dependency>
    <groupId>org.codelibs</groupId>
    <artifactId>corelib</artifactId>
    <version>0.7.3</version>
</dependency>
```

### Gradle Dependency
```gradle
implementation 'org.codelibs:corelib:0.7.3'
```

## Usage Examples

### Bean Utilities
```java
import org.codelibs.core.beans.*;
import org.codelibs.core.beans.factory.BeanDescFactory;
import org.codelibs.core.beans.util.BeanUtil;

// Bean metadata introspection
BeanDesc beanDesc = BeanDescFactory.getBeanDesc(MyBean.class);
PropertyDesc nameProperty = beanDesc.getPropertyDesc("name");
nameProperty.setValue(bean, "John Doe");

// Bean copying with flexible options
BeanUtil.copyBeanToBean(source, destination);
BeanUtil.copyBeanToBean(source, destination, options -> 
    options.exclude("password", "internalId"));

// Convert between beans and maps
Map<String, Object> map = BeanUtil.copyBeanToNewMap(bean);
MyBean newBean = BeanUtil.copyMapToNewBean(map, MyBean.class);
```

### Type Conversion
```java
import org.codelibs.core.convert.*;

// Safe type conversions with null handling
Integer value = IntegerConversionUtil.toInteger("123");        // Returns 123
Integer nullValue = IntegerConversionUtil.toInteger(null);     // Returns null
Boolean flag = BooleanConversionUtil.toBoolean("true");        // Returns true
Date date = DateConversionUtil.toDate("2023-12-25", "yyyy-MM-dd");

// Primitive conversion
int primitiveInt = IntegerConversionUtil.toPrimitiveInt(nullValue);  // Returns 0 for null
```

### Collection Utilities
```java
import org.codelibs.core.collection.*;
import java.util.*;

// Collection creation
List<String> list = CollectionsUtil.newArrayList();
Map<String, Object> map = CollectionsUtil.newLinkedHashMap();
Set<String> caseInsensitiveSet = new CaseInsensitiveSet();

// Java 21 Sequenced Collections support
SequencedCollection<String> sequenced = CollectionsUtil.newLinkedHashSet();
String first = CollectionsUtil.getFirst(sequenced);
String last = CollectionsUtil.getLast(sequenced);
SequencedCollection<String> reversed = CollectionsUtil.reversed(sequenced);

// Specialized collections
LruHashMap<String, Object> lruCache = new LruHashMap<>(100); // LRU cache with max 100 entries
CaseInsensitiveMap<String> configMap = new CaseInsensitiveMap<>();
```

### Resource Management
```java
import org.codelibs.core.io.*;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.Properties;

// Resource loading and management
URL resource = ResourceUtil.getResource("config.properties");
Properties props = new Properties();
PropertiesUtil.load(props, resource);

// File operations with proper resource handling
try (InputStream input = ResourceUtil.getResourceAsStream("data.txt")) {
    byte[] content = InputStreamUtil.getBytes(input);
}

// Resource traversal for processing multiple files
ResourceTraversalUtil.forEach(new File("target/classes"), (path, is) -> {
    // Process each file under the directory
    System.out.println("Processing: " + path);
});
```

### JSON Escaping
```java
import org.codelibs.core.text.JsonUtil;

String escaped = JsonUtil.escape("Hello \"World\" with special chars");
```

### Exception Handling
```java
import org.codelibs.core.exception.*;
import org.codelibs.core.lang.ClassUtil;

// Runtime exception wrappers eliminate try-catch boilerplate
try {
    // Code that might throw checked exceptions
    Object instance = ClassUtil.newInstance(className); // Wraps checked exceptions automatically
} catch (ClassNotFoundRuntimeException e) {
    // Handle the wrapped exception
    logger.error("Class not found: " + className, e);
}
```

## Conventions

- Most functionality is exposed through static methods on utility classes.
- Checked exceptions are wrapped in runtime exceptions (for example, `ClassNotFoundException` becomes `ClassNotFoundRuntimeException`).
- Arguments are validated with `AssertionUtil`.
- `BeanDescFactory.getBeanDesc(Class)` caches bean metadata.

## Building and Testing

### Development Setup
```bash
# Clone the repository
git clone https://github.com/codelibs/corelib.git
cd corelib

# Compile the project
mvn clean compile

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=BeanUtilTest

# Run specific test method  
mvn test -Dtest=BeanUtilTest#testCopyBeanToBean
```

### Code Quality and Formatting
```bash
# Format code according to project standards
mvn formatter:format

# Apply license headers to source files
mvn license:format

# Build JAR with all verifications
mvn clean package

# Generate test coverage report
mvn verify
# Coverage report available at: target/site/jacoco/index.html
```

### Project Structure
```
corelib/
├── src/main/java/org/codelibs/core/
│   ├── beans/          # Bean manipulation and introspection
│   ├── collection/     # Collection utilities
│   ├── convert/        # Type conversion utilities
│   ├── exception/      # Runtime exception wrappers
│   ├── io/            # I/O and resource management
│   ├── lang/          # Reflection and language utilities
│   ├── log/           # Logging abstraction
│   ├── text/          # Text processing utilities
│   ├── xml/           # XML processing utilities
│   └── ...            # Additional utility packages
└── src/test/java/      # Tests
```

## Configuration

### Logging
`org.codelibs.core.log.Logger` writes to `java.util.logging` or Commons Logging. It uses Commons Logging when that is on the class path and SLF4J is not. There is no SLF4J adapter yet, so `java.util.logging` is used when SLF4J is present.

```java
Logger logger = Logger.getLogger(MyClass.class);
logger.info("message");
```

### Bean Copy Options
```java
BeanUtil.copyBeanToBean(source, dest, options -> options
    .exclude("password", "internalId")           // Exclude specific properties
    .excludeNull()                               // Skip null values
    .dateConverter("yyyy-MM-dd", "dateField"));  // Date format for a property
```

## Contributing

Contributions are welcome.

### Development Workflow
1. **Fork** the repository on GitHub
2. **Create** your feature branch: `git checkout -b feature/my-feature`
3. **Follow** the coding standards: `mvn formatter:format`
4. **Add** tests for new functionality
5. **Commit** your changes: `git commit -m 'Add my feature'`
6. **Push** to the branch: `git push origin feature/my-feature`
7. **Submit** a Pull Request with detailed description

### Code Standards
- Follow the project's Eclipse formatter configuration
- Add Apache License 2.0 headers to new files: `mvn license:format`
- Document public APIs with Javadoc
- Cover changes with unit tests
- Follow existing naming conventions and patterns

## License

This project is licensed under the [Apache License 2.0](LICENSE) - see the LICENSE file for details.
