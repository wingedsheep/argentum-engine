# `compile/`

Module rules: [`oracle-assay/AGENTS.md`](../../../../../../../AGENTS.md).

## The compiler (`compile/`) and the Scenario Builder sandbox

`CardCompiler` is that design-time tool with the last step taken: the answer to "what exactly does it
say?" is a `CardDefinition`, and the Scenario Builder plays it. `just assay compile --file card.json`
is the same path from the command line, and a custom card takes it without a corpus at all.

Rules for working on it:

- **Fail-closed is the whole design.** A card compiles only if normalization holds, *every* line is
  `ROUND_TRIP` or `VARIANT`, the fragments fold into one card, the printed header parses, and
  `CardValidator` passes. Each failure is a named `CompileDecline` carrying the line that caused it.
  Loosening any of these to make more cards playable inverts what the module is for — the decline is
  the product, and a card that compiled with an ability missing would look right on the board.
- **The reader is shared, not copied.** Pasted JSON goes through `corpus/ScryfallJson.kt`, the same
  function the bulk file streams through. A second reader would mean the gates no longer say
  anything about what the builder plays.
- **The header is the compiler's business; the text is the grammar's.** Power/toughness, loyalty and
  defense live on `OracleFace` and only this package reads them. A `*` power declines — mapping a
  characteristic-defining ability into the stat slot is grammar work nobody has done, and reading it
  as 0 is the reversible-but-wrong class in one line.
- **Ability ids are re-minted here and nowhere else.** The grammar mints a fixed constant per family
  because no printed word determines an id and the differential normalizes by position. A *played*
  card cannot share ids — activation dispatches on them — so the compiler assigns fresh ones. That
  asymmetry is deliberate; do not "fix" either half to match the other.

## Custom cards

Custom cards have no Scryfall text, so the touchstone's direction does not apply to them — but the
**inverse gate does**, and it is the more useful one: print the `CardDefinition`, reparse, compare
models. `model → text → model`. That is the Phase 4 renderer turned into a linter, and it runs on
custom cards with no new infrastructure because they are already hand-written definitions in the
goldens.

Three consequences worth getting right before the first custom set:

- **The grammar is the templating standard, and the custom card yields to it.** This inverts the rule
  for real cards. A real card that declines is an SDK gap to fix; a custom card that declines is
  usually a card to reword — its text is *authorable*, and text outside canonical Magic templating is
  text that will confuse players. Extending the grammar for a custom card is the exception and needs
  the same family test every other rule gets.
- **One grammar, never a fork.** A custom keyword is a rule like any other, in the same files, checked
  by the same global ambiguity gate. A custom surface form colliding with real Oracle text is
  precisely the finding you want; a separate custom grammar would hide it.
- **Separate the populations in the report.** A decline on a real card means "extend the SDK"; a
  decline on a custom card means "retemplate the card". Mixing them corrupts the ranked SDK backlog,
  which is this module's primary product.

The payoff is that Assay becomes a design-time tool as well as an audit: *is this card expressible in
canonical Magic templating, and what exactly does it say?* — answered mechanically, with generated
Oracle text as the by-product.
