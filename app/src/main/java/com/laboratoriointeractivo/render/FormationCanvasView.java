package com.pineroalarconlizardodemian.laboratoriointeractivo.render;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FormationCanvasView extends View {

    public static class AtomNode {
        public final String symbol;
        public final int count;
        public final int color;

        public AtomNode(String symbol, int count, int color) {
            this.symbol = symbol;
            this.count = count;
            this.color = color;
        }
    }

    private final List<AtomNode> nodes = new ArrayList<>();
    private final Paint spherePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint symbolPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint countPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float progress = 0f; // 0.0f al inicio -> 1.0f unido por completo (~3 segundos)

    public FormationCanvasView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initPaints();
    }

    private void initPaints() {
        spherePaint.setStyle(Paint.Style.FILL);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(4f);
        borderPaint.setColor(Color.WHITE);

        symbolPaint.setColor(Color.WHITE);
        symbolPaint.setTextAlign(Paint.Align.CENTER);
        symbolPaint.setFakeBoldText(true);

        countPaint.setColor(Color.LTGRAY);
        countPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setNodes(List<AtomNode> newNodes) {
        nodes.clear();
        nodes.addAll(newNodes);
        progress = 0f;
        invalidate();
    }

    public void setMergeProgress(float value) {
        this.progress = Math.max(0f, Math.min(1f, value));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (nodes.isEmpty()) return;

        float width = getWidth();
        float height = getHeight();
        float centerX = width / 2f;
        float centerY = height / 2f;
        float radius = Math.min(width, height) * 0.085f;
        float orbitRadius = Math.min(width, height) * 0.28f;

        symbolPaint.setTextSize(radius * 0.65f);
        countPaint.setTextSize(radius * 0.52f);

        int n = nodes.size();
        for (int i = 0; i < n; i++) {
            AtomNode node = nodes.get(i);

            float startX;
            float startY;

            if (n == 1) {
                startX = centerX;
                startY = centerY;
            } else if (n == 2) {
                startX = (i == 0) ? centerX - orbitRadius : centerX + orbitRadius;
                startY = centerY;
            } else {
                // 3 = triángulo, 4 = cuadrado, 8 = octágono, y así sucesivamente
                double angle = (2.0 * Math.PI * i / n) - (Math.PI / 2.0);
                startX = centerX + (float) (orbitRadius * Math.cos(angle));
                startY = centerY + (float) (orbitRadius * Math.sin(angle));
            }

            float currentX = startX + (centerX - startX) * progress;
            float currentY = startY + (centerY - startY) * progress;

            spherePaint.setColor(node.color);
            canvas.drawCircle(currentX, currentY, radius, spherePaint);
            canvas.drawCircle(currentX, currentY, radius, borderPaint);

            float textOffset = (symbolPaint.descent() + symbolPaint.ascent()) / 2f;
            canvas.drawText(node.symbol, currentX, currentY - textOffset, symbolPaint);

            // Solo mostrar el numerito debajo de la esfera si está entre 2 y 300,000
            if (node.count >= 2 && node.count <= 300_000) {
                float countY = currentY + radius + (countPaint.getTextSize() * 1.15f);
                canvas.drawText(String.valueOf(node.count), currentX, countY, countPaint);
            }
        }
    }
}
