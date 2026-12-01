--  AI-Generated: written with Claude Code (Claude Opus 5.5)

--  Server which replies to /ping with pong

with Ada.Text_IO;

with AWS.Server;

with Pong_Callback;

procedure AWS_Pong is
   Server : AWS.Server.HTTP;
begin
   AWS.Server.Start
     (Server, "pong",
      Callback       => Pong_Callback.Reply'Access,
      Max_Connection => 2,
      Port           => 8080);

   Ada.Text_IO.Put_Line ("listening");
   Ada.Text_IO.Flush;

   AWS.Server.Wait (AWS.Server.Forever);
end AWS_Pong;
