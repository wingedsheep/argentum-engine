# Fifth Dawn (5DN) — Mechanics

Sunburst rewards spending different colours of mana on artifacts. Scry lets players plan their draws. Cards can appear in multiple groups.

### - [x] Sunburst (16 cards)

Count distinct colours spent to cast the spell. Creatures enter with that many +1/+1 counters. Other permanents get charge counters. Ignore type changes when determining which kind.

**Engine support** Keyword.SUNBURST and PermanentEntry

**Cards** Arcbound Wanderer, Baton of Courage, Clearwater Goblet, Engineered Explosives, Etched Oracle, Heliophial, Infused Arrows, Lunar Avenger, Opaline Bracers, Pentad Prism, Sawtooth Thresher, Skyreach Manta, Solarion, Spinal Parasite, Suncrusher, Suntouched Myr

### - [x] Flying (11 cards)

Only creatures with flying or reach can block these attackers.

**Engine support** Keyword.FLYING

**Cards** Advanced Hoverguard, Auriok Windwalker, Cackling Imp, Ebon Drake, Furnace Whelp, Hoverguard Sweepers, Mephidross Vampire, Qumulox, Skyhunter Prowler, Skyhunter Skirmisher, Skyreach Manta

### - [x] Equip (10 cards)

Attach Equipment to a creature you control at sorcery speed. Goblin Brawler cannot be equipped.

**Engine support** equipAbility and GroupFilter.attachedCreature

**Cards** Cranial Plating, Ensouled Scimitar, Grafted Wargear, Healer's Headdress, Helm of Kaldra, Horned Helm, Neurok Stealthsuit, Opaline Bracers, Paradise Mantle, Sparring Collar

### - [x] Charge counters (10 cards)

Artifacts spend these counters as a cost or use the current count to scale an effect.

**Engine support** CounterType.CHARGE and counter costs

**Cards** Baton of Courage, Clearwater Goblet, Energy Chamber, Engineered Explosives, Gemstone Array, Heliophial, Infused Arrows, Ion Storm, Opaline Bracers, Pentad Prism

### - [x] Scry (9 cards)

Look at the specified number of cards from the top of your library. Put any number on the bottom and the rest on top in any order.

**Engine support** Patterns.Library.scry

**Cards** Condescend, Eyes of the Watcher, Ferocious Charge, Fill with Fright, Lose Hope, Magma Jet, Serum Visions, Stand Firm, Tel-Jilad Justice

### - [x] Trample (7 cards)

Assign lethal damage to blockers before assigning excess damage to the defender.

**Engine support** Keyword.TRAMPLE

**Cards** Bringer of the Black Dawn, Bringer of the Blue Dawn, Bringer of the Green Dawn, Bringer of the Red Dawn, Bringer of the White Dawn, Cosmic Larva, Spark Elemental

### - [x] Entwine (5 cards)

Choose one mode, or pay the additional cost to choose both in printed order.

**Engine support** entwine and entwineModal

**Cards** Abuna's Chant, Plunge into Darkness, Rain of Rust, Rude Awakening, Spectral Shift

### - [x] Bringers (5 cards)

Pay one mana of each colour instead of the printed cost. Each Bringer has trample and a different upkeep trigger.

**Engine support** SelfAlternativeCost and upkeep triggers

**Cards** Bringer of the Black Dawn, Bringer of the Blue Dawn, Bringer of the Green Dawn, Bringer of the Red Dawn, Bringer of the White Dawn

### - [x] Beacons (5 cards)

Shuffle the spell back into its owner’s library as the final instruction during resolution.

**Engine support** Spell resolution and shuffle effects

**Cards** Beacon of Creation, Beacon of Destruction, Beacon of Immortality, Beacon of Tomorrows, Beacon of Unrest

### - [x] Affinity (4 cards)

Each matching permanent you control reduces the generic part of the cost by one. Mycosynth Golem also grants affinity to your artifact creature spells.

**Engine support** ModifySpellCost and CostReductionSource

**Cards** Blinkmoth Infusion, Into Thin Air, Mycosynth Golem, Qumulox

### - [x] Token creation (4 cards)

Create an Insect, Beast, Pincher or legendary Avatar.

**Engine support** Effects.CreateToken and FifthDawnSet.tokenArt

**Cards** Beacon of Creation, Bringer of the Green Dawn, Helm of Kaldra, Summoning Station

### - [x] Stations (4 cards)

Each Station may untap when a matching permanent enters or moves from play to the graveyard.

**Engine support** Triggered abilities and Effects.Untap

**Cards** Blasting Station, Grinding Station, Salvaging Station, Summoning Station

### - [x] Enchant (3 cards)

Put an Aura on a legal host and apply its effects while it remains attached.

**Engine support** auraTarget and Triggers.attached

**Cards** Dawn's Reflection, Disruption Aura, Stasis Cocoon

### - [x] Haste (3 cards)

The creature can attack and use its tap abilities as soon as it enters.

**Engine support** Keyword.HASTE

**Cards** Iron-Barb Hellion, Spark Elemental, Vulshok Sorcerer

### - [x] Vigilance (3 cards)

Attacking does not tap the creature.

**Engine support** Keyword.VIGILANCE

**Cards** Loxodon Stalwart, Raksha Golden Cub, Skyhunter Prowler

### - [x] Double (3 cards)

Double each amount in a mana pool or double a counter count or life total.

**Engine support** DynamicAmounts.unspentMana, counter effects and dynamic life totals

**Cards** Beacon of Immortality, Doubling Cube, Solarion

### - [x] First strike (2 cards)

The creature deals combat damage in the first combat damage step.

**Engine support** Keyword.FIRST_STRIKE

**Cards** Goblin Brawler, Razormane Masticore

### - [x] Modular (1 card)

Arcbound Wanderer uses sunburst for its entry counters. When it dies, its controller may put as many +1/+1 counters as it last had on a target artifact creature.

**Engine support** Keyword.MODULAR, Keyword.SUNBURST and DynamicAmounts.lastKnownPlusOneCounters

**Cards** Arcbound Wanderer

### - [x] Imprint (1 card)

An ability exiles cards and another ability on the same object can refer to those cards.

**Engine support** CardSource.FromLinkedExile and hidden exile

**Cards** Summoner's Egg

### - [x] Reach (1 card)

The creature can block a creature with flying.

**Engine support** Keyword.REACH

**Cards** Arachnoid

### - [x] Protection (1 card)

Matching sources cannot damage, enchant, equip, block or target the protected permanent.

**Engine support** KeywordAbility and protection filters

**Cards** Auriok Champion

### - [x] Fear (1 card)

Only black creatures and artifact creatures can block the attacker.

**Engine support** Keyword.FEAR

**Cards** Desecration Elemental

### - [x] Flash (1 card)

The controller can cast the spell whenever they could cast an instant.

**Engine support** Keyword.FLASH

**Cards** Baton of Courage

### - [x] Defender (1 card)

The creature cannot attack.

**Engine support** Keyword.DEFENDER

**Cards** Razorgrass Screen

### - [x] Regenerate (1 card)

A shield replaces the next destruction with tapping, damage removal and removal from combat.

**Engine support** Effects.Regenerate

**Cards** Tel-Jilad Lifebreather

### - [x] Double strike (1 card)

Deal combat damage in both combat damage steps.

**Engine support** Keyword.DOUBLE_STRIKE

**Cards** Skyhunter Skirmisher

### - [x] Mill (1 card)

Put cards from the top of a library into the graveyard.

**Engine support** Effects.Mill

**Cards** Grinding Station
