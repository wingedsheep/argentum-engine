# Odyssey (ODY) — Mechanics

Flashback lets you cast a spell from your graveyard. Threshold rewards keeping at least seven cards there. A card can belong to several groups.

### - [x] Threshold (44 cards)

Seven or more cards in your graveyard enable the stated benefits or costs. Continuous bonuses change immediately as the count changes.

**Engine support** Conditions.CardsInGraveyardAtLeast, ConditionalStaticAbility and ActivationRestriction.OnlyIfCondition

**Cards** Aboshan's Desire, Barbarian Ring, Bloodcurdler, Cabal Inquisitor, Cabal Pit, Centaur Garden, Cephalid Coliseum, Chainflinger, Childhood Horror, Chlorophant, Crashing Centaur, Decaying Soil, Demoralize, Dirty Wererat, Divine Sacrament, Epicenter, Frightcrawler, Hallowed Healer, Infected Vermin, Kamahl's Desire, Kirtar's Desire, Kirtar's Wrath, Krosan Avenger, Krosan Beast, Metamorphic Wurm, Mystic Crusader, Mystic Enforcer, Mystic Penitent, Mystic Visionary, Mystic Zealot, Nimble Mongoose, Nomad Decoy, Nomad Stadium, Nut Collector, Otarian Juggernaut, Patriarch's Desire, Repentant Vampire, Seton's Desire, Shower of Coals, Springing Tiger, Stone-Tongue Basilisk, Thermal Blast, Wayward Angel, Werebear

### - [x] Flashback (28 cards)

Cast a spell from the graveyard for an alternate cost. It goes to exile when it leaves the stack.

**Engine support** KeywordAbility.flashback and FlashbackGrants

**Cards** Ancestral Tribute, Bash to Bits, Beast Attack, Call of the Herd, Chatter of the Squirrel, Coffin Purge, Deep Reconnaissance, Dematerialize, Earth Rift, Elephant Ambush, Embolden, Engulfing Flames, Fervent Denial, Firebolt, Howling Gale, Moment's Peace, Morbid Hunger, Morgue Theft, Ray of Distortion, Reckless Charge, Recoup, Roar of the Wurm, Scorching Missile, Seize the Day, Skull Fracture, Sylvan Might, Volcanic Spray, Volley of Boulders

### - [x] Flying (27 cards)

Only creatures with flying or reach can block these attackers.

**Engine support** Keyword.FLYING

**Cards** Amugaba, Angelic Wall, Aven Archer, Aven Cloudchaser, Aven Fisher, Aven Flock, Aven Smokeweaver, Aven Windreader, Balshan Griffin, Bloodcurdler, Cephalid Scout, Childhood Horror, Cognivore, Cursed Monstrosity, Dusk Imp, Iridescent Angel, Lieutenant Kirtar, Pulsating Illusion, Repentant Vampire, Soulcatcher, Stalking Bloodsucker, Thought Devourer, Thought Eater, Thought Nibbler, Treetop Sentinel, Vampiric Dragon, Wayward Angel

### - [x] Enchant (17 cards)

An Aura targets a legal host on the stack and applies its effects while attached.

**Engine support** auraTarget, GroupFilter.attachedCreature and Triggers.attached

**Cards** Aboshan's Desire, Animal Boneyard, Caustic Tar, Chamber of Manipulation, Druid's Call, Immobilizing Ink, Kamahl's Desire, Kirtar's Desire, Patriarch's Desire, Persuasion, Primal Frenzy, Psionic Gift, Seton's Desire, Squirrel Nest, Steam Vines, Tattoo Ward, Traveling Plague

### - [x] Token creation (12 cards)

Create creatures under the specified player’s control. Odyssey supplies art for seven different token shapes.

**Engine support** Effects.CreateToken and OdysseySet.tokenArt

**Cards** Bearscape, Beast Attack, Call of the Herd, Chatter of the Squirrel, Druid's Call, Elephant Ambush, Kirtar's Wrath, Nantuko Shrine, Nut Collector, Roar of the Wurm, Squirrel Nest, Zombie Infestation

### - [x] Filter lands and Eggs (10 cards)

Pay generic mana to produce an allied pair of colors. The Eggs sacrifice themselves and draw a card.

**Engine support** Effects.AddMana, Costs.Composite and Effects.DrawCards

**Cards** Darkwater Catacombs, Darkwater Egg, Mossfire Egg, Mossfire Valley, Shadowblood Egg, Shadowblood Ridge, Skycloud Egg, Skycloud Expanse, Sungrass Egg, Sungrass Prairie

### - [x] Protection (8 cards)

Matching sources cannot damage, enchant, equip, block or target the protected permanent. Tattoo Ward exempts itself from the restriction on Auras.

**Engine support** KeywordAbility.protectionFrom, GrantProtection and GrantProtectionFromCardType

**Cards** Aven Smokeweaver, Beloved Chaplain, Iridescent Angel, Mystic Crusader, Mystic Enforcer, Pilgrim of Justice, Pilgrim of Virtue, Treetop Sentinel

### - [x] Bursts (7 cards)

Count all graveyards for copies of the spell. Aether Burst fixes its target limit as you cast it. Two creatures count as extra copies for their named spells.

**Engine support** DynamicAmounts.count and dynamicMaxCount

**Cards** Aether Burst, Diligent Farmhand, Flame Burst, Life Burst, Mind Burst, Muscle Burst, Pardic Firecat

### - [x] Atogs (6 cards)

Feed different resources to an Atog to raise its power and toughness until end of turn.

**Engine support** Costs.Sacrifice, Costs.Discard, Costs.ExileFromGraveyard and Effects.ModifyStats

**Cards** Atogatog, Lithatog, Phantatog, Psychatog, Sarcatog, Thaumatog

### - [x] Mill (5 cards)

Move cards from the top of the library to the graveyard. Charmed Pendant uses the colored mana symbols in the cost of the card milled to activate it.

**Engine support** Patterns.Library.mill and Costs.MillCard

**Cards** Bloodcurdler, Charmed Pendant, Millikin, Predict, Traumatize

### - [x] Regenerate (5 cards)

A shield replaces the next destruction with tapping, damage removal and removal from combat.

**Engine support** Effects.Regenerate

**Cards** Dirty Wererat, Krosan Avenger, Mortivore, Patchwork Gnomes, Refresh

### - [x] Shrines (5 cards)

Count cards in all graveyards with the same name as the spell that triggered the Shrine.

**Engine support** GameObjectFilter.sharingNameWith and EffectTarget.TriggeringEntity

**Cards** Aven Shrine, Cabal Shrine, Cephalid Shrine, Dwarven Shrine, Nantuko Shrine

### - [x] Threshold lands (5 cards)

Each land deals a point of damage when tapped for colored mana. At threshold it can be sacrificed for another effect.

**Engine support** Costs.Tap, Costs.SacrificeSelf and ActivationRestriction.OnlyIfCondition

**Cards** Barbarian Ring, Cabal Pit, Centaur Garden, Cephalid Coliseum, Nomad Stadium

### - [x] Landwalk (4 cards)

An attacker cannot be blocked if the defending player controls a land with the named subtype.

**Engine support** Keyword.LANDWALK

**Cards** Dwarven Grunt, Graceful Antelope, Leaf Dancer, Whispering Shade

### - [x] Trample (4 cards)

An attacker can assign excess combat damage to the defending player or attacked permanent.

**Engine support** Keyword.TRAMPLE

**Cards** Gorilla Titan, Krosan Avenger, Savage Firecat, Terravore

### - [x] Haste (3 cards)

A creature can attack and pay tap costs the turn it comes under your control.

**Engine support** Keyword.HASTE

**Cards** Kamahl, Pit Fighter, Magnivore, Pardic Firecat

### - [x] Vigilance (3 cards)

Attacking leaves the creature untapped.

**Engine support** Keyword.VIGILANCE

**Cards** Cantivore, Mystic Penitent, Wayward Angel

### - [x] Fear (2 cards)

Only artifact creatures and black creatures can block the attacker.

**Engine support** Keyword.FEAR

**Cards** Frightcrawler, Shadowmage Infiltrator

### - [x] First strike (2 cards)

The creature deals combat damage in the earlier damage step.

**Engine support** Keyword.FIRST_STRIKE

**Cards** Halberdier, Resilient Wanderer

### - [x] Reach (2 cards)

The creature can block fliers.

**Engine support** Keyword.REACH

**Cards** Krosan Archer, Skyshooter

### - [x] Defender (1 card)

The creature cannot attack.

**Engine support** Keyword.DEFENDER

**Cards** Angelic Wall

### - [x] Shroud (1 card)

Spells and abilities cannot target the creature.

**Engine support** Keyword.SHROUD

**Cards** Nimble Mongoose

### - [x] Surveil (1 card)

Look at the top cards of your library. Put any number into your graveyard and the rest back on top.

**Engine support** Patterns.Library.surveil

**Cards** Think Tank
