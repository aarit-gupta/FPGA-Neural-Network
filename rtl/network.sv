module network (
   input logic clk,
   input logic reset,
   input logic start,

   //input ram
   input logic [9:0] input_address,
   input logic signed [15:0] input_data,
   input logic input_write_enable,

   //output ram
   input logic [3:0] output_address,
   output logic signed [15:0] output_data,

   output logic busy,
   output logic done
);

   typedef enum logic [2:0] {
      IDLE,
      START_L1,
      WAIT_L1,
      START_L2,
      WAIT_L2,
      START_L3,
      WAIT_L3,
      DONE
   } state_t;

   state_t state;

   // layer addresses and data
   logic start_l1;
   logic done_l1;

   logic [9:0] l1_input_address;
   logic signed [15:0] l1_input_data;

   logic [5:0] l1_output_address;
   logic signed [15:0] l1_output_data;
   logic l1_output_write_enable;

   logic start_l2;
   logic done_l2;

   logic [5:0] l2_input_address;
   logic signed [15:0] l2_input_data;

   logic [4:0] l2_output_address;
   logic signed [15:0] l2_output_data;
   logic l2_output_write_enable;

   logic start_l3;
   logic done_l3;

   logic [4:0] l3_input_address;
   logic signed [15:0] l3_input_data;

   logic [3:0] l3_output_address;
   logic signed [15:0] l3_output_data;
   logic l3_output_write_enable;

   //dense layers and ram
   logic [9:0] input_ram_address;
   assign input_ram_address = busy ? l1_input_address : input_address;

   ram #(
      .WIDTH(16),
      .DEPTH(784)
   ) input_ram (
      .clk(clk),
      .write_enable(input_write_enable && !busy && !reset),
      .address(input_ram_address),
      .write_data(input_data),
      .data(l1_input_data)
   );

   dense_layer #(
      .NUM_INPUTS(784),
      .NUM_OUTPUTS(64),
      .SHIFT(17),
      .RELU(1),
      .WEIGHT_FILE("model/weights_l1.hex"),
      .BIAS_FILE("model/biases_l1.hex")
   ) layer1 (
      .clk(clk),
      .reset(reset),
      .start(start_l1),
      .input_address(l1_input_address),
      .input_data(l1_input_data),
      .output_address(l1_output_address),
      .output_data(l1_output_data),
      .output_write_enable(l1_output_write_enable),
      .done(done_l1)
   );

   logic [5:0] activation_ram1_address;
   assign activation_ram1_address = l1_output_write_enable ? l1_output_address : l2_input_address;

   ram #(
      .WIDTH(16),
      .DEPTH(64)
   ) activation_ram1 (
      .clk(clk),
      .write_enable(l1_output_write_enable && !reset),
      .address(activation_ram1_address),
      .write_data(l1_output_data),
      .data(l2_input_data)
   );

   dense_layer #(
      .NUM_INPUTS(64),
      .NUM_OUTPUTS(32),
      .SHIFT(13),
      .RELU(1),
      .WEIGHT_FILE("model/weights_l2.hex"),
      .BIAS_FILE("model/biases_l2.hex")
   ) layer2 (
      .clk(clk),
      .reset(reset),
      .start(start_l2),
      .input_address(l2_input_address),
      .input_data(l2_input_data),
      .output_address(l2_output_address),
      .output_data(l2_output_data),
      .output_write_enable(l2_output_write_enable),
      .done(done_l2)
   );

   logic [4:0] activation_ram2_address;
   assign activation_ram2_address = l2_output_write_enable ? l2_output_address : l3_input_address;

   ram #(
      .WIDTH(16),
      .DEPTH(32)
   ) activation_ram2 (
      .clk(clk),
      .write_enable(l2_output_write_enable && !reset),
      .address(activation_ram2_address),
      .write_data(l2_output_data),
      .data(l3_input_data)
   );

   dense_layer #(
      .NUM_INPUTS(32),
      .NUM_OUTPUTS(10),
      .SHIFT(12),
      .RELU(0),
      .WEIGHT_FILE("model/weights_l3.hex"),
      .BIAS_FILE("model/biases_l3.hex")
   ) layer3 (
      .clk(clk),
      .reset(reset),
      .start(start_l3),
      .input_address(l3_input_address),
      .input_data(l3_input_data),
      .output_address(l3_output_address),
      .output_data(l3_output_data),
      .output_write_enable(l3_output_write_enable),
      .done(done_l3)
   );

   logic [3:0] output_ram_address;
   assign output_ram_address = l3_output_write_enable ? l3_output_address : output_address;

   ram #(
      .WIDTH(16),
      .DEPTH(10)
   ) output_ram (
      .clk(clk),
      .write_enable(l3_output_write_enable && !reset),
      .address(output_ram_address),
      .write_data(l3_output_data),
      .data(output_data)
   );

   assign start_l1 = (state == START_L1);
   assign start_l2 = (state == START_L2);
   assign start_l3 = (state == START_L3);

   assign busy = (state != IDLE && state != DONE);
   assign done = (state == DONE);

   always_ff @(posedge clk) begin
      if (reset) begin
         state <= IDLE;
      end
      else begin
         case (state)
            IDLE: begin
               if (start) begin
                  state <= START_L1;
               end
            end

            START_L1: begin
               state <= WAIT_L1;
            end
            WAIT_L1: begin
               if (done_l1) begin
                  state <= START_L2;
               end
            end

            START_L2: begin
               state <= WAIT_L2;
            end
            WAIT_L2: begin
               if (done_l2) begin
                  state <= START_L3;
               end
            end

            START_L3: begin
               state <= WAIT_L3;
            end
            WAIT_L3: begin
               if (done_l3) begin
                  state <= DONE;
               end
            end

            DONE: begin
               state <= IDLE;
            end

            default: begin
               state <= IDLE;
            end
         endcase
      end
   end
endmodule

