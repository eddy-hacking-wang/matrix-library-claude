package com.eddy;

public class App {
    public static void main(String[] args) {
        Matrix newMatrix = new Matrix(new double[][] {
            {13.1, -14.5, -20.24, -63.86, 34.36},
            {50.57, -20.78, -88.93, 91.75, 39.48},
            {-18.95, 73.91, 99.32, -69.77, -45.32},
            {-58.33, 43.94, 73.83, 1.04, -54.01},
            {16.54, 6.45, -71.67, 73.43, 21.85}
        });

        System.out.println("Determinant: " + newMatrix.determinant());
    }
}
