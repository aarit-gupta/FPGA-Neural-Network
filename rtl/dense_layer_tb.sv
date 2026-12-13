`timescale 1ns/1ps

module dense_layer_tb;

   localparam NUM_INPUTS = 32;
   localparam NUM_OUTPUTS = 10;

   logic clk = 0;
   logic reset;
   logic start;
   logic done;

   always #5 clk = ~clk;

   logic [$clog2(NUM_INPUTS)-1:0] input_address;
   logic signed [15:0] input_data;

   logic [$clog2(NUM_OUTPUTS)-1:0] output_address;
   logic signed [15:0] output_data;
   logic output_write_enable;

   logic [$clog2(NUM_INPUTS)-1:0] tb_input_address;
   logic signed [15:0] tb_write_data;
   logic tb_write_enable;

   logic [$clog2(NUM_OUTPUTS)-1:0] tb_output_address;
   logic signed [15:0] tb_output_data;

   logic running;

   logic [$clog2(NUM_INPUTS)-1:0] input_ram_address;
   assign input_ram_address = running ? input_address : tb_input_address;

   logic [$clog2(NUM_OUTPUTS)-1:0] output_ram_address;
   assign output_ram_address = running ? output_address : tb_output_address;

   logic signed [15:0] test_inputs [0:NUM_INPUTS-1];
   logic signed [15:0] expected_outputs [0:NUM_OUTPUTS-1];

   int errors = 0;

   ram #(
      .WIDTH(16),
      .DEPTH(NUM_INPUTS)
   ) input_ram (
      .clk(clk),
      .write_enable(tb_write_enable && !running),
      .address(input_ram_address),
      .write_data(tb_write_data),
      .data(input_data)
   );

   dense_layer #(
      .NUM_INPUTS(NUM_INPUTS),
      .NUM_OUTPUTS(NUM_OUTPUTS),
      .SHIFT(12),
      .RELU(0),
      .WEIGHT_FILE("model/weights_l3.hex"),
      .BIAS_FILE("model/biases_l3.hex")
   ) dut (
      .clk(clk),
      .reset(reset),
      .start(start),
      .input_address(input_address),
      .input_data(input_data),
      .output_address(output_address),
      .output_data(output_data),
      .output_write_enable(output_write_enable),
      .done(done)
   );

   ram #(
      .WIDTH(16),
      .DEPTH(NUM_OUTPUTS)
   ) output_ram (
      .clk(clk),
      .write_enable(output_write_enable && running),
      .address(output_ram_address),
      .write_data(output_data),
      .data(tb_output_data)
   );

   initial begin
      $dumpfile("rtl/dense_layer.vcd");
      $dumpvars(0, dense_layer_tb);

      $readmemh("model/expected_l2.hex", test_inputs);
      $readmemh("model/expected_l3.hex", expected_outputs);

      reset = 1;
      start = 0;
      running = 0;
      tb_write_enable = 0;
      tb_input_address = 0;
      tb_write_data = 0;
      tb_output_address = 0;
      #10;

      reset = 0;
      tb_write_enable = 1;

      for (int i = 0; i < NUM_INPUTS; i++) begin
         tb_input_address = i;
         tb_write_data = test_inputs[i];
         #10;
      end

      tb_write_enable = 0;

      running = 1;
      start = 1;
      #10;
      start = 0;

      wait(done == 1);

      @(negedge clk);
      running = 0;

      for (int i = 0; i < NUM_OUTPUTS; i++) begin
         tb_output_address = i;
         #10;

         if ($isunknown(expected_outputs[i]) || tb_output_data !== expected_outputs[i]) begin
            errors++;
            $display("FAIL: Neuron %0d, Expected: %0d, Actual: %0d", i, expected_outputs[i], tb_output_data);
         end
         else begin
            $display("PASS: Neuron %0d, Activation: %0d", i, tb_output_data);
         end
      end

      $display("Matched: %0d/%0d", NUM_OUTPUTS - errors, NUM_OUTPUTS);

      if (errors != 0) begin
         $fatal(1, "Layer verification failed");
      end

      $finish;
   end
   
   initial begin
      #2_000_000;
      $fatal(1, "Dense layer timed out");
   end
endmodule
