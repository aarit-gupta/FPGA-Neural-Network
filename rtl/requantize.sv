module requantize #(
   parameter int SHIFT = 17,
   parameter bit RELU = 1
)(
   input logic signed [47:0] value,
   output logic signed [15:0] activation
);

   logic signed [47:0] processed;
   logic signed [47:0] rounded;

   always_comb begin
      if (RELU && value < 0) begin
         processed = 0;
      end
      else begin
         processed = value;
      end

      rounded = (processed + (1 << (SHIFT-1))) >>> SHIFT;

      if (rounded >= 1 << 15) begin
         activation = (1 << 15) - 1;
      end
      else if (rounded < -(1 << 15)) begin
         activation = -(1 << 15);
      end
      else begin
         activation = rounded[15:0];
      end
   end
endmodule
