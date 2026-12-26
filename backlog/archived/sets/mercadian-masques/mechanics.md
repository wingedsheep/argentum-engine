# Mercadian Masques (MMQ) — Mechanics

A checked box means the engine can express the mechanic. An unchecked box marks a missing capability. See [the card checklist](cards.md) for implementation progress and the [SDK reference](../../../../docs/card-sdk-language-reference.md) for the primitives below.

Entries are ordered by card count. A card may appear in several lists. Keyword lists include cards that grant the ability or create a token with it. The four landwalk variants share one entry. Rule numbers refer to the [Comprehensive Rules](https://magic.wizards.com/en/rules) effective November 6, 2026.

---

### - [x] Flying (29 cards)

Only creatures with flying or reach can block a flier. Afterlife and Giant Caterpillar create flying tokens. (CR 702.9)

**Engine support:** `Keyword.FLYING`

Cards: Aerial Caravan, Afterlife, Balloon Peddler, Battle Squadron, Buoyancy, Caustic Wasps, Charmed Griffin, Cloud Sprite, Drake Hatchling, Extravagant Spirit, Flailing Manticore, Giant Caterpillar, Indentured Djinn, Kyren Glider, Misshapen Fiend, Molting Harpy, Nightwind Glider, Power Matrix, Ramosian Sky Marshal, Rappelling Scouts, Rishadan Airship, Rishadan Brigand, Robber Fly, Sailmonger, Saprazzan Legate, Thermal Glider, Timid Drake, Two-Headed Dragon, Venomous Dragonfly

### - [x] Discard to activate (25 cards)

Most of these abilities cost mana, a tap, and one card. Trade Routes requires a land card. Kyren Archive costs the entire hand and the artifact itself. Squee can return on a later upkeep to pay again. (CR 602.1a, 701.9)

**Engine support:** `Costs.Composite`, `Costs.DiscardCard`, `CostAtom.Discard`, `AbilityCost.DiscardHand`

Cards: Balloon Peddler, Blaster Mage, Bog Witch, Cackling Witch, Charm Peddler, Cho-Arrim Alchemist, Dawnstrider, Deepwood Drummer, Deepwood Elder, Devout Witness, Diplomatic Escort, Hammer Mage, Instigator, Kris Mage, Kyren Archive, Notorious Assassin, Overtaker, Rushwood Herbalist, Seismic Mage, Silverglade Pathfinder, Tonic Peddler, Toymaker, Trade Routes, Undertaker, Waterfront Bouncer

### - [x] Enchant (21 cards)

Every Aura in this set enchants a creature. The Aura spell targets a creature and the restriction continues to govern attachment. (CR 702.5)

**Engine support:** `auraTarget = TargetObject(filter = TargetFilter.Creature)`

Cards: Ancestral Mask, Arrest, Buoyancy, Cave Sense, Charisma, Cho-Manno's Blessing, Dehydration, Diplomatic Immunity, False Demise, Ferocity, Flaming Sword, Insubordination, Inviolability, Lure, Maggot Therapy, Muzzle, Pretender's Claim, Soul Channeling, Stamina, Tiger Claws, Unnatural Hunger

### - [x] Sacrifice to activate (16 cards)

Sacrifice the source or a matching permanent as part of the cost. The permanent is already gone by the time anyone can respond to a nonmana ability. (CR 602.1a, 701.21)

**Engine support:** `Costs.SacrificeSelf`, `CostAtom.Sacrifice`

Cards: Arms Dealer, Cateran Overlord, Cinder Elemental, Credit Voucher, Dust Bowl, Eye of Ramos, Giant Caterpillar, Heart of Ramos, High Market, Horn of Ramos, Kyren Archive, Shock Troops, Skull of Ramos, Stamina, Sustenance, Tooth of Ramos

### - [x] Becomes blocked (15 cards)

Trigger once when an attacker becomes blocked, even if several creatures block it. Ferocity also triggers when the enchanted creature blocks. Trap Runner can trigger the attacker's ability without supplying a blocker. (CR 509.3a, 509.3c)

**Engine support:** `EventPattern.BecomesBlockedEvent`, `Triggers.attached.blocksOrBecomesBlocked`

Cards: Alley Grifters, Chambered Nautilus, Close Quarters, Corrupt Official, Deepwood Tantiv, Deepwood Wolverine, Ferocity, Ignoble Soldier, Port Inspector, Pretender's Claim, Robber Fly, Sacred Prey, Saprazzan Heir, Saprazzan Raider, Snorting Gahr

### - [x] Rebel and Mercenary recruitment (11 cards)

Pay mana and tap to find a permanent of the named subtype up to a fixed mana value, put it directly onto the battlefield, then shuffle. Each Ramosian can recruit the next rank up. Each Cateran searches down the chain. (CR 701.23, 701.24)

**Engine support:** `Patterns.Library.searchLibrary`, `GameObjectFilter.Permanent`, `manaValueAtMost`, `SearchDestination.BATTLEFIELD`

Cards: Cateran Brute, Cateran Enforcer, Cateran Kidnappers, Cateran Overlord, Cateran Persuader, Cateran Slaver, Ramosian Captain, Ramosian Commander, Ramosian Lieutenant, Ramosian Sergeant, Ramosian Sky Marshal

### - [x] Landwalk (9 cards)

A creature with forestwalk, islandwalk, mountainwalk, or swampwalk can’t be blocked if the defending player controls a land of the corresponding type. Cave Sense and Lumbering Satyr grant landwalk. (CR 702.14)

**Engine support:** `Keyword.FORESTWALK`, `Keyword.ISLANDWALK`, `Keyword.MOUNTAINWALK`, `Keyword.SWAMPWALK`

Cards: Bog Smugglers, Cateran Slaver, Cave Sense, Cavern Crawler, Lumbering Satyr, Rock Badger, Rushwood Dryad, Sand Squid, Vine Dryad

### - [x] Abilities any player may activate (8 cards)

The player who pays controls the ability. Players can bid a Flailing creature’s stats up or down, or activate a Monger for {2}. Scandalmonger restricts timing to sorcery speed. (CR 602.2, 113.8)

**Engine support:** `ActivationRestriction.AnyPlayerMay`, `TimingRule.SorcerySpeed`

Cards: Flailing Manticore, Flailing Ogre, Flailing Soldier, Sailmonger, Scandalmonger, Squallmonger, Warmonger, Wishmonger

### - [x] Protection (8 cards)

Protection restricts damage, attachment, blocking, and targeting by sources of the specified quality. Cho-Manno’s Blessing explicitly spares itself. On Wishmonger, the creature’s controller chooses the color. (CR 702.16)

**Engine support:** `KeywordAbility.protectionFrom`, `GrantProtectionFromChosenColorToGroup`, `ProtectionSpares.SELF`

Cards: Cho-Arrim Legate, Cho-Manno's Blessing, Nightwind Glider, Rappelling Scouts, Reverent Mantra, Thermal Glider, Tower of the Magistrate, Wishmonger

### - [x] Trample (8 cards)

After assigning lethal damage to all blockers, the attacker can assign excess damage to the player or permanent it attacks. (CR 702.19)

**Engine support:** `Keyword.TRAMPLE`

Cards: Delraich, Gerrard's Irregulars, Henge Guardian, Jhovall Rider, Megatherium, Power Matrix, Rushwood Elemental, Tiger Claws

### - [x] Flash (7 cards)

Cast the spell whenever an instant could be cast. Vernal Equinox gives every player that permission for creature and enchantment spells. (CR 702.8)

**Engine support:** `Keyword.FLASH`

Cards: Buoyancy, Cho-Manno's Blessing, Flaming Sword, Maggot Therapy, Tiger Claws, Vernal Equinox, Vine Dryad

### - [x] Regenerate (7 cards)

Replace the next destruction this turn by tapping the permanent, removing all damage from it, and removing it from combat if applicable. (CR 701.19)

**Engine support:** `Effects.Regenerate`

Cards: Cateran Overlord, Corrupt Official, Deepwood Ghoul, Horned Troll, Rushwood Herbalist, Soul Channeling, Stamina

### - [x] Defender (6 cards)

The creature can’t attack. (CR 702.3)

**Engine support:** `Keyword.DEFENDER`

Cards: Alabaster Wall, Battle Rampart, Crenellated Wall, Stinging Barrier, Vine Trellis, Wall of Distortion

### - [x] Destroy without regeneration (6 cards)

A regeneration shield cannot replace this destruction. Sever Soul and Vendetta also read the creature’s toughness. Word of Blasting reads the Wall’s mana value. (CR 701.8, 701.19)

**Engine support:** `Effects.CantBeRegenerated`, `Effects.Destroy`

Cards: Afterlife, Notorious Assassin, Sever Soul, Snuff Out, Vendetta, Word of Blasting

### - [x] End of combat delays (6 cards)

Schedule destruction or a move to the library at the end of combat. Venomous Breath needs the full history of which creatures blocked or were blocked by the target this turn. (CR 603.7)

**Engine support:** `Effects.CreateDelayedTrigger`, `Step.END_COMBAT`

Cards: Ceremonial Guard, Deathgazer, Saprazzan Outrigger, Silent Assassin, Venomous Breath, Venomous Dragonfly

### - [x] First strike (6 cards)

A creature with first strike deals its combat damage in the first combat damage step, before creatures without first or double strike. (CR 702.7)

**Engine support:** `Keyword.FIRST_STRIKE`

Cards: Flailing Manticore, Flaming Sword, Iron Lance, Lightning Hounds, Power Matrix, Ramosian Captain

### - [x] Prevent all matching damage (6 cards)

Match damage by source, recipient, or combat status. Statecraft works in both directions for your creatures. Dawnstrider covers the entire turn. (CR 615.1)

**Engine support:** `PreventDamage`, `Effects.PreventAllCombatDamage`

Cards: Cho-Manno, Revolutionary, Dawnstrider, Ignoble Soldier, Inviolability, Muzzle, Statecraft

### - [x] Alternative costs conditional on one land type (5 cards)

A Plains lets you tap a creature, a Swamp lets you pay life, and a Forest lets you give an opponent 3 life. Each payment replaces the mana cost. (CR 118.9)

**Engine support:** `SelfAlternativeCost`, `Costs.additional.TapPermanents`, `Costs.additional.PayLife`, `Costs.additional.OthersGainLife`

Cards: Invigorate, Orim's Cure, Ramosian Rally, Rouse, Snuff Out

### - [x] Benefits for each other player (5 cards)

When the creature enters, each other player independently chooses whether to draw cards or put a qualifying card onto the battlefield from hand, graveyard, or library. (CR 603.6a, 101.4)

**Engine support:** `Effects.ForEachPlayer`, `Player.EachOtherPlayer`, `Effects.May`

Cards: Charmed Griffin, Enslaved Horror, Hired Giant, Hunted Wumpus, Indentured Djinn

### - [x] Depletion lands (5 cards)

Enter tapped with two depletion counters. Tap and remove one to add two mana, then sacrifice the land if none remain. Check for zero during the mana ability’s resolution. (CR 614.12, 605.3b)

**Engine support:** `EntersTapped`, `EntersWithCounters`, `Costs.RemoveCounterFromSelf`, `Effects.SacrificeTarget`

Cards: Hickory Woodlot, Peat Bog, Remote Farm, Sandstone Needle, Saprazzan Skerry

### - [x] Exile a card of the spell’s color (5 cards)

Each color has a spell that accepts a matching card exiled from hand in place of its mana cost. The spell itself is already on the stack when costs are paid. (CR 118.9, 701.13)

**Engine support:** `SelfAlternativeCost`, `Costs.additional.ExileCards`, `CostZone.HAND`

Cards: Cave-In, Misdirection, Reverent Mantra, Unmask, Vine Dryad

### - [x] Haste (5 cards)

The creature may attack and activate abilities with a tap or untap symbol in their cost immediately after coming under a player’s control. (CR 702.10)

**Engine support:** `Keyword.HASTE`

Cards: Battle Rampart, Gerrard's Irregulars, Kyren Legate, Lava Runner, Overtaker

### - [x] Legates (5 cards)

Cast a Legate without paying its mana cost if you and an opponent each control the required basic land type. The lands can be nonbasic and stay on the battlefield. (CR 118.9, 305.6)

**Engine support:** `SelfAlternativeCost`, `Conditions.YouControl`, `Conditions.OpponentControls`

Cards: Cho-Arrim Legate, Deepwood Legate, Kyren Legate, Rushwood Legate, Saprazzan Legate

### - [x] Next damage from a chosen source (5 cards)

Choose the source on resolution. Prevent the next qualifying damage this turn or, for General’s Regalia, redirect it. Cho-Arrim Alchemist gains life equal to the damage actually prevented. (CR 120.7, 614.9, 615.1)

**Engine support:** `PreventionSourceFilter.Chosen`, `Effects.PreventDamage`, `Effects.RedirectDamageFromChosenSource`

Cards: Charm Peddler, Cho-Arrim Alchemist, General's Regalia, Righteous Aura, Story Circle

### - [x] Parts of Ramos (5 cards)

Each artifact taps for one mana of its color. A second, independent ability sacrifices it for another mana, even while tapped. (CR 605.3b)

**Engine support:** `Costs.Tap`, `Costs.SacrificeSelf`, `Effects.AddMana`

Cards: Eye of Ramos, Heart of Ramos, Horn of Ramos, Skull of Ramos, Tooth of Ramos

### - [x] Prevent a quantity of damage (5 cards)

Prevent the next N damage this turn. Barbed Wire limits the source. Panacea charges twice X mana to prevent X damage. (CR 615.7)

**Engine support:** `Effects.PreventNextDamage`, `PreventionSourceFilter.Specific`

Cards: Alabaster Wall, Barbed Wire, Orim's Cure, Panacea, Revered Elder

### - [x] Storage lands (5 cards)

Enter tapped. One tap ability adds a storage counter. The other spends any number of counters for that much mana of the land’s color. Only the second is a mana ability. (CR 122.1, 605.1a)

**Engine support:** `Costs.RemoveXCounters`, `CounterType.STORAGE`, `DynamicAmounts.xValue`, `Effects.AddMana`

Cards: Fountain of Cho, Mercadian Bazaar, Rushwood Grove, Saprazzan Cove, Subterranean Hangar

### - [x] Untap restrictions (5 cards)

Keep matching permanents tapped during their controller’s untap step. Misstep lasts for one untap step. Sand Squid may stay tapped to maintain the restriction on its victim. (CR 502.3)

**Engine support:** `UntapLimitPerStep`, `Effects.SkipUntap`

Cards: Crackdown, Dehydration, Embargo, Misstep, Sand Squid

### - [x] Upkeep payments (5 cards)

Sacrifice the permanent on upkeep unless its controller pays mana or sacrifices the required land. Energy Flux grants this trigger to each artifact separately. (CR 503.1, 608.2g)

**Engine support:** `Triggers.you.beginningOf`, `Effects.PayOrSuffer`, `Costs.pay.Sacrifice`

Cards: Energy Flux, Extravagant Spirit, Lithophage, Molting Harpy, Territorial Dispute

### - [x] Becomes a target (4 cards)

Trigger when a spell or ability acquires the creature as a target. The response can move the creature, change its toughness, or make the targeting object’s controller sacrifice a land. (CR 115.1, 603.2)

**Engine support:** `EventPattern.BecomesTargetEvent`

Cards: Cowardice, Lava Runner, Skulking Fugitive, Task Force

### - [x] Choose a color as this enters (4 cards)

Record one color before the permanent enters. Its abilities refer back to that choice to calculate stats, grant protection, recognize spells, or limit damage sources. (CR 614.12a)

**Engine support:** `EntersWithChoice(ChoiceType.COLOR)`

Cards: Chameleon Spirit, Cho-Manno's Blessing, Jeweled Torque, Story Circle

### - [x] Creature deaths (4 cards)

A death can add a charge counter, return the enchanted creature, or gain life. Foster lets you pay to reveal cards until you find a creature card and put the rest into your graveyard. (CR 700.4, 603.6c)

**Engine support:** `EventPattern.ZoneChangeEvent`, `Triggers.attached.dies`

Cards: Black Market, False Demise, Foster, Moonlit Wake

### - [x] Land plays (4 cards)

Pangosaur watches for a land play and Mercadian Atlas checks whether you made one. Cornered Market and Territorial Dispute restrict land plays. Effects that put lands onto the battlefield bypass these restrictions. (CR 305.1, 305.4)

**Engine support:** `EventPattern.LandPlayedEvent`, `PlayerPlayedLandThisTurn`, `PlayersCantPlayLands`

Cards: Cornered Market, Mercadian Atlas, Pangosaur, Territorial Dispute

### - [x] Sacrifice instead of paying mana (4 cards)

Red spells sacrifice one or two Mountains. Delraich sacrifices three black creatures. Check the number and characteristics of the permanents before casting. (CR 118.9, 701.21)

**Engine support:** `SelfAlternativeCost`, `CostAtom.Sacrifice`

Cards: Crash, Delraich, Pulverize, Thunderclap

### - [x] Shroud (4 cards)

Spells and abilities cannot target the protected permanent or player, even if that player controls them. (CR 702.18)

**Engine support:** `Keyword.SHROUD`

Cards: Deadly Insect, Diplomatic Immunity, Fountain Watch, Ivory Mask

### - [x] Artifacts that store counters (3 cards)

Tap an artifact to bank a counter, then tap and spend counters on a later activation. Kyren Toy produces X plus one mana, the Scepter grants a turn for three counters, and Mercadian Lift can put a creature of mana value exactly X onto the battlefield. (CR 122.1, 602.1a)

**Engine support:** `Effects.AddCounters`, `Costs.RemoveXCounters`, `DynamicAmounts.xValue`

Cards: Kyren Toy, Magistrate's Scepter, Mercadian Lift

### - [x] Changing control of creatures (3 cards)

Charisma takes another creature damaged by the enchanted creature for as long as the Aura remains on the battlefield. Crag Saurian goes to the controller of the damage source. Overtaker grants control only until end of turn. (CR 613.1b, 611.2)

**Engine support:** `Effects.GainControl`, `Effects.GiveControl`, `EffectTarget.ControllerOfDamageSource`

Cards: Charisma, Crag Saurian, Overtaker

### - [x] Combat damage to players (3 cards)

Trigger once per creature dealing combat damage to a qualifying player. The damaged player determines whose artifact may be destroyed or who discards. (CR 120.9, 603.2)

**Engine support:** `Triggers.self.dealsCombatDamage`, `Recipient.AnyPlayer`

Cards: Caustic Wasps, Coastal Piracy, Larceny

### - [x] Delayed effects at the next end step (3 cards)

Wait for the next end step to create a Butterfly, draw a card for the player who paid, or destroy the affected creature. An effect set up during that step waits until a later end step. (CR 603.7, 513.1)

**Engine support:** `Effects.CreateDelayedTrigger`, `Step.END`

Cards: Giant Caterpillar, Horn of Plenty, Puffer Extract

### - [x] Power and toughness defined by counts (3 cards)

Count creatures you control, creatures of the chosen type, or opposing permanents of the chosen color. Recalculate both characteristics as the count changes. (CR 604.3)

**Engine support:** `dynamicStats`, `CharacteristicValue.Dynamic`

Cards: Battle Squadron, Caller of the Hunt, Chameleon Spirit

### - [x] Return Islands instead of paying mana (3 cards)

Return one, two, or three Islands you control to their owners’ hands. The Islands can be tapped when you pay. (CR 118.9)

**Engine support:** `SelfAlternativeCost`, `Costs.additional.ReturnToHand`

Cards: Gush, Thwart, Tidal Bore

### - [x] Rishadan Pirates (3 cards)

When the Pirate enters, each opponent must pay {1}, {2}, or {3} according to its rank or sacrifice a permanent of their choice. (CR 603.6a, 701.21)

**Engine support:** `Effects.PayOrSuffer`, `Costs.pay.Mana`

Cards: Rishadan Brigand, Rishadan Cutpurse, Rishadan Footpad

### - [x] Search by name (3 cards)

Assembly Hall matches a revealed card. Bifurcate matches a nontoken creature on the battlefield. Howling Wolf can find up to three copies of its printed name. (CR 201.2a, 701.23)

**Engine support:** `Patterns.Library.searchLibrary`, `GameObjectFilter.sharingNameWith`, `GameObjectFilter.named`

Cards: Assembly Hall, Bifurcate, Howling Wolf

### - [x] Triggers for each combat partner (3 cards)

Trigger separately for each qualifying combat partner. Quagmire Lamprey puts a counter on each blocker. The other two creatures mark their combat partners for destruction at end of combat. (CR 509.3b, 509.3d)

**Engine support:** `Triggers.self.blocksOrBecomesBlocked`, `EventPattern.BlocksOrBecomesBlockedByEvent`

Cards: Deathgazer, Quagmire Lamprey, Venomous Dragonfly

### - [x] Vigilance (3 cards)

Declaring this creature as an attacker doesn’t tap it. (CR 702.20)

**Engine support:** `Keyword.VIGILANCE`

Cards: Jhovall Queen, Stamina, Steadfast Guard

### - [x] Animate noncreature artifacts (2 cards)

The target keeps its abilities and artifact type. Its base power and toughness each become its mana value until end of turn. (CR 613.1d, 613.4b)

**Engine support:** `Effects.BecomeCreatureWithManaValueStats`

Cards: Karn's Touch, Toymaker

### - [x] Coin flips (2 cards)

The outcome determines which creature or group to destroy. Crooked Scales also allows a payment after a loss to repeat the flip. (CR 705.1)

**Engine support:** `Effects.FlipCoin`

Cards: Crooked Scales, Puppet's Verdict

### - [x] Combat taxes (2 cards)

Determine X on activation. War Tax charges for each declared attacker and War Cadence for each declared blocker this turn. Creatures already declared aren’t charged retroactively. (CR 508.1h, 509.1d)

**Engine support:** `Effects.GrantStaticAbility`, `AttackTax`, `BlockTax`

Cards: War Cadence, War Tax

### - [x] Fear (2 cards)

Only black creatures and artifact creatures can block a creature with fear. (CR 702.36)

**Engine support:** `Keyword.FEAR`

Cards: Cateran Enforcer, Intimidation

### - [x] Global activated abilities for creatures (2 cards)

Grant a tap ability to every creature present as the spell resolves. Each creature is the source of its own ability and Brawl uses that creature’s power. (CR 611.2c, 613.1f)

**Engine support:** `Effects.GrantActivatedAbilityToGroup`, `grantedActivatedAbility`

Cards: Brawl, Shoving Match

### - [x] Mercenaries to hand (2 cards)

Cateran Summons searches the library and Strongarm Thug retrieves a target from your graveyard. Both accept Mercenary cards of any mana value. (CR 701.23, 603.6a)

**Engine support:** `GameObjectFilter.Any.withSubtype`, `Patterns.Library.searchLibrary`, `Effects.Move`

Cards: Cateran Summons, Strongarm Thug

### - [x] Mill (2 cards)

Put cards from the top of a library into its owner’s graveyard. Saprazzan Breaker checks whether the milled card was a land. (CR 701.17)

**Engine support:** `Patterns.Library.mill`, `Effects.Pipeline`

Cards: Saprazzan Breaker, Worry Beads

### - [x] Return from the graveyard at upkeep (2 cards)

Squee can return to hand. Nether Spirit can return to the battlefield only if it is the sole creature card in your graveyard, checked both as the ability triggers and as it resolves. (CR 113.6k, 603.4)

**Engine support:** `triggerZone = Zone.GRAVEYARD`, `Triggers.you.beginningOf`, `Effects.Move`

Cards: Nether Spirit, Squee, Goblin Nabob

### - [x] Spell taxes (2 cards)

Increase the generic cost of each qualifying spell. High Seas affects red or green creature spells and Squeeze affects sorceries. These increases also apply to alternative costs. (CR 601.2f, 118.9d)

**Engine support:** `ModifySpellCost`, `SpellCostTarget.AnyCaster`, `CostModification.IncreaseGeneric`

Cards: High Seas, Squeeze

### - [x] Activation cost defined by hand size (1 card)

The number of cards in an opponent’s hand determines X when activating the Table. The player cannot select a cheaper X. (CR 107.3c, 602.2b)

**Engine support:** The activation uses `xPlayerChoices = Player.EachOpponent` with `xDefinedAs` to price the cost.

Cards: Bargaining Table

### - [x] Become blocked without a blocker (1 card)

After blockers are declared, make an unblocked attacker blocked. Even an attacker that can’t be blocked can change status this way. (CR 509.1h, 509.3c)

**Engine support:** `Effects.BecomeBlocked`

Cards: Trap Runner

### - [x] Change the target of a spell (1 card)

Target a spell with a single target. Choose a different legal target on resolution if possible. (CR 115.7)

**Engine support:** `TargetFilter.SpellOnStack.withSingleTarget`, `Effects.ChangeTarget`

Cards: Misdirection

### - [x] Choose a creature type as a casting cost (1 card)

Make the type choice during casting and keep it for the permanent’s power and toughness. A card put directly onto the battlefield has no chosen type. (CR 118.8, 601.2h)

**Engine support:** `castTimeCreatureTypeChoice = CastTimeCreatureTypeSource.ANY` records the choice at casting and makes it available to the permanent.

Cards: Caller of the Hunt

### - [x] Creature type across zones (1 card)

Choose one creature type on entry. Replace the types of creatures you control, creature spells you control, and creature cards you own outside the battlefield. Recruitment searches see the new type. (CR 613.1d)

**Engine support:** `EntersWithChoice`, `GrantChosenSubtype`

Cards: Conspiracy

### - [x] Divide damage as the spell is cast (1 card)

Count creatures on the battlefield as the spell is cast. Announce how much damage goes to each target then, assigning at least one to each. Later changes to the creature count leave the division intact. (CR 601.2d)

**Engine support:** `Effects.DividedDamage`, `dynamicTotal`

Cards: Volcanic Wind

### - [x] Draft permanents from exile (1 card)

Exile all nontoken permanents. Starting with the spell’s controller, players take turns choosing one remaining card and putting it onto the battlefield tapped. Each entry happens before the next choice. (CR 701.13, 608.2c)

**Engine support:** Use `repeatProcess` and `forEachPlayerAccumulating` with an exile collection to process choices in turn order.

Cards: Thieves' Auction

### - [x] Extra turn from charge counters (1 card)

Charge the Scepter with one activation. Tap and remove three charge counters to insert a turn immediately after the current turn. (CR 500.7)

**Engine support:** `CounterType.CHARGE`, `TakeExtraTurnEffect`

Cards: Magistrate's Scepter

### - [x] Face-down linked exile (1 card)

The Archive can hide one card each upkeep. Its second ability returns just the cards still exiled by that particular Archive to their owners’ hands. (CR 607.2a)

**Engine support:** `MoveCollectionEffect`, `AbilityCost.DiscardHand`

Cards: Kyren Archive

### - [x] Matching top cards across libraries (1 card)

Every player reveals the top card of their library. If every card revealed is a creature, put them onto the battlefield together under their owners’ control. (CR 701.20, 608.2f)

**Engine support:** `Effects.Pipeline`, `Effects.ForEachPlayer`, `ConditionalOnCollectionEffect`

Cards: Game Preserve

### - [x] Menace (1 card)

At least two creatures must block this attacker if it is blocked at all. (CR 702.111)

**Engine support:** `Keyword.MENACE`

Cards: Two-Headed Dragon

### - [x] Pay to repeat a lost flip (1 card)

Choose both target creatures at activation. After each loss, offer the controller a chance to pay {3} and flip again. The targets stay fixed throughout the loop. (CR 705.1, 608.2g)

**Engine support:** `repeatProcess` surrounds `Effects.FlipCoin` and `Effects.MayPay` so paying after a loss repeats the flip with the same targets.

Cards: Crooked Scales

### - [x] Play from exile (1 card)

Each activation exiles the top card and gives permission to play that card until end of turn. Normal timing rules, costs, and land play limits still apply. (CR 701.13, 305.1)

**Engine support:** `Patterns.Exile.impulse`

Cards: Aerial Caravan

### - [x] Reach (1 card)

Spidersilk Armor lets creatures without flying block fliers by granting reach. (CR 702.17)

**Engine support:** `Keyword.REACH`

Cards: Spidersilk Armor

### - [x] Replace damage with exile (1 card)

Replace damage to a player with exiling that many cards from the top of their library. The replaced damage never happens, even if the library runs out of cards. (CR 614.1a, 701.13)

**Engine support:** `ReplaceDamageWith`, `EventPattern.DamageEvent`

Cards: Crumbling Sanctuary

### - [x] Restricted mana from an exiled creature (1 card)

Exile a creature you control to add its mana value plus one in a single color. Spend that mana only to cast creature spells. (CR 605.1a, 106.6)

**Engine support:** `EffectTarget.ExiledAsCost`, `DynamicAmounts.manaValueOf`, `ManaRestriction.CreatureSpellsOnly`

Cards: Food Chain

### - [x] Reveal the entire hand as an alternative cost (1 card)

If there are no lands in hand, reveal the remaining hand to cast Land Grant. An empty hand is legal. The subsequent search can find any Forest. (CR 118.9, 701.20)

**Engine support:** `Costs.additional.RevealHand` reveals the whole remaining hand, even if empty.

Cards: Land Grant

### - [x] Same-name play restrictions (1 card)

Check each proposed spell and nonbasic land play against all nontoken permanents on the battlefield. A token with the same name does not impose a restriction. (CR 201.2a, 101.2)

**Engine support:** `PlayersCantCastSpells`, `PlayersCantPlayLands`, `GameObjectFilter.sharingNameWithPermanent`

Cards: Cornered Market

### - [x] Search an opponent’s library (1 card)

The caster searches an opponent’s library and puts a creature card onto the battlefield under the caster’s control. The opponent shuffles their library. (CR 701.23, 701.24)

**Engine support:** `CardSource.FromZone`, `Player.TargetOpponent`, `CardDestination.ToZone`, `Effects.ShuffleLibrary`

Cards: Bribery

### - [x] Shared color among nonartifact creatures (1 card)

Check whether a single color is present on every nonartifact creature. A different shared color for each pair is insufficient. Reevaluate the bonus as colors and types change. (CR 613.1e, 613.4c)

**Engine support:** `Conditions.Any`, `Conditions.AnyPlayerControls`, `GameObjectFilter.notColor`

Cards: Common Cause

### - [x] Skip one combat this turn (1 card)

Skip the target player’s next combat phase this turn. Later combats still happen. An unused skip expires at cleanup. (CR 614.10)

**Engine support:** `Effects.SkipNextStepOrPhaseThisTurn`, `TurnPart.COMBAT_PHASE`

Cards: Moment of Silence

### - [x] Target chosen by the active player (1 card)

The active player chooses the target creature when Ley Line’s trigger goes on the stack. That player chooses whether to put the counter on it when the trigger resolves. (CR 603.3d, 601.2c)

**Engine support:** `TargetChooser.TriggeringPlayer`, `Player.TriggeringPlayer`

Cards: Ley Line

### - [x] Target chosen by the defending player (1 card)

The defending player for this attack chooses the creature when the attack trigger goes on the stack. (CR 603.3d, 601.2c)

**Engine support:** `TargetChooser.DefendingPlayer` gives the defending player the choice as the ability goes on the stack.

Cards: Erithizon

### - [x] Turn lands into Forests (1 card)

Choose exactly X lands. Until end of turn they lose their former land types and printed abilities and gain the Forest mana ability. This can turn on forestwalk or enable an alternative cost. (CR 305.7, 601.2c)

**Engine support:** `DynamicAmounts.xValue`, `Effects.ForEachTargetOf`, `Effects.SetLandType`

Cards: Deepwood Elder
