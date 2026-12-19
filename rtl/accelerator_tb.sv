`timescale 1ns/1ps

module accelerator_tb;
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

   logic signed [15:0] test_inputs [0:783];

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
      $dumpfile("rtl/accelerator.vcd");
      $dumpvars(0, accelerator_tb);

      $readmemh("model/test_images.hex", test_inputs);

      reset = 1;
      start = 0;
      input_address = 0;
      input_data = 0;
      input_write_enable = 0;
      #10;

      reset = 0;
      input_write_enable = 1;

      for (int i = 0; i < 784; i++) begin
         input_address = i;
         input_data = test_inputs[i];
         #10;
      end

      input_write_enable = 0;
      start = 1;

      @(posedge clk) start_time = $time;

      @(negedge clk) start = 0;

      wait(done == 1);
      end_time = $time;

      $display("Inference latency: %0d ns", end_time - start_time);
      $display("Clock cycles: %0d", (end_time - start_time) / 10);
      
      if (prediction !== 4'd7) begin
         $fatal(1, "FAIL: Expected 7, got %0d", prediction);
      end
      else begin
         $display("Pass: Prediction: %d", prediction);
      end

      $finish;
   end

   initial begin
      #2_000_000;
      $fatal(1, "Accelerator timed out");
   end

endmodule

