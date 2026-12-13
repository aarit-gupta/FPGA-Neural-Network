module mac (
   input logic clk,
   input logic reset,
   input logic enable,
   input logic load_bias,

   input logic signed [15:0] activation,
   input logic signed [15:0] weight,
   input logic signed [31:0] bias,

   output logic signed [47:0] result
);

   logic signed [31:0] product;

   multiplier mult(
      .activation(activation),
      .weight(weight),
      .product(product)
   );

   accumulator acc(
      .clk(clk),
      .reset(reset),
      .enable(enable),
      .load_bias(load_bias),
      .value(product),
      .bias(bias),
      .sum(result)
   );
   
endmodule