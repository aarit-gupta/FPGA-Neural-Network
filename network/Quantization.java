package network;
/*
* Author: Aarit Gupta
* Date Created: 12/7/26
* Description: This java class converts the trained floating-point neural network into a 16-bit
* fixed-point model, as preparation for running inference on an FPGA. The main method loads the network
* configuration and saved weights, quantizes the model, and compares fixed-point inference against
* floating-point inference on the MNIST test dataset.
*
* Table of Contents:
* public static void main(String[] args)
* public static void profileWeights()
* public static void profileActivations()
* public static short quantize(double value, int fracBits)
* public static double dequantize(long value, int fracBits)
* public static void quantizeModel()
* public static short requantize(long value, int shift)
* public static short[] runFixedPoint(double[] input)
* public static void testQuantizedModel()
*/
public class Quantization {

   public static final int WEIGHT_FRAC = 14; // number of fraction bits used by the weights

   // number of fraction bits used by the activations of each layer
   public static final int[] ACTIVATION_FRAC = {
         14, 11, 12, 14
   };

   public static final int MIN_INT16 = -32768; // smallest value of a signed 16-bit integer
   public static final int MAX_INT16 = 32767; // largest value of a signed 16-bit integer

   public static short[][][] quantizedWeights; // fixed-point weights between layers
   public static int[][] quantizedBiases; // fixed-point biases, scaled to match the accumulator
   public static short[][] quantizedActivations; // fixed-point layer values

   /*
    * Main function to run the program. Reads config.txt, loads the weights from
    * relu_9705.bin, quantizes the model and tests it on the MNIST test dataset
    *
    * @param args not used
    *
    * @throws Exception if the weights or the MNIST files cannot be loaded
    */
   public static void main(String[] args) throws Exception {
      Network.setConfigFromFile("config.txt");

      Network.isTraining = false;
      Network.weightLoading = 2;
      Network.weightLoadingFileName = "relu_9705.bin";

      Network.allocateArrays();

      if (!Network.loadWeightsFromFile()) {
         throw new IllegalStateException("Failed to load weights");
      } // if (!Network.loadWeightsFromFile())

      quantizeModel();
      testQuantizedModel();

      
   } // public static void main(String[] args) throws Exception

   /*
    * Prints the range of the weights and biases between each pair of layers
    * Used to choose the number of fraction bits. Not called by main
    */
   public static void profileWeights() {

      for (int n = 0; n < Network.outputLayerIndex; n++) {

         double minWeight = Double.POSITIVE_INFINITY;
         double maxWeight = Double.NEGATIVE_INFINITY;

         for (double[] row : Network.weights[n]) {
            for (double w : row) {
               minWeight = Math.min(minWeight, w);
               maxWeight = Math.max(maxWeight, w);
            } // for (double w : row)
         } // for (double[] row : Network.weights[n])

         double minBias = Double.POSITIVE_INFINITY;
         double maxBias = Double.NEGATIVE_INFINITY;

         for (double b : Network.biases[n + 1]) {
            minBias = Math.min(minBias, b);
            maxBias = Math.max(maxBias, b);
         } // for (double b : Network.biases[n + 1])

         System.out.printf(
               "Layer %d -> %d%n", n, n + 1);

         System.out.printf(
               "Weight range: %.8f to %.8f%n",
               minWeight, maxWeight);

         System.out.printf(
               "Bias range: %.8f to %.8f%n%n",
               minBias, maxBias);
      } // for (int n = 0; n < Network.outputLayerIndex; n++)
   } // public static void profileWeights()

   /*
    * Runs the floating-point network on every MNIST training image and prints the
    * range of the values of each layer before and after the activation function
    * Used to choose the number of fraction bits. Not called by main
    *
    * @throws Exception if the training images cannot be loaded
    */
   public static void profileActivations() throws Exception {

      double[][] images = MNISTLoader.loadImages(
            Network.mnistImagesPathTrain);

      int layers = Network.activationLayers;

      double[] minA = new double[layers];
      double[] maxA = new double[layers];

      double[] minTheta = new double[layers];
      double[] maxTheta = new double[layers];

      java.util.Arrays.fill(minA, Double.POSITIVE_INFINITY);
      java.util.Arrays.fill(maxA, Double.NEGATIVE_INFINITY);

      java.util.Arrays.fill(minTheta, Double.POSITIVE_INFINITY);
      java.util.Arrays.fill(maxTheta, Double.NEGATIVE_INFINITY);

      for (double[] image : images) {

         Network.a[0] = image;

         // Profile input layer
         for (double value : image) {
            minA[0] = Math.min(minA[0], value);
            maxA[0] = Math.max(maxA[0], value);
         } // for (double value : image)

         // Forward propagation
         for (int n = 1; n < layers; n++) {

            for (int j = 0; j < Network.layerSizes[n]; j++) {

               double theta = Network.biases[n][j];

               for (int k = 0; k < Network.layerSizes[n - 1]; k++) {

                  theta += Network.a[n - 1][k]
                        * Network.weights[n - 1][k][j];
               } // for (int k = 0; k < Network.layerSizes[n - 1]; k++)

               // Profile preactivation
               minTheta[n] = Math.min(minTheta[n], theta);
               maxTheta[n] = Math.max(maxTheta[n], theta);

               double activation = n == Network.outputLayerIndex
                     ? theta
                     : Network.activationFunction(theta);

               Network.a[n][j] = activation;

               // Profile activation
               minA[n] = Math.min(minA[n], activation);
               maxA[n] = Math.max(maxA[n], activation);
            } // for (int j = 0; j < Network.layerSizes[n]; j++)
         } // for (int n = 1; n < layers; n++)
      } // for (double[] image : images)

      // Print results
      for (int n = 0; n < layers; n++) {

         System.out.println("Layer " + n);

         if (n != 0) {
            System.out.printf(
                  "Preactivation range: %.8f to %.8f%n",
                  minTheta[n], maxTheta[n]);
         } // if (n != 0)

         System.out.printf(
               "Activation range: %.8f to %.8f%n%n",
               minA[n], maxA[n]);
      } // for (int n = 0; n < layers; n++)
   } // public static void profileActivations() throws Exception

   /*
    * Converts a floating-point value to a signed 16-bit fixed-point value,
    * rounding
    * to nearest and saturating if the value is out of range
    *
    * @param value the value to convert
    * 
    * @param fracBits the number of fraction bits
    *
    * @return the fixed-point value
    */
   public static short quantize(double value, int fracBits) {

      long q = Math.round(value * (1L << fracBits));

      q = Math.max(MIN_INT16, Math.min(MAX_INT16, q));

      return (short) q;
   } // public static short quantize(double value, int fracBits)

   /*
    * Converts a fixed-point value back to floating-point
    *
    * @param value the fixed-point value
    * 
    * @param fracBits the number of fraction bits of the value
    *
    * @return the floating-point value
    */
   public static double dequantize(long value, int fracBits) {
      return (double) value / (1L << fracBits);
   } // public static double dequantize(long value, int fracBits)

   /*
    * Allocates the fixed-point arrays and quantizes the weights and biases of the
    * loaded network. Biases are stored as ints using the same scaling as the
    * accumulator so they can be added to it directly
    */
   public static void quantizeModel() {

      int layers = Network.activationLayers;

      quantizedWeights = new short[layers - 1][][];
      quantizedBiases = new int[layers][];
      quantizedActivations = new short[layers][];

      // Allocate activation memory
      for (int n = 0; n < layers; n++) {
         quantizedActivations[n] = new short[Network.layerSizes[n]];
      } // for (int n = 0; n < layers; n++)

      for (int n = 1; n < layers; n++) {

         int inputSize = Network.layerSizes[n - 1];
         int outputSize = Network.layerSizes[n];

         quantizedWeights[n - 1] = new short[inputSize][outputSize];

         quantizedBiases[n] = new int[outputSize];

         // Quantize weights
         for (int k = 0; k < inputSize; k++) {
            for (int j = 0; j < outputSize; j++) {

               quantizedWeights[n - 1][k][j] = quantize(
                     Network.weights[n - 1][k][j],
                     WEIGHT_FRAC);
            } // for (int j = 0; j < outputSize; j++)
         } // for (int k = 0; k < inputSize; k++)

         // Biases use the accumulator's scaling factor
         int biasFrac = ACTIVATION_FRAC[n - 1]
               + WEIGHT_FRAC;

         for (int j = 0; j < outputSize; j++) {

            quantizedBiases[n][j] = Math.toIntExact(
                  Math.round(Network.biases[n][j]
                        * (1L << biasFrac)));
         } // for (int j = 0; j < outputSize; j++)
      } // for (int n = 1; n < layers; n++)
   } // public static void quantizeModel()

   /*
    * Rescales an accumulator value by shifting it, rounding to nearest when
    * shifting right, and saturates the result to the signed 16-bit range
    *
    * @param value the value to rescale
    * 
    * @param shift number of bits to shift right; negative values shift left
    *
    * @return the rescaled 16-bit value
    */
   public static short requantize(long value, int shift) {

      // Round to nearest, ties toward positive infinity
      if (shift > 0) {
         value = (value + (1L << (shift - 1))) >> shift;
      } else if (shift < 0) {
         value <<= -shift;
      } // if (shift > 0)...else

      // Saturate to signed 16-bit range
      value = Math.max(
            MIN_INT16,
            Math.min(MAX_INT16, value));

      return (short) value;
   } // public static short requantize(long value, int shift)

   /*
    * Runs the network once on the given input using only integer arithmetic after
    * the input has been quantized. ReLU is applied to the hidden layers only
    *
    * @param input values of the input layer
    *
    * @return fixed-point values of the output layer
    */
   public static short[] runFixedPoint(double[] input) {

      // Quantize input pixels
      for (int k = 0; k < input.length; k++) {

         quantizedActivations[0][k] = quantize(input[k], ACTIVATION_FRAC[0]);
      } // for (int k = 0; k < input.length; k++)

      // Forward propagation
      for (int n = 1; n < Network.activationLayers; n++) {

         int shift = ACTIVATION_FRAC[n - 1]
               + WEIGHT_FRAC
               - ACTIVATION_FRAC[n];

         for (int j = 0; j < Network.layerSizes[n]; j++) {

            long accumulator = quantizedBiases[n][j];

            // Multiply-accumulate
            for (int k = 0; k < Network.layerSizes[n - 1]; k++) {

               accumulator += (long) quantizedActivations[n - 1][k]
                     * quantizedWeights[n - 1][k][j];
            } // for (int k = 0; k < Network.layerSizes[n - 1]; k++)

            // ReLU for hidden layers only
            if (n != Network.outputLayerIndex) {
               accumulator = Math.max(0L, accumulator);
            } // if (n != Network.outputLayerIndex)

            // Convert accumulator to 16-bit activation
            quantizedActivations[n][j] = requantize(accumulator, shift);
         } // for (int j = 0; j < Network.layerSizes[n]; j++)
      } // for (int n = 1; n < Network.activationLayers; n++)

      return quantizedActivations[Network.outputLayerIndex];
   } // public static short[] runFixedPoint(double[] input)

   /*
    * Runs both the floating-point and fixed-point networks on the MNIST test
    * dataset and prints the accuracy of each, how often their predictions agree
    * and
    * the mean absolute difference between their outputs
    *
    * @throws Exception if the test images or labels cannot be loaded
    */
   public static void testQuantizedModel() throws Exception {

      double[][] images = MNISTLoader.loadImages(
            Network.mnistImagesPathTest);

      double[][] labels = MNISTLoader.loadLabels(
            Network.mnistLabelsPathTest);

      int correctFloat = 0;
      int correctFixed = 0;
      int agreement = 0;

      double totalOutputError = 0.0;

      for (int i = 0; i < images.length; i++) {

         // Floating-point inference
         Network.a[0] = images[i];

         double[] floatOutput = Network.runSingleTimeRunning();

         // Fixed-point inference
         short[] fixedOutput = runFixedPoint(images[i]);

         int actual = 0;
         int predictedFloat = 0;
         int predictedFixed = 0;

         for (int j = 0; j < floatOutput.length; j++) {

            if (labels[i][j] > labels[i][actual])
               actual = j;

            if (floatOutput[j] > floatOutput[predictedFloat])
               predictedFloat = j;

            if (fixedOutput[j] > fixedOutput[predictedFixed])
               predictedFixed = j;

            double reconstructed = dequantize(
                  fixedOutput[j],
                  ACTIVATION_FRAC[Network.outputLayerIndex]);

            totalOutputError += Math.abs(
                  floatOutput[j] - reconstructed);
         } // for (int j = 0; j < floatOutput.length; j++)

         if (predictedFloat == actual)
            correctFloat++;

         if (predictedFixed == actual)
            correctFixed++;

         if (predictedFloat == predictedFixed)
            agreement++;
      } // for (int i = 0; i < images.length; i++)

      System.out.printf("Floating-point accuracy: %.2f%%%n",
            100.0 * correctFloat / images.length);

      System.out.printf("Fixed-point accuracy: %.2f%%%n",
            100.0 * correctFixed / images.length);

      System.out.printf("Prediction agreement: %.2f%%%n",
            100.0 * agreement / images.length);

      System.out.printf("Mean absolute output error: %.8f%n",
            totalOutputError /
                  (images.length *
                        Network.layerSizes[Network.outputLayerIndex]));
   } // public static void testQuantizedModel() throws Exception
} // public class Quantization
