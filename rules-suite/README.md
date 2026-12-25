# Rules suite

Tests everything the engine can do, once: every keyword, every building block of the card SDK, and the
combinations that are easy to get wrong. Run it with `just test-suite`.

## What goes in

- **A new engine or SDK feature:** a rule for each behaviour it adds, in the same PR.
- **An engine bug fix:** the rule that would have caught it.
- **A tricky combination** nothing here pins down yet.
- **Not cards.** A card made of features the engine already has needs no test.

Before adding a rule, search for one that already covers the behaviour and extend it.

## Where things are

Specs live in `src/test/kotlin/com/wingedsheep/rules/`, one package per rules area:

| Package | About |
|---|---|
| `game/` | The turn, the stack, state-based actions, layers, and permanents such as Sagas and Classes |
| `casting/` | Costs and permissions printed on spells, alternative ways to cast, targets |
| `combat/` | Attacking, blocking, damage, and combinations of combat keywords |
| `permanents/` | Keywords of permanents on the battlefield, and combinations of them |
| `stack/` | Keywords that work while the card is a spell |
| `costs/`, `mana/` | Paying for abilities and spells; making and spending mana |
| `effects/`, `statics/`, `replacement/`, `triggers/` | One spec per kind of effect, static ability, replacement and trigger |
| `vocabulary/` | Filters, conditions, amounts, durations and references, each asked directly |
| `designations/` | Things players and permanents become: monarch, the Ring-bearer, day and night |
| `formats/` | Commander, team formats, Momir, deck building |
| `support/` | The test language |
| `coverage/` | The two coverage gates |

## Writing a rule

```kotlin
class DeathtouchTest : RulesTest({
    keyword(Keyword.DEATHTOUCH) {
        rule("702.2c", "one damage is lethal when a trampler assigns damage") {
            val rhino = you.controls(creature(4, 4, Keyword.TRAMPLE, Keyword.DEATHTOUCH))
            val wall = opponent.controls(creature(0, 5))
            attack(rhino)
            block(wall to rhino)
            assign(rhino, wall to 1, opponent to 3)
            opponent.life shouldBe 17
        }
    }
})
```

- `keyword(...)` says this is where the keyword is tested; `section(...)` groups everything else.
- `rule(cr, behaviour)` cites the Comprehensive Rules. Check the number against the current text. `fact(behaviour)`
  is for what an SDK building block means when no single rule says it.
- Declare the smallest card that shows the behaviour, in the test itself. Don't use real cards.
- Every move goes through the engine's action pipeline, and payments are exact: `paying = "{2}{U}"` fails if the
  spell costs anything else. `illegal { ... }` asserts that a move is refused.
- `Game.matching(filter)`, `holds(condition)` and `count(amount)` ask the engine about a filter, condition or amount
  directly.

## The gates

- `SuiteCoverageTest` fails when a keyword has no home, or two.
- A full run fails when a sealed SDK type is used by no test, and lists them in
  `build/reports/unused-vocabulary.txt`. A type only the engine builds goes in `Vocabulary.EXEMPT` with the rule that
  depends on it.
- The same run fails when a real card sets an *option* (an on/off switch or an enum value) that no test sets. An option
  the engine only passes along goes in `Vocabulary.PARAMETERS`. An option no card uses yet isn't seen: that one is on you.

Every accepted move is also checked against what players are offered: the engine must list it as a legal action, with
those targets, as affordable, and auto-pay must manage it wherever paying by hand did. A test that fails there has
found a move a player could make but would never see. The other way round, a move the engine refuses must not have been
on offer with that target.
Every move on offer with nothing left to choose must be accepted too.

A played move is also tried the way a cheating or outdated client would send it: naming other objects, someone else's,
or ones that have since moved. The engine must refuse those.

Every payment that is accepted is then tampered with: one thing named twice, the card being cast, something an
opponent has. The engine must refuse each of those, or ignore it and take a legal payment instead.
What pays a cost must have been on offer for it, and anything else on offer must do as well.

Each `matching(filter)` question is asked of every other reader the engine has for filters too: a static ability's
group, "spells that ... cost less", last-known information, and "whenever a ... enters or leaves". They must all give
the same answer.

After each rule the turn is played out, and nothing that lasts "this turn" may outlive it.

Each static ability on a permanent is also taken away (the permanent loses its abilities, or is turned face down) and
the rule played again: what the ability did must stop. `coverage/Removal.kt` lists the few that rightly go on, each
with the reason. A full run fails when an ability never stops in any rule.

When something can be attempted in many ways, write a table and not a rule per way: see `CantBeatsCanTest` and
`GoneByThenTest`.
