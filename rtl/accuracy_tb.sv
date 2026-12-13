`timescale 1ns/1ps

module accuracy_tb;
   localparam NUM_IMAGES = 10000;
   localparam IMAGE_SIZE = 784;

   logic clk = 0;
   always #5 clk = ~clk;

   logic reset;
   logic start;
   logic busy;
   logic done;

   logic [9:0] input_address;
   logic signed [15:0] input_data;
   logic input_write_enable;

   logic [3:0] prediction;

   logic signed [15:0] test_images [0:NUM_IMAGES*IMAGE_SIZE-1];
   logic [3:0] test_labels [0:NUM_IMAGES-1];
   logic [3:0] test_predictions [0:NUM_IMAGES-1];

   int correct = 0;
   int agreements = 0;

   time start_time;
   time end_time;
   
   accelerator dut (
      .clk(clk),
      .reset(reset),
      .start(start),
      .input_address(input_address),
      .input_data(input_data),
      .input_write_enable(input_write_enable),
      .prediction(prediction),
      .busy(busy),
      .done(done)
   );

   initial begin

      $readmemh("model/test_images.hex", test_images);
      $readmemh("model/test_labels.hex", test_labels);
      $readmemh("model/test_predictions.hex", test_predictions);

      reset = 1;
      start = 0;
      input_address = 0;
      input_data = 0;
      input_write_enable = 0;
      #10;
      reset = 0;
      
      @(negedge clk) start_time = $time;

      for (int i = 0; i < NUM_IMAGES; i++) begin
         input_write_enable = 1;
      
         for (int j = 0; j < IMAGE_SIZE; j++) begin
            input_address = j;
            input_data = test_images[i * IMAGE_SIZE + j];
            #10;
         end

         input_write_enable = 0;
         start = 1;

         @(posedge clk);
         @(negedge clk);

         start = 0;
         wait(done == 1);

         if ($isunknown(prediction) ||
            $isunknown(test_labels[i]) ||
            $isunknown(test_predictions[i])) begin
            $fatal(1, "Unknown value on image %0d", i);
         end

         if (prediction == test_labels[i]) begin
            correct++;
         end

         if (prediction == test_predictions[i]) begin
            agreements++;
         end
         else begin
            $display("Mismatch: Image %0d, Java: %0d, RTL: %0d",
                     i, test_predictions[i], prediction);
         end

         $display("Image %0d/%0d | Actual: %0d | Predicted: %0d | Accuracy: %0.2f%% | Agreement: %0.2f%%", i + 1, NUM_IMAGES,    test_labels[i], prediction, 100.0 * correct / (i + 1), 100.0 * agreements / (i + 1));

         @(posedge clk);
         @(negedge clk);
      end

      end_time = $time;

      $display("Total simulated time: %0d ns", end_time - start_time);
      $display("Total clock cycles: %0d", (end_time - start_time) / 10);
      
      $display("Images tested: %0d", NUM_IMAGES);
      $display("Correct: %0d", correct);
      $display("Accuracy: %0.2f%%", 100.0 * correct / NUM_IMAGES);

      $display("Prediction agreement: %0.2f%%", 100.0 * agreements / NUM_IMAGES);

      if (agreements != NUM_IMAGES) begin
         $fatal(1, "Hardware verification failed");
      end

      $finish;
   end

   initial begin
      #(64'd2_000_000  * NUM_IMAGES);
      $fatal(1, "Accelerator timed out");
   end

endmodule

