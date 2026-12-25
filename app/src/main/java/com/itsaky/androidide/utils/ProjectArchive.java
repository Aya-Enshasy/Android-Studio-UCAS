package com.itsaky.androidide.utils;

import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.*;

/** Portable Gradle project archives. No extraction into an existing project. */
public final class ProjectArchive {
    private ProjectArchive() {}
    private static final long LIMIT = 512L * 1024 * 1024;
    private static final int MAX_FILES = 20000;

    private static boolean exclude(String path) {
        String name = path.substring(path.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        if (name.equals("build") && !path.contains("/src/")) return true;
        return name.equals(".git") || name.equals(".gradle") || name.equals(".idea")
            || name.equals(".kotlin") || name.equals(".cxx") || name.startsWith(".env")
            || name.equals("local.properties") || name.equals("google-services.json")
            || name.startsWith("id_rsa") || name.startsWith("id_ed25519")
            || name.matches(".*(credential|password|keystore|signing|secret|service.account|token).*\\.(json|properties|xml|txt)")
            || name.matches(".*\\.(jks|keystore|pem|p12|pfx|key|apk|aab|zip)");
    }

    public static void exportProject(File root, OutputStream destination) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(destination))) {
            add(root, "", zip, new long[]{0,0}, 0);
        }
    }

    private static void add(File dir, String prefix, ZipOutputStream zip, long[] counts, int depth) throws IOException {
        if (depth > 64) throw new IOException("Too many nested folders");
        File[] files = dir.listFiles();
        if (files == null) throw new IOException("Cannot read " + dir.getName());
        for (File f : files) {
            String path = prefix + f.getName();
            if (exclude(path) || Files.isSymbolicLink(f.toPath())) continue;
            if (f.isDirectory()) { add(f, path + "/", zip, counts, depth + 1); continue; }
            if (!f.isFile() || ++counts[0] > MAX_FILES || (counts[1] += f.length()) > LIMIT)
                throw new IOException("Project exceeds archive limits");
            if (f.getName().equalsIgnoreCase("gradle.properties")) {
                Properties props = new Properties();
                try (InputStream input = new FileInputStream(f)) { props.load(input); }
                props.keySet().removeIf(k -> k.toString().toLowerCase(Locale.ROOT)
                    .matches(".*(password|token|secret|credential|signing|key|user|java.home|proxy|sdk.dir|storefile|aapt2).*"));
                zip.putNextEntry(new ZipEntry(path));
                props.store(zip, null);
            } else {
                zip.putNextEntry(new ZipEntry(path));
                try (InputStream input = new FileInputStream(f)) { copy(input, zip, LIMIT); }
            }
            zip.closeEntry();
        }
    }

    private static long copy(InputStream input, OutputStream output, long remaining) throws IOException {
        byte[] buffer = new byte[32768];
        int n;
        while ((n = input.read(buffer)) != -1) {
            if ((remaining -= n) < 0) throw new IOException("Archive exceeds 512 MiB");
            output.write(buffer,0,n);
        }
        return remaining;
    }

    public static File unpack(InputStream source, File projects) throws IOException {
        File stage = Files.createTempDirectory(projects.toPath(), ".ucas-").toFile();
        try {
            String base = stage.getCanonicalPath() + File.separator;
            long remaining = LIMIT;
            int count = 0;
            try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(source))) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    String name = entry.getName();
                    if (++count > MAX_FILES || name.startsWith("/") || name.contains("\\") ||
                        name.contains(":") || name.split("/").length > 65 || name.contains("../"))
                        throw new IOException("Unsafe archive entry");
                    File out = new File(stage, name);
                    if (!out.getCanonicalPath().startsWith(base)) throw new IOException("Invalid path");
                    boolean skip = false;
                    String path = "";
                    for (String part : name.split("/")) {
                        path = path.isEmpty() ? part : path + "/" + part;
                        if (exclude(path)) skip = true;
                    }
                    if (entry.isDirectory() || skip) {
                        remaining = copy(zip, new OutputStream() {
                            public void write(int b) {}
                            public void write(byte[] b,int off,int len) {}
                        }, remaining);
                        continue;
                    }
                    Files.createDirectories(out.getParentFile().toPath());
                    if (!out.createNewFile()) throw new IOException("Duplicate archive entry");
                    try (OutputStream stream = new FileOutputStream(out)) {
                        remaining = copy(zip, stream, remaining);
                    }
                }
            }
            File root = stage;
            File[] children = stage.listFiles();
            if (children != null && children.length == 1 && children[0].isDirectory()) root = children[0];
            if (!new File(root,"settings.gradle").isFile() && !new File(root,"settings.gradle.kts").isFile())
                throw new IOException("Choose a ZIP containing one Gradle project");
            File result = new File(projects, "Imported-" + UUID.randomUUID().toString().substring(0,8));
            Files.move(root.toPath(),result.toPath());
            return result;
        } finally { clearStage(stage); }
    }

    private static void clearStage(File f) {
        File[] children = f.listFiles();
        if (children != null) for (File child : children) clearStage(child);
        f.delete();
    }
}
