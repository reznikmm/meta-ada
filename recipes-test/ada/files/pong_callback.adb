--  AI-Generated: written with Claude Code (Claude Opus 5.5)

with AWS.Messages;
with AWS.MIME;

package body Pong_Callback is

   -----------
   -- Reply --
   -----------

   function Reply (Request : AWS.Status.Data) return AWS.Response.Data is
   begin
      if AWS.Status.URI (Request) = "/ping" then
         return AWS.Response.Build (AWS.MIME.Text_Plain, "pong");
      else
         return AWS.Response.Acknowledge (AWS.Messages.S404);
      end if;
   end Reply;

end Pong_Callback;
