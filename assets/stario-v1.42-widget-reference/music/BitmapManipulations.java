package com.stario.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ScaleDrawable;

/* loaded from: classes.dex */
public class BitmapManipulations {
    public static final int CUSTOM_ICON = 50331648;

    public static AdaptiveIconDrawable addBackground(ApplicationInfo applicationInfo, PackageManager packageManager) {
        Drawable loadIcon = applicationInfo.loadIcon(packageManager);
        if (loadIcon instanceof AdaptiveIconDrawable) {
            return (AdaptiveIconDrawable) loadIcon;
        }
        Drawable icon = getIcon(applicationInfo, packageManager);
        if (icon != null) {
            loadIcon = icon;
        }
        if ((loadIcon instanceof BitmapDrawable) && !checkIfCanBeConverted(((BitmapDrawable) loadIcon).getBitmap())) {
            ScaleDrawable scaleDrawable = new ScaleDrawable(loadIcon, 17, 1.0f, 1.0f);
            scaleDrawable.setLevel(5000);
            return new AdaptiveIconDrawable(new ColorDrawable(-1), scaleDrawable);
        }
        ScaleDrawable scaleDrawable2 = new ScaleDrawable(loadIcon, 17, 1.0f, 1.0f);
        scaleDrawable2.setLevel((int) (calculateMultiplier(loadIcon) * 6600.0f));
        return new AdaptiveIconDrawable(scaleDrawable2, new ColorDrawable(0));
    }

    public static float calculateMultiplier(Drawable drawable) {
        if (!(drawable instanceof BitmapDrawable)) {
            return 1.0f;
        }
        Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
        if (bitmap.getWidth() != bitmap.getHeight()) {
            return 1.0f;
        }
        int width = bitmap.getWidth();
        for (int i = 0; i < width; i += 2) {
            for (int i2 = 0; i2 < width; i2 += 2) {
                if (Color.alpha(bitmap.getPixel(i, i2)) > 220 || Color.alpha(bitmap.getPixel(i, i2)) > 220 || Color.alpha(bitmap.getPixel(i2, i)) > 220 || Color.alpha(bitmap.getPixel(i, (width - i2) - 1)) > 220 || Color.alpha(bitmap.getPixel((width - i) - 1, i2)) > 220) {
                    float f = width;
                    return f / (f - (Math.min(i, i2) * 2.0f));
                }
            }
        }
        return 1.0f;
    }

    private static boolean checkIfCanBeConverted(Bitmap bitmap) {
        if (bitmap.getWidth() != bitmap.getHeight()) {
            return false;
        }
        int width = bitmap.getWidth() / 2;
        int width2 = bitmap.getWidth() / 2;
        int width3 = (int) (bitmap.getWidth() * 0.4f);
        float f = 0.0f;
        while (true) {
            double d = f;
            if (d >= 6.283185307179586d) {
                return true;
            }
            double d2 = width3;
            if (Color.alpha(bitmap.getPixel((int) (width + (Math.cos(d) * d2)), (int) (width2 + (d2 * Math.sin(d))))) < 255) {
                return false;
            }
            f = (float) (d + 0.19634954084936207d);
        }
    }

    public static AdaptiveIconDrawable convertToAdaptive(Drawable drawable, int i, float f) {
        ScaleDrawable scaleDrawable = new ScaleDrawable(drawable, 17, 1.0f, 1.0f);
        scaleDrawable.setLevel((int) (f * 6600.0f));
        return new AdaptiveIconDrawable(new ColorDrawable(i), scaleDrawable);
    }

    public static Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        int intrinsicWidth = drawable.getIntrinsicWidth();
        if (intrinsicWidth <= 0) {
            intrinsicWidth = 1;
        }
        int intrinsicHeight = drawable.getIntrinsicHeight();
        Bitmap createBitmap = Bitmap.createBitmap(intrinsicWidth, intrinsicHeight > 0 ? intrinsicHeight : 1, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return createBitmap;
    }

    public static Bitmap addShadow(Bitmap bitmap, int i, int i2, float f, float f2) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Bitmap createBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ALPHA_8);
        Matrix matrix = new Matrix();
        matrix.setRectToRect(new RectF(0.0f, 0.0f, bitmap.getWidth(), bitmap.getHeight()), new RectF(0.0f, 0.0f, width - f, height - f2), Matrix.ScaleToFit.CENTER);
        Matrix matrix2 = new Matrix(matrix);
        matrix2.postTranslate(f, f2);
        Canvas canvas = new Canvas(createBitmap);
        Paint paint = new Paint(1);
        canvas.drawBitmap(bitmap, matrix, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_OUT));
        canvas.drawBitmap(bitmap, matrix2, paint);
        BlurMaskFilter blurMaskFilter = new BlurMaskFilter(i2, BlurMaskFilter.Blur.NORMAL);
        paint.reset();
        paint.setShadowLayer(5.0f, 0.0f, 0.0f, i);
        paint.setAntiAlias(true);
        paint.setColor(i);
        paint.setMaskFilter(blurMaskFilter);
        paint.setFilterBitmap(true);
        Bitmap createBitmap2 = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas2 = new Canvas(createBitmap2);
        canvas2.drawBitmap(createBitmap, 0.0f, 0.0f, paint);
        canvas2.drawBitmap(bitmap, matrix, null);
        createBitmap.recycle();
        return createBitmap2;
    }

    public static Drawable getIcon(ApplicationInfo applicationInfo, PackageManager packageManager) {
        try {
            Resources resourcesForApplication = packageManager.getResourcesForApplication(applicationInfo);
            XmlResourceParser openXmlResourceParser = resourcesForApplication.getAssets().openXmlResourceParser("AndroidManifest.xml");
            for (int i = -1; i != 1; i = openXmlResourceParser.next()) {
                if (openXmlResourceParser.getEventType() == 2 && openXmlResourceParser.getName().equals("application")) {
                    for (int i2 = 0; i2 < openXmlResourceParser.getAttributeCount(); i2++) {
                        if (openXmlResourceParser.getAttributeName(i2).equals("icon")) {
                            return resourcesForApplication.getDrawable(Integer.parseInt(openXmlResourceParser.getAttributeValue(i2).substring(1)));
                        }
                    }
                }
            }
        } catch (Exception unused) {
        }
        return null;
    }

    public static Drawable createIconDrawable(Intent.ShortcutIconResource shortcutIconResource, Context context) {
        try {
            Resources resourcesForApplication = context.getPackageManager().getResourcesForApplication(shortcutIconResource.packageName);
            if (resourcesForApplication != null) {
                return resourcesForApplication.getDrawable(resourcesForApplication.getIdentifier(shortcutIconResource.resourceName, null, null), context.getTheme());
            }
        } catch (Exception unused) {
        }
        return null;
    }
}
