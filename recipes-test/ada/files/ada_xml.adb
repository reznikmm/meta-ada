with Ada.Text_IO;
with DOM.Core.Documents;
with DOM.Core.Nodes;
with DOM.Readers;
with Input_Sources.Strings;
with Unicode.CES.Utf8;

procedure Ada_Xml is
   Input  : Input_Sources.Strings.String_Input;
   Reader : DOM.Readers.Tree_Reader;
begin
   Input_Sources.Strings.Open
     ("<hello/>", Unicode.CES.Utf8.Utf8_Encoding, Input);
   Reader.Parse (Input);
   Ada.Text_IO.Put_Line
     (DOM.Core.Nodes.Node_Name
        (DOM.Core.Documents.Get_Element (Reader.Get_Tree)));
end Ada_Xml;
