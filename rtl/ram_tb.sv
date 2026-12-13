`timescale 1ns/1ps

module ram_tb;
   logic clk = 0;
   logic write_enable;
   logic signed [15:0] write_data;
   logic [$clog2(8)-1:0] address;
   logic signed [15:0] data;

   ram #(
   .WIDTH(16),
   .DEPTH(8)
   ) dut (
      .clk(clk),
      .write_enable(write_enable),
      .address(address),
      .write_data(write_data),
      .data(data)
   );

   always #5 clk = ~clk;

   initial begin
      $dumpfile("rtl/ram.vcd");
      $dumpvars(0, ram_tb);

      write_enable = 1;
      address = 0;
      write_data = 10;
      #10;

      address = 1;
      write_data = -20;
      #10;

      write_enable = 0;
      address = 1;
      #10;

      $display("Address: %0d, Data: %0d", address, data);
      $finish;
   end
endmodule




      