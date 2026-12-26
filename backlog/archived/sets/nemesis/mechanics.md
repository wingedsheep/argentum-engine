# Nemesis (NEM) — Mechanics

Fading appears on 17 permanents. Nine of them let you spend fade counters to activate abilities.
The set also features 16 alternative casting costs, 11 Spellshapers and nine recruiters.

A checked box means the engine models the mechanic with the SDK features listed. The lists cover
all 143 cards and overlap where a card uses several mechanics. Keyword lists include cards that
grant the keyword or create a token with it. Rule references use the Comprehensive Rules (CR).

## Mechanics and set themes

### - [x] Fading (17 cards)

A permanent with fading N enters with N fade counters. At the beginning of your upkeep, remove one.
Sacrifice the permanent only if you cannot remove one. Spending the last counter does not sacrifice the
permanent. (CR 702.32a)

**Engine support** ✅ `KeywordAbility.fading(n)` supplies the entry counters and upkeep trigger through `Fading.printedEntry` and `Fading.upkeepCountdown`.

**Cards** Ancient Hydra · Blastoderm · Cloudskate · Defender en-Vec · Jolting Merfolk · Parallax Dementia · Parallax Nexus · Parallax Tide · Parallax Wave · Phyrexian Prowler · Rejuvenation Chamber · Rusting Golem · Saproling Burst · Skyshroud Behemoth · Skyshroud Ridgeback · Tangle Wire · Woodripper

### - [x] Alternative casting costs (16 cards)

Five spells are free when you and an opponent control the specified land types. The others let you tap a
creature, sacrifice creatures or Mountains, return Islands or let each other player gain life. You choose
the alternative while casting and still pay any additional costs. (CR 118.9)

**Engine support** ✅ `SelfAlternativeCost` accepts land conditions and payments from `Costs.additional`.

**Cards** Angelic Favor · Dark Triumph · Daze · Downhill Charge · Ensnare · Lashknife · Massacre · Mind Swords · Mogg Alarm · Mogg Salvage · Refreshing Rain · Reverent Silence · Sivvi's Ruse · Sivvi's Valor · Skyshroud Cutter · Submerge

### - [x] Flying (14 cards)

Only creatures with flying or reach can normally block a flier. Nine creatures have flying, four cards
grant it, and Angelic Favor creates a flying Angel. (CR 702.9b)

**Engine support** ✅ `Keyword.FLYING`, `GrantKeyword`, `Effects.GrantKeyword` and `Effects.CreateToken`.

**Cards** Air Bladder · Angelic Favor · Ascendant Evincar · Battlefield Percher · Belbe's Percher · Blinding Angel · Cloudskate · Defiant Falcon · Flowstone Thopter · Predator, Flagship · Rootwater Thief · Stronghold Zeppelin · Voice of Truth · Wandering Eye

### - [x] Attack and block restrictions in rules text (12 cards)

These cards restrict attacking, blocking or which creatures may block one another. Mogg Toady compares
creature counts. Sneaky Homunculus checks the opposing creature’s power on either side of combat. (CR
508.1c, 509.1b)

**Engine support** ✅ `Effects.CantAttack`, `Effects.CantBlock`, `AbilityFlag.CANT_BE_BLOCKED`, `CantAttackUnless`, `CantBlockUnless`, `CanOnlyBlockCreaturesWith`, `CantBeBlockedBy` and `CantBeBlockedExceptBy`.

**Cards** Air Bladder · Battlefield Percher · Belbe's Percher · Bola Warrior · Infiltrate · Mogg Toady · Netter en-Dal · Off Balance · Sneaky Homunculus · Spineless Thug · Stronghold Zeppelin · Treetop Bracers

### - [x] Sacrifice costs on activated abilities (12 cards)

Sacrifice a Seal to activate its ability. Lawbringer, Lightbringer and Parallax Inhibitor also require
their own sacrifice. Other abilities let you spend a creature or land. The sacrificed permanent is
already gone by the time anyone can respond. (CR 602.2, 701.21a)

**Engine support** ✅ `Costs.SacrificeSelf` and `Costs.Sacrifice(filter)` combine with mana and tap costs through `Costs.Composite`.

**Cards** Eye of Yawgmoth · Fanatical Devotion · Lawbringer · Lightbringer · Mind Slash · Parallax Inhibitor · Rath's Edge · Seal of Cleansing · Seal of Doom · Seal of Fire · Seal of Removal · Seal of Strength

### - [x] Spellshapers (11 cards)

Each Spellshaper lets you pay mana, tap it and discard a card to produce a spell-like effect. For
example, Stronghold Biologist counters a creature spell and Stronghold Machinist counters a noncreature
spell. (CR 602.2, 701.9a)

**Engine support** ✅ `Costs.Composite` combines `Costs.Mana`, `Costs.Tap` and `Costs.Discard()` or `Costs.DiscardCard`.

**Cards** Arc Mage · Avenger en-Dal · Bola Warrior · Divining Witch · Harvest Mage · Netter en-Dal · Plague Witch · Stampede Driver · Stronghold Biologist · Stronghold Machinist · Trickster Mage

### - [x] Becoming blocked (9 cards)

The trigger fires once when an attacker becomes blocked, even if several creatures block it. Fog Patch
can cause that change without assigning any blockers. Flint Golem makes the defending player mill and the
two Silkenfist creatures untap. (CR 509.1h, 509.3c)

**Engine support** ✅ `Triggers.self.becomesBlocked()`, `Triggers.attached.becomesBlocked()` and `Effects.BecomeBlocked`.

**Cards** Flint Golem · Fog Patch · Laccolith Grunt · Laccolith Rig · Laccolith Titan · Laccolith Warrior · Laccolith Whelp · Silkenfist Fighter · Silkenfist Order

### - [x] Flowstone and Belbe’s Armor (9 cards)

The eight Flowstone cards add power and subtract the same amount of toughness. Belbe’s Armor reverses the
trade. A creature with zero or less toughness goes to the graveyard even if it can regenerate. (CR
613.4c, 704.5f)

**Engine support** ✅ `Effects.ModifyStats` and static `ModifyStats` apply the bonuses. `Duration.WhileSourceTapped` handles Flowstone Armor and `DynamicAmounts.xValue()` supplies variable amounts.

**Cards** Belbe's Armor · Flowstone Armor · Flowstone Crusher · Flowstone Overseer · Flowstone Slide · Flowstone Strike · Flowstone Surge · Flowstone Thopter · Flowstone Wall

### - [x] Rebel, Mercenary and other recruiters (9 cards)

Tap a recruiter and pay mana to search for a permanent card of the specified subtype, put it onto the
battlefield and shuffle. Rebels and Mercenaries use mana value limits. Moggcatcher, Seahunter and
Skyshroud Poacher find Goblins, Merfolk and Elves respectively. (CR 701.23a–b)

**Engine support** ✅ `Patterns.Library.searchLibrary` uses `GameObjectFilter.Permanent.withSubtype`, `manaValueAtMost` or `manaValueAtMostX` where needed, and `SearchDestination.BATTLEFIELD`.

**Cards** Defiant Falcon · Defiant Vanguard · Lin Sivvi, Defiant Hero · Moggcatcher · Rathi Assassin · Rathi Fiend · Rathi Intimidator · Seahunter · Skyshroud Poacher

### - [x] Spending fade counters (9 cards)

These permanents let you spend a fade counter to activate an ability. The cost leaves fewer counters for
future upkeeps. Ancient Hydra and Woodripper also require one mana. (CR 122.1, 602.2)

**Engine support** ✅ `Costs.RemoveCounterFromSelf(CounterType.FADE)` alone or in `Costs.Composite`.

**Cards** Ancient Hydra · Defender en-Vec · Jolting Merfolk · Parallax Nexus · Parallax Tide · Parallax Wave · Phyrexian Prowler · Saproling Burst · Woodripper

### - [x] Group power and toughness changes (8 cards)

Static abilities track the current group continuously. Temporary effects here affect creatures in the
group when the ability or spell resolves. Death Pit Offering boosts creatures even while its sacrifice
trigger is on the stack. Phyrexian Driver boosts other Mercenaries regardless of controller. (CR 611.2,
611.3, 613.4c)

**Engine support** ✅ Static `ModifyStats`, `Patterns.Group.modifyStatsForAll` and `Effects.ForEachInGroup` use `GroupFilter` to select creatures.

**Cards** Ascendant Evincar · Dark Triumph · Death Pit Offering · Flowstone Slide · Flowstone Surge · Massacre · Phyrexian Driver · Stampede Driver

### - [x] Counting and finding cards by name (5 cards)

Nesting Wurm and Skyshroud Sentinel may find up to three more copies when they enter. Pack Hunt looks for
up to three cards sharing the target creature’s name. Accumulated Knowledge draws once before counting
copies in all graveyards. Divining Witch looks for a name chosen on resolution. (CR 201.2a, 701.23b)

**Engine support** ✅ `named`, `sharingNameWith` and `namedFromVariable` filter by name for library effects and `DynamicAmounts.count`.

**Cards** Accumulated Knowledge · Divining Witch · Nesting Wurm · Pack Hunt · Skyshroud Sentinel

### - [x] Damage prevention and redirection (5 cards)

Defender en-Vec prevents the next 2 damage to any target. Kor Haven stops combat damage from one attacker
and Sivvi’s Ruse protects all your creatures. Oracle’s Attendants and Sivvi’s Valor change who receives
damage instead. (CR 614.9, 615.1)

**Engine support** ✅ `Effects.PreventDamage` selects an amount, source or group. `Effects.RedirectNextDamage` and `Effects.RedirectDamageFromChosenSource` with `RedirectScope.CONTINUOUS` redirect all applicable damage for the turn.

**Cards** Defender en-Vec · Kor Haven · Oracle's Attendants · Sivvi's Ruse · Sivvi's Valor

### - [x] Enchant creature (5 cards)

Each Aura targets a creature when cast and must remain attached to a legal creature. Laccolith Rig
watches the enchanted creature become blocked. Parallax Dementia tracks the creature when the Aura
leaves. (CR 115.1b, 702.5)

**Engine support** ✅ `auraTarget = TargetObject(filter = TargetFilter.Creature)`, `Triggers.attached` and `EffectTarget.EnchantedCreature`.

**Cards** Air Bladder · Laccolith Rig · Lashknife · Parallax Dementia · Treetop Bracers

### - [x] Flying restrictions on blockers (5 cards)

The three flying creatures and the creature wearing Air Bladder can block only fliers. Treetop Bracers
reverses that restriction, so only a flier can block the enchanted creature. Reach alone does not
qualify. (CR 509.1b, 702.9b)

**Engine support** ✅ `CanOnlyBlockCreaturesWith` and `CantBeBlockedExceptBy` check `Keyword.FLYING` on the other creature.

**Cards** Air Bladder · Battlefield Percher · Belbe's Percher · Stronghold Zeppelin · Treetop Bracers

### - [x] Laccolith damage (5 cards)

Choose a target creature when the trigger goes on the stack. On resolution you may have the blocked
creature deal damage equal to its power to that target. If you do, it assigns no combat damage this turn.
With Laccolith Rig, the enchanted creature deals the damage. (CR 509.3c, 120.2b)

**Engine support** ✅ `Effects.May` pairs `Effects.DealDamage` with `AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE`. The Rig supplies `EffectTarget.TriggeringEntity` as the damage source.

**Cards** Laccolith Grunt · Laccolith Rig · Laccolith Titan · Laccolith Warrior · Laccolith Whelp

### - [x] Creature destruction that forbids regeneration (4 cards)

These effects prevent regeneration from replacing the destruction they cause. Murderous Betrayal also
costs half your life, rounded up. (CR 701.8c, 701.19a)

**Engine support** ✅ `Effects.Destroy` and `Effects.DestroyAll` take `noRegenerate = true`. Murderous Betrayal uses `Costs.PayLife` and `divRoundedUp`.

**Cards** Murderous Betrayal · Parallax Dementia · Saproling Burst · Seal of Doom

### - [x] Creature tokens (4 cards)

The set creates Angels, Goblins and Saprolings. Angelic Favor exiles its Angel at the next end step.
Saproling Burst tracks its own tokens, changes their size with its remaining counters and destroys them
when it leaves. (CR 701.7a, 603.7)

**Engine support** ✅ `Effects.CreateToken` supports `exileAtStep` and `stampCreator`. `EffectTarget.TokenCreator` and `createdBySource()` link the Saprolings to their enchantment.

**Cards** Angelic Favor · Mogg Alarm · Saproling Burst · Saproling Cluster

### - [x] Damage or life loss for every player (4 cards)

Flame Rift and Rupture deal damage to each player, so damage prevention applies. Rathi Fiend and
Stronghold Discipline make players lose life directly. (CR 119.3, 120.3a)

**Engine support** ✅ `Effects.ForEachPlayer(Player.Each, …)` applies `Effects.DealDamage` or `Effects.LoseLife`.

**Cards** Flame Rift · Rathi Fiend · Rupture · Stronghold Discipline

### - [x] Fade counter counts and replenishment (4 cards)

Parallax Inhibitor adds a counter to each permanent with fading you control. Rusting Golem and the tokens
from Saproling Burst use the current count for both power and toughness. Tangle Wire counts its counters
as its tap ability resolves. (CR 122.1, 608.2h)

**Engine support** ✅ `Effects.AddCounters`, `DynamicAmounts.countersOnSelf`, `DynamicAmounts.countersOn`, `dynamicStats` and `SetBasePowerToughnessDynamicStatic`.

**Cards** Parallax Inhibitor · Rusting Golem · Saproling Burst · Tangle Wire

### - [x] Countering spells (3 cards)

Daze allows the spell’s controller to pay one mana. The two Stronghold Spellshapers distinguish creature
spells from noncreature spells. (CR 701.6)

**Engine support** ✅ `Effects.CounterUnlessPays`, `Effects.CounterSpell`, `TargetFilter.CreatureSpellOnStack` and `TargetFilter.NoncreatureSpellOnStack`.

**Cards** Daze · Stronghold Biologist · Stronghold Machinist

### - [x] Creature counts by player (3 cards)

Mogg Toady compares creature counts when attackers or blockers are declared. Stronghold Discipline counts
each player’s creatures separately. Wild Mammoth changes hands only if one player leads outright when the
upkeep trigger resolves and there was a sole leader when it triggered. (CR 608.2h, 603.4)

**Engine support** ✅ `DynamicAmounts.battlefield`, `Conditions.CompareAmounts`, `Conditions.PlayerHasMost` and `interveningIf`.

**Cards** Mogg Toady · Stronghold Discipline · Wild Mammoth

### - [x] Land mana effects (3 cards)

Harvest Mage changes the output of each land you tap for mana to one mana of a chosen color. Pale Moon
changes nonbasic land mana to colorless. Overlaid Terrain grants lands you control a separate tap ability
for two mana of one color. (CR 106.12, 614.1a, 613.1f)

**Engine support** ✅ `ReplaceLandManaColor` handles the two replacements, including `singleMana = true` for Harvest Mage. `GrantActivatedAbility` grants the new mana ability.

**Cards** Harvest Mage · Overlaid Terrain · Pale Moon

### - [x] Parallax exile and return (3 cards)

Each activation exiles a card linked to that particular enchantment. Its separate leaves-the-battlefield
trigger returns the linked cards still in exile. Nexus returns them to their owners’ hands. Tide and Wave
return them under their owners’ control. (CR 607.2a, 603.6c)

**Engine support** ✅ `linkToSource = true`, `Triggers.self.leaves()` and `CardSource.FromLinkedExile()`.

**Cards** Parallax Nexus · Parallax Tide · Parallax Wave

### - [x] Regeneration and healing (3 cards)

Regeneration replaces the next destruction this turn. Tap the permanent, heal all its marked damage and
remove it from combat if necessary. Rhox mentions healing in its reminder text. (CR 701.19a, 701.69a)

**Engine support** ✅ `Effects.Regenerate` creates the shield and handles the healing when the shield applies.

**Cards** Carrion Wall · Fanatical Devotion · Rhox

### - [x] Returning a creature to its owner’s hand (3 cards)

Sliptide Serpent can return itself. Complex Automaton checks for seven permanents both as upkeep begins
and as its trigger resolves. Seal of Removal returns a targeted creature. (CR 603.4, 400.7)

**Engine support** ✅ `Effects.ReturnToHand` or `Effects.Move` to `Zone.HAND`. Complex Automaton uses `interveningIf` with `Conditions.ControlPermanentsAtLeast`.

**Cards** Complex Automaton · Seal of Removal · Sliptide Serpent

### - [x] Untap restrictions and choices (3 cards)

Flowstone Armor may stay tapped to maintain its bonus. Kill Switch keeps affected artifacts from
untapping while it stays tapped. Rising Waters stops lands from untapping in the untap step and instructs
each player to untap one land during their upkeep. (CR 701.26b, 611.2b)

**Engine support** ✅ `AbilityFlag.MAY_NOT_UNTAP`, `AbilityFlag.DOESNT_UNTAP`, `Duration.WhileSourceTapped` and `UntapLimitPerStep`.

**Cards** Flowstone Armor · Kill Switch · Rising Waters

### - [x] Abilities that trigger on blocking (2 cards)

Noble Stand gains life for each creature you control that blocks. Defiant Vanguard sets up an
end-of-combat trigger to destroy itself and all creatures it blocked this turn. (CR 509.3a, 603.7)

**Engine support** ✅ `Triggers.a(…).blocks()`, `Triggers.self.blocks()`, `Effects.CreateDelayedTrigger` and `wasBlockedByThisTurn`.

**Cards** Defiant Vanguard · Noble Stand

### - [x] Characteristic-defining power and toughness (2 cards)

Coiling Woodworm counts Forests controlled by every player. Rusting Golem counts its own fade counters.
The relevant count changes the characteristic immediately. (CR 604.3, 613.4a)

**Engine support** ✅ `dynamicPower` with `DynamicAmounts.battlefield(Player.Each, …)` and `dynamicStats` with `DynamicAmounts.countersOnSelf`.

**Cards** Coiling Woodworm · Rusting Golem

### - [x] Combat casting windows (2 cards)

Angelic Favor is legal only during combat. Fog Patch narrows the window to the declare blockers step. (CR
506.1, 601.3)

**Engine support** ✅ `castOnlyDuring(Phase.COMBAT)` and `castOnlyDuring(Step.DECLARE_BLOCKERS)`.

**Cards** Angelic Favor · Fog Patch

### - [x] Defender (2 cards)

A creature with defender cannot attack. (CR 702.3)

**Engine support** ✅ `Keyword.DEFENDER`.

**Cards** Carrion Wall · Flowstone Wall

### - [x] Discard costs beyond Spellshapers (2 cards)

Any player can discard a card to Saproling Cluster. Volrath requires a creature card and uses that card’s
mana value to calculate the bonus. (CR 602.2, 701.9a)

**Engine support** ✅ `Costs.Discard` accepts a card filter and `DynamicAmounts.discardedAsCostTotalManaValue()` reads the payment.

**Cards** Saproling Cluster · Volrath the Fallen

### - [x] First strike (2 cards)

First strike allows a creature to deal combat damage in an earlier combat damage step. Chieftain en-Dal
grants it to attackers and Lashknife to the enchanted creature. (CR 702.7)

**Engine support** ✅ `Keyword.FIRST_STRIKE` through `Effects.GrantKeyword` or `GrantKeyword`.

**Cards** Chieftain en-Dal · Lashknife

### - [x] Hand size damage (2 cards)

At the beginning of each opponent’s upkeep, Rackling deals one damage for each card short of three.
Viseling deals one damage for each card beyond four. Both use the opponent’s hand size on resolution. (CR
503.1, 608.2h)

**Engine support** ✅ `Triggers.anOpponent.beginningOf(Step.UPKEEP)`, `DynamicAmounts.count(Player.TriggeringPlayer, Zone.HAND)` and `DynamicAmounts.nonNegative`.

**Cards** Rackling · Viseling

### - [x] Haste (2 cards)

Haste lets a creature attack and use abilities with the tap or untap symbol even if it came under its
controller’s control this turn. (CR 702.10)

**Engine support** ✅ `Keyword.HASTE` and `Effects.GrantKeyword`.

**Cards** Flowstone Strike · Shrieking Mogg

### - [x] Life gain after creature removal or damage (2 cards)

Avenger en-Dal exiles an attacker and gives its controller life equal to its last known toughness.
Vicious Hunger deals two damage to a creature and gives its caster two life even if the damage is
prevented. (CR 608.2c, 608.2h)

**Engine support** ✅ `Effects.GainLife` follows `Effects.Exile` or `Effects.DealDamage`. Avenger en-Dal records the controller and toughness with `storePlayer` and `storeNumber`.

**Cards** Avenger en-Dal · Vicious Hunger

### - [x] Pay one mana or suffer a consequence (2 cards)

Aether Barrier gives the caster of a creature spell the choice to pay one mana or sacrifice a permanent.
Daze counters its target unless that spell’s controller pays one mana. (CR 118.12a)

**Engine support** ✅ `Effects.PayOrSuffer` with `Player.TriggeringPlayer` and `Effects.CounterUnlessPays`.

**Cards** Aether Barrier · Daze

### - [x] Power and mana value limits on creature targets (2 cards)

Dominate sets a mana value ceiling with X. Topple checks the greatest power among all creatures,
including ties. Both restrictions apply when choosing the target and again on resolution. (CR 601.2c,
608.2b)

**Engine support** ✅ `TargetFilter.Creature.manaValueAtMostX()` and `compareNumericProperty` with `DynamicAmounts.battlefield(Player.Each, …).maxPower()`.

**Cards** Dominate · Topple

### - [x] Power of a sacrificed creature (2 cards)

Eye of Yawgmoth uses the power of the creature sacrificed to activate it. Rupture asks for the sacrifice
during resolution and deals that much damage. (CR 608.2h, 701.21a)

**Engine support** ✅ `Costs.Sacrifice` with `DynamicAmounts.sacrificedPower()` reads a cost payment. `Effects.SacrificeOwn` with `DynamicAmounts.totalPowerSacrificedThisWay()` reads a sacrifice during resolution.

**Cards** Eye of Yawgmoth · Rupture

### - [x] Protection from a color (2 cards)

Oraxid has protection from red and Voice of Truth from white. Protection prevents damage from sources of
that color and restricts targeting, attachments and blocking. (CR 702.16)

**Engine support** ✅ `KeywordAbility.Protection` with `ProtectionScope.Color`.

**Cards** Oraxid · Voice of Truth

### - [x] Putting lands onto the battlefield (2 cards)

Skyshroud Claim searches for up to two Forest cards, including nonbasic Forests. Terrain Generator puts a
basic land from hand onto the battlefield tapped. Neither uses the player’s land play. (CR 305.4)

**Engine support** ✅ `Patterns.Library.searchLibrary` with `SearchDestination.BATTLEFIELD` and `Patterns.Hand.putFromHand` with `entersTapped = true`.

**Cards** Skyshroud Claim · Terrain Generator

### - [x] Revealing the top of the library (2 cards)

Divining Witch’s controller names a card on resolution, exiles six cards, then reveals until a match. Eye
of Yawgmoth reveals a number based on the sacrificed creature’s power. Each ability puts at most one of
the revealed cards into hand and exiles the rest. (CR 701.20a, 608.2d)

**Engine support** ✅ `chooseCardName`, `Patterns.Library.revealUntilMatchToHand` and `Patterns.Library.lookAtTopAndKeep` with `revealed = true`.

**Cards** Divining Witch · Eye of Yawgmoth

### - [x] Shared activated abilities (2 cards)

Any player may activate Saproling Cluster. Mana Cache allows a player to remove a charge counter for
colorless mana only on their own turn before the end step. (CR 602.2)

**Engine support** ✅ `ActivationRestriction.AnyPlayerMay`, `OnlyDuringYourTurn` and `BeforeStep(Step.END)`.

**Cards** Mana Cache · Saproling Cluster

### - [x] Shroud (2 cards)

No player can target a permanent with shroud. Spiritual Asylum grants it to your creatures and lands
until the enchantment leaves the battlefield. (CR 702.18)

**Engine support** ✅ `Keyword.SHROUD` and `GrantKeyword`.

**Cards** Blastoderm · Spiritual Asylum

### - [x] Simultaneous choices from hands (2 cards)

Each player chooses cards privately. Mind Swords exiles the chosen cards together. Stronghold Gambit
reveals the choices together and puts all creature cards with the lowest mana value among the revealed
creatures onto the battlefield. (CR 101.4a, 701.20a)

**Engine support** ✅ `collectFrom(Player.ActivePlayerFirst)`, `chooseExactly` and `CollectionFilter.LeastManaValue` with a creature filter.

**Cards** Mind Swords · Stronghold Gambit

### - [x] Sorcery timing on activated abilities (2 cards)

Mind Slash and Parallax Nexus let you remove cards from an opponent’s hand only when you have priority
during your main phase with an empty stack. (CR 602.5d)

**Engine support** ✅ `TimingRule.SorcerySpeed`.

**Cards** Mind Slash · Parallax Nexus

### - [x] Trample (2 cards)

Once an attacker assigns lethal damage to its blockers, it can assign remaining damage to the player,
planeswalker or battle it is attacking. (CR 702.19)

**Engine support** ✅ `Keyword.TRAMPLE` and `Effects.GrantKeyword`.

**Cards** Nesting Wurm · Stampede Driver

### - [x] Assigning combat damage as though unblocked (1 card)

Rhox’s controller can assign its combat damage as though the creature were unblocked. The blocking
creatures can still assign their damage to Rhox. (CR 609.4, 510.1c)

**Engine support** ✅ `AssignCombatDamageAsUnblocked`.

**Cards** Rhox

### - [x] Becoming a target (1 card)

Mossdog grows when an opponent’s spell or ability targets it. (CR 603.2e)

**Engine support** ✅ `Triggers.self.becomesTarget(byOpponent = true)` and `Effects.AddCounters`.

**Cards** Mossdog

### - [x] Creature type choice (1 card)

Choose a creature type as Belbe’s Portal enters. Each activation lets you put a creature card of that
type from your hand onto the battlefield. (CR 614.1c, 607.1)

**Engine support** ✅ `EntersWithChoice(ChoiceType.CREATURE_TYPE)` and `Patterns.Hand.putFromHand` with `withChosenSubtype()`.

**Cards** Belbe's Portal

### - [x] Fear (1 card)

Only artifact creatures and black creatures can block a creature with fear. (CR 702.36)

**Engine support** ✅ `Keyword.FEAR`.

**Cards** Rathi Intimidator

### - [x] Islandwalk (1 card)

Islandwalk is the Island form of landwalk. Rootwater Commando cannot be blocked if the defending player
controls an Island. (CR 702.14)

**Engine support** ✅ `Keyword.ISLANDWALK`.

**Cards** Rootwater Commando

### - [x] Land animation (1 card)

Animate Land adds the creature type and sets base power and toughness to 3/3 for the turn. The land keeps
its existing land types and abilities. (CR 613.1d, 613.4b)

**Engine support** ✅ `Effects.BecomeCreature` leaves the land type intact.

**Cards** Animate Land

### - [x] Mill (1 card)

When Flint Golem becomes blocked, the defending player puts the top three cards of their library into
their graveyard. (CR 701.17a)

**Engine support** ✅ `Patterns.Library.mill` with `Player.DefendingPlayer`.

**Cards** Flint Golem

### - [x] Skipping a combat phase (1 card)

A player dealt combat damage by Blinding Angel skips their next combat phase. Multiple hits cause that
many upcoming combat phases to be skipped. (CR 614.10, 614.10a)

**Engine support** ✅ `Effects.SkipNextStepOrPhase` with `TurnPart.COMBAT_PHASE` and `Player.TriggeringPlayer`.

**Cards** Blinding Angel

### - [x] Upkeep damage to your own creature (1 card)

Spiteful Bully’s upkeep trigger requires a target creature you control. The Bully can target itself. (CR
115.1d, 603.3d)

**Engine support** ✅ `Triggers.you.beginningOf(Step.UPKEEP)` and `TargetFilter.Creature.youControl()`.

**Cards** Spiteful Bully
