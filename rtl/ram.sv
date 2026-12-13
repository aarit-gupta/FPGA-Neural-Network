module ram #(
   parameter int WIDTH = 16,
   parameter int DEPTH = 784
)(
   input logic clk,
   input logic write_enable,
   input logic [$clog2(DEPTH)-1:0] address,
   input logic signed [WIDTH-1:0] write_data,
   output logic signed [WIDTH-1:0] data
);

   logic signed [WIDTH-1:0] mem [0:DEPTH-1];
   
   always_ff @(posedge clk) begin
      if (write_enable) begin
         mem[address] <= write_data;
      end
      
      data <= mem[address];
   end

endmodule