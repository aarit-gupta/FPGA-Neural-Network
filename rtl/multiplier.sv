module multiplier (
   input logic signed [15:0] activation,
   input logic signed [15:0] weight,

   output logic signed [31:0] product
);

   assign product = activation * weight;
endmodule