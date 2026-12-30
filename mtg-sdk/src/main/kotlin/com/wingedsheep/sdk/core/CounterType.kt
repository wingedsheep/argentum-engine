package com.wingedsheep.sdk.core

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * A kind of counter (CR 122.1) — the one spelling of "which counter" across cards, effects, events
 * and state.
 *
 * Counter kinds are open: the game can name any word a card prints, so this is a value type over its
 * canonical id rather than a closed enum. The companion names every kind a card in the corpus uses
 * ([KNOWN]); a card that needs a new one adds a constant here (and to the web client's
 * `CounterType` mirror) — the corpus test in `mtg-sets` rejects a card that names a kind
 * [KNOWN] does not list, which is the typo safety a closed enum used to give.
 *
 * Where a position means "a counter of any kind" it is typed `CounterType?` and `null` is the
 * wildcard.
 *
 * @property name The canonical id: `PLUS_ONE_PLUS_ONE`, `FIRST_STRIKE`, `CHARGE`. This is what
 * serializes, what the client receives, and what equality compares.
 */
@Serializable(with = CounterTypeSerializer::class)
@JvmInline
value class CounterType(val name: String) {

    /**
     * The spelling a card prints: `+1/+1` and `-1/-0` for the stat counters (CR 122.1a), otherwise
     * the id in lower case with spaces (`first strike`, `stun`).
     */
    val printed: String
        get() = STAT_ID.matchEntire(name)?.destructured?.let { (sign1, n1, sign2, n2) ->
            "${SIGNS.getValue(sign1)}${NUMBERS.indexOf(n1)}/${SIGNS.getValue(sign2)}${NUMBERS.indexOf(n2)}"
        } ?: name.lowercase().replace('_', ' ')

    /**
     * What this counter adds to power and toughness (CR 122.1a — a `+X/+Y` counter adds X to power
     * and Y to toughness), derived from the id's shape: `MINUS_ZERO_MINUS_TWO` is `0 to -2`. `null`
     * for every kind that isn't a stat counter. The layer system sums this over a permanent's
     * counters, so a new printed size only needs its constant, never an engine change.
     */
    val ptDelta: Pair<Int, Int>?
        get() {
            // Split rather than regex: the layer system reads this for every counter on every projection.
            if (!name.startsWith("PLUS_") && !name.startsWith("MINUS_")) return null
            val parts = name.split('_')
            if (parts.size != 4) return null
            val power = NUMBERS.indexOf(parts[1])
            val toughness = NUMBERS.indexOf(parts[3])
            if (power < 0 || toughness < 0 || parts[0] !in SIGNS || parts[2] !in SIGNS) return null
            return signed(parts[0], power) to signed(parts[2], toughness)
        }

    override fun toString(): String = name

    companion object {
        val PLUS_ONE_PLUS_ONE = CounterType("PLUS_ONE_PLUS_ONE")
        val MINUS_ONE_MINUS_ONE = CounterType("MINUS_ONE_MINUS_ONE")
        val PLUS_ONE_PLUS_ZERO = CounterType("PLUS_ONE_PLUS_ZERO")
        val PLUS_ZERO_PLUS_ONE = CounterType("PLUS_ZERO_PLUS_ONE")

        /**
         * +2/+0 and +0/+2 counters (CR 122.1a — a +X/+Y counter adds X to power and Y to toughness).
         * Distinct kinds from two +1/+0 counters, which matters for anything that counts counters.
         * Frankenstein's Monster enters with a +2/+0, +1/+1, or +0/+2 counter per creature card exiled.
         */
        val PLUS_TWO_PLUS_ZERO = CounterType("PLUS_TWO_PLUS_ZERO")
        val PLUS_ZERO_PLUS_TWO = CounterType("PLUS_ZERO_PLUS_TWO")
        val MINUS_ONE_MINUS_ZERO = CounterType("MINUS_ONE_MINUS_ZERO")
        val MINUS_ZERO_MINUS_ONE = CounterType("MINUS_ZERO_MINUS_ONE")

        /** -0/-2 counter (LEG — Spirit Shackle: one each time the enchanted creature becomes tapped). */
        val MINUS_ZERO_MINUS_TWO = CounterType("MINUS_ZERO_MINUS_TWO")

        /**
         * The Fallen Empires stat counters. CR 122.1a defines a +X/+Y counter generally and the layer
         * system sums any stat-shaped id through [ptDelta]; the constants exist so [KNOWN] lists them:
         * `+1/+2` (Armor Thrull), `+2/+2` (Soul Exchange), `-2/-2` (Ebon Praetor).
         */
        val PLUS_ONE_PLUS_TWO = CounterType("PLUS_ONE_PLUS_TWO")

        /** +2/+2 counter (FEM — Soul Exchange). */
        val PLUS_TWO_PLUS_TWO = CounterType("PLUS_TWO_PLUS_TWO")

        /** -2/-1 counter (ALL — Contagion). */
        val MINUS_TWO_MINUS_ONE = CounterType("MINUS_TWO_MINUS_ONE")
        /** -2/-2 counter (FEM — Ebon Praetor). */
        val MINUS_TWO_MINUS_TWO = CounterType("MINUS_TWO_MINUS_TWO")
        val LOYALTY = CounterType("LOYALTY")

        /**
         * Defense counter (CR 310.4). A battle's defense *is* its number of defense counters
         * (CR 310.4c): it enters with as many as its printed defense number, damage removes that
         * many (CR 120.3h), and a battle at 0 is put into its owner's graveyard (CR 704.5v/w). The
         * battle analogue of [LOYALTY].
         */
        val DEFENSE = CounterType("DEFENSE")
        val STORY = CounterType("STORY")
        val CHARGE = CounterType("CHARGE")
        val RALLY = CounterType("RALLY")
        val COMPONENT = CounterType("COMPONENT")
        val GEM = CounterType("GEM")
        val GLYPH = CounterType("GLYPH")
        val MATRIX = CounterType("MATRIX")
        val HATCHLING = CounterType("HATCHLING")
        val SCREAM = CounterType("SCREAM")
        val SLEEP = CounterType("SLEEP")
        val SLUMBER = CounterType("SLUMBER")
        val PIN = CounterType("PIN")
        val CARRION = CounterType("CARRION")
        val PUPA = CounterType("PUPA")
        val POISON = CounterType("POISON")
        val SILVER = CounterType("SILVER")
        val GOLD = CounterType("GOLD")
        val PLOT = CounterType("PLOT")
        val PLAGUE = CounterType("PLAGUE")
        val FURY = CounterType("FURY")
        val SPITE = CounterType("SPITE")
        val TRAP = CounterType("TRAP")
        val FATE = CounterType("FATE")
        val DEPLETION = CounterType("DEPLETION")
        val ECHO = CounterType("ECHO")
        val EGG = CounterType("EGG")
        val LORE = CounterType("LORE")
        val AIM = CounterType("AIM")
        val STUN = CounterType("STUN")

        /**
         * Shield counter (SNC onward; MSH — Captain America, Super-Soldier). CR 122.1c: one *or more*
         * shield counters on a permanent create a **single** replacement effect and a **single**
         * prevention effect — "if this permanent would be destroyed as the result of an effect, instead
         * remove a shield counter from it" and "if damage would be dealt to this permanent, prevent that
         * damage and remove a shield counter from it". Both consume exactly one counter per event, so a
         * permanent with three shield counters survives three separate damage/destroy events, not one
         * event three times over.
         *
         * Inherent to the counter, not an ability of the permanent — a creature that loses all abilities
         * is still protected. Deliberately **not** a keyword counter, so it is absent from
         * `StateProjector.KEYWORD_COUNTER_MAP`. Realized by the engine at the four chokepoints that can
         * consume it: `DamageUtils.dealDamageToTarget` and `CombatDamageManager` (prevention — combat
         * damage marks itself rather than routing through `dealDamageToTarget`), plus
         * `ZoneMovementUtils.destroyPermanent` and `MoveCollectionExecutor`'s destroy branch
         * (replacement). Notably it does **not** stop sacrifice, the lethal-damage state-based action,
         * or 0-toughness death, and it is not regeneration.
         */
        val SHIELD = CounterType("SHIELD")
        val FINALITY = CounterType("FINALITY")
        val SUPPLY = CounterType("SUPPLY")
        val FLYING = CounterType("FLYING")
        val FIRST_STRIKE = CounterType("FIRST_STRIKE")
        val DOUBLE_STRIKE = CounterType("DOUBLE_STRIKE")
        val VIGILANCE = CounterType("VIGILANCE")
        val LIFELINK = CounterType("LIFELINK")
        val INDESTRUCTIBLE = CounterType("INDESTRUCTIBLE")
        val DEATHTOUCH = CounterType("DEATHTOUCH")
        val TRAMPLE = CounterType("TRAMPLE")
        val HEXPROOF = CounterType("HEXPROOF")
        val REACH = CounterType("REACH")

        /**
         * Haste counter (MSH — Super-Adaptoid). Keyword counter (CR 122.1b / 613.1f): the permanent
         * gains haste for as long as it has one. Wired through `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val HASTE = CounterType("HASTE")

        /**
         * Menace counter (MSH — Super-Adaptoid). Keyword counter (CR 122.1b / 613.1f): the permanent
         * gains menace for as long as it has one. Wired through `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val MENACE = CounterType("MENACE")

        /**
         * Exalted counter (MH3 — Emissary of Soulfire). Keyword counter (CR 122.1b / 613.1f): the
         * permanent has exalted for as long as it has one, and **each** exalted counter is a separate
         * instance of exalted that triggers on its own. Wired through `StateProjector.KEYWORD_COUNTER_MAP`
         * for the keyword and `TriggerAbilityResolver` for the per-counter triggers.
         */
        val EXALTED = CounterType("EXALTED")

        /**
         * Shadow counter (LTC — Minas Morgul, Dark Fortress). Keyword counter (CR 122.1b / 613.1f): the
         * permanent has shadow for as long as it has one. Wired through `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val SHADOW = CounterType("SHADOW")
        val STASH = CounterType("STASH")

        /**
         * Croak counter (VOW — Grolnok, the Omnivore). A pure marker: it grants nothing on its own
         * and exists only so the card's play permission has something to filter exile by, the same
         * role [STASH] plays for Tinybones, Bauble Burglar.
         */
        val CROAK = CounterType("CROAK")
        val BLIGHT = CounterType("BLIGHT")
        val COIN = CounterType("COIN")
        val FLOOD = CounterType("FLOOD")

        /**
         * Fuse counter (SPE — Pumpkin Bombs). A pure tally: the artifact deals damage equal to the
         * number of fuse counters on it, so the bomb hits harder each time it changes hands.
         */
        val FUSE = CounterType("FUSE")

        /** Mine Layer marks a land for destruction when it next becomes tapped. */
        val MINE = CounterType("MINE")

        /**
         * Foreshadow counter (IKO — Ominous Seas). A pure tally: one goes on each time its controller
         * draws a card, and removing eight of them pays for an 8/8 Kraken token.
         */
        val FORESHADOW = CounterType("FORESHADOW")

        /** Plane counters track exposure and eruption while the plane remains face up. */
        val EXPOSURE = CounterType("EXPOSURE")
        val ERUPTION = CounterType("ERUPTION")

        /**
         * Luck counter (TSP — Gemstone Caverns). A marker: the land begins the game with one when put
         * onto the battlefield from an opening hand, and taps for any color while it has one.
         */
        val LUCK = CounterType("LUCK")
        val CHORUS = CounterType("CHORUS")
        val DREAM = CounterType("DREAM")
        val DISCOVERY = CounterType("DISCOVERY")
        val TAKEOVER = CounterType("TAKEOVER")
        val DUTY = CounterType("DUTY")
        val QUEST = CounterType("QUEST")
        val GROWTH = CounterType("GROWTH")
        val VORTEX = CounterType("VORTEX")
        val TIME = CounterType("TIME")

        /** Fade counter, what fading counts down (CR 702.32a). */
        val FADE = CounterType("FADE")
        val FEATHER = CounterType("FEATHER")
        val HOURGLASS = CounterType("HOURGLASS")

        /**
         * Decayed counter (Tarkir: Dragonstorm). A keyword-ability counter (CR 702.147a): a creature
         * with one or more decayed counters has Decayed — "This creature can't block" and "When this
         * creature attacks, sacrifice it at end of combat." Granted to *any* creature, independent of
         * its printed abilities (e.g. Rot-Curse Rakshasa's Renew). The counter projects the
         * [Keyword.DECAYED] keyword, and the engine realizes the ability off that keyword exactly as
         * it does for a printed or token Decayed.
         */
        val DECAYED = CounterType("DECAYED")

        /**
         * Hope counter (LTR — Dawn of a New Age). Passive counter: no inherent rule, the card
         * referencing it reads the count via `DynamicAmounts.countersOnSelf(...)`.
         */
        val HOPE = CounterType("HOPE")

        /**
         * Verse counter (LTR — Lost Isle Calling). Passive counter accumulated on a Saga-like
         * permanent; the card itself reads the count.
         */
        val VERSE = CounterType("VERSE")

        /**
         * Influence counter (LTR — Palantír of Orthanc). Passive counter the card's own abilities
         * scale off of.
         */
        val INFLUENCE = CounterType("INFLUENCE")

        /**
         * Burden counter (LTR — The One Ring). Passive counter that the card's own legendary-rule
         * and damage trigger read; the engine has no inherent behavior tied to it.
         */
        val BURDEN = CounterType("BURDEN")

        /**
         * Loot counter (OTJ — Bandit's Haul). Passive storage counter with no inherent rule; the
         * card's own abilities accumulate it (commit-a-crime trigger) and spend it (remove two as an
         * activation cost to draw).
         */
        val LOOT = CounterType("LOOT")

        /**
         * Wind counter (ARN — Cyclone). Passive counter accumulated each upkeep; the card reads the
         * count to scale its pay-or-sacrifice cost and the damage it deals. No inherent rule.
         */
        val WIND = CounterType("WIND")

        /**
         * Nest counter (DSK — Twitching Doll). Passive storage counter with no inherent rule; the
         * card's own abilities accumulate it (a mana-ability adds one per activation) and read the
         * count to scale a token-creation payoff. No inherent rule.
         */
        val NEST = CounterType("NEST")

        /**
         * Page counter (SOS — Diary of Dreams). Passive storage counter with no inherent rule; the
         * card's own abilities accumulate it (an instant/sorcery-cast trigger adds one) and read the
         * count to reduce an activated ability's cost. No inherent rule.
         */
        val PAGE = CounterType("PAGE")
        val PETAL = CounterType("PETAL")
        val SOOT = CounterType("SOOT")
        val DESCENT = CounterType("DESCENT")
        val ROPE = CounterType("ROPE")

        /**
         * Hoofprint counter (LRW — Hoofprints of the Stag). Passive storage counter with no inherent
         * rule; the enchantment's draw trigger accumulates one and its activated ability spends four
         * to make a 4/4 flying Elemental. No inherent rule.
         */
        val HOOFPRINT = CounterType("HOOFPRINT")

        /**
         * Mannequin counter (LRW — Makeshift Mannequin). A pure marker with no inherent rule: it is
         * the thing the reanimated creature's granted "when this becomes the target of a spell or
         * ability, sacrifice it" ability is keyed to, via
         * [com.wingedsheep.sdk.scripting.Duration.WhileAffectedHasCounter]. Remove the counter and the
         * drawback goes with it.
         */
        val MANNEQUIN = CounterType("MANNEQUIN")

        /**
         * Awakening counter (SOM — Liege of the Tangle). A pure marker with no inherent rule: each
         * land Liege marks is an 8/8 green Elemental creature through a
         * [com.wingedsheep.sdk.scripting.Duration.WhileAffectedHasCounter] animation keyed to it, so
         * removing the counter ends the animation (and moving it to another land doesn't start one).
         */
        val AWAKENING = CounterType("AWAKENING")

        /**
         * Bribery counter (CON — Gwafa Hazid, Profiteer). A pure marker with no inherent rule: the
         * card's own static (`CantAttack` / `CantBlock` over creatures `withCounter(BRIBERY)`) keeps
         * every marked creature out of combat, whoever's Gwafa put it there, while Gwafa is in play.
         */
        val BRIBERY = CounterType("BRIBERY")

        /**
         * Incarnation counter (M21 — Nine Lives). A pure marker with no inherent rule: Nine Lives
         * puts one on itself each time it prevents damage to you, and its state trigger exiles it at
         * nine or more.
         */
        val INCARNATION = CounterType("INCARNATION")

        /**
         * Rev counter (DSK — Chainsaw). Passive storage counter with no inherent rule; the card's own
         * abilities accumulate it (a "whenever one or more creatures die" trigger adds one) and read
         * the count to scale the equipped creature's power bonus (+X/+0). No inherent rule.
         */
        val REV = CounterType("REV")

        /**
         * Bloodstain counter (MKM — Blood Spatter Analysis). Passive storage counter with no inherent
         * rule; the enchantment's own "whenever one or more creatures die" trigger accumulates one and
         * the same trigger reads the count to decide whether to sacrifice itself at five or more. No
         * inherent rule.
         */
        val BLOODSTAIN = CounterType("BLOODSTAIN")

        /**
         * Blood counter (RAV — Bloodletter Quill). Passive storage counter with no inherent rule; the
         * artifact's draw ability puts one on as part of its activation cost and the same ability reads
         * the running count to size the life lost, while a second ability spends {U}{B} to take one
         * back off. No inherent rule.
         */
        val BLOOD = CounterType("BLOOD")

        /**
         * Soul counter (FDN — Ravenous Amulet). Passive storage counter with no inherent rule; the
         * card's own abilities accumulate it (a "sacrifice a creature: draw a card" activation adds
         * one) and its sacrifice ability reads the count to size the life each opponent loses. No
         * inherent rule.
         */
        val SOUL = CounterType("SOUL")
        val CELL = CounterType("CELL")
        val FETCH = CounterType("FETCH")

        /**
         * Divinity counter (CHK — Myojin cycle). Passive counter with no inherent rule; each Myojin's
         * own static and activated abilities check for or remove it.
         */
        val DIVINITY = CounterType("DIVINITY")

        /** Marks a permanent for Geyadrone Dihada's protection and control effects. */
        val CORRUPTION = CounterType("CORRUPTION")

        /**
         * Doom counter (ATQ — Armageddon Clock). Passive counter accumulated one-per-upkeep; the card
         * reads the count to scale the damage it deals to each player in the draw step, and a {4}
         * activated ability removes one. No inherent rule.
         */
        val DOOM = CounterType("DOOM")

        /**
         * Despair counter (AVR — Descent into Madness). Passive counter accumulated one-per-upkeep; the
         * same resolution reads the count to size how many cards each player exiles, falling back to the
         * enchantment's last-known count if it has left the battlefield. No inherent rule.
         */
        val DESPAIR = CounterType("DESPAIR")

        /**
         * Possession counter (DSK — Unwilling Vessel). Passive storage counter with no inherent rule;
         * Eerie triggers accumulate it (an enchantment you control entering / fully unlocking a Room
         * each add one) and the card's dies trigger reads the count to size the X/X Spirit token it
         * leaves behind. No inherent rule.
         */
        val POSSESSION = CounterType("POSSESSION")

        /**
         * Fire counter (TLA — War Balloon; later Fated Firepower / "Fated" cards). Passive named
         * counter with no inherent rule of its own — the card referencing it reads the count (e.g.
         * "As long as this Vehicle has three or more fire counters on it, it's an artifact creature")
         * via `Conditions.SourceCounterCountAtLeast(...)` / `DynamicAmounts.countersOnSelf(...)`.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val FIRE = CounterType("FIRE")

        /**
         * Conqueror counter (TLA — Zhao, the Moon Slayer). Passive named counter with no inherent
         * rule of its own — the card referencing it reads the count (e.g. "As long as Zhao has a
         * conqueror counter on him, nonbasic lands are Mountains") via
         * `Conditions.SourceCounterCountAtLeast(...)` / `DynamicAmounts.countersOnSelf(...)`.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val CONQUEROR = CounterType("CONQUEROR")

        /**
         * Net counter (LCI — Braided Net). Passive named counter with no inherent rule of its
         * own — the card enters with three (an `EntersWithCounters` replacement with
         * [NET]) and removes one as an activation cost
         * (`Costs.RemoveCounterFromSelf(CounterType.NET, 1)`).
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val NET = CounterType("NET")

        /**
         * Landmark counter (LCI — Treasure Map). Passive named counter with no inherent rule of its
         * own — Treasure Map's activated ability adds one per activation and reads the count (via
         * `Conditions.SourceCounterCountAtLeast(...)`) to remove three, transform into Treasure Cove,
         * and make three Treasures.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val LANDMARK = CounterType("LANDMARK")

        /**
         * Level counter (CR 702.87a, Rise of the Eldrazi levelers). Put on a leveler by its Level up
         * ability (`levelUp(cost)`); its count selects which level striation (CR 711.2) applies,
         * read by `levelStriation(...)` through `Conditions.SourceCounterCountAtLeast/AtMost`. No
         * inherent rule of its own, so it is intentionally absent from
         * `StateProjector.KEYWORD_COUNTER_MAP`. Not the same as a Class's level (CR 702.87c).
         */
        val LEVEL = CounterType("LEVEL")

        /**
         * Dread counter (LCI — Grasping Shadows). Passive named counter with no inherent rule of its
         * own — Grasping Shadows adds one whenever a creature you control attacks alone and reads the
         * count (via `Conditions.SourceCounterCountAtLeast(...)`) to transform into Shadows' Lair,
         * whose activated ability spends one (`Costs.RemoveCounterFromSelf(CounterType.DREAD, 1)`).
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val DREAD = CounterType("DREAD")
        val SPORE = CounterType("SPORE")
        val STRIFE = CounterType("STRIFE")

        /**
         * Incubation counter (FDN — Drake Hatcher). Passive storage counter with no inherent rule; the
         * card's own abilities accumulate it (a combat-damage trigger adds one per point of damage) and
         * spend it (remove three as an activation cost to hatch a Drake token). NOT a keyword counter,
         * so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         * Not MTG's Incubate/incubator-token mechanic.
         */
        val INCUBATION = CounterType("INCUBATION")

        /**
         * Fellowship counter (FDN — Banner of Kinship). Passive storage counter with no inherent rule;
         * the Banner enters with one per creature of its chosen type and its static ability reads the
         * count to size the anthem. NOT a keyword counter, so it is intentionally absent from
         * `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val FELLOWSHIP = CounterType("FELLOWSHIP")

        /**
         * Bait counter (FDN — Fishing Pole). Passive storage counter with no inherent rule; the
         * Equipment's granted activated ability accumulates one and its "equipped creature becomes
         * untapped" trigger spends one to reel in a Fish token. No inherent rule.
         */
        val BAIT = CounterType("BAIT")

        /**
         * Bore counter (LCI — Brass's Tunnel-Grinder). Passive named counter with no inherent rule of
         * its own — Brass's Tunnel-Grinder adds one at its end step if you descended this turn and reads
         * the count (via `Conditions.SourceCounterCountAtLeast(...)`) to remove three and transform into
         * Tecutlan, the Searing Rift. NOT a keyword counter, so it is intentionally absent from
         * `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val BORE = CounterType("BORE")

        /**
         * Point counter (LCI — Contested Game Ball). Passive storage counter with no inherent rule of
         * its own — Contested Game Ball's activated ability adds one per activation and reads the count
         * (via `Conditions.SourceCounterCountAtLeast(...)`) to sacrifice itself and create a Treasure
         * once it has five or more. NOT a keyword counter, so it is intentionally absent from
         * `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val POINT = CounterType("POINT")

        /**
         * Wish counter (ELD — Wishclaw Talisman). Passive "uses left" counter with no inherent rule of
         * its own — the Talisman enters with three and each activation of its tutor ability removes one
         * as part of the cost, so the counters bound how many times it can be used before it is stuck on
         * the battlefield. NOT a keyword counter, so it is intentionally absent from
         * `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val WISH = CounterType("WISH")

        /**
         * Revival counter (FDN — Nine-Lives Familiar). Passive "lives left" counter with no inherent
         * rule of its own — the Familiar enters with eight if you cast it, and its dies trigger reads
         * the last-known count (via
         * `DynamicAmounts.lastKnownSourceCounters(CounterType.REVIVAL)`) to
         * return itself with one fewer. NOT a keyword counter, so it is intentionally absent from
         * `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val REVIVAL = CounterType("REVIVAL")

        /**
         * Ingenuity counter (SPM — Lady Octopus, Inspired Inventor). Passive storage counter with no
         * inherent rule of its own — Lady Octopus's first/second-draw triggers each add one and her
         * {T} ability reads the count (via `DynamicAmounts.countersOnSelf(
         * CounterType.INGENUITY)`) to cap the mana value of the artifact she can free-cast from hand.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val INGENUITY = CounterType("INGENUITY")

        /**
         * Film counter (SPM — Peter Parker's Camera). Passive "uses left" counter with no inherent rule
         * of its own — the Camera enters with three (`EntersWithCounters(
         * CounterType.FILM, count = 3, selfOnly = true)`) and each activation of its copy ability removes
         * one as part of the cost (`Costs.RemoveCounterFromSelf(CounterType.FILM, 1)`), bounding how many
         * times it can copy an ability before it sits inert. Same shape as [WISH] / [NET].
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val FILM = CounterType("FILM")

        /**
         * Skewer counter (WOE — Rotisserie Elemental). A tally counter with no inherent rule: the
         * Elemental accumulates one per combat-damage hit, and the size of the impulse-exile it can
         * cash itself in for is read straight off the tally. Same shape as [FILM] /
         * [WISH]. NOT a keyword counter, so it is intentionally absent from
         * `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val SKEWER = CounterType("SKEWER")

        /**
         * Energy counter (Kaladesh block onward, CR 107.14). Unlike most kinds,
         * energy counters are placed on **players**, not permanents (CR 122.1 — "a marker placed on an
         * object or player"), the same way poison counters are (see [POISON] usage via
         * `CountersComponent` on a player entity). "You get {E}{E}{E}" places counters on the controller
         * (`Effects.AddCounters(CounterType.ENERGY, 3, EffectTarget.Controller)` — no new plumbing needed,
         * `AddCountersExecutor` already supports player-shaped targets for the same reason poison does).
         * "Pay {E}" (CR 107.14) removes one as part of a cost; "pay any amount of {E}" (Galvanic
         * Discharge) is the resolution-time variable form — see `Effects.PayCounters`. Reading a
         * player's current total: `DynamicAmount.PlayerCounterCount(CounterType.ENERGY, player)`.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val ENERGY = CounterType("ENERGY")

        /** Ticket counters are kept on a player and can be proliferated (CR 122.1). */
        val TICKET = CounterType("TICKET")

        /** Marks an Attraction already linked to a spell by Myra the Magnificent. */
        val MIDWAY = CounterType("MIDWAY")

        /** Player counters whose inherent precombat-main trigger processes radiation. */
        val RAD = CounterType("RAD")

        /**
         * Experience counter (Commander 2015 onward; Avatar: The Last Airbender Eternal). Like
         * [ENERGY] and [POISON] it is placed on a **player**, not a permanent (CR 122.1 — "a marker
         * placed on an object or player"), and has no inherent rule: the cards that give them read
         * the total back. "You get an experience counter" is
         * `Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)`; "for each
         * experience counter you have" is `DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE)`.
         * All experience counters are interchangeable, whatever gave them (Aang, Airbending Master;
         * Toph, Earthbending Master). Projected to the client as `ClientPlayer.experienceCounters`.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val EXPERIENCE = CounterType("EXPERIENCE")

        /**
         * Ice counter (SOI — Thing in the Ice). Passive "thaw countdown" counter with no inherent rule
         * of its own — Thing in the Ice enters with four (`EntersWithCounters(
         * CounterType.ICE, count = 4, selfOnly = true)`) and its instant/sorcery cast trigger removes one,
         * then transforms the permanent once the tally reaches zero (a `Gate.WhenCondition` on
         * `Conditions.SourceCounterCountAtMost(CounterType.ICE, 0)`). Same countdown shape as
         * [WISH] / [FILM], but read down to zero rather than spent as a cost — and
         * per the printed ruling, removing the last counter *any other way* does not transform it.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val ICE = CounterType("ICE")

        /**
         * Omen counter (VOW — Soulcipher Board). Passive countdown counter with no inherent rule; the
         * artifact enters with three and its "whenever a creature card is put into your graveyard"
         * trigger removes one, transforming the artifact once the last one is gone.
         */
        val OMEN = CounterType("OMEN")

        /**
         * Suspect counter (VOW — Investigator's Journal). Passive storage counter with no inherent
         * rule; the artifact enters with one per creature the most-creatured player controls and its
         * activated ability removes one to draw. Unrelated to the *suspected* keyword action
         * (CR 701.58), which grants menace and can't-block and places no counter.
         */
        val SUSPECT = CounterType("SUSPECT")

        /**
         * Plan counter (MSH — the Plan enchantment cycle: Political Triumph, Rewrite History,
         * Construct a Cosmic Cube, Robot Domination, Death to Our Enemies, Claim the Kingdom).
         * Passive named counter with no inherent rule of its own — each Plan enchantment's own
         * "whenever …" trigger adds one, and a second ability gated on
         * `Conditions.SourceCounterCountAtLeast(CounterType.PLAN, N)` fires when the Nth one lands and
         * sacrifices the enchantment. Same accumulate-then-threshold shape as [POINT] /
         * [LANDMARK], but the payoff removes the source instead of transforming it.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val PLAN = CounterType("PLAN")

        /**
         * Invasion counter (MSH — Alien Invasion). Passive tally counter with no inherent rule of its
         * own — the enchantment's begin-combat trigger reads the count (via
         * `DynamicAmounts.countersOnSelf(CounterType.INVASION)`) to size the
         * +1/+1 counters on the Alien token it just made, then adds one more, so each combat's Alien
         * is one bigger than the last. Same tally shape as [SKEWER].
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val INVASION = CounterType("INVASION")

        /**
         * Unlock counter (MKM — Cryptex). Passive accumulate-then-threshold counter with no inherent
         * rule of its own: Cryptex's mana ability adds one per activation, and its sacrifice ability is
         * gated on `Conditions.SourceCounterCountAtLeast(CounterType.UNLOCK, 5)`. Same shape as
         * [POINT] / [PLAN], and like them the payoff removes the source.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val UNLOCK = CounterType("UNLOCK")

        /**
         * Harness counter (Marvel's Spider-Man Infinity Stones). A binary "harnessed" marker: the Stone's
         * activated Harness ability places one, and its `∞` ability is gated on the Stone having a harness
         * counter (CR-style "as long as this permanent has a harness counter"). Not a resource — exactly
         * one is ever placed; it models the permanent "once harnessed" state that resets if the Stone
         * leaves the battlefield.
         */
        val HARNESS = CounterType("HARNESS")

        /**
         * Hone counter (The Hobbit). CR 122.1j: "A hone counter on an Equipment gives +1/+0 to any
         * creature that Equipment is attached to."
         *
         * Like [SHIELD] and [STUN], the behavior is inherent to the *counter*, not an ability of the
         * permanent carrying it — a hone counter placed on an Equipment that never mentions hone still
         * pumps that Equipment's equipped creature. That is exactly what Dwalin, Weaponmaster relies on
         * when he puts a counter on *each* Equipment you control, so it cannot be modelled as a static
         * ability printed on the two cards that happen to grant hone counters.
         *
         * Realized in `StateProjector.collectContinuousEffects`, which synthesizes one Layer 7c P/T
         * modification (CR 613.4c — "effects **and counters** that modify power and/or toughness") per
         * honed Equipment, aimed at whatever it is attached to. Deliberately **not** a keyword counter,
         * so it is absent from `StateProjector.KEYWORD_COUNTER_MAP`: it grants the Equipment nothing and
         * modifies a *different* object than the one it sits on.
         */
        val HONE = CounterType("HONE")

        /**
         * Storage counter (The Dark — City of Shadows; the later storage-land cycles). A passive
         * counter with no inherent rule of its own, exactly like [LOOT] and [NEST]: the card that
         * places them is also the only thing that reads them. City of Shadows exiles a creature to add
         * one, then taps to add {C} for each.
         */
        val STORAGE = CounterType("STORAGE")

        /**
         * Hunger counter (Fasting). A pure bookkeeping counter: it modifies nothing on its own, and the
         * card that uses it reads its own count back through `Conditions.SourceCounterCountAtLeast`.
         */
        val HUNGER = CounterType("HUNGER")

        /**
         * Petrification counter (M13 — Xathrid Gorgon). A pure marker with no rule of its own, like
         * [HUNGER]: the Gorgon's ability grants defender, the artifact type, colorlessness and the
         * activation ban as separate permanent effects, so removing the counter changes nothing.
         */
        val PETRIFICATION = CounterType("PETRIFICATION")

        /**
         * Pressure counter (M13 — Hellion Crucible). Passive tally with no rule of its own: one
         * ability adds them, and the token ability's cost removes two
         * ([com.wingedsheep.sdk.dsl.Costs.RemoveCounterFromSelf]).
         */
        val PRESSURE = CounterType("PRESSURE")

        /**
         * Tower counter (EVE — Helix Pinnacle). Passive tally with no rule of its own: `{X}` adds X of
         * them, and an intervening-if upkeep trigger wins the game at 100 or more.
         */
        val TOWER = CounterType("TOWER")

        /**
         * Age counter (CR 702.24, cumulative upkeep). Each upkeep the cumulative upkeep trigger puts one on
         * its permanent and then charges the upkeep cost once per age counter; the counter itself has no
         * rule of its own (CR 702.24b: the counters aren't tied to any one instance of the ability).
         */
        val AGE = CounterType("AGE")

        /** Mindbender Spores grants abilities that read and remove these markers. */
        val FUNGUS = CounterType("FUNGUS")

        /**
         * Slime counter (VOW — Toxrill, the Corrosive). A pure marker with no inherent rule of its
         * own, like [STORAGE] and [HUNGER]: Toxrill's own static ability is what reads the tally
         * ("creatures you don't control get -1/-1 for each slime counter on them"), and his dies
         * trigger only asks whether one is present. Per the printed ruling, both of those apply to
         * *any* slime counter, including ones placed by another source — so the counter is deliberately
         * not modelled as an ability of the permanent carrying it.
         *
         * NOT a stat counter: a slime counter shrinks a creature only while a Toxrill is on the
         * battlefield, so it is not one of the stat kinds and stays out of the intrinsic P/T folding in
         * `EffectApplicator.applyCounters`.
         */
        val SLIME = CounterType("SLIME")

        /**
         * Oil counter (ONE — Phyrexia: All Will Be One, and later Phyrexian sets). A passive
         * counter with no inherent rule of its own, like [STORAGE] and [SLIME]: every card that cares
         * places, spends or reads it itself — "enters with N oil counters", "{T}, Remove an oil counter
         * from this creature: …", "for each permanent you control with an oil counter on it" (a
         * battlefield count over `GameObjectFilter.Permanent.withCounter(OIL)`). Proliferate adds oil like any other kind.
         */
        val OIL = CounterType("OIL")

        /**
         * Javelin counter (FEM — Icatian Javelineers). A plain resource counter: the creature enters
         * with one and removing it is part of the cost of its ping. The counter does nothing of its
         * own — the card spends it.
         */
        val JAVELIN = CounterType("JAVELIN")

        /**
         * Credit counter (FEM — Icatian Moneychanger). Accrues one per upkeep and is cashed in for
         * life when the creature sacrifices itself. Purely a stored quantity, like [STORAGE].
         */
        val CREDIT = CounterType("CREDIT")

        /**
         * Cube counter (FEM — Delif's Cube). Charged one at a time by the artifact's first ability and
         * spent by its second — the same store-and-spend shape as [STORAGE].
         */
        val CUBE = CounterType("CUBE")

        /**
         * Tide counter (FEM — Homarid, Tidal Influence). Unlike the other stored counters, a tide
         * counter's *exact* count is what matters: the permanent's static effect switches on at
         * exactly one and again at exactly three, and it sheds all of them on reaching four.
         */
        val TIDE = CounterType("TIDE")

        /**
         * Judgment counter (VOW — Faithbound Judge // Sinner's Judgment). A passive
         * accumulate-then-threshold counter with no inherent rule of its own, the same shape as
         * [PLAN] and [UNLOCK]: each face's own upkeep trigger adds one, and a second ability gated on
         * `Conditions.SourceCounterCountAtLeast(CounterType.JUDGMENT, 3)` reads the tally back — the
         * creature face to shed its defender restriction, the Aura face to make the enchanted player
         * lose the game. The two faces do *not* share a tally: they are different objects (CR 400.7),
         * so a disturbed Sinner's Judgment starts at zero.
         * NOT a keyword counter, so it is intentionally absent from `StateProjector.KEYWORD_COUNTER_MAP`.
         */
        val JUDGMENT = CounterType("JUDGMENT")

        /**
         * Bloodline counter (VOW — Edgar, Charmed Groom // Edgar Markov's Coffin). A tally with no
         * inherent rule: the Coffin adds one each upkeep and transforms once it has three.
         */
        val BLOODLINE = CounterType("BLOODLINE")

        /**
         * Invitation counter (VOW — Wedding Announcement). A tally with no inherent rule: the
         * enchantment adds one each end step and transforms once it has three.
         */
        val INVITATION = CounterType("INVITATION")

        /**
         * Vow counter (C21 — Promise of Loyalty). A pure marker with no inherent rule: the spell
         * grants each chosen creature "can't attack you or planeswalkers you control" for as long
         * as it has one (`Duration.WhileAffectedHasCounter(VOW)`).
         */
        val VOW = CounterType("VOW")

        /** Sauron, Dino Devotee keeps its animation while this marker remains. */
        val SAURIAN = CounterType("SAURIAN")

        /**
         * Impostor counter (MKM — Illicit Masquerade). A pure marker: the enchantment's dies trigger
         * keys off any impostor counter, including ones another source placed.
         */
        val IMPOSTOR = CounterType("IMPOSTOR")

        /**
         * Devotion counter (CHK — Bloodthirsty Ogre). A tally with no inherent rule: one tap
         * ability adds one, another reads the count back as the size of a -X/-X.
         */
        val DEVOTION = CounterType("DEVOTION")

        /**
         * Theft counter (CHK — Night Dealings). A tally with no inherent rule: damage your sources
         * deal to other players adds them, and an activated cost removes X of them.
         */
        val THEFT = CounterType("THEFT")

        /**
         * Acorn counter (MH2 — Chitterspitter). A tally with no inherent rule: an upkeep trigger
         * adds one when you sacrifice a token, and a Squirrel anthem reads the count.
         */
        val ACORN = CounterType("ACORN")
        val CONTRACT = CounterType("CONTRACT")
        val ODOR = CounterType("ODOR")

        /**
         * Ingredient counter (BLC — Communal Brewing). A tally with no inherent rule: the enters
         * trigger adds them, and a creature-cast trigger reads the count as +1/+1 counters.
         */
        val INGREDIENT = CounterType("INGREDIENT")

        /**
         * Training counter (CHK — Sensei Golden-Tail). A marker with no inherent rule: it records
         * which creatures the Sensei trained; removing it undoes nothing.
         */
        val TRAINING = CounterType("TRAINING")

        /** Mire counter: a passive marker used by Cyclopean Tomb; no inherent rule. */
        val MIRE = CounterType("MIRE")

        /**
         * Collection counter (MH3 — Charitable Levy). A passive accumulate-then-threshold counter
         * with no inherent rule, like [JUDGMENT]: the card's own cast trigger adds one and its
         * threshold gate reads the tally back to sacrifice the enchantment.
         */
        val COLLECTION = CounterType("COLLECTION")

        /**
         * Reprieve counter (J22 — Magnanimous Magistrate). A spendable budget with no inherent rule:
         * the creature enters with five, and its dies trigger removes as many as the dead creature's
         * mana value to return it.
         */
        val REPRIEVE = CounterType("REPRIEVE")

        /**
         * Bounty counter (J22 — Termination Facilitator). A passive marker with no inherent rule: the
         * card's own observer trigger reads it to destroy a marked permanent when it is dealt damage.
         */
        val BOUNTY = CounterType("BOUNTY")
        val CAGE = CounterType("CAGE")

        /**
         * Hit counter (GRN — Etrata, the Silencer). A passive mark on **cards in exile** with no
         * inherent rule: Etrata exiles a creature with one on it, then reads how many exiled cards
         * the damaged player owns that carry one ("loses the game if they own three or more").
         */
        val HIT = CounterType("HIT")

        /**
         * Corpse counter (LEA — Scavenging Ghoul). A passive spendable store with no inherent rule:
         * the card's end-step trigger adds one per creature that died this turn, and its regeneration
         * ability removes one as its cost.
         */
        val CORPSE = CounterType("CORPSE")

        /** Passive progress marker used by Amonkhet artifacts such as Edifice of Authority. */
        val BRICK = CounterType("BRICK")

        /**
         * Vitality counter (LEA — Living Artifact). A passive spendable store with no inherent rule:
         * the card's damage trigger adds one per point of damage dealt to its controller, and its
         * upkeep trigger may remove one to gain 1 life.
         */
        val VITALITY = CounterType("VITALITY")

        /**
         * Void counter (AFR — Sphere of Annihilation). A passive tally with no inherent rule: the
         * card enters with X of them and its upkeep trigger exiles everything with mana value at
         * most their number.
         */
        val VOID = CounterType("VOID")

        /**
         * Harmony counter (AFR — Instrument of the Bards). A passive tally with no inherent rule:
         * its upkeep trigger may add one, and its search ability finds a creature card whose mana
         * value equals their number.
         */
        val HARMONY = CounterType("HARMONY")

        /**
         * Enlightened counter (AFR — The Book of Exalted Deeds). A pure marker with no inherent
         * rule: the Book puts one on the Angel it grants "You can't lose the game and your
         * opponents can't win the game", and nothing reads it.
         */
        val ENLIGHTENED = CounterType("ENLIGHTENED")

        /**
         * Phyresis counter (DMU — Weatherlight Compleated). A passive tally with no inherent rule:
         * the card reads it as "four or more" (it's a Phyrexian creature) and "seven or more"
         * (draw instead of scry).
         */
        val PHYRESIS = CounterType("PHYRESIS")

        /**
         * Muster counter (GTC — Assemble the Legion). A passive tally with no inherent rule: the
         * card's upkeep trigger adds one, then creates a Soldier token for each muster counter.
         */
        val MUSTER = CounterType("MUSTER")

        /**
         * Shred counter (TOR — Cephalid Vandal). A passive tally with no inherent rule: the card's
         * upkeep trigger adds one, then mills a card for each shred counter.
         */
        val SHRED = CounterType("SHRED")

        /**
         * Brain counter (PIP — Rex, Cyber-Hound). A pure marker on a card in exile: it grants nothing
         * on its own; Rex's `HasAllActivatedAbilitiesOfCards(DonorCards.ALL_EXILE)` filters exile by it.
         */
        val BRAIN = CounterType("BRAIN")

        /**
         * Hatching counter (NEO — The Dragon-Kami Reborn). A pure marker on a face-down card in exile:
         * Dragon-Kami's Egg lets its owner cast a creature spell from among the exiled cards that have one.
         */
        val HATCHING = CounterType("HATCHING")

        /**
         * Intervention counter (LEG — Divine Intervention). A countdown with no inherent rule: an
         * upkeep trigger removes one, and "when you remove the last intervention counter" ends the
         * game in a draw.
         */
        val INTERVENTION = CounterType("INTERVENTION")

        /**
         * Rejection counter (MAT — Tolarian Contempt). A mark with no inherent rule: the enchantment's
         * enters trigger puts one on each opposing creature, and its end-step trigger may only target
         * creatures that carry one.
         */
        val REJECTION = CounterType("REJECTION")

        /**
         * Valor counter (MID — Intrepid Adversary). A mark with no inherent rule: the creature's
         * enters trigger puts one on it per repeated payment, and its static anthem gives creatures
         * you control +1/+1 for each one on it.
         */
        val VALOR = CounterType("VALOR")

        /**
         * Ritual counter (MID — Heirloom Mirror). A mark with no inherent rule: the artifact's
         * activated ability adds one, then removes them all and transforms it once it has three.
         */
        val RITUAL = CounterType("RITUAL")

        /**
         * Flame counter (MID — Embodiment of Flame). A mark with no inherent rule: a spell you
         * control dealing damage adds one, and its impulse-draw ability removes one as a cost.
         */
        val FLAME = CounterType("FLAME")

        /**
         * Ember counter (MID — Smoldering Egg). A mark with no inherent rule: each instant or
         * sorcery cast adds the mana spent on it, and at seven or more they're removed and it transforms.
         */
        val EMBER = CounterType("EMBER")

        /**
         * Book counter (STX — Spell Satchel). A mark with no inherent rule: magecraft adds one, and
         * its two mana/draw abilities remove one or three as a cost.
         */
        val BOOK = CounterType("BOOK")

        /**
         * Study counter (STX — Kianne, Dean of Substance // Imbraham, Dean of Theory). A mark with no
         * inherent rule, placed on cards in exile: the deans' abilities read the nonland cards you own
         * in exile that carry one, wherever the counters came from.
         */
        val STUDY = CounterType("STUDY")

        /**
         * Refine counter (STX — Uvilda, Dean of Perfection). A countdown on a card in exile: Uvilda puts
         * three on the instant or sorcery she exiles, the abilities that card gains remove one each
         * upkeep, and removing the last lets its owner cast it for {4} less.
         */
        val REFINE = CounterType("REFINE")

        /**
         * Voyage counter (KHM — Cosima, God of the Voyage). A tally on a card in exile with no inherent
         * rule: the ability Cosima gains as she exiles herself adds one per land you control entering,
         * and returning her reads the count for her +1/+1 counters and cards drawn.
         */
        val VOYAGE = CounterType("VOYAGE")

        /**
         * Ghostform counter (KHM — Kaya the Inexorable). A reminder with no rule of its own: the
         * returning trigger Kaya's +1 grants keeps working even if the counter is removed.
         */
        val GHOSTFORM = CounterType("GHOSTFORM")

        /**
         * Night counter (KHM — Replicating Ring). A passive countdown with no inherent rule, unrelated
         * to the day/night designation: the Ring's upkeep trigger adds one and, at eight, removes them
         * all and makes eight Replicated Ring tokens.
         */
        val NIGHT = CounterType("NIGHT")

        /**
         * Task counter (THB — Heliod's Punishment). A passive countdown with no inherent rule: the
         * Aura enters with four, and the "{T}" ability it grants the enchanted creature removes one,
         * then destroys the Aura once none are left.
         */
        val TASK = CounterType("TASK")

        /**
         * Hour counter (ELD — Midnight Clock). A passive tally with no inherent rule: the Clock gains
         * one each upkeep and from its activated ability, and "when the twelfth hour counter is put
         * on" it (`getsCounters(HOUR, nth = 12)`) it resets your hand and exiles itself.
         */
        val HOUR = CounterType("HOUR")

        /**
         * Knowledge counter (ELD — The Magic Mirror). A passive tally with no inherent rule: the
         * Mirror gains one each upkeep, then its controller draws a card for each.
         */
        val KNOWLEDGE = CounterType("KNOWLEDGE")

        /** Accumulated by the Baku and the Kamigawa flip creatures. */
        val KI = CounterType("KI")

        /**
         * Phylactery counter (M19 — Phylactery Lich). A pure marker with no inherent rule: the Lich
         * puts one on an artifact you control as it enters, and its state trigger sacrifices it when
         * you control no permanent with one.
         */
        val PHYLACTERY = CounterType("PHYLACTERY")

        /**
         * Peace counter (TRK — Peace in Our Time). A passive tally with no inherent rule: the
         * enchantment gains one each time a player trades their attack for a card, and wins the game
         * for its controller at twelve.
         */
        val PEACE = CounterType("PEACE")

        /**
         * Promotion counter (TRK — Beckett Mariner, Impetuous Ensign). A passive tally with no
         * inherent rule: one each time she becomes tapped, and at three they are removed and she
         * deals 2 damage to each opponent.
         */
        val PROMOTION = CounterType("PROMOTION")

        /**
         * Prey counter (RIX — Tetzimoc, Primal Death). A pure marker with no inherent rule: the
         * hand-activated ability puts one on a creature, and Tetzimoc's entry trigger
         * destroys each opponent's creature that has one.
         */
        val PREY = CounterType("PREY")
        /** A death counter marks a returned Bogardan Phoenix for exile when it dies again. */
        val DEATH = CounterType("DEATH")

        /** Corrosion compares the number of rust counters with each artifact's mana value. */
        val RUST = CounterType("RUST")

        /** Tempest counters. */
        val ELIXIR = CounterType("ELIXIR")
        val PAIN = CounterType("PAIN")
        val TREASURE = CounterType("TREASURE")
        val MAGNET = CounterType("MAGNET")
        val DELAY = CounterType("DELAY")

        /** Ice Age counters for Fylgja, Dread Wight, Chromatic Armor and Musician. */
        val HEALING = CounterType("HEALING")
        val PARALYZATION = CounterType("PARALYZATION")
        val SLEIGHT = CounterType("SLEIGHT")
        val MUSIC = CounterType("MUSIC")

        /** Weatherlight counters for Roc Hatchling and Gemstone Mine. */
        val SHELL = CounterType("SHELL")
        val MINING = CounterType("MINING")

        /** Homelands counters spent by Trade Caravan, Coral Reef, Orcish Mine and Serrated Arrows. */
        val CURRENCY = CounterType("CURRENCY")
        val POLYP = CounterType("POLYP")
        val ORE = CounterType("ORE")
        val WINCH = CounterType("WINCH")
        val ARROW = CounterType("ARROW")
        val ARROWHEAD = CounterType("ARROWHEAD")

        /** Palliation counter (DIS — Palliation Accord). A spendable store with no inherent rule. */
        val PALLIATION = CounterType("PALLIATION")

        /**
         * Unity counter (AER — Call for Unity). A tally with no inherent rule: the revolt end-step
         * trigger puts one on the enchantment, and its static anthem gives creatures you control
         * +1/+1 for each one on it.
         */
        val UNITY = CounterType("UNITY")

        /**
         * Velocity counter (AER — Daredevil Dragster). A tally with no inherent rule: the Vehicle's
         * end-of-combat trigger puts one on it after it attacked or blocked, then sacrifices it and
         * draws two cards once it has two or more.
         */
        val VELOCITY = CounterType("VELOCITY")

        /**
         * Feeding counter (J25 — Nazar, the Velvet Fang). A tally with no inherent rule: a
         * lifegain trigger puts one on the creature, and its attack trigger may remove three
         * to draw three cards and lose 3 life.
         */
        val FEEDING = CounterType("FEEDING")

        /**
         * Isolation counter (BFZ — Quarantine Field). A pure marker with no inherent rule: the
         * enchantment enters with X of them, and its entry trigger reads the count as the number
         * of "up to one target" slots it gets.
         */
        val ISOLATION = CounterType("ISOLATION")

        /**
         * Crystal counter (BFZ — Prism Array). A pure marker with no inherent rule: the
         * enchantment enters with one for each color of mana spent to cast it (converge), and
         * removing one is the cost of its tap ability.
         */
        val CRYSTAL = CounterType("CRYSTAL")

        /**
         * Manifestation counter (BNG — Arbiter of the Ideal). A memory aid with no inherent rule:
         * the card Arbiter puts onto the battlefield enters with one, and is an enchantment in
         * addition to its other types whether or not the counter is still there.
         */
        val MANIFESTATION = CounterType("MANIFESTATION")

        /**
         * Blaze counter (GTC — Five-Alarm Fire). Passive storage counter with no inherent rule: the
         * enchantment's own "whenever a creature you control deals combat damage" trigger accumulates
         * one per creature, and removing five is the cost of its 5-damage ability.
         */
        val BLAZE = CounterType("BLAZE")
        val BLESSING = CounterType("BLESSING")
        val EVERYTHING = CounterType("EVERYTHING")
        val RIBBON = CounterType("RIBBON")
        val AEGIS = CounterType("AEGIS")
        val CONTESTED = CounterType("CONTESTED")
        val NECRODERMIS = CounterType("NECRODERMIS")

        /**
         * Eon counter (ZEN — Magosi, the Waterveil). Passive store with no inherent rule: the land's
         * "{U}, {T}: Put an eon counter on this land. Skip your next turn." banks one, and removing one
         * (with returning the land to hand) is the cost of its extra-turn ability.
         */
        val EON = CounterType("EON")

        /**
         * Filibuster counter (RTR — Azor's Elocutors). Passive tally with no inherent rule: the
         * creature's upkeep trigger adds one and wins the game at five, and each source that deals
         * damage to its controller removes one.
         */
        val FILIBUSTER = CounterType("FILIBUSTER")

        /** Alliances tallies for Diseased Vermin and Rogue Skycaptain. */
        val INFECTION = CounterType("INFECTION")
        val WAGE = CounterType("WAGE")

        /**
         * Eyeball counter (DKA — Jar of Eyeballs). Passive tally with no inherent rule: the artifact's
         * own "whenever a creature you control dies" trigger adds two, and removing all of them is the
         * cost of its look-at-the-top-X ability.
         */
        val EYEBALL = CounterType("EYEBALL")

        /** Every counter kind the SDK names, in declaration order. */
        val KNOWN: List<CounterType> = listOf(
            PLUS_ONE_PLUS_ONE,
            MINUS_ONE_MINUS_ONE,
            PLUS_ONE_PLUS_ZERO,
            PLUS_ZERO_PLUS_ONE,
            PLUS_TWO_PLUS_ZERO,
            PLUS_ZERO_PLUS_TWO,
            MINUS_ONE_MINUS_ZERO,
            MINUS_ZERO_MINUS_ONE,
            MINUS_ZERO_MINUS_TWO,
            PLUS_ONE_PLUS_TWO,
            PLUS_TWO_PLUS_TWO,
            MINUS_TWO_MINUS_ONE,
            MINUS_TWO_MINUS_TWO,
            LOYALTY,
            DEFENSE,
            STORY,
            CHARGE,
            RALLY,
            COMPONENT,
            GEM,
            GLYPH,
            MATRIX,
            HATCHLING,
            SCREAM,
            SLEEP,
            SLUMBER,
            PIN,
            CARRION,
            PUPA,
            POISON,
            SILVER,
            GOLD,
            PLOT,
            PLAGUE,
            FURY,
            SPITE,
            TRAP,
            FATE,
            DEPLETION,
            ECHO,
            EGG,
            LORE,
            AIM,
            STUN,
            SHIELD,
            FINALITY,
            SUPPLY,
            FLYING,
            FIRST_STRIKE,
            DOUBLE_STRIKE,
            VIGILANCE,
            LIFELINK,
            INDESTRUCTIBLE,
            DEATHTOUCH,
            TRAMPLE,
            HEXPROOF,
            REACH,
            HASTE,
            MENACE,
            EXALTED,
            SHADOW,
            STASH,
            CROAK,
            BLIGHT,
            COIN,
            FLOOD,
            FUSE,
            MINE,
            FORESHADOW,
            EXPOSURE,
            ERUPTION,
            LUCK,
            CHORUS,
            DREAM,
            DISCOVERY,
            DUTY,
            TAKEOVER,
            QUEST,
            GROWTH,
            VORTEX,
            TIME,
            FADE,
            FEATHER,
            HOURGLASS,
            DECAYED,
            HOPE,
            VERSE,
            INFLUENCE,
            BURDEN,
            LOOT,
            WIND,
            NEST,
            PAGE,
            PETAL,
            SOOT,
            DESCENT,
            ROPE,
            HOOFPRINT,
            MANNEQUIN,
            AWAKENING,
            INCARNATION,
            REV,
            BLOODSTAIN,
            BLOOD,
            SOUL,
            CELL,
            FETCH,
            DIVINITY,
            CORRUPTION,
            DOOM,
            DESPAIR,
            POSSESSION,
            FIRE,
            CONQUEROR,
            NET,
            LANDMARK,
            LEVEL,
            DREAD,
            SPORE,
            STRIFE,
            INCUBATION,
            FELLOWSHIP,
            BAIT,
            BORE,
            POINT,
            WISH,
            REVIVAL,
            INGENUITY,
            FILM,
            SKEWER,
            ENERGY,
            TICKET,
            MIDWAY,
            RAD,
            EXPERIENCE,
            ICE,
            OMEN,
            SUSPECT,
            PLAN,
            INVASION,
            UNLOCK,
            HARNESS,
            HONE,
            STORAGE,
            HUNGER,
            PETRIFICATION,
            PRESSURE,
            TOWER,
            AGE,
            FUNGUS,
            SLIME,
            OIL,
            JAVELIN,
            CREDIT,
            CUBE,
            TIDE,
            JUDGMENT,
            BLOODLINE,
            INVITATION,
            VOW,
            SAURIAN,
            IMPOSTOR,
            DEVOTION,
            THEFT,
            ACORN,
            CONTRACT,
            ODOR,
            INGREDIENT,
            TRAINING,
            MIRE,
            COLLECTION,
            REPRIEVE,
            BOUNTY,
            CAGE,
            HIT,
            CORPSE,
            BRICK,
            VITALITY,
            VOID,
            HARMONY,
            ENLIGHTENED,
            PHYRESIS,
            MUSTER,
            SHRED,
            BRAIN,
            HATCHING,
            INTERVENTION,
            REJECTION,
            VALOR,
            RITUAL,
            FLAME,
            EMBER,
            BOOK,
            STUDY,
            REFINE,
            VOYAGE,
            GHOSTFORM,
            NIGHT,
            TASK,
            HOUR,
            KNOWLEDGE,
            KI,
            PHYLACTERY,
            PEACE,
            PROMOTION,
            PREY,
            DEATH,
            RUST,
            ELIXIR,
            PAIN,
            TREASURE,
            MAGNET,
            DELAY,
            HEALING,
            PARALYZATION,
            SLEIGHT,
            MUSIC,
            SHELL,
            MINING,
            CURRENCY,
            POLYP,
            ORE,
            WINCH,
            ARROW,
            ARROWHEAD,
            PALLIATION,
            UNITY,
            VELOCITY,
            FEEDING,
            ISOLATION,
            CRYSTAL,
            MANIFESTATION,
            BLAZE,
            BLESSING,
            EVERYTHING,
            RIBBON,
            AEGIS,
            CONTESTED,
            NECRODERMIS,
            EON,
            FILIBUSTER,
            INFECTION,
            WAGE,
            EYEBALL,
            BRIBERY,
        )

        /**
         * The counter kind a [spelling] names — a canonical id (`PLUS_ONE_PLUS_ONE`, `FIRST_STRIKE`)
         * or a printed spelling (`+1/+1`, `first strike`), in any case. The one lenient normaliser:
         * every conversion from text goes through it. It never guesses — a name it does not know is
         * simply a new kind, never a fallback to `+1/+1`.
         */
        fun of(spelling: String): CounterType {
            val trimmed = spelling.trim()
            STAT_PRINTED.matchEntire(trimmed)?.destructured?.let { (sign1, n1, sign2, n2) ->
                val power = "${SIGN_WORDS.getValue(sign1)}_${NUMBERS[n1.toInt()]}"
                val toughness = "${SIGN_WORDS.getValue(sign2)}_${NUMBERS[n2.toInt()]}"
                return CounterType("${power}_$toughness")
            }
            return CounterType(trimmed.uppercase().replace(' ', '_'))
        }

        private val NUMBERS = listOf("ZERO", "ONE", "TWO", "THREE", "FOUR", "FIVE", "SIX", "SEVEN", "EIGHT", "NINE")
        private val SIGNS = mapOf("PLUS" to "+", "MINUS" to "-")
        private val SIGN_WORDS = SIGNS.entries.associate { (word, sign) -> sign to word }
        private val STAT_ID = NUMBERS.joinToString("|").let { n -> Regex("""(PLUS|MINUS)_($n)_(PLUS|MINUS)_($n)""") }
        private fun signed(sign: String, n: Int) = if (sign == "MINUS") -n else n
        private val STAT_PRINTED = Regex("""([+-])(\d)/([+-])(\d)""")
    }
}

/**
 * Serializes a [CounterType] as its canonical id — a plain JSON string, so it also works as a map
 * key (`{"PLUS_ONE_PLUS_ONE": 2}`).
 *
 * Decoding is lenient through [CounterType.of], and a JSON decoder also accepts the shapes of the
 * retired `CounterTypeFilter` (`"PlusOnePlusOne"`, `"Loyalty"`, `{"type": "Named", "name": "stun"}`)
 * so card definitions pinned into stored replays still load. Its any-kind wildcard (`"CounterAny"`)
 * has no [CounterType] — that position is `null` now — so it fails to decode, and the replay falls
 * back to the live card rather than reading "any counter" as one particular kind.
 */
object CounterTypeSerializer : KSerializer<CounterType> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.wingedsheep.sdk.core.CounterType", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: CounterType) = encoder.encodeString(value.name)

    override fun deserialize(decoder: Decoder): CounterType {
        if (decoder !is JsonDecoder) return CounterType.of(decoder.decodeString())
        return when (val element = decoder.decodeJsonElement()) {
            is JsonPrimitive -> fromText(element.content)
            is JsonObject -> {
                val type = (element["type"] as? JsonPrimitive)?.contentOrNull
                    ?: throw SerializationException("Unrecognised counter type: $element")
                if (type == "Named") {
                    val name = (element["name"] as? JsonPrimitive)?.contentOrNull
                        ?: throw SerializationException("Named counter type without a name: $element")
                    CounterType.of(name)
                } else {
                    fromText(type)
                }
            }
            else -> throw SerializationException("Unrecognised counter type: $element")
        }
    }

    private fun fromText(text: String): CounterType {
        if (text == "CounterAny") {
            throw SerializationException("\"CounterAny\" is no longer a counter type; an any-kind position is null")
        }
        return LEGACY_FILTER_NAMES[text] ?: CounterType.of(text)
    }

    /** The retired `CounterTypeFilter` singletons, by serial name. */
    private val LEGACY_FILTER_NAMES = mapOf(
        "PlusOnePlusOne" to CounterType.PLUS_ONE_PLUS_ONE,
        "MinusOneMinusOne" to CounterType.MINUS_ONE_MINUS_ONE,
        "PlusOnePlusZero" to CounterType.PLUS_ONE_PLUS_ZERO,
        "PlusZeroPlusOne" to CounterType.PLUS_ZERO_PLUS_ONE,
        "MinusOneMinusZero" to CounterType.MINUS_ONE_MINUS_ZERO,
        "MinusZeroMinusOne" to CounterType.MINUS_ZERO_MINUS_ONE,
    )
}
