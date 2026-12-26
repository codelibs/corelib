# Upgrading

## 0.7.x to 0.8.0

### Source and binary compatibility

- Every `CopyUtil.copy` overload, and the protected `copyInternal` methods, return `long` instead of `int`. Code compiled against 0.7.x must be recompiled.
- The protected field `TimeoutManager.timeoutTaskList` is a `java.util.List` instead of an `SLinkedList`.
- `org.codelibs.core.xml.SchemaUtil` and `SchemaFactoryUtil` are removed. Use `javax.xml.validation.SchemaFactory` directly. For untrusted input, set a resource resolver on the factory and on each `Validator` that throws for external resources; returning `null` loads them as usual.

### Behavior changes

#### Beans

- Static getters and setters are no longer bean properties. `public final` fields are read-only.
- The type of a property inherited from a generic superclass is the type argument, so values are converted to it.
- `BeanUtil` and `PropertyDesc` convert strings to `char`, `Character`, `java.time` and `Calendar` properties. `null` or `""` sets a `char` property to `'\0'`.
- `NumberConverter` rejects input it cannot read completely, such as `"12abc"`, and uses the symbols of `LocaleUtil.getDefault()`, not the JVM locale.
- The default converters accept date-time and time strings for `Date`, `Timestamp` and `Time`.
- With a date or number converter registered, a String to String copy keeps the original value. A converter registered without property names also applies to primitive properties.
- Empty property names are skipped, a `null` option throws `NullArgumentException`, and `BeanMap.equals` no longer throws.
- A number out of range, or `null` for a primitive parameter, no longer selects a method or constructor. An exact overload is preferred.
- `Error`s thrown by accessors and converters are not wrapped. A setter's exception is kept as the cause.

#### Conversion

- Dates and numbers formatted with a pattern use `LocaleUtil.getDefault()` (English by default), not the JVM locale.
- Dates and times without an offset are read and written in UTC, not in the JVM time zone. This covers strings, `LocalDate` and `LocalDateTime` values, and `Calendar` results. Call `TimeZoneUtil.setDefault(TimeZone::getDefault)` to keep the old behavior. `java.sql.Date`, `Time` and `Timestamp` still hold the date and time of the JVM time zone, so converting a `java.util.Date` to one of them keeps the instant, not the date. The `TemporalConversionUtil` overloads without a `ZoneId` follow the same rule.
- A `Timestamp` kept in a `java.util.Date` property is written as text in the JVM time zone and read back in UTC. An application that does this should call `TimeZoneUtil.setDefault(TimeZone::getDefault)`.
- A `DateConverter` passed to `CopyOptions.converter` reads UTC, also for a `java.sql` property. Use `dateConverter`, `sqlDateConverter`, `timeConverter` or `timestampConverter` for those.
- On the class path, `ResourceBundleUtil` no longer falls back to the JVM locale: a locale without a bundle of its own gets the base bundle. `getBundle(name)` uses `LocaleUtil.getDefault()`.
- `NumberConverter` takes the currency of `LocaleUtil.getDefault()` only. The default, English, has no country, so a `¤` in the pattern is written as it is.
- Parsing with the locale's own date and time formats is strict: impossible values and wrong weekdays throw `ParseRuntimeException`. Patterns passed by the caller stay lenient.
- An ordinary space is accepted where the locale pattern has a no-break space, for example before AM/PM.
- `24:00` without seconds is rejected, as other impossible values are. `24:00:00`, the JDBC escape format, rolls over as before.
- `DateConversionUtil.toDate` returns a `java.util.Date`, not a `java.sql.Date`, for `yyyy-MM-dd`.
- Booleans: `""` is `null` (`false` for the primitive methods), not `TRUE`. Every non-zero number is `true`. A `Boolean` converts to `1.0` or `0.0` for `float` and `double` instead of throwing.
- A number out of range for `byte`, `short`, `int` or `long` throws `NumberFormatException` instead of being truncated.
- `BigDecimal` accepts strings with the grouping separators of the locale. `BigInteger` keeps values beyond the range of `long`.
- The `Date`, `Time` and `Timestamp` converters accept `java.time` values. `TimeConversionUtil` also accepts `LocalTime`.
- `CalendarConversionUtil` parses date-time strings.

#### Collections

- `ArrayMap.equals` and `hashCode` follow the `Map` contract: order is ignored, any `Map` can be equal, and values are part of the hash code.
- `ArrayMap` throws `ClIndexOutOfBoundsException` for an invalid index, and its iterators throw `NoSuchElementException` at the end.
- `ArrayMap.entrySet()` accepts any `Map.Entry` and compares the value too.
- A clone of a `CaseInsensitiveMap` stays case-insensitive. `CaseInsensitiveSet` and `CaseInsensitiveMap.keySet()` ignore case in `remove`, `removeAll` and `retainAll`.
- `MultiIterator.iterable` and `IndexedIterator.indexed` can be iterated more than once.
- `ArrayUtil.indexOf` and `contains` find `NaN` in `float[]` and `double[]`.

#### I/O, JAR and ZIP

- Copying a file onto itself throws `IORuntimeException`. It used to empty the file.
- A `FileInputStream` is copied from its current position.
- A partial write, or a failure to close a written file, throws.
- `readText` and `readUTF8` accept up to 10,485,760 characters.
- Traversal no longer includes sibling packages, or the `module-info` and `META-INF/` classes of JAR and ZIP files, and does not follow a link loop twice.
- Filters from `SerializeUtil.createCustomFilter` apply the same resource limits as the default filter.
- `getExtension` and `removeExtension` ignore dots in directory names.
- `createCustomFilter` copies the pattern set, so later changes to the set have no effect.
- `JarFileUtil.toJarFile` and `toJarFilePath` throw `ClRuntimeException`, not `IORuntimeException`, for a `jrt:` URL or a URL without `!`.

#### Language utilities

- `StringUtil.toHex(int)` and `appendHex(StringBuilder, int)` always give eight digits.
- `StringUtil.camelize` and `decamelize` use `Locale.ROOT`, and `camelize` drops leading and trailing underscores (`_abc` is `Abc`). `substringToLast` skips the whole separator. `contains(s, null)` is `false`.
- `AnnotationUtil.getProperties` returns only the elements declared by the annotation.
- `GenericsUtil` resolves the type arguments of subtypes, and returns `null` for raw supertypes.
- `ClassUtil.forNameNoException` no longer swallows errors such as `OutOfMemoryError`.

#### Logging and messages

- A failure to close a resource, and an exception thrown by a `CommonPoolUtil` task, are logged at WARN instead of ERROR. An `Error` thrown by a `TimeoutManager` or `CommonPoolUtil` task is logged at ERROR; it used to be left uncaught.
- `Logger` uses SLF4J when an SLF4J provider is on the class path; `fatal` is logged as `error`. It used to write to `java.util.logging`. Messages of this library, errors included, therefore appear in the log of the application.
- Message arguments are formatted for the locale of `LocaleUtil`. Some message texts, and the types of some `getArgs()` elements, changed.

#### Properties, timers and crypto

- `DynamicProperties.store()` writes a new file and renames it over the old one. Owner, group, permissions, symbolic links and, on Linux, POSIX ACLs are kept. Hard links are not, and on macOS ACL entries are lost.
- `DynamicProperties` loads a file whose timestamp went back, keeps the old values when a reload fails, and `clone()` copies the values in memory.
- `TimeoutManager` task threads are daemon threads, so a task still running when the JVM exits is cut off. A canceled task cannot be restarted.
- `CachedCipher.encrypt` methods throw for a mode that needs an IV, such as CBC or GCM. Use `encryptWithIv`.

#### XML, text and JDBC

- `DocumentBuilderFactoryUtil.newInstance(true)` allows external access, as documented.
- With parsers that do not support the JAXP access properties, such as Apache Xerces, the factory utilities no longer load external entities, DTDs or schemas while parsing. This does not cover validation that the caller turns on; see the Javadoc.
- `DomUtil` writes tabs and line breaks as character references where a parser would change them, splits `]]>` in CDATA sections, and reads and writes UTF-8 by default.
- `Tokenizer` treats U+00C0 to U+00FF as word characters.
- `DecimalFormatUtil.normalize` also removes the separators that can be typed for the locale's own, such as a plain space.
- `DriverManagerUtil.deregisterAllDrivers()` leaves the drivers of parent class loaders.

### Deprecations

Apart from the two classes above, nothing is removed in 0.8.0.

| Deprecated | Use instead |
|------------|-------------|
| `CollectionsUtil.newXxx()` | the constructor, for example `new ArrayList<>()` (`HashMap.newHashMap(n)` takes a number of entries, not a capacity) |
| `CollectionsUtil.addFirst`, `addLast`, `reversed`, `firstEntry`, `lastEntry` | the methods of the Java 21 sequenced collections |
| `ArrayIterator`, `EmptyIterator`, `EmptyEnumeration`, `SingleValueIterator`, `new EnumerationIterator` | `java.util.Collections`, `Arrays.asList`, `Enumeration.asIterator` |
| `SLinkedList` | `java.util.LinkedList` or `ArrayDeque` |
| `CopyOptionsUtil` | `BeanUtil` with an options lambda |
| `JarFileUtil.close`, `ZipFileUtil.close` | try-with-resources or `CloseableUtil.close` |
| `ObjectUtil.equals`, `hashCode` | `java.util.Objects` |
| `ClassUtil.getPackageName`, `getSimpleClassName` | `Class.getPackageName`, `Class.getTypeName` |
| `UuidUtil.create` | `java.util.UUID.randomUUID` |
| `URLUtil.encode`, `decode` | `URLEncoder` and `URLDecoder` with a `Charset` |
| `fromWindowsMapping`, `toWindowsMapping` | `toWindows31JCharacters`, `toJisCharacters` |

`ZipInputStreamUtil.reset`, `ModifierUtil.isInstanceField`, `SystemUtil.FILE_ENCODING`, `DynamicProperties.save`, `TraversalUtil.VfsZipTraverser` and `BeanDescImpl.createParameterizedClassDesc` are deprecated too. `StringUtil.newStringUnsafe` is now marked for removal.
