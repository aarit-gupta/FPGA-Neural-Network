module accelerator (
   input logic clk,
   input logic reset,
   input logic start,

   input logic input_write_enable,
   input logic [9:0] input_address,
   input logic signed [15:0] input_data,

   output logic [3:0] prediction,

   output logic busy,
   output logic done
);

   logic network_start;
   logic network_busy;
   logic network_done;

   logic argmax_start;
   logic argmax_busy;
   logic argmax_done;

   logic [3:0] score_address;
   logic signed [15:0] score_data;

   typedef enum logic [2:0] {
      IDLE,
      START_NETWORK,
      WAIT_NETWORK,
      START_ARGMAX,
      WAIT_ARGMAX,
      DONE
   } state_t;

   state_t state;

   assign network_start = (state == START_NETWORK);
   assign argmax_start = (state == START_ARGMAX);

   assign busy = (state != IDLE && state != DONE);
   assign done = (state == DONE);

   network network_module (
      .clk(clk),
      .reset(reset),
      .start(network_start),
      .input_address(input_address),
      .input_data(input_data),
      .input_write_enable(input_write_enable && !busy),
      .output_address(score_address),
      .output_data(score_data),
      .busy(network_busy),
      .done(network_done)
   );

   argmax argmax_module (
      .clk(clk),
      .reset(reset),
      .start(argmax_start),
      .address(score_address),
      .data(score_data),
      .prediction(prediction),
      .busy(argmax_busy),
      .done(argmax_done)
   );

   always_ff @(posedge clk) begin
      if (reset) begin
         state <= IDLE;
      end
      else begin
         case (state)
            IDLE: begin
               if (start) begin
                  state <= START_NETWORK;
               end
            end

            START_NETWORK: begin
               state <= WAIT_NETWORK;
            end

            WAIT_NETWORK: begin
               if (network_done) begin
                  state <= START_ARGMAX;
               end
            end

            START_ARGMAX: begin
               state <= WAIT_ARGMAX;
            end

            WAIT_ARGMAX: begin
               if (argmax_done) begin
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