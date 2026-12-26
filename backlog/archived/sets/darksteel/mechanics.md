# Darksteel (DST) — Mechanics

Modular rewards keeping another artifact creature in play. Indestructible makes exile and bounce important answers to artifacts. Cards can appear in multiple groups.

### - [x] Flying (14 cards)

Only creatures with flying or reach can block these attackers.

**Engine support** Keyword.FLYING

**Cards** Arcbound Stinger, Chromescale Drake, Darksteel Gargoyle, Drill-Skimmer, Eater of Days, Emissary of Despair, Emissary of Hope, Furnace Dragon, Grimclaw Bats, Hoverguard Observer, Neurok Prodigy, Pristine Angel, Pteron Ghost, Spire Golem

### - [x] Equip (12 cards)

Attach Equipment to a creature you control at sorcery speed. Leonin Shikari lets you equip whenever you could cast an instant.

**Engine support** equipAbility and GroupFilter.attachedCreature

**Cards** Heartseeker, Leonin Bola, Nemesis Mask, Shield of Kaldra, Skullclamp, Specter's Shroud, Spellbinder, Surestrike Trident, Sword of Fire and Ice, Sword of Light and Shadow, Vulshok Morningstar, Whispersilk Cloak

### - [x] Modular (11 cards)

Modular N puts N +1/+1 counters on the creature as it enters. When it dies, its controller may put as many +1/+1 counters as it last had on a target artifact creature.

**Engine support** modular(n), EntersWithCounters and DynamicAmounts.lastKnownPlusOneCounters

**Cards** Arcbound Bruiser, Arcbound Crusher, Arcbound Fiend, Arcbound Hybrid, Arcbound Lancer, Arcbound Overseer, Arcbound Ravager, Arcbound Reclaimer, Arcbound Slith, Arcbound Stinger, Arcbound Worker

### - [x] Charge counters (9 cards)

Noncreature artifacts use charge counters to store resources or track progress across turns.

**Engine support** CounterType.CHARGE and counter costs

**Cards** Aether Vial, Arcane Spyglass, Chimeric Egg, Coretapper, Darksteel Reactor, Dismantle, Mirrodin's Core, Spawning Pit, Talon of Pain

### - [x] Affinity (8 cards)

Each matching permanent you control reduces the generic part of the cost by one. The Golems count specific basic land types.

**Engine support** ModifySpellCost and CostReductionSource

**Cards** Chromescale Drake, Dross Golem, Furnace Dragon, Oxidda Golem, Quicksilver Behemoth, Razor Golem, Spire Golem, Tangle Golem

### - [x] Indestructible (8 cards)

Effects that destroy and state-based actions for lethal damage leave the permanent in play. Sacrifice, exile and zero toughness can still remove it.

**Engine support** Keyword.INDESTRUCTIBLE and GrantKeyword

**Cards** Darksteel Brute, Darksteel Citadel, Darksteel Colossus, Darksteel Gargoyle, Darksteel Ingot, Darksteel Pendant, Darksteel Reactor, Myr Matrix

### - [x] Token creation (8 cards)

Effects create creatures with defined colours, stats, types and abilities. Gemini Engine measures its power and toughness when the trigger resolves.

**Engine support** Effects.CreateToken and DarksteelSet.tokenArt

**Cards** Gemini Engine, Genesis Chamber, Infested Roothold, Myr Matrix, Pulse of the Tangle, Spawning Pit, Wand of the Elements, Wirefly Hive

### - [x] Entwine (6 cards)

Choose one mode, or pay the additional cost to choose both in printed order.

**Engine support** entwine and entwineModal

**Cards** Barbed Lightning, Reap and Sow, Savage Beating, Second Sight, Shriveling Rot, Stir the Pride

### - [x] Echoing spells (5 cards)

The effect spreads to other objects with the same name as the target.

**Engine support** name matching against the chosen target

**Cards** Echoing Calm, Echoing Courage, Echoing Decay, Echoing Ruin, Echoing Truth

### - [x] Pulses (5 cards)

After the first instruction, compare resources. If the condition holds, return the resolving card to its owner’s hand.

**Engine support** conditional effects and movement from the stack

**Cards** Pulse of the Dross, Pulse of the Fields, Pulse of the Forge, Pulse of the Grid, Pulse of the Tangle

### - [x] Imprint (3 cards)

An ability exiles cards and another ability on the same object can refer to those cards.

**Engine support** CardSource.FromLinkedExile and copyCards

**Cards** Death-Mask Duplicant, Panoptic Mirror, Spellbinder

### - [x] Enchant (3 cards)

Put an Aura on a legal host and apply its effects while it remains attached.

**Engine support** auraTarget and Triggers.attached

**Cards** Carry Away, Psychic Overload, Screams from Within

### - [x] Trample (3 cards)

Assign lethal damage to blockers before assigning excess damage to the defender.

**Engine support** Keyword.TRAMPLE

**Cards** Arcbound Crusher, Darksteel Colossus, Eater of Days

### - [x] Protection (2 cards)

Matching sources cannot damage, enchant, equip, block or target the protected permanent.

**Engine support** KeywordAbility and protection filters

**Cards** Infested Roothold, Tel-Jilad Outrider

### - [x] Fear (2 cards)

Only black creatures and artifact creatures can block the attacker.

**Engine support** Keyword.FEAR

**Cards** Arcbound Fiend, Dross Golem

### - [x] Haste (2 cards)

The creature can attack and use its tap abilities as soon as it enters.

**Engine support** Keyword.HASTE

**Cards** Arcbound Hybrid, Oxidda Golem

### - [x] Reach (1 card)

The creature can block a creature with flying.

**Engine support** Keyword.REACH

**Cards** Tangle Spider

### - [x] Flash (1 card)

The controller can cast the spell whenever they could cast an instant.

**Engine support** Keyword.FLASH

**Cards** Tangle Spider

### - [x] Vigilance (1 card)

Attacking does not tap the creature.

**Engine support** Keyword.VIGILANCE

**Cards** Razor Golem

### - [x] Defender (1 card)

The creature cannot attack.

**Engine support** Keyword.DEFENDER

**Cards** Infested Roothold

### - [x] First strike (1 card)

The creature deals combat damage in the first combat damage step.

**Engine support** Keyword.FIRST_STRIKE

**Cards** Arcbound Lancer

### - [x] Regenerate (1 card)

A shield replaces the next destruction with tapping, damage removal and removal from combat.

**Engine support** Effects.Regenerate

**Cards** Pteron Ghost

### - [x] Scry (1 card)

Look at the top card of your library and leave it there or put it on the bottom.

**Engine support** Patterns.Library.scry

**Cards** Darksteel Pendant

### - [x] Opening hand (1 card)

A player who could mulligan can exile their hand and draw that many new cards. The new hand costs no additional mulligan.

**Engine support** AbilityFlag.EXILE_HAND_BEFORE_MULLIGAN

**Cards** Serum Powder

### - [x] Minimum spell cost (1 card)

While untapped, Trinisphere raises the final mana requirement to three if other cost adjustments leave it lower.

**Engine support** CostModification.MinimumMana

**Cards** Trinisphere
