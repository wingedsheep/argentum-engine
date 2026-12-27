# Torment (TOR) — Mechanics

Torment is the black set of its block: it has more black cards than any other color, and rewards both Swamps and a full graveyard. Discarding is often a benefit, through madness and threshold. Cards can appear in several groups.

### - [x] Threshold (23 cards)

Seven or more cards in your graveyard enable the stated benefits. Continuous bonuses change immediately as the count changes.

**Engine support** Conditions.CardsInGraveyardAtLeast, ConditionalStaticAbility and ActivationRestriction.OnlyIfCondition

**Cards** Boneshard Slasher, Cabal Ritual, Cabal Torturer, Centaur Chieftain, Cephalid Sage, Cleansing Meditation, Far Wanderings, Gloomdrifter, Kamahl's Sledge, Krosan Restorer, Mystic Familiar, Nantuko Blightcutter, Nantuko Calmer, Pardic Arsonist, Possessed Aven, Possessed Barbarian, Possessed Centaur, Possessed Nomad, Putrid Imp, Rancid Earth, Reborn Hero, Seton's Scout, Teroh's Vanguard

### - [x] Flying (13 cards)

Only creatures with flying or reach can block these attackers.

**Engine support** Keyword.FLYING

**Cards** Angel of Retribution, Aven Trooper, Balshan Collaborator, Boneshard Slasher, Gloomdrifter, Hydromorph Gull, Hypnox, Major Teroh, Mystic Familiar, Possessed Aven, Sengir Vampire, Skywing Aven, Soul Scourge

### - [x] Madness (10 cards)

Discard the card into exile, then cast it for its madness cost or put it into your graveyard.

**Engine support** madness and MadnessComponent

**Cards** Arrogant Wurm, Basking Rootwalla, Circular Logic, Fiery Temper, Frantic Purification, Obsessive Search, Psychotic Haze, Strength of Isolation, Strength of Lunacy, Violent Eruption

### - [x] Flashback (9 cards)

Cast a spell from the graveyard for an alternate cost. It goes to exile when it leaves the stack. Several cards ask for more than mana.

**Engine support** KeywordAbility.flashback with an additional cost

**Cards** Acorn Harvest, Alter Reality, Chainer's Edict, Crippling Fatigue, Deep Analysis, Flaming Gambit, Flash of Defiance, Parallel Evolution, Spirit Flare

### - [x] Enchant (8 cards)

An Aura targets a legal host on the stack and applies its effects while attached.

**Engine support** auraTarget and GroupFilter.attachedCreature

**Cards** Coral Net, Crackling Club, Floating Shield, Ghostly Wings, Shade's Form, Strength of Isolation, Strength of Lunacy, Stupefying Touch

### - [x] Mill (5 cards)

Put cards from the top of a library into its owner’s graveyard, which also feeds threshold.

**Engine support** Patterns.Library.mill

**Cards** Ambassador Laquatus, Cephalid Aristocrat, Cephalid Illusionist, Cephalid Vandal, False Memories

### - [x] First strike (4 cards)

First strike creates an earlier combat damage step.

**Engine support** Keyword.FIRST_STRIKE

**Cards** Angel of Retribution, Hell-Bent Raider, Pardic Collaborator, Possessed Barbarian

### - [x] Vigilance (3 cards)

Attacking does not tap these creatures.

**Engine support** Keyword.VIGILANCE

**Cards** Militant Monk, Possessed Nomad, Reborn Hero

### - [x] Haste (3 cards)

A creature with haste can attack or tap to pay a cost on the turn it enters.

**Engine support** Keyword.HASTE

**Cards** Centaur Chieftain, Hell-Bent Raider, Ichorid

### - [x] Trample (3 cards)

An attacker can assign excess damage beyond lethal damage on its blockers.

**Engine support** Keyword.TRAMPLE

**Cards** Arrogant Wurm, Centaur Veteran, Possessed Centaur

### - [x] Swampwalk (2 cards)

The creature can’t be blocked while the defending player controls a Swamp.

**Engine support** Keyword.SWAMPWALK

**Cards** Krosan Constrictor, Slithery Stalker

### - [x] Regenerate (2 cards)

A regeneration shield can replace a destruction event this turn.

**Engine support** Effects.Regenerate

**Cards** Centaur Veteran, Laquatus's Champion

### - [x] Protection (2 cards)

Protection restricts targeting, attachments and blocking, and prevents damage from sources with the specified quality.

**Engine support** KeywordAbility.protectionFrom

**Cards** Anurid Scavenger, Nantuko Blightcutter

### - [x] Flash (1 card)

The spell can be cast whenever its controller could cast an instant.

**Engine support** Keyword.FLASH

**Cards** Teroh's Vanguard

### - [x] Defender (1 card)

The creature cannot attack without an effect allowing it to do so.

**Engine support** Keyword.DEFENDER

**Cards** Pitchstone Wall

### - [x] Reach (1 card)

The creature can block creatures with flying.

**Engine support** Keyword.REACH

**Cards** Seton's Scout

### - [x] Nightmares (9 cards)

The second ability undoes the first when the creature leaves the battlefield. Both are linked, so a creature that leaves first takes the cards for good.

**Engine support** Effects.ExileLinkedToSource, Effects.ReturnLinkedExileUnderOwnersControl and linksTargetedPlayer

**Cards** Faceless Butcher · Gravegouger · Hypnox · Laquatus's Champion · Mesmeric Fiend · Petradon · Petravark · Slithery Stalker · Soul Scourge

### - [x] Dreams (7 cards)

Discard X cards as an additional cost. X then sets the number of targets or the size of the effect.

**Engine support** Costs.additional.DiscardVariableCards and DynamicAmounts.xValue

**Cards** Devastating Dreams · Insidious Dreams · Nostalgic Dreams · Restless Dreams · Sickening Dreams · Turbulent Dreams · Vengeful Dreams

### - [x] Discard or sacrifice enchantments (5 cards)

Each has one effect for mana and a discarded card, and the same effect once for mana and the enchantment itself.

**Engine support** Costs.DiscardCard, Costs.DiscardAtRandom and Costs.SacrificeSelf

**Cards** Compulsion · Hypochondria · Mortiphobia · Narcissism · Pyromania

### - [x] Possessed creatures (4 cards)

With threshold, the creature gets +1/+1, becomes black and gains an ability that destroys a creature of its original color.

**Engine support** CompositeStaticAbility and SetColors

**Cards** Possessed Aven · Possessed Barbarian · Possessed Centaur · Possessed Nomad

### - [x] Tainted lands (4 cards)

Tap for colorless mana, or for one of two colors while you control a Swamp.

**Engine support** Mana abilities and ActivationRestriction.OnlyIfCondition

**Cards** Tainted Field · Tainted Isle · Tainted Peak · Tainted Wood

### - [x] Swamp count (3 cards)

Count the Swamps their controller has as the effect resolves.

**Engine support** DynamicAmounts.battlefield

**Cards** Cabal Coffers · Mind Sludge · Mutilate
