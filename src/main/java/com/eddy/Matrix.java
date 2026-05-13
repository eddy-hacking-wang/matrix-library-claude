package com.eddy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Matrix {
    private BigDecimal[][] data;
    private int rows;
    private int cols;

    public Matrix(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.data = new BigDecimal[this.rows][this.cols];
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < this.cols; j++) {
                this.data[i][j] = BigDecimal.ZERO;
            }
        }
    }

    public Matrix(double[][] data) {
        this.rows = data.length;
        this.cols = data[0].length;
        this.data = new BigDecimal[this.rows][this.cols];
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < this.cols; j++) {
                this.data[i][j] = new BigDecimal(String.valueOf(data[i][j]));
            }
        }
    }

    public int getRows() { return this.rows; }
    public int getCols() { return this.cols; }
    public BigDecimal get(int row, int col) { return this.data[row][col]; }

    public Matrix add(Matrix other) {
        if (this.rows != other.rows || this.cols != other.cols) {
            throw new IllegalArgumentException("Incompatible matrix dimensions for addition");
        }
        Matrix result = new Matrix(this.rows, this.cols);
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < this.cols; j++) {
                result.data[i][j] = this.data[i][j].add(other.data[i][j]);
            }
        }
        return result;
    }

    public Matrix multiply(Matrix other) {
        if (this.cols != other.rows) {
            throw new IllegalArgumentException("Incompatible matrix dimensions for multiplication");
        }
        Matrix result = new Matrix(this.rows, other.cols);
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < other.cols; j++) {
                for (int k = 0; k < this.cols; k++) {
                    result.data[i][j] = result.data[i][j].add(this.data[i][k].multiply(other.data[k][j]));
                }
            }
        }
        return result;
    }

    /**
     * Calculates the determinant using cofactor expansion. Result is rounded down to 5 decimal places.
     */
    public BigDecimal determinant() {
        if (this.rows != this.cols) {
            throw new IllegalArgumentException("Determinant requires a square matrix");
        }
        return det(this.data, this.rows).setScale(5, RoundingMode.DOWN);
    }

    private BigDecimal det(BigDecimal[][] m, int n) {
        if (n == 1) return m[0][0];
        if (n == 2) return m[0][0].multiply(m[1][1]).subtract(m[0][1].multiply(m[1][0]));
        BigDecimal result = BigDecimal.ZERO;
        for (int j = 0; j < n; j++) {
            BigDecimal cofactor = m[0][j].multiply(det(minor(m, 0, j, n), n - 1));
            result = (j % 2 == 0) ? result.add(cofactor) : result.subtract(cofactor);
        }
        return result;
    }

    private BigDecimal[][] minor(BigDecimal[][] m, int skipRow, int skipCol, int n) {
        BigDecimal[][] sub = new BigDecimal[n - 1][n - 1];
        int ri = 0;
        for (int i = 0; i < n; i++) {
            if (i == skipRow) continue;
            int ci = 0;
            for (int j = 0; j < n; j++) {
                if (j == skipCol) continue;
                sub[ri][ci++] = m[i][j];
            }
            ri++;
        }
        return sub;
    }

    public Iterator<BigDecimal> rowMajorIterator() {
        return new Iterator<BigDecimal>() {
            int i = 0, j = 0;

            public boolean hasNext() { return i < Matrix.this.rows; }

            public BigDecimal next() {
                if (!hasNext()) throw new NoSuchElementException();
                BigDecimal val = Matrix.this.data[i][j++];
                if (j == Matrix.this.cols) { j = 0; i++; }
                return val;
            }
        };
    }

    public Iterator<BigDecimal> colMajorIterator() {
        return new Iterator<BigDecimal>() {
            int i = 0, j = 0;

            public boolean hasNext() { return j < Matrix.this.cols; }

            public BigDecimal next() {
                if (!hasNext()) throw new NoSuchElementException();
                BigDecimal val = Matrix.this.data[i++][j];
                if (i == Matrix.this.rows) { i = 0; j++; }
                return val;
            }
        };
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Matrix)) return false;
        Matrix other = (Matrix) obj;
        if (this.rows != other.rows || this.cols != other.cols) return false;
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < this.cols; j++) {
                if (this.data[i][j].compareTo(other.data[i][j]) != 0) return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.rows; i++) {
            sb.append("[");
            for (int j = 0; j < this.cols; j++) {
                sb.append(this.data[i][j].toPlainString());
                if (j < this.cols - 1) sb.append(", ");
            }
            sb.append("]");
            if (i < this.rows - 1) sb.append("\n");
        }
        return sb.toString();
    }
}
