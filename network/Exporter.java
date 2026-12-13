package network;

/*
* Author: Aarit Gupta
* Date Created: 12/7/26
* Description: This java class exports the quantized neural network to hex files. It writes the weights
* and biases of each layer to the model folder, and writes the fixed-point layer values for selected
* MNIST test images to the test_vectors folder as reference values to verify other implementations.
*
* Table of Contents:
* public static void main(String[] args)
* public static void exportWeights()
* public static void exportBiases()
* public static void exportTestVector(int index)
* public static void exportActivations(short[] activations, String file)
*/
import java.io.PrintWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Exporter {

   /*
    * Main function to run the program. Reads config.txt, loads the saved weights,
    * quantizes the model, then exports the weights, biases and the test vectors
    * for
    * the first three MNIST test images
    *
    * @param args not used
    *
    * @throws Exception if the weights cannot be loaded or a file cannot be written
    */
   public static void main(String[] args) throws Exception {

      Network.setConfigFromFile("config.txt");

      Network.isTraining = false;
      Network.weightLoading = 2;
      Network.allocateArrays();

      if (!Network.loadWeightsFromFile()) {
         throw new IllegalStateException("Failed to load weights");
      } // if (!Network.loadWeightsFromFile())

      Quantization.quantizeModel();

      Files.createDirectories(Path.of("model"));

      exportWeights();
      exportBiases();

      exportDataset(10000);
   } // public static void main(String[] args) throws Exception

   /*
    * Writes the quantized weights of each layer to model/weights_l<n>.hex, one
    * 16-bit hex value per line. Values are ordered by destination node, then by
    * source node
    *
    * @throws IOException if a file cannot be written
    */
   public static void exportWeights() throws IOException {

      for (int n = 1; n < Network.activationLayers; n++) {

         String filename = "model/weights_l" + n + ".hex";

         try (PrintWriter out = new PrintWriter(filename)) {

            for (int j = 0; j < Network.layerSizes[n]; j++) {

               for (int k = 0; k < Network.layerSizes[n - 1]; k++) {

                  short weight = Quantization.quantizedWeights[n - 1][k][j];

                  out.printf("%04X%n", weight & 0xFFFF);
               } // for (int k = 0; k < Network.layerSizes[n - 1]; k++)
            } // for (int j = 0; j < Network.layerSizes[n]; j++)
         } // try (PrintWriter out = new PrintWriter(filename))

         System.out.println("Exported " + filename);
      } // for (int n = 1; n < Network.activationLayers; n++)
   } // public static void exportWeights() throws IOException

   /*
    * Writes the quantized biases of each layer to model/biases_l<n>.hex, one
    * 32-bit
    * hex value per line
    *
    * @throws IOException if a file cannot be written
    */
   public static void exportBiases() throws IOException {

      for (int n = 1; n < Network.activationLayers; n++) {

         String filename = "model/biases_l" + n + ".hex";

         try (PrintWriter out = new PrintWriter(filename)) {

            for (int j = 0; j < Network.layerSizes[n]; j++) {

               int bias = Quantization.quantizedBiases[n][j];

               out.printf("%08X%n", bias);
            } // for (int j = 0; j < Network.layerSizes[n]; j++)
         } // try (PrintWriter out = new PrintWriter(filename))

         System.out.println("Exported " + filename);
      } // for (int n = 1; n < Network.activationLayers; n++)
   } // public static void exportBiases() throws IOException

   /*
    * Runs the fixed-point network on one MNIST test image and writes the values of
    * every layer as 16-bit hex to test_vectors/test_<index>/, along with the
    * actual
    * and predicted digits in result.txt
    *
    * @param index index of the image in the MNIST test dataset
    *
    * @throws Exception if the dataset cannot be loaded or a file cannot be written
    */
   public static void exportTestVector(int index)
         throws Exception {

      double[][] images = MNISTLoader.loadImages(
            Network.mnistImagesPathTest);

      double[][] labels = MNISTLoader.loadLabels(
            Network.mnistLabelsPathTest);

      short[] output = Quantization.runFixedPoint(
            images[index]);

      String folder = "test_vectors/test_" + index;

      Files.createDirectories(Path.of(folder));

      for (int n = 0; n < Network.activationLayers; n++) {

         String filename = n == 0
               ? folder + "/input.hex"
               : folder + "/layer" + n + ".hex";

         try (PrintWriter out = new PrintWriter(filename)) {

            for (short value : Quantization.quantizedActivations[n]) {

               out.printf("%04X%n", value & 0xFFFF);
            } // for (short value : Quantization.quantizedActivations[n])
         } // try (PrintWriter out = new PrintWriter(filename))
      } // for (int n = 0; n < Network.activationLayers; n++)

      int predicted = 0;
      int actual = 0;

      for (int j = 1; j < output.length; j++) {

         if (output[j] > output[predicted])
            predicted = j;

         if (labels[index][j] > labels[index][actual])
            actual = j;
      } // for (int j = 1; j < output.length; j++)

      System.out.println("Test vector: " + index);
      System.out.println("Actual digit: " + actual);
      System.out.println("Predicted digit: " + predicted);

      try (PrintWriter out = new PrintWriter(folder + "/result.txt")) {

         out.println("Actual: " + actual);
         out.println("Predicted: " + predicted);
      } // try (PrintWriter out = new PrintWriter(folder + "/result.txt"))
   } // public static void exportTestVector(int index) throws Exception

   /*
    * Writes the given fixed-point activations to a file, one 16-bit hex value per
    * line
    *
    * @param activations fixed-point activation values to write
    *
    * @param file path of the output file
    *
    * @throws IOException if the file cannot be written
    */
   public static void exportActivations(short[] activations, String file)
         throws IOException {

      try (PrintWriter writer = new PrintWriter(file)) {

         for (short activation : activations) {

            writer.printf("%04X%n", activation & 0xFFFF);
         } // for (short activation : activations)
      } // try (PrintWriter writer = new PrintWriter(file))
   } // public static void exportActivations(short[] activations, String file) throws
     // IOException

   public static void exportDataset(int count) throws Exception {

      double[][] testImages = MNISTLoader.loadImages(
            Network.mnistImagesPathTest);

      double[][] testLabels = MNISTLoader.loadLabels(
            Network.mnistLabelsPathTest);

      if (count < 1 || count > testImages.length) {
         throw new IllegalArgumentException("Invalid image count");
      }

      try (
            PrintWriter images = new PrintWriter("model/test_images.hex");
            PrintWriter labels = new PrintWriter("model/test_labels.hex");
            PrintWriter predictions = new PrintWriter("model/test_predictions.hex")) {

         for (int i = 0; i < count; i++) {

            // Run fixed-point inference
            short[] output = Quantization.runFixedPoint(testImages[i]);

            // Export input activations
            for (short activation : Quantization.quantizedActivations[0]) {
               images.printf("%04X%n", activation & 0xFFFF);
            }

            // Calculate actual and predicted digits
            int predicted = 0;
            int actual = 0;

            for (int j = 1; j < output.length; j++) {

               if (output[j] > output[predicted])
                  predicted = j;

               if (testLabels[i][j] > testLabels[i][actual])
                  actual = j;
            }

            // Export digits
            labels.printf("%X%n", actual);
            predictions.printf("%X%n", predicted);
         }
      }

      System.out.println("Exported " + count + " test images");
   }
} // public class Exporter