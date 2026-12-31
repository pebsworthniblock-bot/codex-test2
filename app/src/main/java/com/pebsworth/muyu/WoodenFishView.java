package com.pebsworth.muyu;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/**
 * 画一只木鱼和一根木棒。点一下：木棒落下敲中木鱼，
 * 木鱼轻轻一震，旁边飘出「功德 +1」。
 */
public class WoodenFishView extends View {

    public interface OnKnockListener {
        void onKnock();
    }

    private OnKnockListener listener;
    private long knockStartMs = -1;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public WoodenFishView(Context context) {
        super(context);
        setContentDescription("木鱼，点击敲击");
        setClickable(true);
    }

    public void setOnKnockListener(OnKnockListener listener) {
        this.listener = listener;
    }

    /** 触发一次敲击动画（声音和计数由 MainActivity 处理）。 */
    public void knock() {
        knockStartMs = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            performClick();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        knock();
        if (listener != null) {
            listener.onKnock();
        }
        return true;
    }

    /** 敲击进度 0~1，超过动画时长返回 -1（静止）。 */
    private float knockProgress() {
        if (knockStartMs < 0) return -1f;
        long elapsed = SystemClock.uptimeMillis() - knockStartMs;
        float duration = 420f;
        if (elapsed >= duration) {
            knockStartMs = -1;
            return -1f;
        }
        postInvalidateOnAnimation();
        return elapsed / duration;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float cx = w * 0.47f;
        float cy = h * 0.56f;
        float r = Math.min(w, h) * 0.34f;

        float progress = knockProgress();
        // 木棒角度：静止时抬起，快速落下敲中，再弹回
        float stickAngle;
        float fishScale = 1f;
        float ripple = -1f;
        float floatUp = -1f;
        if (progress < 0) {
            stickAngle = -32f;
        } else if (progress < 0.28f) {
            float t = progress / 0.28f;
            stickAngle = -32f + 40f * t * t; // 加速落下到 +8°
        } else {
            float t = (progress - 0.28f) / 0.72f;
            stickAngle = 8f - 40f * (1f - (1f - t) * (1f - t)); // 减速弹回
            fishScale = 1f - 0.035f * (float) Math.sin(Math.min(1f, t * 1.6f) * Math.PI);
            ripple = t;
            floatUp = t;
        }

        drawShadow(canvas, cx, cy, r);
        if (ripple >= 0) drawRipple(canvas, cx, cy, r, ripple);

        canvas.save();
        canvas.translate(cx, cy);
        canvas.scale(fishScale, fishScale);
        canvas.translate(-cx, -cy);
        drawFish(canvas, cx, cy, r);
        canvas.restore();

        drawStick(canvas, cx, cy, r, stickAngle);
        if (floatUp >= 0) drawPlusOne(canvas, cx, cy, r, floatUp);
    }

    private void drawShadow(Canvas canvas, float cx, float cy, float r) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(Color.argb(46, 90, 50, 20));
        canvas.drawOval(new RectF(cx - r * 1.05f, cy + r * 0.72f, cx + r * 1.05f, cy + r * 1.02f), paint);
    }

    private void drawRipple(Canvas canvas, float cx, float cy, float r, float t) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3f + 4f * (1f - t));
        paint.setColor(Color.argb((int) (120 * (1f - t)), 180, 110, 50));
        float rr = r * (1.05f + 0.55f * t);
        canvas.drawOval(new RectF(cx - rr, cy - rr * 0.82f, cx + rr, cy + rr * 0.82f), paint);
    }

    private void drawFish(Canvas canvas, float cx, float cy, float r) {
        // 身体：上圆下平的木鱼轮廓
        RectF body = new RectF(cx - r, cy - r * 0.88f, cx + r, cy + r * 0.82f);
        paint.reset();
        paint.setAntiAlias(true);
        paint.setShader(new LinearGradient(
                cx, body.top, cx, body.bottom,
                new int[]{0xFFD99A55, 0xFFB06A32, 0xFF7E4520},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawOval(body, paint);
        paint.setShader(null);

        // 描边
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * 0.035f);
        paint.setColor(0xFF5E3317);
        canvas.drawOval(body, paint);

        // 顶部两个凸起（鱼眼）
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF8A5227);
        canvas.drawCircle(cx - r * 0.34f, cy - r * 0.80f, r * 0.17f, paint);
        canvas.drawCircle(cx + r * 0.34f, cy - r * 0.80f, r * 0.17f, paint);
        paint.setColor(0xFF5E3317);
        canvas.drawCircle(cx - r * 0.34f, cy - r * 0.80f, r * 0.07f, paint);
        canvas.drawCircle(cx + r * 0.34f, cy - r * 0.80f, r * 0.07f, paint);

        // 鱼鳞纹
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * 0.022f);
        paint.setColor(Color.argb(90, 94, 51, 23));
        for (int row = 0; row < 2; row++) {
            float y = cy - r * (0.42f - row * 0.26f);
            for (int i = -2; i <= 2; i++) {
                float x = cx + i * r * 0.34f + (row % 2 == 0 ? 0 : r * 0.17f);
                RectF arc = new RectF(x - r * 0.17f, y - r * 0.17f, x + r * 0.17f, y + r * 0.17f);
                canvas.drawArc(arc, 20f, 140f, false, paint);
            }
        }

        // 木鱼的缝（发声的口）
        Path slit = new Path();
        slit.moveTo(cx - r * 0.78f, cy + r * 0.28f);
        slit.quadTo(cx, cy + r * 0.10f, cx + r * 0.78f, cy + r * 0.28f);
        slit.quadTo(cx, cy + r * 0.46f, cx - r * 0.78f, cy + r * 0.28f);
        slit.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF3E2210);
        canvas.drawPath(slit, paint);

        // 高光
        paint.setColor(Color.argb(70, 255, 240, 210));
        canvas.save();
        canvas.rotate(-24f, cx - r * 0.42f, cy - r * 0.48f);
        canvas.drawOval(new RectF(cx - r * 0.72f, cy - r * 0.62f, cx - r * 0.12f, cy - r * 0.34f), paint);
        canvas.restore();
    }

    private void drawStick(Canvas canvas, float cx, float cy, float r, float angleDeg) {
        // 木棒支点在右上方，棒头敲在木鱼顶部
        float pivotX = cx + r * 1.28f;
        float pivotY = cy - r * 1.30f;
        canvas.save();
        canvas.rotate(angleDeg, pivotX, pivotY);

        // 棒身：从支点斜向木鱼顶部
        float headX = cx + r * 0.30f;
        float headY = cy - r * 0.92f;
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * 0.13f);
        paint.setColor(0xFF6B3E1E);
        canvas.drawLine(pivotX, pivotY, headX, headY, paint);
        paint.setStrokeWidth(r * 0.07f);
        paint.setColor(0xFF96622F);
        canvas.drawLine(pivotX, pivotY - r * 0.02f, headX, headY - r * 0.02f, paint);

        // 棒头（包着软垫的圆头）
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFE8B87A);
        canvas.drawCircle(headX, headY, r * 0.20f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(r * 0.03f);
        paint.setColor(0xFF8A5227);
        canvas.drawCircle(headX, headY, r * 0.20f, paint);

        canvas.restore();
    }

    private void drawPlusOne(Canvas canvas, float cx, float cy, float r, float t) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setFakeBoldText(true);
        paint.setTextSize(r * 0.34f);
        paint.setColor(Color.argb((int) (255 * (1f - t * t)), 166, 84, 20));
        canvas.drawText("功德 +1", cx, cy - r * (1.15f + 0.55f * t), paint);
    }
}
