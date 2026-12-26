# Planeshift (PLS) — Mechanics

Planeshift rewards decks that combine colors. The Familiars reduce costs, Lairs fix mana, and creatures with return abilities can reuse other creatures’ entry triggers. Cards may appear in several groups.

### - [x] Kicker (16 cards)

Players choose extra costs as they cast the spell. The Battlemages have two separate choices and each paid kicker produces its own entry trigger.

**Engine support** KeywordAbility.kicker, Conditions.WasKickedWithFirstKicker, Conditions.WasKickedWithSecondKicker and cast choice checks

**Cards** Arctic Merfolk, Bog Down, Dralnu's Pet, Falling Timber, Magma Burst, Nightscape Battlemage, Orim's Chant, Phyrexian Scuta, Pollen Remedy, Primal Growth, Rushing River, Stormscape Battlemage, Sunscape Battlemage, Thornscape Battlemage, Thunderscape Battlemage, Waterspout Elemental

### - [x] Flying (11 cards)

Only creatures with flying or reach can block a flying attacker.

**Engine support** Keyword.FLYING

**Cards** Aurora Griffin, Cavern Harpy, Doomsday Specter, Draco, Hunting Drake, Sawtooth Loon, Silver Drake, Stormscape Familiar, Voice of All, Volcano Imp, Waterspout Elemental

### - [x] Enchant (8 cards)

An Aura targets its host as a spell. Static and triggered abilities then use the attached permanent.

**Engine support** TargetObject, GroupFilter.attachedCreature and Triggers.attached

**Cards** Heroic Defiance, Hobble, Insolence, Keldon Mantle, Multani's Harmony, Sinister Strength, Sisay's Ingenuity, Sleeping Potion

### - [x] Domain (7 cards)

Count different basic land types, including those on nonbasic lands. Allied Strategies counts the targeted player’s types.

**Engine support** DynamicAmounts.domain, CostReductionSource.Dynamic and ConditionalStaticAbility

**Cards** Allied Strategies, Draco, Exotic Disease, Gaea's Might, Magnigoth Treefolk, Samite Pilgrim, Stratadon

### - [x] First strike (3 cards)

First strike creates an earlier combat damage step.

**Engine support** Keyword.FIRST_STRIKE

**Cards** Ancient Spider, Steel Leaf Paladin, Thunderscape Familiar

### - [x] Regenerate (2 cards)

A regeneration shield can replace a destruction event this turn.

**Engine support** Effects.Regenerate

**Cards** Keldon Mantle, Nightscape Familiar

### - [x] Trample (2 cards)

An attacker can assign excess damage beyond lethal damage on its blockers.

**Engine support** Keyword.TRAMPLE

**Cards** Shivan Wurm, Stratadon

### - [x] Defender (1 card)

The creature cannot attack without an effect allowing it to do so.

**Engine support** Keyword.DEFENDER

**Cards** Sunscape Familiar

### - [x] Flash (1 card)

The spell can be cast whenever its controller could cast an instant.

**Engine support** Keyword.FLASH

**Cards** Fleetfoot Panther

### - [x] Reach (1 card)

A creature with reach can block creatures with flying.

**Engine support** Keyword.REACH

**Cards** Ancient Spider

### - [x] Vigilance (1 card)

Attacking does not tap this creature.

**Engine support** Keyword.VIGILANCE

**Cards** Tahngarth, Talruum Hero

### - [x] Choose one (6 cards)

The caster chooses a mode before its targets. Hull Breach’s last mode destroys an artifact and an enchantment together.

**Engine support** modal and ModalEffect.chooseOne

**Cards** Crosis's Charm, Darigaaz's Charm, Dromar's Charm, Hull Breach, Rith's Charm, Treva's Charm

### - [x] Gating (13 cards)

Return a permanent of either indicated color when this permanent enters. The choice does not target and can include the source itself.

**Engine support** Effects.Pipeline, gather and chooseExactly

**Cards** Cavern Harpy · Doomsday Specter · Fleetfoot Panther · Horned Kavu · Lava Zombie · Marsh Crocodile · Natural Emergence · Razing Snidd · Sawtooth Loon · Shivan Wurm · Silver Drake · Sparkcaster · Steel Leaf Paladin

### - [x] Lairs (5 cards)

Each land taps for one of three colors. Its controller must return a non-Lair land or sacrifice the Lair.

**Engine support** chooseUpTo, toHand, Effects.SacrificeTarget and mana abilities

**Cards** Crosis's Catacombs · Darigaaz's Caldera · Dromar's Cavern · Rith's Grove · Treva's Ruins

### - [x] Planeswalker enchantments (5 cards)

A random reveal from an opponent’s hand sets the effect. Mischief grants a free cast while the instant or sorcery remains exiled and returns an uncast card at the next end step.

**Engine support** chooseRandom, DynamicAmounts.manaValueSumOf, Effects.GrantMayPlayFromExile and Effects.CreateDelayedTrigger

**Cards** Planeswalker's Favor · Planeswalker's Fury · Planeswalker's Mirth · Planeswalker's Mischief · Planeswalker's Scorn

### - [x] Choices across colors and land types (2 cards)

Each player makes a choice for each applicable color or type. The same card may satisfy several choices.

**Engine support** forEachPlayerCollecting, chooseExactly and exclude

**Cards** Noxious Vapors · Planar Overlay

### - [x] Secret numbers (1 card)

Everyone chooses a positive number privately. Everyone loses that much life before all players tied for lowest lose half their remaining life, rounded up.

**Engine support** Effects.SecretNumbers and Effects.LoseHalfLife

**Cards** Goblin Game

### - [x] Linked exile (1 card)

The ship stores the cards it finds and returns a random remaining card on each activation.

**Engine support** exile with linkToSource, CardSource.FromLinkedExile and chooseRandom

**Cards** Skyship Weatherlight

### - [x] Land animation (1 card)

Lands remain lands and become 2/2 creatures with first strike.

**Engine support** AnimateLandGroup and GrantKeyword

**Cards** Natural Emergence

### - [x] Damage prevention (6 cards)

Prevention can be divided among targets, cover a group, or stop a chosen source for the turn.

**Engine support** Effects.PreventDamage and prevention filters

**Cards** Guard Dogs · Lashknife Barrier · Pollen Remedy · Radiant Kavu · Rith's Charm · Samite Pilgrim

### - [x] Familiars (5 cards)

Each Familiar reduces the generic part of a qualifying spell by one, including spells of both indicated colors.

**Engine support** ModifySpellCost and CostModification.ReduceGeneric

**Cards** Nightscape Familiar · Stormscape Familiar · Sunscape Familiar · Thornscape Familiar · Thunderscape Familiar
