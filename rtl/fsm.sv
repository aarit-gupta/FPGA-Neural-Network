module fsm (
   input logic clk,
   input logic reset,
   input logic start,

   output logic done,
   output logic [3:0] count
);

   typedef enum logic [1:0] {
      IDLE,
      COUNTING,
      DONE
   } state_t;

   state_t state;

   always_ff @(posedge clk) begin
      if (reset) begin
         state <= IDLE;
         count <= 0;
      end
      else begin
         case (state)
            IDLE: begin
               if (start) begin
                  state <= COUNTING;
                  count <= 0;
               end
            end

            COUNTING: begin
               count <= count + 1;

               if (count == 4) begin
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

   assign done = (state == DONE);
endmodule