package unahur.orchj.parser;

import java_cup.runtime.Symbol;
import unahur.orchj.ast.*;

%%

%public
%class Scanner
%cup
%line
%column

%{
    // Codigo extra si es necesario
%}

%%

/* Palabras reservadas */
"agente"       { return new Symbol(sym.AGENTE, yyline, yycolumn); }
"tarea"        { return new Symbol(sym.TAREA, yyline, yycolumn); }
"flujo"        { return new Symbol(sym.FLUJO, yyline, yycolumn); }
"si"           { return new Symbol(sym.SI, yyline, yycolumn); }
"sino"         { return new Symbol(sym.SINO, yyline, yycolumn); }
"responsable"  { return new Symbol(sym.RESPONSABLE, yyline, yycolumn); }
"prompt"       { return new Symbol(sym.PROMPT, yyline, yycolumn); }
"modelo"       { return new Symbol(sym.MODELO, yyline, yycolumn); }
"rol"          { return new Symbol(sym.ROL, yyline, yycolumn); }

/* Símbolos y operadores */
"->"           { return new Symbol(sym.FLECHA, yyline, yycolumn); }
"{"            { return new Symbol(sym.LLAVE_I, yyline, yycolumn); }
"}"            { return new Symbol(sym.LLAVE_D, yyline, yycolumn); }
"("            { return new Symbol(sym.PAR_I, yyline, yycolumn); }
")"            { return new Symbol(sym.PAR_D, yyline, yycolumn); }
"."            { return new Symbol(sym.PUNTO, yyline, yycolumn); }
":"            { return new Symbol(sym.DOS_PUNTOS, yyline, yycolumn); }
"+"            { return new Symbol(sym.MAS, yyline, yycolumn); }

/* Identificadores */
[a-zA-Z_][a-zA-Z0-9_]* { return new Symbol(sym.ID, yyline, yycolumn, yytext()); }

/* Textos (Cadenas) */
\"[^\"]*\"             { return new Symbol(sym.CADENA, yyline, yycolumn, yytext().substring(1, yytext().length()-1)); }

/* Elementos a Ignorar */
[ \t\r\n]+             { /* ignorar */ }

/* Error Lexico */
.                      { throw new SemanticException("Lexical error at line " + (yyline+1) + " column " + (yycolumn+1) + ": unrecognized character '" + yytext() + "'"); }
