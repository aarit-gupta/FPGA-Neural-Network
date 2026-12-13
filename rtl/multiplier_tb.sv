`timescale 1ns/1ps

module multiplier_tb;

   logic signed [15:0] activation;
   logic signed [15:0] weight;
   logic signed [31:0] product;

   multiplier dut (
      .activation(activation),
      .weight(weight),
      .product(product)
   );

   initial begin
      $dumpfile("rtl/multiplier.vcd");
      $dumpvars(0, multiplier_tb);

      activation = 10;
      weight = 5;
      #10;
      $display("Activation: %d, Weight: %d, Product: %d", activation, weight, product);

      activation = 20;
      weight = -3;
      #10;
      $display("Activation: %d, Weight: %d, Product: %d", activation, weight, product);

      activation = -8;
      weight = -4;
      #10;
      $display("Activation: %d, Weight: %d, Product: %d", activation, weight, product);

      $finish; 
   end

endmodule
