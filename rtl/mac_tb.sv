`timescale 1ns/1ps

module mac_tb;
   logic clk;
   logic reset;
   logic enable;
   logic load_bias;

   logic signed [15:0] activation;
   logic signed [15:0] weight;
   logic signed [31:0] bias;

   logic signed [47:0] result;

   always #5 clk = ~clk;

   mac dut (
      .clk(clk),
      .reset(reset),
      .enable(enable),
      .load_bias(load_bias),
      .activation(activation),
      .weight(weight),
      .bias(bias),
      .result(result)
   );

   initial begin
      $dumpfile("rtl/mac.vcd");
      $dumpvars(0, mac_tb);

      clk = 0;
      reset = 1;
      enable = 0;
      load_bias = 0;
      activation = 0;
      weight = 0;
      bias = 0;
      #10;

      reset = 0;
      bias = -100;
      load_bias = 1;
      #10;
      $display("Bias: %d, Result: %d, Load Bias: %d", bias, result, load_bias);

      load_bias = 0;
      enable = 1;
      activation = 10;
      weight = 5;
      #10;
      $display("Activation: %d, Weight: %d, Result: %d, Enable: %d", activation, weight, result, enable);

      activation = 20;
      weight = -3;
      #10;
      $display("Activation: %d, Weight: %d, Result: %d, Enable: %d", activation, weight, result, enable);

      enable = 0;
      activation = -8;
      weight = -4;
      #10;
      $display("Activation: %d, Weight: %d, Result: %d, Enable: %d", activation, weight, result, enable);

      enable = 1;
      #10;
      $display("Activation: %d, Weight: %d, Result: %d, Enable: %d", activation, weight, result, enable);

      $finish;
   end
endmodule
