# Symbols and Mathematical Contexts

## Symbol identity

A `SymbolId` is the stable semantic identity of a symbol. Its display name is
presentation metadata and may differ between source languages or documents.
Resolution never relies on display-name equality.

## Declarations

A `SymbolDeclaration` associates an identifier with a `MathType` and an
optional numeric-domain constraint. A domain is allowed only for scalar
declarations in this initial version. Its carrier scalar type must fit within
the declared scalar type; for example, a natural-valued symbol may use an
integer or wider real scalar type.

The domain constraint narrows the set of permitted mathematical values. It
does not change the declared representation type.

## Lexical contexts

A `MathematicalContext` is immutable. Each context stores only declarations
introduced in that scope and may refer to a parent context. Resolution searches
the current scope first, then parent scopes. A declaration in a child scope
may shadow a parent declaration with the same stable identifier. Duplicate
identifiers within one scope are rejected.

Display names are not required to be unique. Source-language name lookup,
alpha-renaming, and ambiguity diagnostics belong to the interpretation layer,
which maps source names to stable identifiers.

## Deliberate limits

This layer does not yet define assumptions, proposition semantics, mutable
symbol tables, or a parser-facing name resolver. It provides the stable
declaration and scope contracts those capabilities can build upon.
