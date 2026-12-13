module argmax (
   input logic clk,
   input logic reset,
   input logic start,

   output logic [3:0] address,
   input logic signed [15:0] data,

   output logic [3:0] prediction,
   output logic busy,
   output logic done
);

   logic [3:0] index;
   logic [3:0] max_index;
   logic signed [15:0] max_value;

   typedef enum logic [1:0] { 
      IDLE,
      READ,
      COMPARE,
      DONE
   } state_t;

   state_t state;

   assign busy = (state == READ || state == COMPARE);
   assign done = (state == DONE);
   assign address = index;
   assign prediction = max_index;

   always_ff @(posedge clk) begin
      if (reset) begin
         state <= IDLE;
         index <= 0;
         max_index <= 0;
         max_value <= -(1 << 15);
      end
      else begin
         case (state)
            IDLE: begin
               if (start) begin
                  index <= 0;
                  max_index <= 0;
                  max_value <= -(1 << 15);
                  state <= READ;
               end
            end

            READ: begin
               state <= COMPARE;
            end

            COMPARE: begin
               if (data > max_value) begin
                  max_index <= index;
                  max_value <= data;
               end

               if (index == 9) begin
                  state <= DONE;
               end
               else begin
                  index <= index + 1;
                  state <= READ;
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