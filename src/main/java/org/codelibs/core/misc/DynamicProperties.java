/*
 * Copyright 2012-2025 CodeLibs Project and the Others.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.codelibs.core.misc;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFileAttributes;
import java.util.Collection;
import java.util.Enumeration;
import java.util.InvalidPropertiesFormatException;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.codelibs.core.exception.FileAccessException;
import org.codelibs.core.exception.IORuntimeException;
import org.codelibs.core.log.Logger;

/**
 * The {@code DynamicProperties} class extends {@link Properties} to provide dynamic
 * loading and storing of properties from a file. It monitors the file for changes
 * and reloads the properties if the file is updated. This class is thread-safe.
 *
 * <p>Reading methods check the file at most once per check interval (5 seconds by default), so they can
 * return values that are that old. Modifying methods check it every time. Loading a changed file replaces
 * all values: values that were set but not stored are dropped. If the changed file cannot be read or parsed,
 * the previous values are kept and a warning is logged.
 *
 * <p>Key Features:
 * <ul>
 *   <li>Automatically reloads properties if the file is modified.</li>
 *   <li>Supports custom check intervals for file modification checks.</li>
 *   <li>Provides synchronized methods for loading and storing properties.</li>
 *   <li>Extends {@link Properties} and overrides its methods to work with dynamic properties.</li>
 * </ul>
 *
 * <p>Usage:
 * <pre>
 * DynamicProperties dynamicProperties = new DynamicProperties("path/to/properties/file");
 * String value = dynamicProperties.getProperty("key");
 * dynamicProperties.setProperty("key", "newValue");
 * dynamicProperties.store();
 * </pre>
 *
 * <p>Exceptions:
 * <ul>
 *   <li>{@link FileAccessException} - Thrown if there are issues accessing the file.</li>
 *   <li>{@link IORuntimeException} - Thrown if there are I/O errors during file operations.</li>
 * </ul>
 *
 * <p>Thread Safety:
 * This class uses synchronization to ensure thread-safe access to the properties.
 *
 * @see Properties
 */
public class DynamicProperties extends Properties {

    private static final long serialVersionUID = 1L;

    private static final Logger logger = Logger.getLogger(DynamicProperties.class);

    /**
     * The interval in milliseconds to check for file modifications. Default is 5000ms.
     */
    protected volatile long checkInterval = 5000L;

    /**
     * The timestamp of the last check for file modifications.
     */
    protected volatile long lastChecked = 0L;

    /**
     * The timestamp of the last modification of the properties file.
     */
    protected volatile long lastModified = 0L;

    /** Whether there are modifications which are not stored. Reloading for a further one would drop them. */
    private boolean modified;

    /**
     * The properties file.
     */
    protected volatile File propertiesFile;

    /**
     * The properties instance.
     */
    protected volatile Properties properties;

    /**
     * Constructs a {@code DynamicProperties} instance with the specified file path.
     *
     * @param path
     *            The path to the properties file. If {@code null}, a {@link FileAccessException} is thrown.
     * @throws FileAccessException
     *             If the file cannot be accessed or created.
     */
    public DynamicProperties(final String path) {
        this(path == null ? null : new File(path));
    }

    /**
     * Constructs a {@code DynamicProperties} instance with the specified {@link Path}.
     *
     * @param path
     *            The {@link Path} to the properties file. If {@code null}, a {@link FileAccessException} is thrown.
     * @throws FileAccessException
     *             If the file cannot be accessed or created.
     */
    public DynamicProperties(final Path path) {
        this(path == null ? null : path.toFile());
    }

    /**
     * Constructs a {@code DynamicProperties} instance with the specified {@link File}.
     *
     * @param file
     *            The {@link File} representing the properties file. If {@code null}, a {@link FileAccessException} is thrown.
     * @throws FileAccessException
     *             If the file cannot be accessed or created.
     */
    @SuppressWarnings("this-escape")
    public DynamicProperties(final File file) {
        // check path
        if (file == null) {
            throw new FileAccessException("ECL0108");
        }

        this.propertiesFile = file;
        if (!prepareFile(file)) {
            properties = new Properties();
            store();
        }
        load();
    }

    /**
     * Checks a properties file, creating its parent directories if it does not exist.
     *
     * @return {@code true} if the file exists
     */
    private static boolean prepareFile(final File file) {
        if (file.exists()) {
            if (!file.isFile()) {
                throw new FileAccessException("ECL0111", new Object[] { file.getAbsolutePath() });
            }
            return true;
        }
        final File parentDir = file.getAbsoluteFile().getParentFile();
        // mkdirs() also returns false if another thread or process has just created the directory
        if (!parentDir.isDirectory() && !parentDir.mkdirs() && !parentDir.isDirectory()) {
            throw new FileAccessException(parentDir.exists() ? "ECL0110" : "ECL0109", new Object[] { file.getAbsolutePath() });
        }
        return false;
    }

    /**
     * Reloads the properties from the specified path, which becomes the properties file of this instance.
     * <p>
     * If the file does not exist, it is created with the current values. If this method throws an exception,
     * the previous file and values are kept.
     * </p>
     *
     * @param path
     *            The path to the properties file.
     * @throws FileAccessException
     *             If the path is {@code null} or the file cannot be accessed or created.
     */
    public synchronized void reload(final String path) {
        if (path == null) {
            throw new FileAccessException("ECL0108");
        }
        final File file = new File(path);
        final boolean exists = prepareFile(file);
        final File previousFile = propertiesFile;
        final long previousModified = lastModified;
        try {
            propertiesFile = file;
            if (!exists) {
                store();
            }
            load();
        } catch (final RuntimeException e) {
            propertiesFile = previousFile;
            lastModified = previousModified;
            throw e;
        }
    }

    /**
     * Checks if the properties file has been updated since the last load.
     * <p>
     * The file is looked at only if the check interval has passed since the last look. Before that, this method
     * returns {@code false}. A missing file is not regarded as updated.
     * </p>
     *
     * @return {@code true} if the file has been updated, {@code false} otherwise.
     */
    public boolean isUpdated() {
        final long now = System.currentTimeMillis();
        final long elapsed = now - lastChecked;
        if (elapsed >= 0 && elapsed < checkInterval) { // negative if the clock was set back
            return false;
        }
        lastChecked = now;
        return isFileChanged();
    }

    private boolean isFileChanged() {
        final long timestamp = propertiesFile.lastModified();
        // the file can be replaced by an older one; 0 means that it is missing
        return timestamp != 0L && timestamp != lastModified;
    }

    /**
     * Loads properties from the file.
     */
    public synchronized void load() {
        final Properties prop = new Properties();
        // taken before reading, so that a write during the read is noticed by the next check
        final long timestamp = propertiesFile.lastModified();
        try (final FileInputStream fis = new FileInputStream(propertiesFile)) {
            prop.load(fis);
        } catch (final IOException e) {
            throw new IORuntimeException(e);
        } catch (final IllegalArgumentException e) {
            lastModified = timestamp; // a broken file is not read again until it changes
            throw e;
        }
        lastModified = timestamp;
        properties = prop;
        modified = false;
    }

    /**
     * Stores the properties to the file.
     * <p>
     * The values are written to a temporary file in the same directory, which then replaces the properties file, so that
     * the old content is kept if writing fails. A symbolic link, the owner, the group and the POSIX permissions are kept.
     * If the file cannot be replaced in this way (for example, the directory is read-only or the file is a mount point),
     * it is overwritten in place.
     * </p>
     */
    public synchronized void store() {
        try {
            // a value that cannot be written fails here, before the file is touched
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            properties.store(out, propertiesFile.getName());
            write(out.toByteArray());
        } catch (final IOException e) {
            throw new FileAccessException("ECL0112", new Object[] { propertiesFile.getAbsolutePath() }, e);
        }
        lastModified = propertiesFile.lastModified();
        modified = false;
    }

    private void write(final byte[] data) throws IOException {
        if (!propertiesFile.exists()) {
            Files.write(propertiesFile.toPath(), data);
            return;
        }
        final Path file = propertiesFile.toPath().toRealPath(); // keeps a symbolic link
        // writing in place fails for a read-only file, and is the only way in a read-only directory
        if (!Files.isWritable(file) || !Files.isWritable(file.getParent())) {
            Files.write(file, data);
            return;
        }
        final Path temp;
        try {
            temp = Files.createTempFile(file.getParent(), file.getFileName().toString(), ".tmp");
        } catch (final AccessDeniedException e) {
            Files.write(file, data);
            return;
        }
        try {
            if (!writeCopy(file, temp, data) || !replace(temp, file)) {
                Files.write(file, data);
            }
        } finally {
            temp.toFile().delete(); // nothing to delete after a successful rename
        }
    }

    private static boolean writeCopy(final Path file, final Path temp, final byte[] data) throws IOException {
        try {
            // starts as a copy, which keeps what cannot be set one by one, such as a POSIX ACL
            Files.copy(file, temp, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
        } catch (final AccessDeniedException e) {
            return false; // e.g. a file that can be written but not read
        }
        // flushed before the rename, so that a crash does not leave an empty file
        Files.write(temp, data, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.SYNC);
        return true;
    }

    private static boolean replace(final Path temp, final Path file) {
        try {
            final PosixFileAttributeView view = Files.getFileAttributeView(temp, PosixFileAttributeView.class);
            if (view != null) {
                final PosixFileAttributes attributes = Files.readAttributes(file, PosixFileAttributes.class);
                view.setOwner(attributes.owner());
                view.setGroup(attributes.group());
                view.setPermissions(attributes.permissions());
            }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (final IOException e) {
            // e.g. a mount point, a file open on Windows or an owner that cannot be given to the new file
            return false;
        }
    }

    /**
     * Returns the current properties, reloading them if the file has been updated.
     *
     * @return The current {@link Properties} instance.
     */
    protected Properties getProperties() {
        if (isUpdated()) {
            reloadIfChanged();
        }
        return properties;
    }

    /**
     * Returns the properties to be modified, looking at the file regardless of the check interval. The caller holds the
     * lock until the modification is done, so that a reload cannot drop it.
     */
    private Properties getPropertiesForUpdate() {
        // only before the first of several modifications, so that a reload cannot drop the earlier ones
        if (!modified) {
            reloadIfChanged();
            modified = true;
        }
        return properties;
    }

    private synchronized void reloadIfChanged() {
        if (!isFileChanged()) {
            return; // not changed, or already loaded by another thread
        }
        try {
            load();
        } catch (final IORuntimeException | IllegalArgumentException e) {
            logger.warn("Failed to reload " + propertiesFile + ". The previous values are kept.", e);
        }
    }

    @Override
    public synchronized void clear() {
        getPropertiesForUpdate().clear();
    }

    /**
     * Returns a copy which has the current values, including the ones that are not stored, and uses the same file.
     */
    @Override
    public synchronized Object clone() {
        final Properties current = getProperties();
        final DynamicProperties copy = (DynamicProperties) super.clone();
        copy.properties = (Properties) current.clone();
        return copy;
    }

    @Override
    public boolean contains(final Object value) {
        return getProperties().contains(value);
    }

    @Override
    public boolean containsKey(final Object key) {
        return getProperties().containsKey(key);
    }

    @Override
    public boolean containsValue(final Object value) {
        return getProperties().containsValue(value);
    }

    @Override
    public Enumeration<Object> elements() {
        return getProperties().elements();
    }

    @Override
    public Set<java.util.Map.Entry<Object, Object>> entrySet() {
        return getProperties().entrySet();
    }

    @Override
    public boolean equals(final Object o) {
        return getProperties().equals(o);
    }

    @Override
    public Object get(final Object key) {
        return getProperties().get(key);
    }

    @Override
    public String getProperty(final String key, final String defaultValue) {
        return getProperties().getProperty(key, defaultValue);
    }

    @Override
    public String getProperty(final String key) {
        return getProperties().getProperty(key);
    }

    @Override
    public int hashCode() {
        return getProperties().hashCode();
    }

    @Override
    public boolean isEmpty() {
        return getProperties().isEmpty();
    }

    @Override
    public Enumeration<Object> keys() {
        return getProperties().keys();
    }

    @Override
    public Set<Object> keySet() {
        return getProperties().keySet();
    }

    @Override
    public void list(final PrintStream out) {
        getProperties().list(out);
    }

    @Override
    public void list(final PrintWriter out) {
        getProperties().list(out);
    }

    /**
     * Replaces all values with the ones read from the stream, unlike {@link Properties#load(InputStream)}, which adds
     * them. The file is not written until {@link #store()} is called.
     */
    @Override
    public synchronized void load(final InputStream inStream) throws IOException {
        final Properties prop = new Properties();
        prop.load(inStream);
        lastModified = propertiesFile.lastModified();
        properties = prop;
        modified = true;
    }

    /**
     * Replaces all values with the ones read from the reader, unlike {@link Properties#load(Reader)}, which adds them.
     * The file is not written until {@link #store()} is called.
     */
    @Override
    public synchronized void load(final Reader reader) throws IOException {
        final Properties prop = new Properties();
        prop.load(reader);
        lastModified = propertiesFile.lastModified();
        properties = prop;
        modified = true;
    }

    /**
     * Replaces all values with the ones read from the XML document, unlike {@link Properties#loadFromXML(InputStream)},
     * which adds them. The file is not written until {@link #store()} is called.
     */
    @Override
    public synchronized void loadFromXML(final InputStream in) throws IOException, InvalidPropertiesFormatException {
        final Properties prop = new Properties();
        prop.loadFromXML(in);
        lastModified = propertiesFile.lastModified();
        properties = prop;
        modified = true;
    }

    @Override
    public Enumeration<?> propertyNames() {
        return getProperties().propertyNames();
    }

    @Override
    public synchronized Object put(final Object key, final Object value) {
        return getPropertiesForUpdate().put(key, value);
    }

    @Override
    public synchronized void putAll(final Map<? extends Object, ? extends Object> t) {
        getPropertiesForUpdate().putAll(t);
    }

    @Override
    public synchronized Object remove(final Object key) {
        return getPropertiesForUpdate().remove(key);
    }

    /**
     * Not supported.
     *
     * @deprecated always throws {@link UnsupportedOperationException}; use {@link #store(OutputStream, String)}.
     */
    @Deprecated(since = "0.8.0", forRemoval = false)
    @Override
    public void save(final OutputStream out, final String comments) {
        throw new UnsupportedOperationException("Unsupported operation.");
    }

    /**
     * Sets a value, after loading the file if it has changed. The file is not written until {@link #store()} is called.
     */
    @Override
    public synchronized Object setProperty(final String key, final String value) {
        return getPropertiesForUpdate().setProperty(key, value);
    }

    @Override
    public int size() {
        return getProperties().size();
    }

    @Override
    public void store(final OutputStream out, final String comments) throws IOException {
        getProperties().store(out, comments);
    }

    @Override
    public void store(final Writer writer, final String comments) throws IOException {
        getProperties().store(writer, comments);
    }

    @Override
    public void storeToXML(final OutputStream os, final String comment, final String encoding) throws IOException {
        getProperties().storeToXML(os, comment, encoding);
    }

    @Override
    public void storeToXML(final OutputStream os, final String comment) throws IOException {
        getProperties().storeToXML(os, comment);
    }

    @Override
    public Set<String> stringPropertyNames() {
        return getProperties().stringPropertyNames();
    }

    @Override
    public String toString() {
        return getProperties().toString();
    }

    @Override
    public Collection<Object> values() {
        return getProperties().values();
    }

    @Override
    public Object getOrDefault(final Object key, final Object defaultValue) {
        return getProperties().getOrDefault(key, defaultValue);
    }

    @Override
    public void forEach(final BiConsumer<? super Object, ? super Object> action) {
        getProperties().forEach(action);
    }

    @Override
    public synchronized void replaceAll(final BiFunction<? super Object, ? super Object, ? extends Object> function) {
        getPropertiesForUpdate().replaceAll(function);
    }

    @Override
    public synchronized Object putIfAbsent(final Object key, final Object value) {
        return getPropertiesForUpdate().putIfAbsent(key, value);
    }

    @Override
    public synchronized boolean remove(final Object key, final Object value) {
        return getPropertiesForUpdate().remove(key, value);
    }

    @Override
    public synchronized boolean replace(final Object key, final Object oldValue, final Object newValue) {
        return getPropertiesForUpdate().replace(key, oldValue, newValue);
    }

    @Override
    public synchronized Object replace(final Object key, final Object value) {
        return getPropertiesForUpdate().replace(key, value);
    }

    @Override
    public synchronized Object computeIfAbsent(final Object key, final Function<? super Object, ? extends Object> mappingFunction) {
        return getPropertiesForUpdate().computeIfAbsent(key, mappingFunction);
    }

    @Override
    public synchronized Object computeIfPresent(final Object key,
            final BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
        return getPropertiesForUpdate().computeIfPresent(key, remappingFunction);
    }

    @Override
    public synchronized Object compute(final Object key,
            final BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
        return getPropertiesForUpdate().compute(key, remappingFunction);
    }

    @Override
    public synchronized Object merge(final Object key, final Object value,
            final BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
        return getPropertiesForUpdate().merge(key, value, remappingFunction);
    }

    /**
     * Sets the check interval for file modifications.
     *
     * @param checkInterval
     *            The new check interval in milliseconds.
     */
    public void setCheckInterval(final long checkInterval) {
        this.checkInterval = checkInterval;
    }
}
