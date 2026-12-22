# Visions (VIS) — Mechanics

The 167 cards in Visions use the mechanics and recurring patterns below. A checked box means the engine can express the pattern. Individual implementations are tracked in [cards.md](cards.md). A card may appear under several headings.

The keyword lists cover printed abilities. A separate entry covers effects that phase permanents in or out. The two forms of landwalk share one entry.

Rules references use the [Magic Comprehensive Rules](https://magic.wizards.com/en/rules). The [SDK language reference](../../../../docs/card-sdk-language-reference.md) describes the listed primitives.

### - [x] Sacrifice as an activation cost (19 cards)

The sacrifice is paid during activation, before opponents can respond (CR 602.1a and 701.21).

**Engine support** `Costs.SacrificeSelf`, `Costs.Sacrifice` and `Costs.Composite`. Magma Mine reads the sacrificed permanent’s last known counters.

**Cards** Army Ants, Brass-Talon Chimera, Daraja Griffin, Dark Privilege, Diamond Kaleidoscope, Giant Caterpillar, Iron-Heart Chimera, Kyscu Drake, Lead-Belly Chimera, Magma Mine, Necrosavant, Quicksand, Resistance Fighter, Snake Basket, Squandered Resources, Tin-Wing Chimera, Triangle of War, Urborg Mindsucker, Wake of Vultures

### - [x] Flying (18 cards)

A flyer can be blocked only by a creature with flying or reach (CR 702.9).

**Engine support** `Keyword.FLYING`.

**Cards** Archangel, Bogardan Phoenix, Breezekeeper, Cloud Elemental, Daraja Griffin, Firestorm Hellkite, Freewind Falcon, Guiding Spirit, Kyscu Drake, Rainbow Efreet, Shimmering Efreet, Shrieking Drake, Spitting Drake, Tempest Drake, Tin-Wing Chimera, Viashivan Dragon, Wake of Vultures, Waterspout Djinn

### - [x] Return a land to hand (12 cards)

Returning lands pays activation or casting costs, keeps a permanent in play or happens during the next untap step. The original permanent changes zones (CR 400.7, 602.1a and 603.6a).

**Engine support** `Costs.additional.ReturnXToHand`, `Costs.pay.ReturnToHand`, entry triggers and filtered pipeline moves.

**Cards** Bull Elephant, Coral Atoll, Dormant Volcano, Everglades, Flooded Shoreline, Infernal Harvest, Jungle Basin, Karoo, Ovinomancer, Quirion Ranger, Undiscovered Paradise, Waterspout Djinn

### - [x] Enchant (11 cards)

The enchant ability limits what an Aura can target and what it can stay attached to (CR 702.5).

**Engine support** `auraTarget` with `TargetObject` and the appropriate `TargetFilter`.

**Cards** Betrayal, Dark Privilege, Death Watch, Mob Mentality, Mortal Wound, Mystic Veil, Relic Ward, Spider Climb, Sun Clasp, Vampirism, Vanishing

### - [x] Phasing by spell or ability (8 cards)

Permanents can phase out directly. Attached permanents normally follow them, without a zone change or an entry trigger (CR 702.26).

**Engine support** `Effects.PhaseOut` and `Effects.PerformPhasing` support targeted effects and simultaneous phasing.

**Cards** Equipoise, Rainbow Efreet, Shimmering Efreet, Teferi's Honor Guard, Teferi's Realm, Time and Tide, Vanishing, Vision Charm

### - [x] Destruction that forbids regeneration (7 cards)

The destruction bypasses regeneration shields. Indestructible still applies (CR 701.8 and 701.19c).

**Engine support** `Effects.Destroy`, `Effects.DestroyAll` and pipeline `destroy` accept `noRegenerate = true`.

**Cards** Corrosion, Eye of Singularity, Knight of the Mists, Nekrataal, Ovinomancer, Retribution of the Meek, Suleiman's Legacy

### - [x] Flanking (6 cards)

Each blocker without flanking gets −1/−1 until end of turn when it blocks this attacker (CR 702.25).

**Engine support** `Keyword.FLANKING` supplies the trigger for each qualifying blocker.

**Cards** Fallen Askari, Knight of the Mists, Knight of Valor, Suq'Ata Lancer, Teferi's Honor Guard, Zhalfirin Crusader

### - [x] Charms (5 cards)

The caster chooses one mode and then chooses targets for that mode (CR 700.2 and 115.8).

**Engine support** `modal(chooseCount = 1)` with targets declared in each `mode`.

**Cards** Emerald Charm, Funeral Charm, Hearth Charm, Hope Charm, Vision Charm

### - [x] Cumulative upkeep (5 cards)

At the beginning of the controller’s upkeep, add an age counter, then sacrifice the permanent unless its controller pays the cost once for every age counter on it (CR 702.24).

**Engine support** `cumulativeUpkeep` takes the printed mana cost, including colored costs.

**Cards** Corrosion, Elephant Grass, Firestorm Hellkite, Heat Wave, Juju Bubble

### - [x] Damage prevention (5 cards)

These effects prevent a specified amount of damage, the next damage from a chosen source or combat damage from a creature (CR 615).

**Engine support** `Effects.PreventDamage` and `Effects.PreventAllDamageDealtBy`.

**Cards** Gossamer Chains, Honorable Passage, Remedy, Resistance Fighter, Righteous Aura

### - [x] Flash with a cleanup sacrifice (5 cards)

Casting outside sorcery timing using this permission creates a delayed sacrifice at the next cleanup step (CR 117.1a, 603.7 and 514.3a).

**Engine support** `flashSacrificeAtStep = Step.CLEANUP` tracks use of that permission.

**Cards** Mystic Veil, Necromancy, Parapet, Relic Ward, Spider Climb

### - [x] Trample (5 cards)

An attacker can assign excess damage to the player, planeswalker or battle it attacks after assigning lethal damage to its blockers (CR 702.19).

**Engine support** `Keyword.TRAMPLE`.

**Cards** Aku Djinn, Firestorm Hellkite, Kookus, Lead-Belly Chimera, Stampeding Wildebeests

### - [x] Two-mana land cycle (5 cards)

These lands enter tapped. Their entry trigger makes the controller return an untapped land of the specified type or sacrifice the new land. Tapping one produces colorless and colored mana together (CR 603.6a and 605.1a).

**Engine support** `EntersTapped`, `Triggers.self.enters()`, filtered land selection and a mana ability.

**Cards** Coral Atoll, Dormant Volcano, Everglades, Jungle Basin, Karoo

### - [x] Variable mana costs (5 cards)

The announced value of X governs the mana payment and the effect or entry counters (CR 107.3).

**Engine support** `DynamicAmounts.xValue()` and `EntersWithDynamicCounters`.

**Cards** Crypt Rats, Phyrexian Marauder, Prosperity, Rock Slide, Snake Basket

### - [x] Additional spell costs (4 cards)

The caster returns lands, sacrifices permanents or discards their hand while paying to cast the spell (CR 118.8).

**Engine support** `additionalCost` and `Costs.additional`.

**Cards** Infernal Harvest, Kaervek's Spite, Natural Order, Wicked Reward

### - [x] Chimera cycle (4 cards)

Sacrificing one Chimera gives a target Chimera a +2/+2 counter and a keyword with no stated ending (CR 122.1 and 611.2a).

**Engine support** `CounterType.PLUS_TWO_PLUS_TWO` and `Effects.GrantKeyword` with `Duration.Permanent`.

**Cards** Brass-Talon Chimera, Iron-Heart Chimera, Lead-Belly Chimera, Tin-Wing Chimera

### - [x] Creature tokens (4 cards)

Effects create a token with defined types, colors, power and toughness (CR 701.7).

**Engine support** `Effects.CreateToken`, including variable counts, artifact creatures and delayed creation.

**Cards** Diamond Kaleidoscope, Giant Caterpillar, Ovinomancer, Snake Basket

### - [x] Delayed card draw (4 cards)

The spell or entry trigger schedules a card draw at the next turn’s upkeep, even when that upkeep belongs to another player (CR 603.7).

**Engine support** `Effects.CreateDelayedTrigger` with `Step.UPKEEP` and `DelayedTriggerTiming.NEXT_TURN`.

**Cards** Feral Instinct, Foreshadow, Solfatara, Vampirism

### - [x] First strike (4 cards)

A first striker deals combat damage in an earlier damage step than creatures without first strike or double strike (CR 702.7).

**Engine support** `Keyword.FIRST_STRIKE`.

**Cards** Brass-Talon Chimera, Longbow Archer, Nekrataal, Talruum Champion

### - [x] Regenerate (4 cards)

A shield replaces the next destruction this turn by tapping the permanent, clearing its marked damage and removing it from combat (CR 701.19).

**Engine support** `Effects.Regenerate` supports a `whenRegenerated` trigger for Matopi Golem.

**Cards** Dark Privilege, Matopi Golem, River Boa, Wake of Vultures

### - [x] World enchantments (4 cards)

Only the most recent world permanent remains. A tie for shortest time with the world supertype puts every world permanent into its owner’s graveyard (CR 704.5k).

**Engine support** The world supertype and `WorldRuleCheck`.

**Cards** Elkin Lair, Eye of Singularity, Pillar Tombs of Aku, Teferi's Realm

### - [x] Divided damage or prevention (3 cards)

The caster specifies how much each target receives as part of casting (CR 601.2d).

**Engine support** `Effects.DividedDamage` and `Effects.PreventDamage(dividedAmongTargets = true)`.

**Cards** Infernal Harvest, Remedy, Rock Slide

### - [x] Mill (3 cards)

A player puts cards from the top of their library into their graveyard (CR 701.17).

**Engine support** `Patterns.Library.mill` and the pipeline `mill` step.

**Cards** Foreshadow, Song of Blood, Vision Charm

### - [x] Phasing (3 cards)

Before a player untaps, their permanents with phasing phase out while permanents that phased out under their control phase in (CR 702.26).

**Engine support** `Keyword.PHASING`.

**Cards** Breezekeeper, Katabatic Winds, Shimmering Efreet

### - [x] Unblocked attack triggers (3 cards)

The trigger waits until blockers are declared. Two creatures can give up their combat damage for another effect and one gives a poison counter (CR 508.3f and 509.3g).

**Engine support** `Triggers.self.attacksAndIsntBlocked()` and `AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE`.

**Cards** Dwarven Vigilantes, Pygmy Hippo, Suq'Ata Assassin

### - [x] Vigilance (3 cards)

Attacking does not cause the creature to tap (CR 702.20).

**Engine support** `Keyword.VIGILANCE`.

**Cards** Archangel, Iron-Heart Chimera, Tempest Drake

### - [x] Draw-step hand changes (2 cards)

A draw-step trigger changes the active player’s hand after the normal draw (CR 504.1 and 603.1).

**Engine support** `Triggers.anyPlayer.beginningOf(Step.DRAW)` and hand pipelines.

**Cards** Anvil of Bogardan, Teferi's Puzzle Box

### - [x] Haste (2 cards)

The creature can attack and activate abilities with a tap or untap symbol without waiting a turn (CR 702.10).

**Engine support** `Keyword.HASTE`.

**Cards** Suq'Ata Lancer, Viashino Sandstalker

### - [x] Landwalk (2 cards)

Islandwalk and swampwalk prevent blocking when the defending player controls the corresponding land type (CR 702.14).

**Engine support** `Keyword.ISLANDWALK` and `Keyword.SWAMPWALK`.

**Cards** River Boa, Warthog

### - [x] Named creature interactions (2 cards)

A name check gates the upkeep trigger or restricts the creatures that can be sacrificed and the card that can be found (CR 603.4 and 701.23).

**Engine support** `GameObjectFilter.named`, `interveningIf` and `Patterns.Library.searchLibrary`.

**Cards** Kookus, Kyscu Drake

### - [x] Protection (2 cards)

The stated quality restricts targeting, attachment and blocking, and damage from matching sources is prevented (CR 702.16).

**Engine support** `KeywordAbility.Protection` with `ProtectionScope.Color`.

**Cards** Freewind Falcon, Scalebane's Elite

### - [x] Fear (1 card)

Only artifact creatures and black creatures can block this creature (CR 702.36).

**Engine support** `Keyword.FEAR`.

**Cards** Suq'Ata Assassin

### - [x] Fight (1 card)

Each creature deals noncombat damage equal to its power to the other (CR 701.14).

**Engine support** `Effects.Fight`.

**Cards** Triangle of War

### - [x] Flash (1 card)

This spell can be cast any time its controller could cast an instant (CR 702.8).

**Engine support** `Keyword.FLASH`.

**Cards** King Cheetah

### - [x] Reach (1 card)

This creature can block creatures with flying (CR 702.17).

**Engine support** `Keyword.REACH`.

**Cards** Longbow Archer
