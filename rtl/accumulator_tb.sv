`timescale 1ns/1ps

module accumulator_tb;

   logic clk = 0;
   logic reset;
   logic enable;

   logic signed [31:0] value;
   logic signed [47:0] sum;

   accumulator dut (
      .clk(clk),
      .reset(reset),
      .enable(enable),
      .value(value),
      .sum(sum)
   );

   always #5 clk = ~clk;

   initial begin
      $dumpfile("rtl/accumulator.vcd");
      $dumpvars(0, accumulator_tb);

      reset = 1;
      enable = 0;
      value = 0;
      #10;

      reset = 0;
      enable = 1;
      value = 10;
      #10;
      $display("Value: %d, Sum: %d, Enable: %d", value, sum, enable);

      value = 20;
      #10;
      $display("Value: %d, Sum: %d, Enable: %d", value, sum, enable);

      value = -5;
      #10;
      $display("Value: %d, Sum: %d, Enable: %d", value, sum, enable);

      enable = 0;
      value = 15;
      #10;
      $display("Value: %d, Sum: %d, Enable: %d", value, sum, enable);

      enable = 1;
      #10;
      $display("Value: %d, Sum: %d, Enable: %d", value, sum, enable);

      $finish; 
   end
endmodule