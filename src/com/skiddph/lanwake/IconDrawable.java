package com.skiddph.lanwake;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Small line icons drawn in code on a 24x24 grid, so the app needs no image resources. */
final class IconDrawable extends Drawable {

    static final int POWER = 0, PLUS = 1, DESKTOP = 2, TRASH = 3, EDIT = 4, WIFI = 5,
            WIFI_OFF = 6, CHECK = 7, MORE = 8, CLOCK = 9, INFO = 10, ALERT = 11;

    private final int type;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF oval = new RectF();

    IconDrawable(int type, int color) {
        this(type, color, 2f);
    }

    IconDrawable(int type, int color, float strokeWidth) {
        this.type = type;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(strokeWidth);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setColor(color);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(color);
    }

    void setColor(int color) {
        stroke.setColor(color);
        fill.setColor(color);
        invalidateSelf();
    }

    /** Renders the icon to a bitmap (used for the notification icon). */
    static Bitmap bitmap(int type, int color, int sizePx) {
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        IconDrawable d = new IconDrawable(type, color, 2.4f);
        d.setBounds(0, 0, sizePx, sizePx);
        d.draw(new Canvas(bmp));
        return bmp;
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        c.save();
        c.translate(b.left, b.top);
        c.scale(b.width() / 24f, b.height() / 24f);
        path.reset();
        switch (type) {
            case POWER:
                oval.set(4.5f, 5.5f, 19.5f, 20.5f);
                c.drawArc(oval, -55, 290, false, stroke);
                c.drawLine(12, 3, 12, 11.5f, stroke);
                break;
            case PLUS:
                c.drawLine(12, 5, 12, 19, stroke);
                c.drawLine(5, 12, 19, 12, stroke);
                break;
            case DESKTOP:
                oval.set(3, 4, 21, 16);
                c.drawRoundRect(oval, 2.2f, 2.2f, stroke);
                c.drawLine(12, 16, 12, 20, stroke);
                c.drawLine(8, 20, 16, 20, stroke);
                break;
            case TRASH:
                c.drawLine(4, 7, 20, 7, stroke);
                path.moveTo(6, 7);
                path.lineTo(7, 19.5f);
                path.quadTo(7.1f, 21, 8.6f, 21);
                path.lineTo(15.4f, 21);
                path.quadTo(16.9f, 21, 17, 19.5f);
                path.lineTo(18, 7);
                path.moveTo(9, 7);
                path.lineTo(9, 4.8f);
                path.quadTo(9, 4, 9.8f, 4);
                path.lineTo(14.2f, 4);
                path.quadTo(15, 4, 15, 4.8f);
                path.lineTo(15, 7);
                c.drawPath(path, stroke);
                c.drawLine(10, 11, 10, 17, stroke);
                c.drawLine(14, 11, 14, 17, stroke);
                break;
            case EDIT:
                path.moveTo(4, 20);
                path.lineTo(4.4f, 16.2f);
                path.lineTo(15.6f, 5);
                path.quadTo(16.6f, 4, 17.6f, 5);
                path.lineTo(19, 6.4f);
                path.quadTo(20, 7.4f, 19, 8.4f);
                path.lineTo(7.8f, 19.6f);
                path.close();
                c.drawPath(path, stroke);
                c.drawLine(13.5f, 7, 17, 10.5f, stroke);
                break;
            case WIFI:
            case WIFI_OFF:
                drawArcAround(c, 12, 19, 3.8f);
                drawArcAround(c, 12, 19, 8f);
                drawArcAround(c, 12, 19, 12.2f);
                c.drawCircle(12, 19, 1.3f, fill);
                if (type == WIFI_OFF) c.drawLine(4, 4, 20, 20, stroke);
                break;
            case CHECK:
                path.moveTo(5, 12.5f);
                path.lineTo(9.8f, 17.2f);
                path.lineTo(19, 7.2f);
                c.drawPath(path, stroke);
                break;
            case MORE:
                c.drawCircle(12, 5.5f, 1.7f, fill);
                c.drawCircle(12, 12, 1.7f, fill);
                c.drawCircle(12, 18.5f, 1.7f, fill);
                break;
            case CLOCK:
                c.drawCircle(12, 12, 8.5f, stroke);
                path.moveTo(12, 7.5f);
                path.lineTo(12, 12);
                path.lineTo(15, 14);
                c.drawPath(path, stroke);
                break;
            case INFO:
                c.drawCircle(12, 12, 8.5f, stroke);
                c.drawLine(12, 11, 12, 16.5f, stroke);
                c.drawCircle(12, 7.8f, 1.2f, fill);
                break;
            case ALERT:
                path.moveTo(12, 3.8f);
                path.lineTo(21, 19.5f);
                path.lineTo(3, 19.5f);
                path.close();
                c.drawPath(path, stroke);
                c.drawLine(12, 9.5f, 12, 13.8f, stroke);
                c.drawCircle(12, 16.6f, 1.1f, fill);
                break;
        }
        c.restore();
    }

    private void drawArcAround(Canvas c, float cx, float cy, float r) {
        oval.set(cx - r, cy - r, cx + r, cy + r);
        c.drawArc(oval, -135, 90, false, stroke);
    }

    @Override public void setAlpha(int alpha) {
        stroke.setAlpha(alpha);
        fill.setAlpha(alpha);
    }

    @Override public void setColorFilter(ColorFilter cf) {
        stroke.setColorFilter(cf);
        fill.setColorFilter(cf);
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
