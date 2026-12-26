# Prophecy (PCY) — Mechanics

Prophecy asks players when to tap out, when to sacrifice a land and when to keep mana open to interfere with another player’s spell. The Fields add another use for lands by turning them into sources of damage, prevention, countermagic or a combat bonus.

This index covers all 143 draft cards. A checked entry names the SDK support used by the set. Counts include abilities a card can grant, and a card can appear under several mechanics. Rules references follow the November 2026 Comprehensive Rules.

### - [x] Rhystic payments (23 cards)

Players can spend mana during resolution to stop or change an effect. Some cards name the payer. Others let anyone pay. Rhystic Lightning still deals 2 damage if paid, and Rhystic Scrying draws before anyone decides. (CR 118.12a, 608.2d)

**Engine support** `Effects.PayOrSuffer`, `Effects.UnlessAnyPlayerPays`, `Effects.AnyPlayerMayPay` and `Effects.CounterUnlessDynamicPays` distinguish who may pay and what happens on each branch.

**Cards** Death Charmer · Excise · Flay · Nakaya Shade · Plague Fiend · Rethink · Rhystic Cave · Rhystic Circle · Rhystic Deluge · Rhystic Lightning · Rhystic Scrying · Rhystic Shield · Rhystic Study · Rhystic Syphon · Rhystic Tutor · Shrouded Serpent · Soul Charmer · Soul Strings · Spiketail Drake · Spiketail Hatchling · Sunken Field · Wild Might · Withdraw

### - [x] Land sacrifice (21 cards)

Lands pay for abilities and upkeep costs. Brutal Suppression adds a land sacrifice to nontoken Rebel activations. Keldon Firebombers lets each player keep three lands, while Thresher Beast forces the defending player to sacrifice one. (CR 701.21, 602.2)

**Engine support** `Costs.Sacrifice`, `Costs.SacrificeMultiple`, `Costs.SacrificePermanents`, `IncreaseActivatedAbilityCost`, `Effects.Sacrifice` and `eachPlayerKeepsAndSacrificesRest`.

**Cards** Agent of Shauku · Aura Fracture · Bog Elemental · Bog Glider · Brutal Suppression · Coastal Hornclaw · Coffin Puppets · Copper-Leaf Angel · Excavation · Fault Riders · Jeweled Spirit · Keldon Arsonist · Keldon Firebombers · Lesser Gargadon · Spitting Spider · Squirrel Wrangler · Stormwatch Eagle · Thresher Beast · Trenching Steed · Troubled Healer · Wintermoon Mesa

### - [x] Flying (15 cards)

Only creatures with flying or reach can block a flyer. Coastal Hornclaw gains flying temporarily and any player can ground Ribbon Snake. (CR 702.9)

**Engine support** `Keyword.FLYING`, `Effects.GrantKeyword` and `Effects.RemoveKeyword`.

**Cards** Avatar of Fury · Avatar of Hope · Avatar of Will · Bog Glider · Coastal Hornclaw · Copper-Leaf Angel · Diving Griffin · Jeweled Spirit · Pit Raptor · Ribbon Snake · Spiketail Drake · Spiketail Hatchling · Stormwatch Eagle · Troublesome Spirit · Windscouter

### - [x] Enchant (12 cards)

An Aura spell targets a legal creature or land. Its enchant ability also limits what it can stay attached to after resolution. (CR 702.5, 303.4)

**Engine support** `auraTarget` with `TargetFilter.Creature` or `TargetFilter.Land`, plus `Triggers.attached` for the enchanted creature’s combat damage.

**Cards** Alexi's Cloak · Barbed Field · Entangler · Flowering Field · Greel's Caress · Jolrael's Favor · Latulla's Orders · Living Terrain · Mageta's Boon · Noxious Field · Sunken Field · Verdant Field

### - [x] Untapped lands (12 cards)

Tapping the last land can turn on a bonus or protect a player from Citadel of Pain. Controlling no lands also satisfies “no untapped lands.” The Brawlers and Hazy Homunculus check the appropriate defending player in combat. (CR 701.26, 603.4, 508.5)

**Engine support** `GameObjectFilter.Land.untapped()` with `Conditions.YouControl`, `Exists`, `Player.DefendingPlayer` or a battlefield count. Intervening conditions use `interveningIf`.

**Cards** Branded Brawlers · Calming Verse · Citadel of Pain · Fen Stalker · Hazy Homunculus · Keldon Berserker · Scoria Cat · Spur Grappler · Veteran Brawlers · Vintara Snapper · Well of Discovery · Well of Life

### - [x] Abilities any player can activate (11 cards)

The activating player pays the cost. Endbringer’s Revel and Task Mage Assembly also require sorcery timing. Some activations temporarily remove an ability from the permanent itself. (CR 602.2, 602.5b)

**Engine support** `ActivationRestriction.AnyPlayerMay` combines with `TimingRule.SorcerySpeed` when required.

**Cards** Endbringer's Revel · Excavation · Glittering Lion · Glittering Lynx · Quicksilver Wall · Ribbon Snake · Samite Sanctuary · Task Mage Assembly · Vintara Elephant · Wall of Vipers · Zerapa Minotaur

### - [x] Effects that depend on X (11 cards)

The caster or activating player chooses X when paying a variable cost. Other cards define X using battlefield counts, power or mana value. Rethink reads the mana value of the spell on the stack. (CR 107.3)

**Engine support** `DynamicAmounts.xValue()`, `DynamicAmounts.battlefield`, `DynamicAmounts.powerOf` and `DynamicAmounts.manaValueOf`.

**Cards** Alexi, Zephyr Mage · Citadel of Pain · Copper-Leaf Angel · Excise · Greel, Mind Raker · Infernal Genesis · Keldon Battlewagon · Latulla, Keldon Overseer · Rethink · Soul Strings · Thrive

### - [x] Damage prevention (8 cards)

Prevention ranges from a single point to all combat damage. Glittering Lion and Glittering Lynx prevent damage to themselves until someone pays to remove that ability for the turn. (CR 615.1)

**Engine support** `Effects.PreventNextDamage`, `Effects.PreventAllCombatDamage`, `Effects.PreventCombatDamageFrom` and `AbilityFlag.PREVENT_ALL_DAMAGE_TO_SELF`.

**Cards** Flowering Field · Glittering Lion · Glittering Lynx · Rhystic Circle · Samite Sanctuary · Snag · Spore Frog · Troubled Healer

### - [x] Multiple targets (8 cards)

Target counts can be fixed, optional or determined by X. Flameshot divides 3 damage as the spell is cast. Steal Strength and Withdraw require a second, distinct creature. (CR 115.3, 601.2c)

**Engine support** `targets`, `TargetOther`, `Effects.DividedDamage` and `Effects.ForEachTarget`.

**Cards** Alexi, Zephyr Mage · Flameshot · Panic Attack · Soul Strings · Steal Strength · Thrive · Wintermoon Mesa · Withdraw

### - [x] Graveyard resources (7 cards)

Graveyard counts set a spell discount or token size. Other effects exile, return or randomly select cards there. Coffin Puppets can activate from the graveyard only during its controller’s upkeep while they control a Swamp. (CR 400.7, 701.13)

**Engine support** `DynamicAmounts` zone counts, graveyard targets, `ActivationRestriction`, `Effects.ReturnToHandFromGraveyard` and `Effects.Pipeline`.

**Cards** Avatar of Woe · Coffin Puppets · Elephant Resurgence · Endbringer's Revel · Forgotten Harvest · Search for Survivors · Soul Strings

### - [x] Tapping lands and restricting untaps (7 cards)

Some effects tap lands immediately. Mana Vapors stops one player’s lands from untapping on their next untap step. Mungha Wurm limits its controller to one land per untap step. (CR 701.26, 502.3)

**Engine support** `Patterns.Group.tapAll`, `Effects.TapEachTarget`, `Effects.SkipUntap` and `UntapLimitPerStep`.

**Cards** Chimeric Idol · Gulf Squid · Mana Vapors · Mungha Wurm · Silt Crawler · Troublesome Spirit · Wintermoon Mesa

### - [x] Combat-specific targets (6 cards)

A creature must be attacking, unblocked or blocked by a particular creature to qualify. Wall of Vipers can destroy only itself and an attacker it blocks. (CR 115.1, 509.1)

**Engine support** `TargetFilter.AttackingCreature`, `unblocked()` and `blockedBySource()`.

**Cards** Excise · Mine Bearer · Mirror Strike · Shield Dancer · Sword Dancer · Wall of Vipers

### - [x] Avatar discounts (5 cards)

Each Avatar costs six generic mana less when its condition holds. The five conditions check land count, life total, a creature-count difference, an empty hand or creature cards across graveyards. (CR 601.2f)

**Engine support** `ModifySpellCost` with `Conditions.LifeAtMost` or `Conditions.CompareAmounts`.

**Cards** Avatar of Fury · Avatar of Hope · Avatar of Might · Avatar of Will · Avatar of Woe

### - [x] Combat damage triggers (5 cards)

Chilling Apparition and Latulla’s Orders check damage to a player. Death Charmer, Plague Fiend and Soul Charmer offer the damaged creature’s controller a payment. (CR 603.1, 510.2, 508.5)

**Engine support** `Triggers.self.dealsCombatDamage`, `Triggers.attached.dealsCombatDamage`, `Recipient` and `EffectTarget.DamageRecipient`.

**Cards** Chilling Apparition · Death Charmer · Latulla's Orders · Plague Fiend · Soul Charmer

### - [x] Countering spells (5 cards)

Foil counters outright. The others let the spell’s controller pay to keep it on the stack. Rethink uses the targeted spell’s mana value. (CR 701.6)

**Engine support** `Effects.CounterSpell`, `Effects.CounterUnlessPays` and `Effects.CounterUnlessDynamicPays`.

**Cards** Foil · Rethink · Spiketail Drake · Spiketail Hatchling · Sunken Field

### - [x] Damage across the battlefield (5 cards)

Devastate and Noxious Field hit each creature and player. Inflame checks earlier damage this turn. Spitting Spider hits flyers and Wing Storm counts each player’s flyers separately. (CR 120.1, 610.1)

**Engine support** `Effects.ForEachInGroup`, `wasDealtDamageThisTurn()`, `withKeyword` and `Effects.ForEachPlayer`.

**Cards** Devastate · Inflame · Noxious Field · Spitting Spider · Wing Storm

### - [x] Discarding a land instead of paying mana (5 cards)

Each spell accepts a card with a specified basic land type in place of its mana cost. Foil requires an Island card and one other card. (CR 118.9, 701.9)

**Engine support** `SelfAlternativeCost` with `ManaCost.ZERO` and filtered discard costs.

**Cards** Abolish · Flameshot · Foil · Outbreak · Snag

### - [x] Flash (5 cards)

These creature Auras can be cast whenever their caster could cast an instant. (CR 702.8)

**Engine support** `Keyword.FLASH` changes casting timing while preserving the Aura’s target requirement.

**Cards** Alexi's Cloak · Greel's Caress · Jolrael's Favor · Latulla's Orders · Mageta's Boon

### - [x] Legendary Spellshapers (5 cards)

Each legend taps, spends mana and discards two cards. Alexi, Greel and Latulla use the chosen value of X for a target count, random discards or damage. (CR 602.2, 701.9)

**Engine support** `Costs.Composite` combines mana, `Costs.Tap` and `Costs.Discard(count = 2)`. `DynamicAmounts.xValue()` carries X into resolution.

**Cards** Alexi, Zephyr Mage · Greel, Mind Raker · Jolrael, Empress of Beasts · Latulla, Keldon Overseer · Mageta the Lion

### - [x] Losing an ability for the turn (5 cards)

Any player can switch off a creature’s built-in damage prevention, flying, trample or first strike for a turn. Other abilities remain in effect. (CR 113.10)

**Engine support** `Effects.RemoveKeyword` accepts a keyword or the damage-prevention flag.

**Cards** Glittering Lion · Glittering Lynx · Ribbon Snake · Vintara Elephant · Zerapa Minotaur

### - [x] Rebels and Mercenaries (5 cards)

Bog Glider recruits a Mercenary. Brutal Suppression taxes nontoken Rebels, Root Cage stops Mercenaries from untapping, and the Informers put nontoken permanents of the opposing type on the bottom of their owners’ libraries. (CR 205.3m, 602.2)

**Engine support** `withSubtype`, `nontoken()`, `Patterns.Library`, `IncreaseActivatedAbilityCost`, `AbilityFlag.DOESNT_UNTAP` and `Effects.PutOnBottomOfLibrary`.

**Cards** Bog Glider · Brutal Suppression · Mercenary Informer · Rebel Informer · Root Cage

### - [x] The Fields (5 cards)

Each Aura gives its land a tap ability. The land’s controller activates it and the land is the source, including when Noxious Field deals damage. (CR 113.10, 602.2)

**Engine support** `GrantActivatedAbility` with `grantedActivatedAbility` and `Costs.Tap`.

**Cards** Barbed Field · Flowering Field · Noxious Field · Sunken Field · Verdant Field

### - [x] The Winds (5 cards)

Each nine-mana sorcery has a different payoff. They set life to 20, exile up to seven library cards, destroy opposing creatures, deal 10 damage or give the caster’s creatures +7/+7 for the turn. (CR 610.1, 119.5)

**Engine support** `Effects.SetLifeTotal`, `Effects.Pipeline`, `Effects.DestroyAll`, `Effects.DealDamage` and `Effects.ForEachInGroup`.

**Cards** Blessed Wind · Denying Wind · Plague Wind · Searing Wind · Vitalizing Wind

### - [x] Additional conditions on triggered abilities (4 cards)

The Berserker and the Wells check for no untapped lands. Reveille Squad checks whether it is untapped as creatures attack its controller. The condition must hold both when the ability triggers and when it resolves. (CR 603.4)

**Engine support** `interveningIf` with `Conditions.YouControl` or `Conditions.SourceIsUntapped`.

**Cards** Keldon Berserker · Reveille Squad · Well of Discovery · Well of Life

### - [x] Token creation (4 cards)

The set creates copies, Elephants with graveyard-based stats, Minions based on a milled card’s mana value and pairs of Squirrels. Dual Nature tracks both names and the tokens it created. (CR 701.7, 707.2)

**Engine support** `Effects.CreateToken`, `CreatureStats`, `Effects.CreateTokenCopyOfTarget` and a pipeline for exiling the matching tokens.

**Cards** Dual Nature · Elephant Resurgence · Infernal Genesis · Squirrel Wrangler

### - [x] Trample (4 cards)

Once all blockers have been assigned lethal damage, the attacker may assign the excess to the player, planeswalker or battle it attacks. (CR 702.19)

**Engine support** `Keyword.TRAMPLE` and `Effects.RemoveKeyword`.

**Cards** Avatar of Might · Keldon Battlewagon · Pygmy Razorback · Vintara Elephant

### - [x] Upkeep payments (4 cards)

A creature’s controller can keep it during upkeep by paying mana or, for Bog Elemental, sacrificing a land. (CR 603.1, 118.12a)

**Engine support** `Triggers.you.beginningOf(Step.UPKEEP)` with `Effects.PayOrSuffer`.

**Cards** Bog Elemental · Darba · Pit Raptor · Whipstitched Zombie

### - [x] Animating permanents (3 cards)

A land or artifact becomes a creature and retains its original type. Living Terrain sets color and creature type for as long as it enchants the land. (CR 205.1b, 613.1)

**Engine support** `Effects.BecomeCreature` and `AnimateLandGroup` scoped to the enchanted land.

**Cards** Chimeric Idol · Jolrael, Empress of Beasts · Living Terrain

### - [x] Counters that increase power and toughness (3 cards)

Copper-Leaf Angel converts lands into +1/+1 counters. Forgotten Harvest requires exiling a land card. Thrive puts one counter on each chosen creature. (CR 122.1)

**Engine support** `Effects.AddCounters` and `Effects.AddDynamicCounters` with `CounterType.PLUS_ONE_PLUS_ONE`.

**Cards** Copper-Leaf Angel · Forgotten Harvest · Thrive

### - [x] Destroying lands (3 cards)

Destroying a land can also cost its controller life or damage every creature and player. (CR 701.8)

**Engine support** `Effects.Destroy` or `Effects.Move` with `byDestruction = true`, followed by the additional effect when applicable.

**Cards** Despoil · Devastate · Keldon Arsonist

### - [x] End of combat (3 cards)

Attacking or blocking schedules a later coin flip or return to hand. Keldon Battlewagon schedules its sacrifice only when it attacks. (CR 603.7)

**Engine support** `Effects.CreateDelayedTrigger(step = Step.END_COMBAT, …)` with `Effects.FlipCoin`, `Effects.ReturnToHand` or `Effects.SacrificeTarget`.

**Cards** Fickle Efreet · Keldon Battlewagon · Windscouter

### - [x] First strike (3 cards)

First strikers deal combat damage in an earlier damage step. Fault Riders can gain the ability and Zerapa Minotaur can lose it. (CR 702.7)

**Engine support** `Keyword.FIRST_STRIKE`, `Effects.GrantKeyword` and `Effects.RemoveKeyword`.

**Cards** Fault Riders · Pit Raptor · Zerapa Minotaur

### - [x] Random choices (3 cards)

Flay and Greel discard random cards. Search for Survivors randomizes the graveyard before an opponent selects one card at random. (CR 701.9, 608.2d)

**Engine support** `Patterns.Hand.discardRandom`, `shufflePile` and `chooseRandom`.

**Cards** Flay · Greel, Mind Raker · Search for Survivors

### - [x] Repeatable power boosts paid with mana (3 cards)

Each activation raises the source’s power for the turn. Nakaya Shade also raises its toughness, unless someone pays to stop the boost. (CR 602.2, 611.2)

**Engine support** `Effects.ModifyStats` on `EffectTarget.Self`.

**Cards** Avatar of Fury · Nakaya Shade · Ridgeline Rager

### - [x] Shroud (3 cards)

No player can target a permanent with shroud. Sheltering Prayers checks the number of lands controlled by each basic land’s controller. (CR 702.18)

**Engine support** `GrantKeyword` with `Keyword.SHROUD` and `controllerMeets` for a condition that varies by land.

**Cards** Alexi's Cloak · Sheltering Prayers · Vintara Snapper

### - [x] Blocking any number of creatures (2 cards)

Avatar of Hope and the creature enchanted by Entangler can each block multiple attackers in the same combat. (CR 509.1b)

**Engine support** `CanBlockAnyNumber`.

**Cards** Avatar of Hope · Entangler

### - [x] Combat damage redirection (2 cards)

Mirror Strike redirects all combat damage the unblocked creature would deal to you this turn. Shield Dancer redirects just the next qualifying damage event. (CR 614.9)

**Engine support** `Effects.RedirectNextDamage` with `DamageType.Combat`, a specific source and either continuous or single-use scope.

**Cards** Mirror Strike · Shield Dancer

### - [x] Defender (2 cards)

These Walls cannot attack. (CR 702.3)

**Engine support** `Keyword.DEFENDER`.

**Cards** Quicksilver Wall · Wall of Vipers

### - [x] Fear (2 cards)

Only black creatures and artifact creatures can block a creature with fear. Fen Stalker gains it conditionally. (CR 702.36)

**Engine support** `Keyword.FEAR` and `GrantKeyword`.

**Cards** Avatar of Woe · Fen Stalker

### - [x] Nontoken creatures entering (2 cards)

Dual Nature gives the entering creature’s controller a token copy. Overburden makes the player who put the creature onto the battlefield return one of their lands. (CR 603.2, 701.7)

**Engine support** `Triggers.a(GameObjectFilter.Creature.nontoken()).enters()`, `EffectTarget.ControllerOfTriggeringEntity` and `Player.TriggeringPlayer`.

**Cards** Dual Nature · Overburden

### - [x] Protection (2 cards)

The specified quality restricts damage, attachments, blocking and targeting. Jeweled Spirit’s controller chooses artifacts or a color when the ability resolves. (CR 702.16)

**Engine support** `KeywordAbility.Protection`, `Effects.ChooseAction`, `Effects.GrantProtectionFromCardType` and `Effects.GrantProtectionFromChosenColor`.

**Cards** Bog Elemental · Jeweled Spirit

### - [x] Reach (2 cards)

These Spiders can block creatures with flying. (CR 702.17)

**Engine support** `Keyword.REACH`.

**Cards** Rib Cage Spider · Spitting Spider

### - [x] Regenerate (2 cards)

The next time the creature would be destroyed this turn, remove its marked damage, tap it and remove it from combat instead. (CR 701.19)

**Engine support** `Effects.Regenerate` targets the source or the enchanted creature.

**Cards** Chilling Apparition · Jolrael's Favor

### - [x] Casting a card from exile (1 card)

Psychic Theft lets its caster choose an instant or sorcery from the revealed hand and cast it while it remains exiled. The end-step return can be answered by casting the card if timing allows. (CR 701.13, 400.7, 603.7)

**Engine support** `Effects.RevealHand`, `moveTracked`, `Effects.GrantMayPlayFromExile` and `Effects.CreateDelayedTrigger` carrying the exiled card.

**Cards** Psychic Theft

### - [x] Discarding a hand for extra draws (1 card)

Heightened Awareness discards the controller’s hand as it enters, then grants an additional draw at the beginning of each of that player’s draw steps. (CR 614.1c, 121.1)

**Engine support** `OnEnterRun`, `Patterns.Hand.discardHand` and `Effects.DrawCards`.

**Cards** Heightened Awareness

### - [x] Haste (1 card)

Whip Sergeant lets a creature attack and use its own tap or untap abilities without waiting through summoning sickness. (CR 702.10)

**Engine support** `Effects.GrantKeyword` with `Keyword.HASTE`.

**Cards** Whip Sergeant

### - [x] Landwalk and swampwalk (1 card)

Swampwalk is the set’s only landwalk ability. Marsh Boa can’t be blocked while the defending player controls a Swamp. (CR 702.14)

**Engine support** `Keyword.SWAMPWALK`.

**Cards** Marsh Boa

### - [x] Mill (1 card)

The active player puts the top card of their library into their graveyard. Infernal Genesis then uses that card’s mana value as the number of Minions. (CR 701.17)

**Engine support** `Effects.Pipeline` combines `mill`, `DynamicAmounts.manaValueOf` and `Effects.CreateToken`.

**Cards** Infernal Genesis

### - [x] Omen counters and a life-total victory (1 card)

Celestial Convergence starts with seven counters. After the upkeep removal, if none remain, the sole life leader wins. A tie for first draws the game. (CR 122.1, 104.2, 104.4)

**Engine support** `EntersWithCounters`, `Conditions.PlayerHasMostLife`, `Effects.WinGame` and `Effects.GameIsDraw`.

**Cards** Celestial Convergence

### - [x] Paying to attack or block (1 card)

Hollow Warrior requires tapping an untapped creature its controller did not declare as an attacker or blocker this combat. Payment happens during declaration. (CR 508.1j, 509.1f)

**Engine support** `CantAttackOrBlockUnlessPay` with `tapUndeclared`.

**Cards** Hollow Warrior

### - [x] State triggers (1 card)

Task Mage Assembly’s controller sacrifices it when the battlefield contains no creatures. (CR 603.8)

**Engine support** `stateTriggeredAbility` with a negated `Exists` condition.

**Cards** Task Mage Assembly

### - [x] Vigilance (1 card)

Declaring Diving Griffin as an attacker does not tap it. (CR 702.20)

**Engine support** `Keyword.VIGILANCE`.

**Cards** Diving Griffin
