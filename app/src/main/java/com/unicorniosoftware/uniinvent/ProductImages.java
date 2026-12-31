package com.unicorniosoftware.uniinvent;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

public final class ProductImages {
    public static final String FOLDER = "product_images";
    public static final String COLUMN = "image_path";
    public static final int REQUEST_CAPTURE = 7201;
    public static final int REQUEST_PICK = 7202;
    private static final int MAX_SIDE = 1024;
    private static final int QUALITY = 85;

    private ProductImages() {
    }

    public static File folder(Context context) {
        return folderFor(context, BusinessManager.activeId(context));
    }

    /** Carpeta de imagenes de un negocio concreto (para respaldos de cualquier negocio). */
    public static File folderFor(Context context, String businessId) {
        File dir = new File(context.getFilesDir(), BusinessManager.imagesFolderName(context, businessId));
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private static File backupFolder(Context context) {
        return backupFolderFor(context, BusinessManager.activeId(context));
    }

    private static File backupFolderFor(Context context, String businessId) {
        File dir = new File(context.getFilesDir(), BusinessManager.backupImagesFolderName(context, businessId));
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private static String baseName(String relativePath) {
        if (relativePath == null) return "";
        String name = relativePath.trim();
        if (name.startsWith(FOLDER + "/")) {
            name = name.substring(FOLDER.length() + 1);
        }
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        return name;
    }

    private static File backupOf(Context context, String relativePath) {
        String name = baseName(relativePath);
        if (name.isEmpty()) {
            return null;
        }
        return new File(backupFolder(context), name);
    }

    private static void copyFile(File source, File target) {
        FileInputStream input = null;
        FileOutputStream output = null;
        try {
            input = new FileInputStream(source);
            output = new FileOutputStream(target);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        } catch (Exception ignored) {
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception ignored) {
                }
            }
            if (output != null) {
                try {
                    output.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static void backupFile(Context context, String relativePath, File source) {
        File backup = backupOf(context, relativePath);
        if (backup == null || source == null || !source.exists()) {
            return;
        }
        long limit = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L;
        File[] old = backupFolder(context).listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.isFile() && !f.equals(backup) && f.lastModified() < limit) {
                    f.delete();
                }
            }
        }
        copyFile(source, backup);
    }

    private static File restoreBackup(Context context, String relativePath) {
        File backup = backupOf(context, relativePath);
        if (backup == null || !backup.exists()) {
            return null;
        }
        File target = new File(folder(context), baseName(relativePath));
        copyFile(backup, target);
        if (target.exists() && target.length() > 0) {
            return target;
        }
        return null;
    }

    public static void ensureColumn(Context context) {
        try {
            SQLiteDatabase db = Db.get(context).getWritableDatabase();
            boolean exists = false;
            Cursor cursor = db.rawQuery("PRAGMA table_info(products)", null);
            try {
                int index = cursor.getColumnIndex("name");
                while (cursor.moveToNext()) {
                    if (COLUMN.equalsIgnoreCase(cursor.getString(index))) {
                        exists = true;
                        break;
                    }
                }
            } finally {
                cursor.close();
            }
            if (!exists) {
                db.execSQL("ALTER TABLE products ADD COLUMN image_path TEXT");
            }
        } catch (Exception ignored) {
        }
    }

    public static String pathOf(Context context, long productId) {
        ensureColumn(context);
        Cursor cursor = null;
        try {
            cursor = Db.get(context).getReadableDatabase().rawQuery("SELECT image_path FROM products WHERE id=?", new String[]{String.valueOf(productId)});
            if (cursor.moveToFirst()) {
                String path = cursor.getString(0);
                return path == null ? "" : path;
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return "";
    }

    public static File fileOf(Context context, String relativePath) {
        if (relativePath == null || relativePath.trim().isEmpty()) {
            return null;
        }
        String name = relativePath.trim();
        if (name.startsWith(FOLDER + "/")) {
            name = name.substring(FOLDER.length() + 1);
        }
        File file = new File(folder(context), name);
        if (file.exists()) {
            return file;
        }
        return restoreBackup(context, relativePath);
    }

    public static boolean hasImage(Context context, long productId) {
        return fileOf(context, pathOf(context, productId)) != null;
    }

    public static void setPath(Context context, long productId, String path) {
        ensureColumn(context);
        ContentValues values = new ContentValues();
        values.put(COLUMN, path == null ? "" : path);
        Db.get(context).getWritableDatabase().update("products", values, "id=?", new String[]{String.valueOf(productId)});
    }

    public static void delete(Context context, long productId) {
        String path = pathOf(context, productId);
        File file = fileOf(context, path);
        if (file != null) {
            file.delete();
        }
        File backup = backupOf(context, path);
        if (backup != null && backup.exists()) {
            backup.delete();
        }
        try {
            setPath(context, productId, "");
        } catch (Exception ignored) {
        }
    }

    public static void clearAll(Context context) {
        File[] files = folder(context).listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    file.delete();
                }
            }
        }
        File[] backups = backupFolder(context).listFiles();
        if (backups != null) {
            for (File file : backups) {
                if (file.isFile()) {
                    file.delete();
                }
            }
        }
    }

    public static File newCaptureFile(Context context) {
        return new File(folder(context), "captura_" + System.currentTimeMillis() + ".jpg");
    }

    public static Intent captureIntent(Context context, File output) {
        Uri uri = androidx.core.content.FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", output);
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return intent;
    }

    public static Intent pickIntent() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        return intent;
    }

    public static String saveFromUri(Context context, long productId, Uri uri) {
        InputStream input = null;
        try {
            input = context.getContentResolver().openInputStream(uri);
            if (input == null) {
                return "";
            }
            return save(context, productId, input);
        } catch (Exception e) {
            return "";
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public static String saveFromFile(Context context, long productId, File source) {
        if (source == null || !source.exists()) {
            return "";
        }
        InputStream input = null;
        try {
            input = new FileInputStream(source);
            return save(context, productId, input);
        } catch (Exception e) {
            return "";
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception ignored) {
                }
            }
            source.delete();
        }
    }

    /**
     * Guarda una imagen ya optimizada incluida en los assets (datos de ejemplo).
     * Se copia tal cual para no volver a decodificarla ni recomprimirla.
     */
    public static String saveBundled(Context context, long productId, String assetPath) {
        if (assetPath == null || assetPath.trim().isEmpty()) {
            return "";
        }
        InputStream input = null;
        FileOutputStream output = null;
        try {
            input = context.getAssets().open(assetPath);
            File target = new File(folder(context), "producto_" + productId + ".jpg");
            output = new FileOutputStream(target);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.close();
            output = null;
            if (target.length() <= 0) {
                return "";
            }
            String path = FOLDER + "/" + target.getName();
            backupFile(context, path, target);
            setPath(context, productId, path);
            return path;
        } catch (Exception e) {
            return "";
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception ignored) {
                }
            }
            if (output != null) {
                try {
                    output.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static String save(Context context, long productId, InputStream input) throws Exception {
        byte[] data = readAll(input);
        if (data.length == 0) {
            return "";
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, bounds);
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        if (longest <= 0) {
            return "";
        }
        int sample = 1;
        while (longest / (sample * 2) >= MAX_SIDE) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length, options);
        if (bitmap == null) {
            return "";
        }
        bitmap = scale(bitmap);
        File target = new File(folder(context), "producto_" + productId + ".jpg");
        FileOutputStream output = new FileOutputStream(target);
        try {
            bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, output);
        } finally {
            output.close();
            bitmap.recycle();
        }
        String path = FOLDER + "/" + target.getName();
        backupFile(context, path, target);
        setPath(context, productId, path);
        return path;
    }

    private static byte[] readAll(InputStream input) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    private static Bitmap scale(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int longest = Math.max(width, height);
        if (longest <= MAX_SIDE) {
            return source;
        }
        float ratio = (float) MAX_SIDE / (float) longest;
        int newWidth = Math.max(1, (int) (width * ratio));
        int newHeight = Math.max(1, (int) (height * ratio));
        Bitmap scaled = Bitmap.createScaledBitmap(source, newWidth, newHeight, true);
        if (scaled != source) {
            source.recycle();
        }
        return scaled;
    }

    public static Bitmap load(File file, int target) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int sample = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= target) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean show(Context context, ImageView view, long productId) {
        return show(context, view, pathOf(context, productId));
    }

    public static boolean show(Context context, ImageView view, String path) {
        if (view == null) {
            return false;
        }
        File file = fileOf(context, path);
        if (file == null) {
            view.setVisibility(View.GONE);
            return false;
        }
        File backup = backupOf(context, path);
        if (backup != null && !backup.exists()) {
            backupFile(context, path, file);
        }
        Bitmap bitmap = load(file, 240);
        if (bitmap == null) {
            view.setVisibility(View.GONE);
            return false;
        }
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setImageBitmap(bitmap);
        view.setVisibility(View.VISIBLE);
        return true;
    }
}
