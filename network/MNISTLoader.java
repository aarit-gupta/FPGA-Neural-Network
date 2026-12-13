package network;
import java.io.*;

/*
* Author: Aarit Gupta
* Date Created: 12/7/26
* Description: This java class loads the MNIST dataset from its IDX binary files into arrays
* that can be used as inputs and targets for the neural network.
*
* Table of Contents:
* public static double[][] loadImages(String fileName)
* public static double[][] loadLabels(String fileName)
*/
public class MNISTLoader {
   /*
    * Loads images from an IDX image file. Each image is flattened into a 1D array
    * with pixel values scaled to the range 0 to 1
    *
    * @param fileName the name of the image file to read
    *
    * @return 2D array indexed by image, then pixel
    *
    * @throws IOException if the file cannot be read or its magic number is wrong
    */
   public static double[][] loadImages(String fileName) throws IOException {
      DataInputStream dis = new DataInputStream(new FileInputStream(fileName));

      int magicNumber = dis.readInt();
      if (magicNumber != 2051) {
         dis.close();
         throw new IOException("Invalid magic number in image file: " + magicNumber);
      } // if (magicNumber != 2051)

      int numImages = dis.readInt();
      int numRows = dis.readInt();
      int numCols = dis.readInt();

      double[][] images = new double[numImages][numRows * numCols];
      for (int i = 0; i < numImages; i++) {
         for (int j = 0; j < numRows * numCols; j++) {
            images[i][j] = dis.readUnsignedByte() / 255.0;
         } // for (int j = 0; j < numRows * numCols; j++)
      } // for (int i = 0; i < numImages; i++)
      dis.close();
      return images;
   } // public static double[][] loadImages(String fileName)

   /*
    * Loads labels from an IDX label file. Each label is converted to a one-hot
    * array of length 10
    *
    * @param fileName the name of the label file to read
    *
    * @return 2D array indexed by label, then digit
    *
    * @throws IOException if the file cannot be read or its magic number is wrong
    */
   public static double[][] loadLabels(String fileName) throws IOException {
      DataInputStream dis = new DataInputStream(new FileInputStream(fileName));

      int magicNumber = dis.readInt();
      if (magicNumber != 2049) {
         dis.close();
         throw new IOException("Invalid magic number in label file: " + magicNumber);
      } // if (magicNumber != 2049)

      int numLabels = dis.readInt();
      double[][] labels = new double[numLabels][10];
      for (int i = 0; i < numLabels; i++) {
         int label = dis.readUnsignedByte();
         labels[i][label] = 1.0;
      } // for (int i = 0; i < numLabels; i++)

      dis.close();
      return labels;
   } // public static double[][] loadLabels(String fileName)
} // public class MNISTLoader
