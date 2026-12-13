`timescale 1ns/1ps

module argmax_tb;
   logic clk = 0;
   logic reset;
   logic start;
   logic busy;

   always #5 clk = ~clk;

   logic write_enable;
   logic [3:0] write_address;
   logic signed [15:0] write_data;
   
   logic [3:0] read_address;

   logic [3:0] ram_address;
   logic signed [15:0] data;
   assign ram_address = busy ? read_address : write_address;

   logic [3:0] prediction;
   logic done;

   ram #(
   .WIDTH(16),
   .DEPTH(10)
   ) score_ram (
      .clk(clk),
      .write_enable(write_enable && !busy && !reset),
      .address(ram_address),
      .write_data(write_data),
      .data(data)
   );

   argmax dut (
      .clk(clk),
      .reset(reset),
      .start(start),
      .address(read_address),
      .data(data),
      .prediction(prediction),
      .busy(busy),
      .done(done)
   );

   logic signed [15:0] scores [0:9];

   initial begin
      scores[0] = -50;
      scores[1] = -20;
      scores[2] = -80;
      scores[3] = 10;
      scores[4] = 10;
      scores[5] = -60;
      scores[6] = -30;
      scores[7] = -40;
      scores[8] = -70;
      scores[9] = 100;

      reset = 1;
      start = 0;
      write_enable = 0;
      write_address = 0;
      write_data = 0;

      #10;
      reset = 0;

      write_enable = 1;

      for (int i = 0; i < 10; i++) begin
         write_data = scores[i];
         write_address = i;
         #10;
      end

      write_enable = 0;


      start = 1;
      #10;
      start = 0;

      wait (done == 1);

      if (prediction !== 4'd3) begin
         $fatal(1, "FAIL: Expected 1, got %0d", prediction);
      end

      $display("PASS: Predicted digit %0d", prediction);

      $finish;
   end

   initial begin
      #1000;
      $fatal(1, "Argmax timed out");
   end
endmodule