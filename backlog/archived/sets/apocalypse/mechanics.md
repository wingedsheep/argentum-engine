# Apocalypse (APC) — Mechanics

Apocalypse rewards enemy color pairs. A third color can unlock both kicker costs of a Volver or the stronger effect of a Sanctuary. Cards can appear in several groups.

### - [x] Kicker (13 cards)

The Volvers have two independent kicker costs. Both can contribute counters and abilities as they enter. Emblazoned Golem’s variable kicker requires distinct colors.

**Engine support** KeywordAbility.kicker, EntersWithCounters and EntersWithAbilities

**Cards** Anavolver, Cetavolver, Degavolver, Desolation Angel, Desolation Giant, Dwarven Landslide, Emblazoned Golem, Illuminate, Jilt, Necravolver, Orim's Thunder, Rakavolver, Strength of Night

### - [x] Enchant (9 cards)

An Aura targets its host as a spell. Static and triggered abilities then use the attached permanent.

**Engine support** TargetObject, GroupFilter.attachedCreature and Triggers.attached

**Cards** Bloodfire Infusion, Coalition Flag, Foul Presence, Manacles of Decay, Quicksilver Dagger, Shield of Duty and Reason, Soul Link, Squee's Embrace, Yavimaya's Embrace

### - [x] Flying (8 cards)

Only creatures with flying or reach can block a flying attacker.

**Engine support** Keyword.FLYING

**Cards** Coastal Drake, Desolation Angel, Gaea's Skyfolk, Haunted Angel, Helionaut, Lightning Angel, Living Airship, Whirlpool Drake

### - [x] Regenerate (7 cards)

A regeneration shield can replace a destruction event this turn.

**Engine support** Effects.Regenerate

**Cards** Anavolver, Cromat, Degavolver, Grave Defiler, Living Airship, Spectral Lynx, Spiritmonger

### - [x] Trample (4 cards)

An attacker can assign excess damage beyond lethal damage on its blockers.

**Engine support** Keyword.TRAMPLE

**Cards** Fungal Shambler, Kavu Mauler, Penumbra Wurm, Sylvan Messenger

### - [x] Haste (3 cards)

A creature with haste can attack or tap to pay a cost on the turn it enters.

**Engine support** Keyword.HASTE

**Cards** Goblin Ringleader, Lightning Angel, Minotaur Tactician

### - [x] Domain (2 cards)

Count the distinct basic land types among the indicated player’s lands.

**Engine support** DynamicAmounts.domain

**Cards** Evasive Action, Planar Despair

### - [x] Defender (1 card)

The creature cannot attack without an effect allowing it to do so.

**Engine support** Keyword.DEFENDER

**Cards** Jungle Barrier

### - [x] First strike (1 card)

First strike creates an earlier combat damage step.

**Engine support** Keyword.FIRST_STRIKE

**Cards** Enlistment Officer

### - [x] Flash (1 card)

The spell can be cast whenever its controller could cast an instant.

**Engine support** Keyword.FLASH

**Cards** Mystic Snake

### - [x] Protection (1 card)

Protection restricts targeting, attachments and blocking, and prevents damage from sources with the specified quality.

**Engine support** Protection filters

**Cards** Spectral Lynx

### - [x] Vigilance (1 card)

Attacking does not tap this creature.

**Engine support** Keyword.VIGILANCE

**Cards** Lightning Angel

### - [x] Flagbearers (3 cards)

An opponent must choose at least one legal Flagbearer when casting a targeted spell or activating a targeted ability if possible.

**Engine support** OpponentsMustTargetSubtype and target validation

**Cards** Coalition Flag · Coalition Honor Guard · Standard Bearer

### - [x] Sanctuaries (5 cards)

At upkeep, check for permanents of one or both indicated colors. A permanent of both colors meets both conditions.

**Engine support** Triggers.you.beginningOf, interveningIf, Conditions.Any and Conditions.All

**Cards** Ana Sanctuary · Ceta Sanctuary · Dega Sanctuary · Necra Sanctuary · Raka Sanctuary

### - [x] Split cards (5 cards)

The caster chooses one half to cast. Each face supplies its own cost, targets and effects.

**Engine support** CardLayout.SPLIT and face

**Cards** Fire // Ice · Illusion // Reality · Life // Death · Night // Day · Order // Chaos

### - [x] Disciples (5 cards)

Each creature taps and spends mana of one of its two enemy colors to activate a corresponding ability.

**Engine support** Costs.Composite

**Cards** Ana Disciple · Ceta Disciple · Dega Disciple · Necra Disciple · Raka Disciple

### - [x] Whirlpool creatures (3 cards)

Shuffle a hand into its owner’s library and draw the same number of cards.

**Engine support** Patterns.Hand.wheelEffect

**Cards** Whirlpool Drake · Whirlpool Rider · Whirlpool Warrior

### - [x] Penumbra creatures (3 cards)

When the creature dies, its controller creates a black token matching its size and creature type.

**Engine support** Triggers.self.dies and Effects.CreateToken

**Cards** Penumbra Bobcat · Penumbra Kavu · Penumbra Wurm

### - [x] Enemy pain lands (5 cards)

Tap for colorless mana or take one damage to add mana of one of the two colors.

**Engine support** Mana abilities and Effects.DealDamage

**Cards** Battlefield Forge · Caves of Koilos · Llanowar Wastes · Shivan Reef · Yavimaya Coast
