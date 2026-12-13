package network;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

/*
* Author: Aarit Gupta
* Date Created: 12/7/26
* Description: This java class constructs an n-layer structured neural network. The main method sets up, 
* allocates memory for, and executes the run method. The outcome of the run method is dependent of the values defined in the
* configuration file. This project is capable of training the network using back propagation or running the network
* given fixed or random weights and saving and loading weights to and from a binary file.
* 
* Table of Contents:
* public static void setConfigFromFile(String fileName)
* public static Map<String, String> readConfigFile(String fileName)
* public static void echoConfig()
* public static void allocateArrays()
* public static boolean populateArrays()
* public static boolean setTruthTableInputs()
* public static boolean setTruthTableInputsFromFolder(String folderPath)
* public static boolean setTruthTableInputsFromFile(String fileName)
* public static boolean setTruthTableOutputs()
* public static boolean setTruthTableOutputsFromFolder(String folderPath)
* public static boolean setTruthTableOutputsFromFile(String fileName)
* public static boolean setInputs(String fileName)
* public static boolean populateWeights()
* public static void setManualWeights()
* public static void randomizeWeights()
* public static double randomNumber(double low, double high)
* public static boolean loadWeightsFromFile()
* public static void saveWeightsToFile()
* public static void printWeights()
* public static double runSingleTimeTraining(double[] targets)
* public static double[] runSingleTimeRunning()
* public static void printLayerValues()
* public static double activationFunction(double x)
* public static double activationFunctionDerivative(double x)
* public static double sigmoid(double x)
* public static double tanh(double x)
* public static double relu(double x)
* public static double sigmoidDerivative(double x)
* public static double tanhDerivative(double x)
* public static double reluDerivative(double x)
* public static double calculateError(double[] targets)
* public static double runWithTruthTable()
* public static void testMNIST() throws IOException
* public static void updateWeights()
* public static void trainNetwork() 
* public static void reportTrainingResults()
* public static void startTimer()
* public static long stopTimer()
* public static void run()
* public static void main(String[] args)
*/
public class Network {
   public static int activationLayers; // total number of layers

   public static int[] layerSizes; // array holding the number of nodes in each layer
   public static int maxLayerSize; // maximum number of nodes in any layer

   public static int inputLayerIndex; // index of input layer in arrays
   public static int firstHiddenLayerIndex; // index of first hidden layer in arrays
   public static int lastHiddenLayerIndex; // index of last hidden layer in arrays
   public static int outputLayerIndex; // index of output layer in arrays

   public static boolean isTraining; // true when training, false when running

   public static double[][] a; // layer values
   public static double[][] Θ; // layer values before activation function

   public static double[][][] weights; // weights between layers
   public static double[][] biases; // biases for each layer

   public static double λ; // (lambda) learning rate for training

   public static double errorThreshold; // error threshold for stopping training

   public static int keepAlive; // number of iterations between status updates

   public static int maxIterations; // maximum number of iterations for training

   public static int weightLoading; // how the starting weights are loaded 0: manual, 1: random, 2: file

   public static double minWeight; // minimum weight value when using random weights
   public static double maxWeight; // maximum weight value when using random weights
   public static long randomSeed; // seed for random number generator

   public static boolean runAfterTraining; // runs against truth table after training completes if true

   public static int numberOfTestCases; // length of truth table (i.e. number of test cases)

   public static double[][] inputsTable; // truth table inputs in binary order

   public static double[][] targets; // stores correct outputs for truth table

   public static boolean runWithTable; // runs with truth table instead of fixed inputs

   public static double[] inputs; // user provided inputs to run with in run mode

   public static boolean printWeights; // true: print weights after running

   public static String weightLoadingFileName; // file name of file to load weights from

   public static String weightSavingFileName; // file name of file to save weights to

   public static double[][] ψ; // (psi) abstract value; see reference sheet

   public static int iteration; // current number of training iterations
   public static double avgError; // current average error during training

   public static boolean saveWeights; // true: save weights after training

   public static Instant startTime; // time at start of training or running
   public static Instant endTime; // time at end of training or running

   public static String configPath = "config.txt"; // path to configuration file
   public static String tableOutPath; // path to truth table outputs file
   public static String tableInPath; // path to truth table inputs file
   public static String inputsPath; // path to inputs file when running

   public static String inputsFolder; // folder containing input binary files
   public static String outputsFolder; // folder containing output binary files
   public static int xStart, xEnd; // x range for file naming (a in a_b.bin)
   public static int yStart, yEnd; // y range for file naming (b in a_b.bin)
   public static boolean readFromFolders; // true: read from folders of binary files

   public static boolean useMNIST; // true: use MNIST dataset for training and testing
   public static String mnistImagesPathTrain; // path to MNIST images file for training
   public static String mnistLabelsPathTrain; // path to MNIST labels file for training
   public static String mnistImagesPathTest; // path to MNIST images file for testing
   public static String mnistLabelsPathTest; // path to MNIST labels file for testing

   public static boolean heWeights; // true: use He initialization for weights, false: random

   /*
    * Configures the network by reading parameters from a configuration file and
    * setting them appropriately
    */
   public static void setConfigFromFile(String fileName) {
      Map<String, String> configMap = readConfigFile(fileName);

      String[] layerSizesInput = configMap.get("layerSizes").split(",");
      activationLayers = layerSizesInput.length;

      layerSizes = new int[layerSizesInput.length];
      for (int i = 0; i < layerSizesInput.length; i++) {
         layerSizes[i] = Integer.parseInt(layerSizesInput[i].trim());
      } // for (int i = 0; i < layerSizesInput.length; i++)

      inputLayerIndex = 0;
      firstHiddenLayerIndex = 1;
      lastHiddenLayerIndex = activationLayers - 2;
      outputLayerIndex = activationLayers - 1;

      maxLayerSize = Arrays.stream(layerSizes).max().getAsInt();

      isTraining = Boolean.parseBoolean(configMap.get("isTraining"));

      λ = Double.parseDouble(configMap.get("lambda"));
      errorThreshold = Double.parseDouble(configMap.get("errorThreshold"));
      maxIterations = Integer.parseInt(configMap.get("maxIterations"));
      keepAlive = Integer.parseInt(configMap.get("keepAlive"));

      runAfterTraining = Boolean.parseBoolean(configMap.get("runAfterTraining"));

      weightLoading = Integer.parseInt(configMap.get("weightLoading"));

      minWeight = Double.parseDouble(configMap.get("minWeight"));
      maxWeight = Double.parseDouble(configMap.get("maxWeight"));
      heWeights = Boolean.parseBoolean(configMap.getOrDefault("heWeights", "false"));
      randomSeed = Long.parseLong(configMap.getOrDefault("randomSeed", "25"));

      runWithTable = Boolean.parseBoolean(configMap.get("runWithTable"));
      printWeights = Boolean.parseBoolean(configMap.get("printWeights"));

      numberOfTestCases = Integer.parseInt(configMap.get("numberOfTestCases"));

      saveWeights = Boolean.parseBoolean(configMap.get("saveWeights"));
      weightLoadingFileName = configMap.get("weightLoadingFileName");
      weightSavingFileName = configMap.get("weightSavingFileName");

      tableOutPath = configMap.get("tableOutPath");
      tableInPath = configMap.get("tableInPath");

      inputsPath = configMap.get("runningInputs");

      // Folder-based input/output reading
      readFromFolders = Boolean.parseBoolean(configMap.getOrDefault("readFromFolders", "false"));
      inputsFolder = configMap.get("inputsFolder");
      outputsFolder = configMap.get("outputsFolder");
      xStart = Integer.parseInt(configMap.getOrDefault("xStart", "1"));
      xEnd = Integer.parseInt(configMap.getOrDefault("xEnd", "5"));
      yStart = Integer.parseInt(configMap.getOrDefault("yStart", "1"));
      yEnd = Integer.parseInt(configMap.getOrDefault("yEnd", "6"));

      // MNIST dataset configuration
      useMNIST = Boolean.parseBoolean(configMap.getOrDefault("useMNIST", "false"));
      mnistImagesPathTrain = configMap.get("mnistImagesPathTrain");
      mnistLabelsPathTrain = configMap.get("mnistLabelsPathTrain");
      mnistImagesPathTest = configMap.get("mnistImagesPathTest");
      mnistLabelsPathTest = configMap.get("mnistLabelsPathTest");
   } // public static void setConfigFromFile(String fileName)

   /*
    * Reads a configuration file and returns a map of key-value pairs
    */
   public static Map<String, String> readConfigFile(String fileName) {
      Map<String, String> configMap = new HashMap<>();

      try (Scanner sc = new Scanner(new File(fileName))) {
         while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();

            if (!line.isEmpty() && !line.startsWith("#")) {
               String[] parts = line.split("=");
               if (parts.length == 2) {
                  String key = parts[0].trim();
                  String value = parts[1].trim();

                  configMap.put(key, value);
               } // if (parts.length == 2)
            } // if (!line.isEmpty() && !line.startsWith("#"))
         } // while (sc.hasNextLine())
      } // try (Scanner sc = new Scanner(new File(fileName)))
      catch (FileNotFoundException e) {
         System.err.println("Configuration file not found: " + fileName);
      } // catch (FileNotFoundException e)

      return configMap;
   } // public static Map<String, String> readConfigFile(String fileName)

   /*
    * Prints the current configuration to the console
    */
   public static void echoConfig() {
      System.out.println("Loaded Configuration " + configPath);
      System.out.println("Time: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
      System.out.println("Network Architecture: " + Arrays.toString(layerSizes));

      switch (weightLoading) {
         case 0 -> System.out.println("Weights loaded manually");
         case 1 -> System.out.println(heWeights
               ? "Weights initialized using He initialization, Seed: " + randomSeed
               : "Weights randomized between " + minWeight + " and " + maxWeight + ", Seed: " + randomSeed);
         case 2 -> System.out.println("Weights loading from file: " + weightLoadingFileName);
      } // switch (weightLoading)

      if (isTraining) {
         System.out.println("Mode: Training");
         System.out.println("λ: " + λ);
         System.out.println("Error Threshold: " + errorThreshold);
         System.out.println("Max iterations: " + maxIterations);

         if (keepAlive != 0)
            System.out.println("Keep alive print interval: " + keepAlive);

         if (useMNIST) {
            System.out.println("Using MNIST dataset for training");
         } else {
            System.out.println("Using truth table for training");
            System.out.println("Cases in truth table: " + numberOfTestCases);
            System.out.println("Truth table inputs file: " + tableInPath);
            System.out.println("Truth table outputs file: " + tableOutPath);
         } // if (useMNIST)...else

         if (saveWeights)
            System.out.println("Saving weights to file: " + weightSavingFileName);

         if (runAfterTraining)
            System.out.println("Running After Training");
      } // if (isTraining)
      else {
         System.out.println("Mode: Running");

         if (useMNIST) {
            System.out.println("Running with MNIST dataset");
            System.out.println("MNIST images file for testing: " + mnistImagesPathTest);
            System.out.println("MNIST labels file for testing: " + mnistLabelsPathTest);
         } // if (useMNIST)
         else if (runWithTable) {
            System.out.println("Running With Truth Table");
            System.out.println("Truth table inputs file: " + tableInPath);
            System.out.println("Truth table outputs file: " + tableOutPath);
         } // if (runWithTable)
         else {
            System.out.println("Running with inputs from file: " + inputsPath);
         } // if (useMNIST)...else
      } // if (isTraining)...else

      if (printWeights)
         System.out.println("Printing weights After Training/Running");

      System.out.println("-------------------------------");
   } // public static void echoConfig()

   /*
    * Initializes the arrays used in the network.
    * Called in the main function before running or training
    */
   public static void allocateArrays() {
      a = new double[activationLayers][];
      for (int n = inputLayerIndex; n < activationLayers; n++) {
         a[n] = new double[layerSizes[n]];
      } // for (int n = inputLayerIndex; n < activationLayers; n++)
      weights = new double[activationLayers - 1][][];
      biases = new double[activationLayers][];

      for (int n = inputLayerIndex; n < outputLayerIndex; n++) {
         weights[n] = new double[layerSizes[n]][layerSizes[n + 1]];
      } // for (int n = inputLayerIndex; n < outputLayerIndex; n++)

      for (int n = firstHiddenLayerIndex; n < activationLayers; n++) {
         biases[n] = new double[layerSizes[n]];
      } // for (int n = firstHiddenLayerIndex; n < activationLayers; n++)

      if (isTraining) {
         Θ = new double[activationLayers][];
         ψ = new double[activationLayers][];
         for (int n = firstHiddenLayerIndex; n < activationLayers; n++) {
            Θ[n] = new double[layerSizes[n]];
            ψ[n] = new double[layerSizes[n]];
         } // for (int n = firstHiddenLayerIndex; n < activationLayers; n++)
      } // if (isTraining)

      inputs = new double[layerSizes[inputLayerIndex]];

      if (!useMNIST && (isTraining || runWithTable)) {
         inputsTable = new double[numberOfTestCases][layerSizes[inputLayerIndex]];
         targets = new double[numberOfTestCases][layerSizes[outputLayerIndex]];
      } // if (!useMNIST && (isTraining || runWithTable))
   } // public static void allocateArrays()

   /*
    * populate values for all arrays including weights
    */
   public static boolean populateArrays() {
      boolean success = true;
      if (useMNIST) {
         if (isTraining) {
            try {
               inputsTable = MNISTLoader.loadImages(mnistImagesPathTrain);

               targets = MNISTLoader.loadLabels(mnistLabelsPathTrain);

               if (inputsTable.length != targets.length)
                  throw new IOException("Dataset size mismatch");

               if (layerSizes[0] != inputsTable[0].length ||
                     layerSizes[outputLayerIndex] != 10)
                  throw new IOException("Invalid network shape");

               numberOfTestCases = inputsTable.length;
            } catch (IOException e) {
               System.err.println(e.getMessage());
               success = false;
            } // catch (IOException e)
         } // if (isTraining)
      } // if (useMNIST)
      else if (isTraining || runWithTable) {
         success &= setTruthTableInputs();
         success &= setTruthTableOutputs();
      } // if (isTraining || runWithTable)
      else {
         success &= setInputs(inputsPath);
      } // if (isTraining || runWithTable)...else

      success &= populateWeights();
      return success;
   } // public static boolean populateArrays()

   /*
    * Sets Truth Table inputs for all cases based on file or folder
    */
   public static boolean setTruthTableInputs() {
      if (readFromFolders)
         return setTruthTableInputsFromFolder(inputsFolder);
      else
         return setTruthTableInputsFromFile(tableInPath);
   } // public static boolean setTruthTableInputs()

   /*
    * Sets truth table inputs from a folder of binary files (a_b.bin format)
    * Files contain doubles read via DataInputStream
    */
   public static boolean setTruthTableInputsFromFolder(String folderPath) {
      boolean success = true;
      int caseIndex = 0;

      for (int x = xStart; x <= xEnd && success; x++) {
         for (int y = yStart; y <= yEnd && success; y++) {
            String fileName = folderPath + x + "_" + y + ".bin";
            try (java.io.DataInputStream in = new java.io.DataInputStream(new java.io.FileInputStream(fileName))) {
               for (int i = 0; i < layerSizes[inputLayerIndex]; i++) {
                  inputsTable[caseIndex][i] = in.readDouble();
               } // for (int i = 0; i < layerSizes[inputLayerIndex]; i++)
               caseIndex++;
            } catch (IOException e) {
               System.err.println("Error reading input file: " + fileName + " - " + e.getMessage());
               success = false;
            } // catch (IOException e)
         } // for (int y = yStart; y <= yEnd && success; y++)
      } // for (int x = xStart; x <= xEnd && success; x++)
      return success;
   } // public static boolean setTruthTableInputsFromFolder(String folderPath)

   /*
    * Sets truth table inputs from a file
    * 
    * @param fileName the name of the file to read inputs from
    */
   public static boolean setTruthTableInputsFromFile(String fileName) {
      boolean success = true;

      try (Scanner sc = new Scanner(new File(fileName))) {
         for (int c = 0; c < numberOfTestCases; c++) {
            for (int i = 0; i < layerSizes[inputLayerIndex]; i++) {
               if (sc.hasNextDouble()) {
                  inputsTable[c][i] = sc.nextDouble();
               } // if (sc.hasNextDouble())
            } // for (int i = 0; i < layerSizes[inputLayerIndex]; i++)
         } // for (int c = 0; c < numberOfTestCases; c++)
      } // try (Scanner sc = new Scanner(new File(fileName)))
      catch (FileNotFoundException e) {
         System.err.println("Truth table input file not found: " + fileName);
         success = false;
      } // catch (FileNotFoundException e)

      return success;
   } // public static boolean setTruthTableInputsFromFile(String fileName)

   /*
    * Sets Truth Table outputs for all cases based on file or folder
    */
   public static boolean setTruthTableOutputs() {
      if (readFromFolders)
         return setTruthTableOutputsFromFolder(outputsFolder);
      else
         return setTruthTableOutputsFromFile(tableOutPath);
   } // public static boolean setTruthTableOutputs()

   /*
    * Sets truth table outputs from a folder of binary files (a_b.bin format)
    * Files contain doubles read via DataInputStream
    */
   public static boolean setTruthTableOutputsFromFolder(String folderPath) {
      boolean success = true;
      int caseIndex = 0;

      for (int x = xStart; x <= xEnd && success; x++) {
         for (int y = yStart; y <= yEnd && success; y++) {
            String fileName = folderPath + x + "_" + y + ".bin";
            try (java.io.DataInputStream in = new java.io.DataInputStream(new java.io.FileInputStream(fileName))) {
               for (int i = 0; i < layerSizes[outputLayerIndex]; i++) {
                  targets[caseIndex][i] = in.readDouble();
               } // for (int i = 0; i < layerSizes[outputLayerIndex]; i++)
                 // System.out.println("Done reading: " + fileName);
               caseIndex++;
            } catch (IOException e) {
               System.err.println("Error reading output file: " + fileName + " - " + e.getMessage());
               success = false;
            } // catch (IOException e)
         } // for (int y = yStart; y <= yEnd && success; y++)
      } // for (int x = xStart; x <= xEnd && success; x++)
      return success;
   } // public static boolean setTruthTableOutputsFromFolder(String folderPath)

   /*
    * Sets truth table outputs from a file
    */
   public static boolean setTruthTableOutputsFromFile(String fileName) {
      boolean success = true;

      try (Scanner sc = new Scanner(new File(fileName))) {
         for (int c = 0; c < numberOfTestCases; c++) {
            for (int i = 0; i < layerSizes[outputLayerIndex]; i++) {
               if (sc.hasNextDouble()) {
                  targets[c][i] = sc.nextDouble();
               } // if (sc.hasNextDouble())
            } // for (int i = 0; i < layerSizes[outputLayerIndex]; i++)
         } // for (int c = 0; c < numberOfTestCases; c++)
      } // try (Scanner sc = new Scanner(new File(fileName)))
      catch (FileNotFoundException e) {
         System.err.println("Truth table output file not found: " + fileName);
         success = false;
      } // catch (FileNotFoundException e)

      return success;
   } // public static boolean setTruthTableOutputsFromFile(String fileName)

   /*
    * Sets inputs from a file
    */
   public static boolean setInputs(String fileName) {
      boolean success = true;

      try (Scanner sc = new Scanner(new File(fileName))) {
         for (int i = 0; i < layerSizes[inputLayerIndex]; i++) {
            if (sc.hasNextDouble()) {
               inputs[i] = sc.nextDouble();
            } // if (sc.hasNextDouble())
         } // for (int i = 0; i < layerSizes[inputLayerIndex]; i++)
      } // try (Scanner sc = new Scanner(new File(fileName)))
      catch (FileNotFoundException e) {
         System.err.println("Inputs file not found: " + fileName);
         success = false;
      } // catch (FileNotFoundException e)

      return success;
   } // public static boolean setInputs(String fileName)

   /*
    * Populates the weight arrays either randomly or manually; dependent on user
    * selected parameters
    */
   public static boolean populateWeights() {
      boolean weightsLoaded = true;
      switch (weightLoading) {
         case 0 -> setManualWeights();
         case 1 -> randomizeWeights();
         case 2 -> weightsLoaded &= loadWeightsFromFile();
      } // switch (weightLoading)
      return weightsLoaded;
   } // public static boolean populateWeights()

   /*
    * Sets weights to predefined values
    */
   public static void setManualWeights() {
      weights[0][0][0] = 0.5;
      weights[0][0][1] = -7.5;
      weights[0][1][0] = -7.5;
      weights[0][1][1] = -0.1;

      weights[1][0][0] = -5.0;
      weights[1][1][0] = -8.0;
   } // public static void setManualWeights()

   /*
    * Populates the weight arrays with random values. If heWeights is true, uses He
    * initialization (normal distribution with standard deviation sqrt(2 / number
    * of
    * nodes in the source layer)); otherwise uses uniform values between minWeight
    * and maxWeight
    */
   public static void randomizeWeights() {
      Random random = new Random(randomSeed);

      for (int n = inputLayerIndex; n < outputLayerIndex; n++) {
         double std = Math.sqrt(2.0 / layerSizes[n]);

         for (int k = 0; k < layerSizes[n]; k++) {
            for (int j = 0; j < layerSizes[n + 1]; j++) {
               weights[n][k][j] = heWeights
                     ? random.nextGaussian() * std
                     : minWeight + random.nextDouble() * (maxWeight - minWeight);
            } // for (int j = 0; j < layerSizes[n + 1]; j++)
         } // for (int k = 0; k < layerSizes[n]; k++)
      } // for (int n = inputLayerIndex; n < outputLayerIndex; n++)
   } // public static void randomizeWeights()

   /*
    * Returns a random double between the low and high parameters
    */
   public static double randomNumber(double low, double high) {
      return low + Math.random() * (high - low);
   } // public static double randomNumber(double low, double high)

   /*
    * Loads weights from a binary file into the weight arrays
    * Checks that network architecture matches before loading
    */
   public static boolean loadWeightsFromFile() {
      boolean success = true;
      try (java.io.DataInputStream dis = new java.io.DataInputStream(
            new java.io.FileInputStream(weightLoadingFileName))) {
         for (int n = 0; n < activationLayers; n++) {
            int fileLayerNodes = dis.readInt();
            if (fileLayerNodes != layerSizes[n]) {

               success = false;
            } // if (fileLayerNodes != layerSizes[n])
         } // for (int n = 0; n < activationLayers; n++)

         if (!success) {
            System.err.println("Error: Network architecture in file does not match current configuration");
            return false;
         } // if (!success)

         for (int n = inputLayerIndex; n < outputLayerIndex; n++) {
            for (int k = 0; k < layerSizes[n]; k++) {
               for (int j = 0; j < layerSizes[n + 1]; j++) {
                  weights[n][k][j] = dis.readDouble();
               } // for (int j = 0; j < layerSizes[n+1]; j++)
            } // for (int k = 0; k < layerSizes[n]; k++)
         } // for (int n = inputLayerIndex; n < outputLayerIndex; n++){

         if (dis.available() > 0) {

            for (int n = firstHiddenLayerIndex; n < activationLayers; n++) {
               for (int j = 0; j < layerSizes[n]; j++) {
                  biases[n][j] = dis.readDouble();
               } // for (int j = 0; j < layerSizes[n]; j++)
            } // for (int n = firstHiddenLayerIndex; n < activationLayers; n++)
         } // if (dis.available() > 0)

         if (success)
            System.out.println("Weights loaded successfully");
      } // try (java.io.DataInputStream dis = new java.io.DataInputStream(new
        // java.io.FileInputStream(weightLoadingFileName)))
      catch (IOException e) {
         System.err.println("Error loading weights from file");
         success = false;
      } // catch (IOException e)

      return success;
   } // public static boolean loadWeightsFromFile()

   /*
    * Saves the current weights to a binary file for later use
    */
   public static void saveWeightsToFile() {
      try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(weightSavingFileName))) {
         for (int n = 0; n < activationLayers; n++) {
            dos.writeInt(layerSizes[n]);
         } // for (int n = 0; n < activationLayers; n++)

         for (int n = inputLayerIndex; n < outputLayerIndex; n++) {
            for (int k = 0; k < layerSizes[n]; k++) {
               for (int j = 0; j < layerSizes[n + 1]; j++) {
                  dos.writeDouble(weights[n][k][j]);
               } // for (int j = 0; j < layerSizes[n+1]; j++)
            } // for (int k = 0; k < layerSizes[n]; k++)
         } // for (int n = inputLayerIndex; n < outputLayerIndex; n++)

         for (int n = firstHiddenLayerIndex; n < activationLayers; n++) {
            for (int j = 0; j < layerSizes[n]; j++) {
               dos.writeDouble(biases[n][j]);
            } // for (int j = 0; j < layerSizes[n]; j++)
         } // for (int n = firstHiddenLayerIndex; n < activationLayers; n++)

         System.out.println("Weights saved successfully");
      } // try (DataOutputStream dos = new DataOutputStream(new
        // FileOutputStream(weightSavingFileName)))
      catch (IOException e) {
         System.err.println("Error saving weights to file");
      } // catch (IOException e)
   } // public static void saveWeightsToFile()

   /*
    * Prints the current weights to the console
    */
   public static void printWeights() {
      for (int n = inputLayerIndex; n < outputLayerIndex; n++) {
         System.out.println("Weights from Layer " + (n + 1) + " to Layer " + (n + 2) + ":");
         for (int m = 0; m < layerSizes[n]; m++) {
            for (int k = 0; k < layerSizes[n + 1]; k++) {
               System.out.println("w" + (m) + (k) + ": " + weights[n][m][k]);
            } // for (int k = 0; k < layerSizes[n+1]; k++)
            System.out.println();
         } // for (int m = 0; m < layerSizes[n]; m++)
      } // for (int n = inputLayerIndex; n < outputLayerIndex; n++)
   } // public static void printWeights()

   /*
    * Runs the network once for training on the inputs already in the input layer
    * Saves theta values and calculates psi for the output layer
    *
    * @param targets expected values of the output layer
    *
    * @return error of the output layer against the targets
    */
   public static double runSingleTimeTraining(double[] targets) {
      double error = 0.0;

      for (int n = firstHiddenLayerIndex; n < outputLayerIndex; n++) {
         for (int j = 0; j < layerSizes[n]; j++) {
            Θ[n][j] = biases[n][j];
            for (int k = 0; k < layerSizes[n - 1]; k++) {
               Θ[n][j] += (a[n - 1][k] * weights[n - 1][k][j]);
            } // for (int k = 0; < layerSizes[n]; k++)

            a[n][j] = activationFunction(Θ[n][j]);
         } // for (int j = 0; j < layerSizes[n+1]; j++)
      } // for (int n = firstHiddenLayerIndex; n < outputLayerIndex; n++)

      int n = outputLayerIndex;
      for (int j = 0; j < layerSizes[n]; j++) {
         double theta = biases[n][j];
         for (int k = 0; k < layerSizes[n - 1]; k++) {
            theta += (a[n - 1][k] * weights[n - 1][k][j]);
         } // for (int k = 0; < layerSizes[n]; k++)

         a[n][j] = theta;

         double ω = (targets[j] - a[n][j]);
         ψ[n][j] = ω;

         error += ω * ω;
      } // for (int j = 0; j < layerSizes[n+1]; j++)

      error *= 0.5;
      return error;
   } // public static double runSingleTimeTraining(double[] targets)

   /*
    * Runs the network once on the inputs already in the input layer
    * Does not save theta values
    *
    * @return values of the output layer
    */
   public static double[] runSingleTimeRunning() {
      for (int n = firstHiddenLayerIndex; n < activationLayers; n++) {
         for (int j = 0; j < layerSizes[n]; j++) {
            double theta = biases[n][j];
            for (int k = 0; k < layerSizes[n - 1]; k++) {
               theta += (a[n - 1][k] * weights[n - 1][k][j]);
            } // for (int k = 0; < layerSizes[n]; k++)

            a[n][j] = n == outputLayerIndex
                  ? theta
                  : activationFunction(theta);
            ;
         } // for (int j = 0; j < layerSizes[n+1]; j++)
      } // for (int n = firstHiddenLayerIndex; n < activationLayers; n++)
      return a[outputLayerIndex];
   } // public static double runSingleTimeRunning()

   /*
    * Prints the current values of each layer to the console
    */
   public static void printLayerValues() {
      for (double[] layer : a) {
         System.out.println(Arrays.toString(layer));
      } // for (double[] layer : a)
   } // public static void printLayerValues()

   /*
    * Returns the output of the activation function with input x
    * Separated to allow easier edits to activation function
    * 
    * @param x the input of the activation function as a double
    */
   public static double activationFunction(double x) {
      return relu(x);
   } // public static double activationFunction(double x)

   /*
    * Returns the output of the activation function derivative with input x
    * Separated to allow easier edits to activation function derivative
    * 
    * @param x the input of the activation function derivative as a double
    */
   public static double activationFunctionDerivative(double x) {
      return reluDerivative(x);
   } // public static double activationFunctionDerivative(double x)

   /*
    * Returns the output of the sigmoid function with input x
    * 
    * @param x the input of the sigmoid function as a double
    */
   public static double sigmoid(double x) {
      return 1.0 / (1.0 + Math.exp(-x));
   } // public static double sigmoid(double x)

   /*
    * Returns the output of the hyperbolic tangent function with input x
    * 
    * @param x the input of the hyperbolic tangent function as a double
    */
   public static double tanh(double x) {
      double epsilon = (x < 0) ? 1.0 : -1.0;
      double epsilonExponent = Math.exp(epsilon * x * 2.0);

      return epsilon * (epsilonExponent - 1.0) / (epsilonExponent + 1.0);
   } // public static double tanh(double x)

   /*
    * Returns the output of the rectified linear unit (ReLU) function with input x
    *
    * @param x the input of the ReLU function as a double
    */
   public static double relu(double x) {
      return x > 0 ? x : 0;
   } // public static double relu(double x)

   /*
    * Returns the output of the sigmoid function derivative with input x
    * 
    * @param x the input of the sigmoid derivative function as a double
    */
   public static double sigmoidDerivative(double x) {
      double sigmoidAtX = sigmoid(x);
      return sigmoidAtX * (1.0 - sigmoidAtX);
   } // public static double sigmoidDerivative(double x)

   /*
    * Returns the output of the hyperbolic tangent function derivative with input x
    * 
    * @param x the input of the hyperbolic tangent derivative function as a double
    */
   public static double tanhDerivative(double x) {
      double tanhAtX = tanh(x);
      return 1.0 - tanhAtX * tanhAtX;
   } // public static double tanhDerivative(double x)

   /*
    * Returns the output of the ReLU function derivative with input x
    * The derivative at 0 is taken to be 0
    *
    * @param x the input of the ReLU derivative function as a double
    */
   public static double reluDerivative(double x) {
      return x > 0 ? 1 : 0;
   } // public static double reluDerivative(double x)

   /*
    * Calculates the error between the target values and the current output layer
    *
    * @param targets expected values of the output layer
    *
    * @return half the sum of the squared differences
    */
   public static double calculateError(double[] targets) {
      double error = 0.0;

      for (int i = 0; i < layerSizes[outputLayerIndex]; i++) {
         error += (targets[i] - a[outputLayerIndex][i]) * (targets[i] - a[outputLayerIndex][i]);
      } // for (int i = 0; i < outputLayerNodes; i++)

      return 0.5 * error;
   } // public static double calculateError(double[] targets)

   /*
    * Runs the network with a truth table and prints the results to the console
    * 
    * @return average error of all test cases in truth table
    */
   public static double runWithTruthTable() {
      double totalError = 0.0;
      for (int c = 0; c < numberOfTestCases; c++) {
         a[inputLayerIndex] = inputsTable[c];
         runSingleTimeRunning();

         double error = calculateError(targets[c]);
         totalError += error;

         System.out.print("Case: " + (c + 1 >= 10 ? "" : "0") + (c + 1) + " Target: "
               + Arrays.toString(targets[c]) + " Output: ");

         for (int i = 0; i < layerSizes[outputLayerIndex]; i++) {
            System.out.printf("%.2f ", a[outputLayerIndex][i]);
         } // for (int i = 0; i < layerSizes[outputLayerIndex]; i++)
         System.out.println(" Error: " + error);
      } // for (int c = 0; c < numberOfTestCases; c++)

      avgError = totalError / (double) numberOfTestCases;

      System.out.print("Average Error: ");
      System.out.printf("%.4g", avgError);
      System.out.println();

      return avgError;
   } // public static double runWithTruthTable()

   /*
    * Runs the network on the MNIST test dataset and prints the average error and
    * accuracy to the console. The predicted digit is the output node with the
    * largest value
    *
    * @throws IOException if the test images or labels cannot be loaded
    */
   public static void testMNIST() throws IOException {
      double[][] testInputs = MNISTLoader.loadImages(mnistImagesPathTest);
      double[][] testTargets = MNISTLoader.loadLabels(mnistLabelsPathTest);

      double totalError = 0.0;
      int correct = 0;

      for (int i = 0; i < testInputs.length; i++) {
         a[inputLayerIndex] = testInputs[i];
         runSingleTimeRunning();
         totalError += calculateError(testTargets[i]);

         int predicted = 0;
         int actual = 0;

         for (int j = 1; j < layerSizes[outputLayerIndex]; j++) {
            if (a[outputLayerIndex][j] > a[outputLayerIndex][predicted])
               predicted = j;

            if (testTargets[i][j] > testTargets[i][actual])
               actual = j;
         } // for (int j = 1; j < layerSizes[outputLayerIndex]; j++)

         if (predicted == actual)
            correct++;
      } // for (int i = 0; i < testInputs.length; i++)

      System.out.println("Average testing error: " + totalError / testInputs.length);
      System.out.printf("Testing accuracy: %.2f%%%n", 100.0 * correct / testInputs.length);
   } // public static void testMNIST() throws IOException

   /*
    * Updates the weights and biases of the network using back propagation
    * Relies on the layer values, theta values and output layer psi values saved by
    * runSingleTimeTraining
    */
   public static void updateWeights() {
      for (int n = lastHiddenLayerIndex; n > firstHiddenLayerIndex; n--) {
         for (int k = 0; k < layerSizes[n]; k++) {
            double Ω = 0.0;
            for (int j = 0; j < layerSizes[n + 1]; j++) {
               Ω += ψ[n + 1][j] * weights[n][k][j];
               weights[n][k][j] += λ * ψ[n + 1][j] * a[n][k];
            } // for (int k = 0; k < layerSizes[n+1]; k++)

            ψ[n][k] = Ω * activationFunctionDerivative(Θ[n][k]);
            biases[n][k] += λ * ψ[n][k];
         } // for (int j = 0; j < layerSizes[n]; j++)
      } // for (int n = lastHiddenLayerIndex; n > firstHiddenLayerIndex; n--)

      int n = firstHiddenLayerIndex;
      for (int k = 0; k < layerSizes[n]; k++) {
         double Ω = 0.0;
         for (int j = 0; j < layerSizes[n + 1]; j++) {
            Ω += ψ[n + 1][j] * weights[n][k][j];
            weights[n][k][j] += λ * ψ[n + 1][j] * a[n][k];
         } // for (int k = 0; k < layerSizes[n+1]; k++)

         ψ[n][k] = Ω * activationFunctionDerivative(Θ[n][k]);
         biases[n][k] += λ * ψ[n][k];

         for (int m = 0; m < layerSizes[n - 1]; m++) {
            weights[n - 1][m][k] += λ * ψ[n][k] * a[n - 1][m];
         } // for (int m = 0; m < layerSizes[n-1]; m++)
      } // for (int k = 0; k < layerSizes[n]; k++)

      for (int j = 0; j < layerSizes[outputLayerIndex]; j++) {
         biases[outputLayerIndex][j] += λ * ψ[outputLayerIndex][j];
      } // for (int j = 0; j < layerSizes[outputLayerIndex]; j++)
   } // public static void updateWeights()

   /*
    * Trains the network using back propagation.
    * Much of this function is managing prints and testing the average error.
    * Updating weights is moved to updateWeights method.
    */
   public static void trainNetwork() {
      iteration = 0;
      avgError = errorThreshold;

      // Initialize shuffled indices
      int[] order = new int[numberOfTestCases];
      Random random = new Random(randomSeed);

      for (int i = 0; i < order.length; i++) {
         order[i] = i;
      }

      while (iteration < maxIterations && avgError >= errorThreshold) {
         iteration++;
         double totalError = 0.0;

         // Shuffle training order
         for (int i = order.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);

            int temp = order[i];
            order[i] = order[j];
            order[j] = temp;
         }

         // Train in shuffled order
         for (int c : order) {
            a[inputLayerIndex] = inputsTable[c];

            double error = runSingleTimeTraining(targets[c]);
            updateWeights();

            totalError += error;
         }

         avgError = totalError / (double) numberOfTestCases;

         if ((keepAlive != 0) && ((iteration % keepAlive) == 0)) {
            System.out.println("Iteration: " + iteration +
                  ", Avg Error: " + avgError + " " +
                  LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("MM-dd HH:mm:ss")));

            if (saveWeights)
               saveWeightsToFile();
         }
      }
   }

   /*
    * Reports the results of training to the console
    */
   public static void reportTrainingResults() {
      if (avgError < errorThreshold) {
         System.out.println("After " + iteration + " iterations:");
         System.out.println("Error Threshold (" + errorThreshold + ") Met. Training Stopped. Avg Error: " + avgError);
      } // if (avgError < errorThreshold)

      if (iteration == maxIterations) {
         System.out.println("Iterations (" + maxIterations + ") Complete. Training Stopped");
      } // if (iteration == maxIterations)
   } // public static void reportTrainingResults()

   /*
    * Starts timer for measuring training or running duration
    */
   public static void startTimer() {
      startTime = Instant.now();
   } // public static void startTimer()

   /*
    * Stops timer for measuring training or running
    * returns duration in milliseconds
    */
   public static long stopTimer() {
      endTime = Instant.now();
      return Duration.between(startTime, endTime).toMillis();
   } // public static long stopTimer()

   /*
    * Manages running versus training. Added to remove if-statements from main
    * method
    */
   public static void run() {
      if (isTraining) {
         startTimer();
         System.out.println("Starting Training...");

         trainNetwork();
         reportTrainingResults();

         System.out.println("Training Duration: " + stopTimer() + " milliseconds");

         if (saveWeights)
            saveWeightsToFile();

         if (runAfterTraining) {
            System.out.println();
            System.out.println("Running After Training...");

            if (useMNIST) {
               try {
                  testMNIST();
               } catch (IOException e) {
                  System.err.println("Error testing MNIST dataset: " + e.getMessage());
               } // catch (IOException e)
            } else if (runWithTable) {
               startTimer();
               runWithTruthTable();
               System.out.println("Running Duration: " + stopTimer() + " milliseconds");
            } // if (runWithTable)
            else {
               startTimer();
               a[inputLayerIndex] = inputs;
               runSingleTimeRunning();

               System.out.println("Running with inputs from file: " + inputsPath);
               System.out.println("Inputs: " + Arrays.toString(inputs));

               System.out.print("Output: ");
               for (int i = 0; i < layerSizes[outputLayerIndex]; i++) {
                  System.out.printf("%.4f ", a[outputLayerIndex][i]);
               } // for (int i = 0; i < layerSizes[outputLayerIndex]; i++)
               System.out.println();

               System.out.println("Running Duration: " + stopTimer() + " milliseconds");
            } // if (runWithTable)...else
         } // if (runAfterTraining)
      } // if (isTraining)
      else {
         System.out.println("-------------------------------");
         System.out.println("Running Without Training...");

         if (useMNIST) {
            try {
               testMNIST();
            } catch (IOException e) {
               System.err.println("Error testing MNIST dataset: " + e.getMessage());
            } // catch (IOException e)
         } else if (runWithTable) {
            startTimer();
            runWithTruthTable();
            System.out.println("Running Duration: " + stopTimer() + " milliseconds");
         } // if (runWithTable)
         else {
            startTimer();
            a[inputLayerIndex] = inputs;
            runSingleTimeRunning();

            System.out.println("Running with inputs from file: " + inputsPath);
            System.out.println("Inputs: " + Arrays.toString(inputs));

            System.out.print("Output: ");
            for (int i = 0; i < layerSizes[outputLayerIndex]; i++) {
               System.out.printf("%.4f ", a[outputLayerIndex][i]);
            } // for (int i = 0; i < layerSizes[outputLayerIndex]; i++)
            System.out.println();

            System.out.println("Running Duration: " + stopTimer() + " milliseconds");
         } // if (runWithTable)...else
      } // if (isTraining)...else

      if (printWeights) {
         printWeights();
      } // if (printWeights)
   } // public static void run()

   /*
    * Main function to run the program. Functionality is dependent on runtime
    * parameters.
    * Sets and prints configuration
    * Initializes arrays and populates weights
    * Either runs or trains dependent on configuration
    * First value of args is the configuration file path
    */
   public static void main(String[] args) {
      if (args.length > 0)
         configPath = args[0];
      setConfigFromFile(configPath);

      echoConfig();
      allocateArrays();
      System.out.println("Arrays allocated successfully");

      if (populateArrays())
         run();
      else
         System.err.println("Error populating arrays. Exiting program.");
   } // public static void main(String[] args)
} // public class Network