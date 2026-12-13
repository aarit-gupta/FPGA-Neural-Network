module accumulator (
   input logic clk,
   input logic reset,
   input logic enable,
   input logic load_bias,

   input logic signed [31:0] value,
   input logic signed [31:0] bias,

   output logic signed [47:0] sum
);
   always_ff @(posedge clk) begin
      if (reset) begin
         sum <= '0;
      end
      else if (load_bias) begin
         sum <= bias;
      end
      else if (enable) begin
         sum <= sum + value;
      end
   end
endmodule
