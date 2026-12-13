module rom #(
   parameter int WIDTH = 16,
   parameter int DEPTH = 50176,
   parameter FILE = "model/weights_l1.hex"
)(
   input logic clk,
   input logic [$clog2(DEPTH)-1:0] address,
   output logic signed [WIDTH-1:0] data
);

   logic signed [WIDTH-1:0] mem [0:DEPTH-1];

   initial begin
      $readmemh(FILE, mem);
   end

   always_ff @(posedge clk) begin
      data <= mem[address];
   end

endmodule