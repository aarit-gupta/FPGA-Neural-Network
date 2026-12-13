`timescale 1ns/1ps

module rom_tb;
   logic clk;
   logic [$clog2(50176)-1:0] address;
   logic signed [15:0] data;

   rom #(
      .WIDTH(16),
      .DEPTH(50176),
      .FILE("model/weights_l1.hex")
   ) dut (
      .clk(clk),
      .address(address),
      .data(data)
   );

   always #5 clk = ~clk;
   
   initial begin
      $dumpfile("rtl/rom.vcd");
      $dumpvars(0, rom_tb);

      clk = 0;
      address = 0;
      #10;
      $display("Address: %d, Data: %d", address, data);

      address = 1;
      #10;
      $display("Address: %d, Data: %d", address, data);

      address = 2;
      #10;
      $display("Address: %d, Data: %d", address, data);

      address = 783;
      #10;
      $display("Address: %d, Data: %d", address, data);

      address = 784;
      #10;
      $display("Address: %d, Data: %d", address, data);

      address = 50175;
      #10;
      $display("Address: %d, Data: %d", address, data);
      
      $finish; 
   end
endmodule