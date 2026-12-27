# Guildpact (GPT) — Mechanics

The keywords below count printed abilities. The cycle descriptions also cover the cards that grant those abilities.

### - [x] Flying (16 cards)

Only flying or reach can block these creatures. The cards use `Keyword.FLYING`.

Angel of Despair, Belfry Spirit, Blind Hunter, Daggerclaw Imp, Djinn Illuminatus, Graven Dominator, Harrier Griffin, Mourning Thrull, Niv-Mizzet, the Firemind, Shrieking Grotesque, Skarrgan Firebird, Skeletal Vampire, Sky Swallower, Stratozeppelid, Torch Drake, Wee Dragonauts

### - [x] Bloodthirst (11 cards)

The creature enters with +1/+1 counters if an opponent took damage this turn. `Patterns.Mechanic.bloodthirst` handles fixed counts. Petrified Wood-Kin uses `EntersWithDynamicCounters` and sums the damage opponents received.

Battering Wurm, Bloodscale Prowler, Burning-Tree Bloodscale, Ghor-Clan Savage, Gristleback, Petrified Wood-Kin, Rabble-Rouser, Scab-Clan Mauler, Skarrgan Firebird, Skarrgan Pit-Skulk, Skarrgan Skybreaker

### - [x] Enchant (10 cards)

Each Aura declares its legal attachment with `auraTarget`. Wurmweaver Coil requires a green creature.

Beastmaster's Magemark, Fencer's Magemark, Guardian's Magemark, Hypervolt Grasp, Infiltrator's Magemark, Necromancer's Magemark, Pillory of the Sleepless, Shadow Lance, Sinstriker's Will, Wurmweaver Coil

### - [x] Haunt (10 cards)

A dying creature or a resolving spell goes to the graveyard, then a triggered ability exiles the card haunting a target creature. When that creature dies, the card in exile triggers again with fresh targets and modes. The `haunt` builder links the two objects and handles both kinds of source.

Absolver Thrull, Belfry Spirit, Benediction of Moons, Blind Hunter, Cry of Contrition, Exhumer Thrull, Graven Dominator, Orzhov Euthanist, Orzhov Pontiff, Seize the Soul

### - [x] Replicate (9 spells, 1 grant)

Each payment of `KeywordAbility.replicate` adds a copy when the cast trigger resolves. Copies can have different targets. Djinn Illuminatus grants replicate to instant and sorcery spells.

Djinn Illuminatus, Gigadrowse, Leap of Flame, Mimeofacture, Pyromatics, Shattering Spree, Siege of Towers, Thunderheads, Train of Thought, Vacuumelt

### - [x] Enchanted creatures (7 cards)

The five Magemarks use `enchanted()` to benefit every enchanted creature their controller controls, regardless of who controls the Auras. Skyrider Trainee and Gatherer of Graces reward enchanting themselves.

Beastmaster's Magemark, Fencer's Magemark, Gatherer of Graces, Guardian's Magemark, Infiltrator's Magemark, Necromancer's Magemark, Skyrider Trainee

### - [x] Guild mana (6 cards)

Each guild has a Signet and a land that enters tapped and returns a land to hand. The Signets convert one mana to two colors through mana abilities. The lands use `EntersTapped` and a mandatory choice on entry.

Gruul Signet, Gruul Turf, Izzet Boilerworks, Izzet Signet, Orzhov Basilica, Orzhov Signet

### - [x] Off-color mana (6 cards)

An entry trigger checks whether the appropriate color of mana was spent to cast the creature. `Conditions.ManaSpentToCastIncludes` gates both triggering and resolution.

Gruul Scrapper, Ogre Savant, Revenant Patriarch, Shrieking Grotesque, Steamcore Weird, Tin Street Hooligan

### - [x] Rusalkas (5 cards)

Each Spirit trades one mana and a creature for an effect. `Costs.Composite` combines the payment with the sacrifice, which can include the Rusalka itself.

Drowned Rusalka, Martyred Rusalka, Plagued Rusalka, Scorched Rusalka, Starved Rusalka

### - [x] Leylines (5 cards)

Each enchantment can start on the battlefield from its controller’s opening hand through `mayBeginGameOnBattlefield()`.

Leyline of Lifeforce, Leyline of Lightning, Leyline of Singularity, Leyline of the Meek, Leyline of the Void

### - [x] Nephilim (5 cards)

Each four-color creature rewards a different strategy. Their triggers use combat damage, attacking, casting spells or a spell targeting just one creature.

Dune-Brood Nephilim, Glint-Eye Nephilim, Ink-Treader Nephilim, Witch-Maw Nephilim, Yore-Tiller Nephilim

### - [x] Shock lands (3 cards)

These dual lands have two basic land types and enter tapped unless their controller pays two life.

Godless Shrine, Steam Vents, Stomping Ground

### - [x] Defender (3 cards)

The creature cannot attack. Implemented with `Keyword.DEFENDER`.

Order of the Stars, Souls of the Faultless, Vertigo Spawn

### - [x] Regenerate (3 cards)

A regeneration shield replaces the next destruction this turn with tapping, removing marked damage and removing the creature from combat. Implemented with `Effects.Regenerate`.

Gatherer of Graces, Restless Bones, Skeletal Vampire

### - [x] Trample (3 cards)

After assigning lethal damage to all blockers, the attacker may assign excess damage to what it attacked. Implemented with `Keyword.TRAMPLE`.

Borborygmos, Giant Solifuge, Scab-Clan Mauler

### - [x] Equip (1 card)

The Equipment can be attached to a target creature you control at sorcery speed. Implemented with `equipAbility`.

Sword of the Paruns

### - [x] First strike (1 card)

The creature deals combat damage in the first combat damage step. Implemented with `Keyword.FIRST_STRIKE`.

Ghor-Clan Bloodscale

### - [x] Flash (1 card)

The Aura can be cast whenever its controller could cast an instant. Implemented with `Keyword.FLASH`.

Guardian's Magemark

### - [x] Haste (1 card)

The creature can attack and pay tap costs as soon as its controller gains control of it. Implemented with `Keyword.HASTE`.

Giant Solifuge

### - [x] Hexproof (1 card)

Opponents cannot target the creature with their spells or abilities. Implemented with `Keyword.HEXPROOF`.

Silhana Ledgewalker

### - [x] Nonbasic landwalk (1 card)

The creature cannot be blocked if the defending player controls a nonbasic land. Implemented with `Keyword.NONBASIC_LANDWALK`.

Dryad Sophisticate

### - [x] Protection (1 card)

Protection from instants prevents damage and targeting by instant sources. Implemented with `KeywordAbility.Protection`.

Petrified Wood-Kin

### - [x] Reach (1 card)

The creature can block creatures with flying. Implemented with `Keyword.REACH`.

Silhana Starfletcher

### - [x] Shroud (1 card)

The creature cannot be targeted by spells or abilities. Implemented with `Keyword.SHROUD`.

Giant Solifuge

### - [x] Vigilance (1 card)

Attacking does not tap the creature. Implemented with `Keyword.VIGILANCE`.

Lionheart Maverick
