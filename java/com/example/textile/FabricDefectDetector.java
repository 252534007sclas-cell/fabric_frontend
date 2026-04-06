package com.example.textile;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.Color;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class FabricDefectDetector {

    // ---------------- CONSTANTS ----------------
    private static final String MODEL_NAME = "fabric_defect_model.tflite";
    private static final int IMAGE_SIZE = 224;
    private static final int NUM_CLASSES = 6;
    private static final int FLOAT_SIZE = 4;

    // ⚠️ MUST MATCH TRAINING CLASS ORDER
    private static final String[] LABELS = {
            "defect_free",
            "hole",
            "horizontal",
            "lines",
            "stain",
            "vertical"
    };

    private Interpreter interpreter;
    private ByteBuffer inputBuffer;

    // ---------------- CONSTRUCTOR ----------------
    public FabricDefectDetector(Context context) throws IOException {

        Interpreter.Options options = new Interpreter.Options();
        options.setNumThreads(4);

        interpreter = new Interpreter(loadModelFile(context), options);

        inputBuffer = ByteBuffer.allocateDirect(
                IMAGE_SIZE * IMAGE_SIZE * 3 * FLOAT_SIZE
        );
        inputBuffer.order(ByteOrder.nativeOrder());
    }

    // ---------------- LOAD MODEL ----------------
    private MappedByteBuffer loadModelFile(Context context) throws IOException {

        AssetFileDescriptor fileDescriptor =
                context.getAssets().openFd(MODEL_NAME);

        FileInputStream inputStream =
                new FileInputStream(fileDescriptor.getFileDescriptor());

        FileChannel fileChannel = inputStream.getChannel();

        return fileChannel.map(
                FileChannel.MapMode.READ_ONLY,
                fileDescriptor.getStartOffset(),
                fileDescriptor.getDeclaredLength()
        );
    }

    // ---------------- DETECT DEFECT ----------------
    public Result detect(Bitmap bitmap) {

        Bitmap resizedBitmap =
                Bitmap.createScaledBitmap(bitmap, IMAGE_SIZE, IMAGE_SIZE, true);

        inputBuffer.rewind();

        for (int y = 0; y < IMAGE_SIZE; y++) {
            for (int x = 0; x < IMAGE_SIZE; x++) {
                int pixel = resizedBitmap.getPixel(x, y);

                inputBuffer.putFloat(Color.red(pixel) / 255.0f);
                inputBuffer.putFloat(Color.green(pixel) / 255.0f);
                inputBuffer.putFloat(Color.blue(pixel) / 255.0f);
            }
        }

        float[][] output = new float[1][NUM_CLASSES];
        interpreter.run(inputBuffer, output);

        int maxIndex = 0;
        float maxConfidence = output[0][0];

        for (int i = 1; i < NUM_CLASSES; i++) {
            if (output[0][i] > maxConfidence) {
                maxConfidence = output[0][i];
                maxIndex = i;
            }
        }

        return new Result(
                LABELS[maxIndex],
                maxConfidence * 100f
        );
    }

    // ---------------- RESULT CLASS ----------------
    public static class Result {
        public final String label;
        public final float confidence;

        public Result(String label, float confidence) {
            this.label = label;
            this.confidence = confidence;
        }
    }

    // ---------------- CLEANUP ----------------
    public void close() {
        if (interpreter != null) {
            interpreter.close();
        }
    }
}
