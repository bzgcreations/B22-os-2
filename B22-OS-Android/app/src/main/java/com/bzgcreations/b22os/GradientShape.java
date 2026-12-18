package com.bzgcreations.b22os;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Lightweight rounded rectangle drawable used by the launcher surfaces. */
public class GradientShape extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float radius;
    private int strokeColor = 0;
    private float strokeWidth = 0;
    public GradientShape(int color, float radius) { this.radius = radius; paint.setColor(color); }
    public void setStroke(float width, int color) { strokeWidth = width; strokeColor = color; invalidateSelf(); }
    @Override public void draw(Canvas canvas) {
        rect.set(getBounds());
        paint.setStyle(Paint.Style.FILL); canvas.drawRoundRect(rect,radius,radius,paint);
        if(strokeWidth > 0) { paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(strokeWidth); paint.setColor(strokeColor); canvas.drawRoundRect(rect,radius,radius,paint); }
    }
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
}
