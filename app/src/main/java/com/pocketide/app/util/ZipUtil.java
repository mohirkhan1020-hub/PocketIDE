package com.pocketide.app.util;

import java.io.*;
import java.util.zip.*;

public class ZipUtil {
    public static void unzip(File zipFile, File targetDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
            ZipEntry entry;
            byte[] buffer = new byte[8192];
            while ((entry = zis.getNextEntry()) != null) {
                File out = new File(targetDir, entry.getName());
                if (!out.getCanonicalPath().startsWith(targetDir.getCanonicalPath())) continue;
                if (entry.isDirectory()) {
                    out.mkdirs();
                } else {
                    if (out.getParentFile() != null) out.getParentFile().mkdirs();
                    try (FileOutputStream fos = new FileOutputStream(out)) {
                        int count;
                        while ((count = zis.read(buffer)) != -1) fos.write(buffer, 0, count);
                    }
                }
            }
        }
    }

    public static void zipDirectory(File sourceDir, File zipOut) throws IOException {
        if (zipOut.getParentFile() != null) zipOut.getParentFile().mkdirs();
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipOut)))) {
            zipRec(sourceDir, sourceDir, zos);
        }
    }

    private static void zipRec(File root, File curr, ZipOutputStream zos) throws IOException {
        File[] files = curr.listFiles();
        if (files == null) return;
        byte[] buf = new byte[8192];
        for (File f : files) {
            if (f.isDirectory()) {
                zipRec(root, f, zos);
            } else {
                String rel = root.toURI().relativize(f.toURI()).getPath();
                zos.putNextEntry(new ZipEntry(rel));
                try (FileInputStream fis = new FileInputStream(f)) {
                    int len;
                    while ((len = fis.read(buf)) > 0) zos.write(buf, 0, len);
                }
                zos.closeEntry();
            }
        }
    }
}
