with Ada.Text_IO;

procedure Hello is
   --  Use tasking and exceptions so that libgnarl and unwinding are covered
   task Greeter is
      entry Greet;
   end Greeter;

   task body Greeter is
   begin
      accept Greet do
         raise Program_Error;
      end Greet;
   exception
      when Program_Error =>
         null;
   end Greeter;
begin
   Greeter.Greet;
exception
   when Program_Error =>
      Ada.Text_IO.Put_Line ("Hello, World!");
end Hello;
