`timescale 1ns/1ps

module requantize_tb;

   logic signed [47:0] input_value;
   logic signed [15:0] output_value;

   requantize #(3, 1) dut (
      .value(input_value),
      .activation(output_value)
   );

   initial begin
      $dumpfile("rtl/requantize.vcd");
      $dumpvars(0, requantize_tb);

      input_value = 80;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      input_value = 83;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      input_value = 84;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      input_value = 86;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      input_value = -86;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      input_value = -20;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      input_value = 320000;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      input_value = -320000;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      input_value = 0;
      #10;
      $display("Input Value: %d, Output Value: %d", input_value, output_value);

      $finish; 
   end
endmodule