`timescale 1ns/1ps

module fsm_tb;
   logic clk = 0;
   logic reset;
   logic start;
   logic done;
   logic [3:0] count;

   always #5 clk = ~clk;

   fsm dut (
      .clk(clk),
      .reset(reset),
      .start(start),
      .done(done),
      .count(count)
   );

   initial begin
      $dumpfile("rtl/fsm.vcd");
      $dumpvars(0, fsm_tb);

      reset = 1;
      start = 0;
      #10;

      reset = 0;
      start = 1;
      #10;

      start = 0;
      #70;

      $finish;
   end

   always @(negedge clk) begin
      $display("Time: %0t, State: %0d, Count: %0d, Done: %b", $time, dut.state, count, done);
   end
endmodule