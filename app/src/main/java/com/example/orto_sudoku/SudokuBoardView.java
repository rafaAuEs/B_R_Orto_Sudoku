package com.example.orto_sudoku;

import android.view.View;
import android.graphics.Rect;
import android.graphics.Paint;
import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.Nullable;

public class SudokuBoardView extends View {
    private static final int SIZE = 9;
    private int [][] board = new int[SIZE][SIZE];

    private Paint thinPaint;
    private Paint thickPaint;
    private Paint numberPaint;
    private Paint givenPaint;
    private Paint errorPaint;
    private Paint selectionPaint;
    private Rect textBounds = new Rect();
    private float cellSize;

    // datos de referencia para marcar errores
    private int[][] solution = null;
    private boolean[][] givens = null;

    // control de mostrar errores (por dificultad)
    private boolean showErrors = true;

    // selección
    private int selectedRow = -1;
    private int selectedCol = -1;

    // listener para selección de celdas
    public interface OnCellTouchListener {
        void onCellSelected(int row, int col);
    }
    private OnCellTouchListener cellTouchListener;

    public SudokuBoardView(Context context) {
        super(context);
        init();
    }

    public SudokuBoardView(Context context, @Nullable AttributeSet attrs){
        super(context, attrs);
        init();
    }

    public SudokuBoardView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setBackgroundColor(0xFFFFFFFF);

        // permitir recibir toques
        setClickable(true);
        setFocusable(true);
        setFocusableInTouchMode(true);

        thinPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        thinPaint.setStyle(Paint.Style.STROKE);
        thinPaint.setStrokeWidth(2);
        thinPaint.setColor(0xFF888888);

        thickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        thickPaint.setStyle(Paint.Style.STROKE);
        thickPaint.setStrokeWidth(6);
        thickPaint.setColor(0xFF222222);

        numberPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        numberPaint.setStyle(Paint.Style.FILL);
        numberPaint.setColor(0xFF000000);
        numberPaint.setTextAlign(Paint.Align.CENTER);

        givenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        givenPaint.setStyle(Paint.Style.FILL);
        givenPaint.setColor(0xFF111111);
        givenPaint.setTextAlign(Paint.Align.CENTER);
        givenPaint.setFakeBoldText(true);

        errorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        errorPaint.setStyle(Paint.Style.FILL);
        errorPaint.setColor(0xFFFF0000); // rojo para errores
        errorPaint.setTextAlign(Paint.Align.CENTER);

        selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectionPaint.setStyle(Paint.Style.FILL);
        selectionPaint.setColor(0x223399FF); // azul semi-transparente
    }

    public void setOnCellTouchListener(OnCellTouchListener l) {
        this.cellTouchListener = l;
    }

    public void setPuzzle(int[][] puzzle) {
        if (puzzle == null) return;
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(puzzle[r], 0, board[r], 0, SIZE);
        }
        requestLayout();
        invalidate();
    }

    public void setCellValue(int row, int col, int value) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) return;
        board[row][col] = value;
        invalidate();
    }

    public int getCellValue(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) return 0;
        return board[row][col];
    }

    public void setSolution(int[][] sol) {
        if (sol == null) {
            solution = null;
            invalidate();
            return;
        }
        solution = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) System.arraycopy(sol[r], 0, solution[r], 0, SIZE);
        invalidate();
    }

    public void setGivens(boolean[][] g) {
        if (g == null) {
            givens = null;
            invalidate();
            return;
        }
        givens = new boolean[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) System.arraycopy(g[r], 0, givens[r], 0, SIZE);
        invalidate();
    }

    public void setShowErrors(boolean show) {
        this.showErrors = show;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        int size = Math.min(w, h);
        cellSize = size / (float) SIZE;
        numberPaint.setTextSize(cellSize * 0.65f);
        givenPaint.setTextSize(cellSize * 0.65f);
        errorPaint.setTextSize(cellSize * 0.65f);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        int size = Math.min(w, h);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawCells(canvas);
        drawGrid(canvas);
    }

    private void drawCells(Canvas canvas) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                float left = c * cellSize;
                float top = r * cellSize;

                // dibujar selección detrás del número
                if (r == selectedRow && c == selectedCol) {
                    canvas.drawRect(left, top, left + cellSize, top + cellSize, selectionPaint);
                }

                int value = board[r][c];
                if (value != 0) {
                    float cx = c * cellSize + cellSize / 2f;
                    float cy = r * cellSize + cellSize / 2f;
                    String s = Integer.toString(value);
                    Paint paintToUse = numberPaint;

                    boolean isGiven = (givens != null && givens[r][c]);
                    boolean isError = false;
                    // sólo marcar errores si showErrors==true
                    if (showErrors && !isGiven && solution != null) {
                        int solVal = solution[r][c];
                        if (value != 0 && solVal != 0 && value != solVal) isError = true;
                    }

                    if (isError) paintToUse = errorPaint;
                    else if (isGiven) paintToUse = givenPaint;
                    else paintToUse = numberPaint;

                    paintToUse.getTextBounds(s, 0, s.length(), textBounds);
                    float textY = cy + (textBounds.height() / 2f);
                    canvas.drawText(s, cx, textY, paintToUse);
                }
            }
        }
    }

    private void drawGrid(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();

        for (int i = 0; i <= SIZE; i++) {
            float x = i * cellSize;
            Paint p = (i % 3 == 0) ? thickPaint : thinPaint;
            canvas.drawLine(x, 0, x, h, p);
        }
        for (int i = 0; i <= SIZE; i++) {
            float y = i * cellSize;
            Paint p = (i % 3 == 0) ? thickPaint : thinPaint;
            canvas.drawLine(0, y, w, y, p);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (cellSize <= 0) return super.onTouchEvent(event);

        float x = event.getX();
        float y = event.getY();
        int col = (int) (x / cellSize);
        int row = (int) (y / cellSize);
        if (col < 0) col = 0;
        if (col >= SIZE) col = SIZE - 1;
        if (row < 0) row = 0;
        if (row >= SIZE) row = SIZE - 1;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // marcar selección inmediatamente
                selectedRow = row;
                selectedCol = col;
                invalidate();
                // asegúrate de consumir el evento para recibir ACTION_UP
                return true;

            case MotionEvent.ACTION_UP:
                // confirmar selección y notificar listener
                selectedRow = row;
                selectedCol = col;
                invalidate();

                if (cellTouchListener != null) {
                    cellTouchListener.onCellSelected(row, col);
                }
                performClick();
                return true;

            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
