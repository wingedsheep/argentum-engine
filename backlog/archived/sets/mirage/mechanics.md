# Mirage (MIR) — Mechanics

The 335 distinct cards in Mirage are listed in [cards.md](cards.md). Each entry below groups cards that share a keyword or implementation pattern. Scryfall also labels Blind Fury “Double” and Regeneration “Heal”. These cards double combat damage and grant a regeneration ability, respectively.

See the [Magic Comprehensive Rules](https://magic.wizards.com/en/rules) for rule numbers and the [SDK language reference](../../../../docs/card-sdk-language-reference.md) for scripting details.

### - [x] Flying (39 cards)

A flyer can be blocked only by a creature with flying or reach (CR 702.9).

**Engine support** `Keyword.FLYING`.

**Cards** Asmira, Holy Avenger, Azimaet Drake, Bay Falcon, Catacomb Dragon, Cerulean Wyvern, Crimson Hellkite, Crimson Roc, Ekundu Griffin, Emberwilde Caliph, Emberwilde Djinn, Feral Shadow, Frenetic Efreet, Hakim, Loreweaver, Harmattan Efreet, Haunting Apparition, Hazerider Drake, Leering Gargoyle, Locust Swarm, Melesse Spirit, Mindbender Spores, Mtenda Griffin, Pearl Dragon, Ravenous Vampire, Shauku, Endbringer, Skulking Ghost, Spirit of the Night, Sunweb, Tainted Specter, Teeka's Dragon, Teferi's Drake, Teferi's Imp, Teremko Griffin, Uktabi Faerie, Unyaro Griffin, Vaporous Djinn, Volcanic Dragon, Wall of Resistance, Windreaper Falcon, Zuberi, Golden Feather

### - [x] Enchant (20 cards)

The enchant ability limits what an Aura can target and what it can stay attached to (CR 702.5).

**Engine support** `auraTarget` with `TargetObject` and the appropriate `TargetFilter`.

**Cards** Agility, Armor of Thorns, Binding Agony, Cloak of Invisibility, Consuming Ferocity, Decomposition, Enfeeblement, Favorable Destiny, Firebreathing, Grave Servitude, Lightning Reflexes, Mind Harness, Pacifism, Regeneration, Ritual of Steel, Soar, Teferi's Curse, Thirst, Ward of Lights, Wellspring

### - [x] Flanking (10 cards)

Each blocker without flanking gets −1/−1 until end of turn when it blocks this attacker (CR 702.25).

**Engine support** `Keyword.FLANKING` supplies the trigger for each qualifying blocker.

**Cards** Burning Shield Askari, Cadaverous Knight, Femeref Knight, Jolrael's Centaur, Mtenda Herder, Searing Spear Askari, Sidar Jabari, Telim'Tor, Zhalfirin Commander, Zhalfirin Knight

### - [x] Phasing effects (10 cards)

Some effects phase out a permanent immediately. Others grant phasing. Neither action causes entry or departure triggers (CR 702.26).

**Engine support** `Effects.PhaseOut`, `Effects.PhaseOutCollection` and `GrantKeyword`. Teferi’s Imp watches the phase transitions with `phasesOut()` and `phasesIn()`.

**Cards** Cloak of Invisibility, Dream Fighter, Frenetic Efreet, Mist Dragon, Reality Ripple, Sapphire Charm, Shimmer, Taniwha, Teferi's Curse, Teferi's Imp

### - [x] Trample (10 cards)

An attacker can assign excess damage to the player, planeswalker or battle it attacks after assigning lethal damage to its blockers (CR 702.19).

**Engine support** `Keyword.TRAMPLE`.

**Cards** Canopy Dragon, Crash of Rhinos, Emberwilde Caliph, Iron Tusk Elephant, Noble Elephant, Phyrexian Dreadnought, Spirit of the Night, Taniwha, Teeka's Dragon, Wild Elephant

### - [x] Delayed card draw (9 cards)

A delayed trigger draws a card during the next turn’s upkeep (CR 603.7).

**Engine support** `Effects.CreateDelayedTrigger` with `DelayedTriggerTiming.NEXT_TURN`.

**Cards** Aleatory, Bone Harvest, Dazzling Beauty, Flare, Jolt, Ritual of Steel, Sapphire Charm, Soul Rend, Telim'Tor's Edict

### - [x] Regenerate (9 cards)

A shield replaces the next destruction this turn by tapping the permanent, clearing its marked damage and removing it from combat (CR 701.19).

**Engine support** `Effects.Regenerate` creates the regeneration shield.

**Cards** Cadaverous Knight, Jungle Troll, Locust Swarm, Regeneration, Restless Dead, Seedling Charm, Uktabi Wildcats, Vigilant Martyr, Village Elder

### - [x] Tokens (9 cards)

A token can carry a name, subtypes and abilities independent of the source that created it (CR 111).

**Engine support** `Effects.CreateToken` and `MirageSet.tokenArt`. Tidal Wave also schedules a sacrifice.

**Cards** Afterlife, Basalt Golem, Carrion, Goblin Scouts, Jungle Patrol, Sacred Mesa, Tidal Wave, Tombstone Stairwell, Waiting in the Weeds

### - [x] Modal spells (8 cards)

The caster chooses a mode before declaring targets (CR 700.2).

**Engine support** The spell builder’s `modal` and `mode` blocks scope targets to the chosen mode.

**Cards** Chaos Charm, Ebony Charm, Energy Bolt, Healing Salve, Ivory Charm, Reign of Chaos, Sapphire Charm, Seedling Charm

### - [x] Protection (8 cards)

The stated quality restricts targeting, attachment and blocking, and damage from matching sources is prevented (CR 702.16).

**Engine support** `KeywordAbility.Protection` with `ProtectionScope.Color`.

**Cards** Cerulean Wyvern, Hazerider Drake, Karoo Meerkat, Melesse Spirit, Spirit of the Night, Subterranean Spirit, Wildfire Emissary, Windreaper Falcon

### - [x] Defender (7 cards)

A creature with defender cannot attack unless an effect allows it (CR 702.3).

**Engine support** `Keyword.DEFENDER`.

**Cards** Blistering Barrier, Floodgate, Mindbender Spores, Sunweb, Wall of Corpses, Wall of Resistance, Wall of Roots

### - [x] Phasing (7 cards)

Before a player untaps, their permanents with phasing phase out while permanents that phased out under their control phase in (CR 702.26).

**Engine support** `Keyword.PHASING`.

**Cards** Merfolk Raiders, Sandbar Crocodile, Taniwha, Teferi's Drake, Teferi's Imp, Teferi's Isle, Warping Wurm

### - [x] World enchantments (6 cards)

Only the permanent that has had the world supertype for the shortest time remains. If tied, all go to their owners’ graveyards (CR 704.5k).

**Engine support** World is a supertype. The rules engine handles the state-based action.

**Cards** Bazaar of Wonders, Chaosphere, Forsaken Wastes, Hall of Gemstone, Null Chamber, Tombstone Stairwell

### - [x] Lands that search for lands (5 cards)

These lands enter tapped and can be tapped and sacrificed to find a land with either listed basic land type. The card found can be nonbasic.

**Engine support** A composite activation cost pays for the search. The filter checks land subtypes.

**Cards** Bad River, Flood Plain, Grasslands, Mountain Valley, Rocky Tar Pit

### - [x] Landwalk (5 cards)

An attacker cannot be blocked when the defending player controls a land of the specified type (CR 702.14).

**Engine support** The Islandwalk, Forestwalk and Swampwalk keywords check the defending player’s lands.

**Cards** Benthic Djinn, Dirtwater Wraith, Merfolk Raiders, Mind Bend, Unseen Walker

### - [x] Cumulative upkeep (4 cards)

At each upkeep, add an age counter, then sacrifice the permanent unless its controller pays the cost once for every age counter on it (CR 702.24).

**Engine support** `cumulativeUpkeep` takes the printed mana cost, including colored costs.

**Cards** Malignant Growth, Mind Harness, Prismatic Circle, Tombstone Stairwell

### - [x] Haste (3 cards)

The creature can attack and activate abilities with a tap or untap symbol without waiting a turn (CR 702.10).

**Engine support** `Keyword.HASTE`.

**Cards** Spirit of the Night, Talruum Minotaur, Volcanic Dragon

### - [x] Banding (2 cards)

Attackers can form a band. A banding blocker lets the defending player choose how the attacker assigns combat damage (CR 702.22).

**Engine support** `Keyword.BANDING`.

**Cards** Noble Elephant, Teremko Griffin

### - [x] Rampage (2 cards)

When this creature becomes blocked, each blocker after the first adds the printed bonus to its power and toughness (CR 702.23).

**Engine support** The rampage keyword carries the size of the bonus.

**Cards** Horrible Hordes, Teeka's Dragon

### - [x] Reach (2 cards)

This creature can block creatures with flying (CR 702.17).

**Engine support** `Keyword.REACH`.

**Cards** Giant Mantis, Harbor Guardian

### - [x] First strike (1 card)

A first striker deals combat damage in an earlier damage step than creatures without first strike or double strike (CR 702.7).

**Engine support** `Keyword.FIRST_STRIKE`.

**Cards** Ekundu Griffin

### - [x] Shroud (1 card)

This permanent cannot be the target of spells or abilities (CR 702.18).

**Engine support** `Keyword.SHROUD`.

**Cards** Jolrael's Centaur

### - [x] Vigilance (1 card)

Attacking does not cause the creature to tap (CR 702.20).

**Engine support** `Keyword.VIGILANCE`.

**Cards** Bay Falcon
