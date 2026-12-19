module dense_layer #(
   parameter NUM_INPUTS = 784,
   parameter NUM_OUTPUTS = 64,
   parameter SHIFT = 17,
   parameter RELU = 1,
   parameter WEIGHT_FILE = "model/weights_l1.hex",
   parameter BIAS_FILE = "model/biases_l1.hex"
)(
   input logic clk,
   input logic reset,
   input logic start,

   //input ram
   output logic [$clog2(NUM_INPUTS)-1:0] input_address,
   input logic signed [15:0] input_data,

   //output ram
   output logic [$clog2(NUM_OUTPUTS)-1:0] output_address,
   output logic signed [15:0] output_data,
   output logic output_write_enable,

   output logic done
);

   logic [$clog2(NUM_INPUTS)-1:0] input_index;
   logic [$clog2(NUM_OUTPUTS)-1:0] neuron_index;

   logic [$clog2(NUM_INPUTS * NUM_OUTPUTS)-1:0] weight_address;
   logic [$clog2(NUM_OUTPUTS)-1:0] bias_address;

   logic signed [47:0] mac_result;

   logic mac_enable;
   logic mac_load_bias;

   logic signed [15:0] weight;
   logic signed [31:0] bias;

   typedef enum logic [2:0] {
      IDLE,
      READ_BIAS,
      LOAD_BIAS,
      READ_INPUT,
      ACCUMULATE,
      STORE_OUTPUT,
      DONE
   } state_t;

   state_t state;

   assign bias_address = neuron_index;
   assign output_address = neuron_index;

   assign input_address = (state == ACCUMULATE && input_index < NUM_INPUTS - 1) ?  input_index + 1 : input_index;
   assign weight_address = neuron_index * NUM_INPUTS + input_address;

   assign mac_enable = (state == ACCUMULATE);
   assign mac_load_bias = (state == LOAD_BIAS);
   assign output_write_enable = (state == STORE_OUTPUT);
   assign done = (state == DONE);

   rom #(
      .WIDTH(16),
      .DEPTH(NUM_INPUTS * NUM_OUTPUTS),
      .FILE(WEIGHT_FILE)
   ) weight_rom (
      .clk(clk),
      .address(weight_address),
      .data(weight)
   );

   rom #(
      .WIDTH(32),
      .DEPTH(NUM_OUTPUTS),
      .FILE(BIAS_FILE)
   ) bias_rom (
      .clk(clk),
      .address(bias_address),
      .data(bias)
   );
   
   mac mac_unit (
      .clk(clk),
      .reset(reset),
      .enable(mac_enable),
      .load_bias(mac_load_bias),
      .activation(input_data),
      .weight(weight),
      .bias(bias),
      .result(mac_result)
   );

   requantize #(
      .SHIFT(SHIFT),
      .RELU(RELU)
   ) quantizer (
      .value(mac_result),
      .activation(output_data)
   );
   
   always_ff @(posedge clk) begin
      if (reset) begin
         state <= IDLE;
         input_index <= 0;
         neuron_index <= 0;
      end
      else begin
         case (state)
            IDLE: begin
               if (start) begin
                  input_index <= 0;
                  neuron_index <= 0;
                  state <= READ_BIAS;
               end
            end

            READ_BIAS: begin
               state <= LOAD_BIAS;
            end

            LOAD_BIAS: begin
               state <= READ_INPUT;
            end

            READ_INPUT: begin
               state <= ACCUMULATE;
            end

            ACCUMULATE: begin
               if (input_index == NUM_INPUTS - 1) begin
                  state <= STORE_OUTPUT;
               end
               else begin
                  input_index <= input_index + 1;
               end
            end

            STORE_OUTPUT: begin
               if (neuron_index == NUM_OUTPUTS - 1) begin
                  state <= DONE;
               end
               else begin
                  input_index <= 0;
                  neuron_index <= neuron_index + 1;
                  state <= READ_BIAS;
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