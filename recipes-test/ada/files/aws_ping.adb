--  AI-Generated: written with Claude Code (Claude Opus 5.5)

--  Client which sends /ping and expects pong, and 404 for anything else. The
--  server can still be starting, so the first request is repeated.

with Ada.Command_Line;
with Ada.Text_IO;

with AWS.Client;
with AWS.Messages;
with AWS.Response;

procedure AWS_Ping is
   use Ada.Text_IO;
   use type AWS.Messages.Status_Code;

   URL      : constant String := "http://127.0.0.1:8080/";
   Attempts : constant := 30;

   function Get (Path : String) return AWS.Response.Data is
     (AWS.Client.Get
        (URL & Path, Timeouts => AWS.Client.Timeouts (Each => 10.0)));

   function Is_Pong (Response : AWS.Response.Data) return Boolean is
     (AWS.Response.Status_Code (Response) = AWS.Messages.S200
      and then AWS.Response.Message_Body (Response) = "pong");

   Response : AWS.Response.Data;
begin
   Ada.Command_Line.Set_Exit_Status (Ada.Command_Line.Failure);

   for Attempt in 1 .. Attempts loop
      Response := Get ("ping");
      exit when Is_Pong (Response);
      delay 1.0;
   end loop;

   if not Is_Pong (Response) then
      Put_Line ("no pong: " & AWS.Response.Message_Body (Response));
      return;
   end if;

   if AWS.Response.Status_Code (Get ("other")) /= AWS.Messages.S404 then
      Put_Line ("no 404 for an unknown path");
      return;
   end if;

   Put_Line (AWS.Response.Message_Body (Response));
   Ada.Command_Line.Set_Exit_Status (Ada.Command_Line.Success);
end AWS_Ping;
