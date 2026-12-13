`timescale 1ns/1ps

module network_tb;
   logic clk = 0;
   always #5 clk = ~clk;

   logic reset;
   logic start;
   logic busy;
   logic done;

   logic [9:0] input_address;
   logic signed [15:0] input_data;
   logic input_write_enable;

   logic [3:0] output_address;
   logic signed [15:0] output_data;

   logic signed [15:0] test_inputs [0:783];
   logic signed [15:0] expected_outputs [0:9];

   int errors = 0;
   time start_time;
   time end_time;
   
   network dut (
      .clk(clk),
      .reset(reset),
      .start(start),
      .input_address(input_address),
      .input_data(input_data),
      .input_write_enable(input_write_enable),
      .output_address(output_address),
      .output_data(output_data),
      .busy(busy),
      .done(done)
   );

   initial begin
      $dumpfile("rtl/network.vcd");
      $dumpvars(0, network_tb);

      $readmemh("model/test_input.hex", test_inputs);
      $readmemh("model/expected_l3.hex", expected_outputs);

      reset = 1;
      start = 0;
      input_address = 0;
      input_data = 0;
      input_write_enable = 0;
      output_address = 0;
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

      for (int i = 0; i < 10; i++) begin
         output_address = i;
         #10;

         if ($isunknown(expected_outputs[i]) || output_data !== expected_outputs[i]) begin
            errors++;
            $display("FAIL: Neuron %0d, Expected: %0d, Actual: %0d", i, expected_outputs[i], output_data);
         end
         else begin
            $display("PASS: Neuron %0d, Activation: %0d", i, output_data);
         end
      end

      $display("Matched: %0d/10", 10 - errors);

      if (errors != 0) begin
         $fatal(1, "Network verification failed");
      end

      $finish;
   end

   initial begin
      #2_000_000;
      $fatal(1, "Network timed out");
   end

endmodule

