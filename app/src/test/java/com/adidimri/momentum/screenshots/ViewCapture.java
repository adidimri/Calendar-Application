package com.adidimri.momentum.screenshots;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Renders views to PNG files. Under Robolectric's NATIVE graphics mode this produces real
 * pixels from the real layout, fonts and drawables, without an emulator.
 */
final class ViewCapture {

    /** Files are only written when Gradle is run with {@code -PrecordScreenshots}. */
    private static final boolean RECORD = Boolean.getBoolean("screenshots.record");

    private ViewCapture() {
    }

    static Bitmap render(View view) {
        if (view.getWidth() == 0 || view.getHeight() == 0) {
            throw new AssertionError("View has not been laid out: " + view);
        }
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(bitmap));
        return bitmap;
    }

    /** Draws a dialog centered over the screen behind it, with the usual dim. */
    static Bitmap renderWithDialog(View screen, Dialog dialog) {
        Bitmap bitmap = render(screen);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(0x99000000);
        View dialogView = dialog.getWindow().getDecorView();
        Bitmap dialogBitmap = render(dialogView);
        canvas.drawBitmap(dialogBitmap,
                (bitmap.getWidth() - dialogBitmap.getWidth()) / 2f,
                (bitmap.getHeight() - dialogBitmap.getHeight()) / 2f,
                null);
        return bitmap;
    }

    static void save(Bitmap bitmap, String path) {
        if (!RECORD) {
            return;
        }
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new AssertionError("Could not create " + parent);
        }
        try (OutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (IOException e) {
            throw new AssertionError("Could not write " + file, e);
        }
    }
}
