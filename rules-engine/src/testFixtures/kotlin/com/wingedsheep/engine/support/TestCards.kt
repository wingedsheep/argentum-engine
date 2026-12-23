package com.wingedsheep.engine.support

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.CounterEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.GainLifeEffect
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import java.util.UUID
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.core.Subtype

/**
 * Test card definitions for unit tests.
 *
 * These are simplified cards designed for testing specific mechanics.
 * They intentionally use minimal abilities to make test assertions clearer.
 *
 * Cards that exist in real sets (Portal, Onslaught, Scourge) are included
 * via [all] from those sets. Only test-only cards are defined here.
 */
object TestCards {

    // =========================================================================
    // Vanilla Creatures
    // =========================================================================

    /**
     * 3/3 for {2}{G}
     */
    val CentaurCourser = CardDefinition.creature(
        name = "Centaur Courser",
        manaCost = ManaCost.parse("{2}{G}"),
        subtypes = setOf(Subtype("Centaur"), Subtype("Warrior")),
        power = 3,
        toughness = 3
    )

    /**
     * 5/5 for {3}{G}{G}
     */
    val ForceOfNature = CardDefinition.creature(
        name = "Force of Nature",
        manaCost = ManaCost.parse("{3}{G}{G}"),
        subtypes = setOf(Subtype("Elemental")),
        power = 5,
        toughness = 5
    )

    /**
     * 2/1 for {R}
     */
    val TestGoblinScout = CardDefinition.creature(
        name = "Test Goblin Scout",
        manaCost = ManaCost.parse("{R}"),
        subtypes = setOf(Subtype("Goblin"), Subtype("Scout")),
        power = 2,
        toughness = 1
    )

    /**
     * 1/1 for {W}
     */
    val SavannahLions = CardDefinition.creature(
        name = "Savannah Lions",
        manaCost = ManaCost.parse("{W}"),
        subtypes = setOf(Subtype("Cat")),
        power = 1,
        toughness = 1
    )

    /**
     * 1/1 for {2}{B} with "When this creature dies, you gain 3 life."
     * Test card for death triggers.
     */
    val DeathTriggerTestCreature = CardDefinition.creature(
        name = "Death Trigger Test Creature",
        manaCost = ManaCost.parse("{2}{B}"),
        subtypes = setOf(Subtype("Test")),
        power = 1,
        toughness = 1,
        oracleText = "When this creature dies, you gain 3 life.",
        script = CardScript.creature(
            TriggeredAbility.create(
                id = AbilityId("TestCards_1"),
                trigger = EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD),
                binding = TriggerBinding.SELF,
                effect = GainLifeEffect(3)
            )
        )
    )

    // =========================================================================
    // Creatures with Keywords
    // =========================================================================

    /**
     * 2/2 Forestwalk for {1}{G}
     * Test card for landwalk evasion.
     */
    val ForestWalker = CardDefinition.creature(
        name = "Forest Walker",
        manaCost = ManaCost.parse("{1}{G}"),
        subtypes = setOf(Subtype("Dryad")),
        power = 2,
        toughness = 2,
        oracleText = "Forestwalk",
        keywords = setOf(Keyword.FORESTWALK)
    )

    /**
     * 2/2 Islandwalk for {1}{U}
     * Test card for landwalk evasion.
     */
    val IslandWalker = CardDefinition.creature(
        name = "Island Walker",
        manaCost = ManaCost.parse("{1}{U}"),
        subtypes = setOf(Subtype("Merfolk")),
        power = 2,
        toughness = 2,
        oracleText = "Islandwalk",
        keywords = setOf(Keyword.ISLANDWALK)
    )

    /**
     * 2/2 Unblockable for {1}{U}{U}
     * Phantom Warrior can't be blocked.
     */
    val PhantomWarrior = CardDefinition.creature(
        name = "Phantom Warrior",
        manaCost = ManaCost.parse("{1}{U}{U}"),
        subtypes = setOf(Subtype("Illusion"), Subtype("Warrior")),
        power = 2,
        toughness = 2,
        oracleText = "Phantom Warrior can't be blocked."
    ).copy(flags = setOf(AbilityFlag.CANT_BE_BLOCKED))

    /**
     * 2/1 First Strike for {1}{R}
     */
    val BladeOfTheNinthWatch = CardDefinition.creature(
        name = "Blade of the Ninth Watch",
        manaCost = ManaCost.parse("{1}{R}"),
        subtypes = setOf(Subtype("Human"), Subtype("Soldier")),
        power = 2,
        toughness = 1,
        oracleText = "First strike",
        keywords = setOf(Keyword.FIRST_STRIKE)
    )

    /**
     * 3/1 First Strike for {2}{W}
     */
    val FirstStrikeKnight = CardDefinition.creature(
        name = "First Strike Knight",
        manaCost = ManaCost.parse("{2}{W}"),
        subtypes = setOf(Subtype("Human"), Subtype("Knight")),
        power = 3,
        toughness = 1,
        oracleText = "First strike",
        keywords = setOf(Keyword.FIRST_STRIKE)
    )

    /**
     * 2/2 Banding for {1}{W}. Test card for band declaration / banding damage assignment.
     */
    val BandingScout = CardDefinition.creature(
        name = "Banding Scout",
        manaCost = ManaCost.parse("{1}{W}"),
        subtypes = setOf(Subtype("Human"), Subtype("Soldier")),
        power = 2,
        toughness = 2,
        oracleText = "Banding",
        keywords = setOf(Keyword.BANDING)
    )

    /**
     * 2/2 Fear for {1}{B}{B}
     * Test card for fear evasion.
     */
    val FearCreature = CardDefinition.creature(
        name = "Fear Creature",
        manaCost = ManaCost.parse("{1}{B}{B}"),
        subtypes = setOf(Subtype("Zombie")),
        power = 2,
        toughness = 2,
        oracleText = "Fear",
        keywords = setOf(Keyword.FEAR)
    )

    /**
     * 2/2 Shadow for {1}{B}
     * Test card for shadow evasion — CR 702.28b restricts blocking in *both* directions.
     */
    val ShadowCreature = CardDefinition.creature(
        name = "Shadow Creature",
        manaCost = ManaCost.parse("{1}{B}"),
        subtypes = setOf(Subtype("Shade")),
        power = 2,
        toughness = 2,
        oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)",
        keywords = setOf(Keyword.SHADOW)
    )

    /**
     * 2/2 Artifact Creature for {2}
     * Colorless artifact creature for testing fear blocking.
     */
    val ArtifactCreature = CardDefinition(
        name = "Artifact Creature",
        manaCost = ManaCost.parse("{2}"),
        typeLine = TypeLine.artifactCreature(setOf(Subtype("Golem"))),
        creatureStats = CreatureStats(2, 2)
    )

    /**
     * 2/2 Black Creature for {1}{B}
     * For testing fear blocking.
     */
    val BlackCreature = CardDefinition.creature(
        name = "Black Creature",
        manaCost = ManaCost.parse("{1}{B}"),
        subtypes = setOf(Subtype("Zombie")),
        power = 2,
        toughness = 2
    )

    // =========================================================================
    // Instants
    // =========================================================================

    /**
     * {R} - Deal 3 damage to any target.
     */
    val LightningBolt = CardDefinition.instant(
        name = "Lightning Bolt",
        manaCost = ManaCost.parse("{R}"),
        oracleText = "Lightning Bolt deals 3 damage to any target.",
        script = CardScript.spell(
            effect = DealDamageEffect(3, EffectTarget.BoundVariable("target")),
            AnyTarget(id = "target")
        )
    )

    /**
     * {G} - +3/+3 until end of turn.
     */
    val GiantGrowth = CardDefinition.instant(
        name = "Giant Growth",
        manaCost = ManaCost.parse("{G}"),
        oracleText = "Target creature gets +3/+3 until end of turn.",
        script = CardScript.spell(
            effect = ModifyStatsEffect(3, 3, EffectTarget.BoundVariable("target"), Duration.EndOfTurn),
            TargetObject(filter = TargetFilter.Creature, id = "target")
        )
    )

    /**
     * {U}{U} - Counter target spell.
     */
    val Counterspell = CardDefinition.instant(
        name = "Counterspell",
        manaCost = ManaCost.parse("{U}{U}"),
        oracleText = "Counter target spell.",
        script = CardScript.spell(
            effect = CounterEffect(),
            TargetObject(filter = TargetFilter.SpellOnStack)
        )
    )

    /**
     * {1}{U} - Create a token that's a copy of target creature. Test-only instant (no "you
     * control" restriction, unlike the printed copy spells) used to drive instant-speed
     * copy-of-an-opponent's-creature interactions, e.g. copying a dashed creature mid-turn.
     */
    val TokenCopyInstant = CardDefinition.instant(
        name = "Test Token Copy",
        manaCost = ManaCost.parse("{1}{U}"),
        oracleText = "Create a token that's a copy of target creature.",
        script = CardScript.spell(
            effect = CreateTokenCopyOfTargetEffect(target = EffectTarget.BoundVariable("target")),
            TargetObject(filter = TargetFilter.Creature, id = "target")
        )
    )

    /**
     * {U} - Counter target spell with mana value 2 or less.
     */
    val SpellPierce = CardDefinition.instant(
        name = "Spell Pierce",
        manaCost = ManaCost.parse("{U}"),
        oracleText = "Counter target noncreature spell unless its controller pays {2}.",
        script = CardScript.spell(
            effect = CounterEffect(),  // Simplified - no tax mechanic for now
            TargetObject(filter = TargetFilter.NoncreatureSpellOnStack)
        )
    )

    // =========================================================================
    // Sorceries
    // =========================================================================

    /**
     * {1}{B} - Destroy target nonblack creature.
     */
    val DoomBlade = CardDefinition.sorcery(
        name = "Doom Blade",
        manaCost = ManaCost.parse("{1}{B}"),
        oracleText = "Destroy target nonblack creature.",
        script = CardScript.spell(
            effect = MoveToZoneEffect(EffectTarget.BoundVariable("target"), Zone.GRAVEYARD, byDestruction = true),
            TargetObject(filter = TargetFilter.Creature.notColor(Color.BLACK), id = "target")
        )
    )

    /**
     * {B} - Draw a card, then discard a card.
     */
    val CarefulStudy = CardDefinition.sorcery(
        name = "Careful Study",
        manaCost = ManaCost.parse("{B}"),
        oracleText = "Draw a card, then discard a card.",
        script = CardScript.spell(
            effect = CompositeEffect(
                listOf(
                    DrawCardsEffect(1, EffectTarget.Controller),
                    Patterns.Hand.discardCards(1, EffectTarget.Controller)
                )
            )
        )
    )

    /**
     * {R} - Goad target creature (CR 701.15). Test-only sorcery used to drive the
     * goad mechanic without going through Glóin's activated-ability + Treasure setup.
     */
    val GoadSpell = CardDefinition.sorcery(
        name = "Goad Spell",
        manaCost = ManaCost.parse("{R}"),
        oracleText = "Goad target creature.",
        script = CardScript.spell(
            effect = com.wingedsheep.sdk.scripting.effects.GoadEffect(EffectTarget.BoundVariable("target")),
            TargetObject(filter = TargetFilter.Creature, id = "target")
        )
    )

    // =========================================================================
    // Mana Dorks (Creatures with Tap: Add mana abilities)
    // =========================================================================

    /**
     * 1/1 for {G} with "{T}: Add {G}"
     * The classic mana dork.
     */
    val LlanowarElves = CardDefinition(
        name = "Llanowar Elves",
        manaCost = ManaCost.parse("{G}"),
        typeLine = TypeLine.creature(setOf(Subtype("Elf"), Subtype("Druid"))),
        oracleText = "{T}: Add {G}.",
        creatureStats = CreatureStats(1, 1),
        script = CardScript.permanent(
            ActivatedAbility(
                id = AbilityId(UUID.randomUUID().toString()),
                cost = AbilityCost.Tap,
                effect = AddManaEffect(Color.GREEN),
                isManaAbility = true
            )
        )
    )

    /**
     * 0/2 for {2} with "{T}: Add {C}{C}"
     * A colorless mana rock creature.
     */
    val PalladiumMyr = CardDefinition(
        name = "Palladium Myr",
        manaCost = ManaCost.parse("{3}"),
        typeLine = TypeLine.artifactCreature(setOf(Subtype("Myr"))),
        oracleText = "{T}: Add {C}{C}.",
        creatureStats = CreatureStats(2, 2),
        script = CardScript.permanent(
            ActivatedAbility(
                id = AbilityId(UUID.randomUUID().toString()),
                cost = AbilityCost.Tap,
                effect = AddColorlessManaEffect(2),
                isManaAbility = true
            )
        )
    )

    /**
     * 1/1 for {G} with "{T}: Add one mana of any color"
     */
    val BirdsOfParadise = CardDefinition(
        name = "Birds of Paradise",
        manaCost = ManaCost.parse("{G}"),
        typeLine = TypeLine.creature(setOf(Subtype("Bird"))),
        oracleText = "Flying\n{T}: Add one mana of any color.",
        keywords = setOf(Keyword.FLYING),
        creatureStats = CreatureStats(0, 1),
        script = CardScript.permanent(
            ActivatedAbility(
                id = AbilityId(UUID.randomUUID().toString()),
                cost = AbilityCost.Tap,
                effect = Effects.AddAnyColorMana(1),
                isManaAbility = true
            )
        )
    )

    /**
     * 1/1 Haste for {R} with "{T}: Add {R}"
     * A hasty mana dork that can tap immediately.
     *
     * Named to avoid the real "Ragavan, Nimble Pilferer" (MH2) — this fixture predates that
     * card's implementation and is unrelated to it; keep test-fixture names off real card names
     * so a later real implementation never gets silently shadowed in the test registry.
     */
    val TestHastyProspector = CardDefinition(
        name = "Test Hasty Prospector",
        manaCost = ManaCost.parse("{R}"),
        typeLine = TypeLine(
            supertypes = setOf(Supertype.LEGENDARY),
            cardTypes = setOf(CardType.CREATURE),
            subtypes = setOf(Subtype("Monkey"), Subtype("Pirate"))
        ),
        oracleText = "Haste\n{T}: Add {R}.",
        keywords = setOf(Keyword.HASTE),
        creatureStats = CreatureStats(2, 1),
        script = CardScript.permanent(
            ActivatedAbility(
                id = AbilityId(UUID.randomUUID().toString()),
                cost = AbilityCost.Tap,
                effect = AddManaEffect(Color.RED),
                isManaAbility = true
            )
        )
    )

    // =========================================================================
    // Cost Reduction Cards
    // =========================================================================

    /**
     * 12/12 Trample for {10}{G}{G}
     * "This spell costs {X} less to cast, where X is the total power of creatures you control."
     */
    val GhaltaPrimalHunger = CardDefinition(
        name = "Ghalta, Primal Hunger",
        manaCost = ManaCost.parse("{10}{G}{G}"),
        typeLine = TypeLine(
            supertypes = setOf(Supertype.LEGENDARY),
            cardTypes = setOf(CardType.CREATURE),
            subtypes = setOf(Subtype("Elder"), Subtype("Dinosaur"))
        ),
        oracleText = "This spell costs {X} less to cast, where X is the total power of creatures you control.\nTrample",
        keywords = setOf(Keyword.TRAMPLE),
        creatureStats = CreatureStats(12, 12),
        script = CardScript(
            staticAbilities = listOf(
                ModifySpellCost(
                    target = SpellCostTarget.SelfCast,
                    modification = CostModification.ReduceGenericBy(CostReductionSource.TotalPowerYouControl),
                )
            )
        )
    )

    /**
     * 4/4 for {6} with Affinity for artifacts.
     * Costs {1} less for each artifact you control.
     */
    val FrogmiteTestCard = CardDefinition(
        name = "Frogmite",
        manaCost = ManaCost.parse("{4}"),
        typeLine = TypeLine.artifactCreature(setOf(Subtype("Frog"))),
        oracleText = "Affinity for artifacts",
        creatureStats = CreatureStats(2, 2),
        keywordAbilities = listOf(KeywordAbility.Affinity(CardType.ARTIFACT))
    )

    // =========================================================================
    // Morph Creatures
    // =========================================================================

    /**
     * 2/3 for {2}{W} with Morph {1}{W}.
     * A basic morph creature for testing the mechanic.
     */
    val MorphTestCreature = CardDefinition(
        name = "Morph Test Creature",
        manaCost = ManaCost.parse("{2}{W}"),
        typeLine = TypeLine.creature(setOf(Subtype("Test"))),
        oracleText = "Morph {1}{W}",
        creatureStats = CreatureStats(2, 3),
        keywordAbilities = listOf(KeywordAbility.Morph(ManaCost.parse("{1}{W}")))
    )

    /**
     * 4/4 for {3}{G}{G} with Morph {4}{G}{G}.
     * When this creature is turned face up, draw a card.
     */
    val MorphWithTriggerTestCreature = CardDefinition(
        name = "Morph Trigger Test Creature",
        manaCost = ManaCost.parse("{3}{G}{G}"),
        typeLine = TypeLine.creature(setOf(Subtype("Beast"))),
        oracleText = "Morph {4}{G}{G}\nWhen this creature is turned face up, draw a card.",
        creatureStats = CreatureStats(4, 4),
        keywordAbilities = listOf(KeywordAbility.Morph(ManaCost.parse("{4}{G}{G}"))),
        script = CardScript(
            triggeredAbilities = listOf(
                TriggeredAbility(
                    id = AbilityId("morph-trigger-draw"),
                    trigger = EventPattern.TurnFaceUpEvent,
                    binding = TriggerBinding.SELF,
                    effect = DrawCardsEffect(1)
                )
            )
        )
    )

    // =========================================================================
    // Alternative Payment Cards (Delve/Convoke)
    // =========================================================================

    /**
     * 4/4 for {7}{B} with Delve.
     * Can exile cards from graveyard to pay generic costs.
     */
    val GurmagAngler = CardDefinition(
        name = "Gurmag Angler",
        manaCost = ManaCost.parse("{6}{B}"),
        typeLine = TypeLine.creature(setOf(Subtype("Zombie"), Subtype("Fish"))),
        oracleText = "Delve",
        keywords = setOf(Keyword.DELVE),
        creatureStats = CreatureStats(5, 5)
    )

    /**
     * 8/8 for {8} with Convoke.
     * Can tap creatures to pay mana costs.
     */
    val StokeBrillianceToken = CardDefinition(
        name = "Stoke the Flames",
        manaCost = ManaCost.parse("{2}{R}{R}"),
        typeLine = TypeLine.instant(),
        oracleText = "Convoke\nStoke the Flames deals 4 damage to any target.",
        keywords = setOf(Keyword.CONVOKE),
        script = CardScript.spell(
            effect = DealDamageEffect(4, EffectTarget.BoundVariable("target")),
            AnyTarget(id = "target")
        )
    )

    // =========================================================================
    // Trample & Deathtouch Test Creatures
    // =========================================================================

    /**
     * 5/5 Trample for {3}{G}{G}
     * Test card for trample damage assignment.
     */
    val TrampleBeast = CardDefinition.creature(
        name = "Trample Beast",
        manaCost = ManaCost.parse("{3}{G}{G}"),
        subtypes = setOf(Subtype("Beast")),
        power = 5,
        toughness = 5,
        oracleText = "Trample",
        keywords = setOf(Keyword.TRAMPLE)
    )

    /**
     * 1/1 Deathtouch for {B}
     * Test card for deathtouch state-based action (704.5h).
     */
    val DeathtouchRat = CardDefinition.creature(
        name = "Deathtouch Rat",
        manaCost = ManaCost.parse("{B}"),
        subtypes = setOf(Subtype("Rat")),
        power = 1,
        toughness = 1,
        oracleText = "Deathtouch",
        keywords = setOf(Keyword.DEATHTOUCH)
    )

    /**
     * 3/3 Trample Deathtouch for {1}{B}{G}
     * Test card for deathtouch+trample interaction.
     */
    val DeathtouchTrampler = CardDefinition.creature(
        name = "Deathtouch Trampler",
        manaCost = ManaCost.parse("{1}{B}{G}"),
        subtypes = setOf(Subtype("Beast")),
        power = 3,
        toughness = 3,
        oracleText = "Deathtouch, trample",
        keywords = setOf(Keyword.DEATHTOUCH, Keyword.TRAMPLE)
    )

    /**
     * 2/2 Cleric for {1}{W}
     * Vanilla Cleric creature for testing Daunting Defender interaction.
     */
    val TestCleric = CardDefinition.creature(
        name = "Test Cleric",
        manaCost = ManaCost.parse("{1}{W}"),
        subtypes = setOf(Subtype("Human"), Subtype("Cleric")),
        power = 2,
        toughness = 2
    )

    // =========================================================================
    // Enchantments
    // =========================================================================

    /**
     * Simple non-aura enchantment for testing enchantment targeting/removal.
     */
    val TestEnchantment = CardDefinition.enchantment(
        name = "Test Enchantment",
        manaCost = ManaCost.parse("{1}{W}"),
        oracleText = "Test enchantment with no abilities."
    )

    /**
     * Safehold Elite — 2/2 with persist. Used to exercise the persist keyword pipeline.
     */
    val SafeholdElite = CardDefinition.creature(
        name = "Safehold Elite",
        manaCost = ManaCost.parse("{G}{W}"),
        subtypes = setOf(Subtype("Kithkin"), Subtype("Warrior")),
        power = 2,
        toughness = 2,
        oracleText = "Persist",
        keywords = setOf(Keyword.PERSIST)
    )

    /**
     * Back face of the DFC test pair — a 4/4 Werewolf with no abilities.
     */
    val TestDfcBack = CardDefinition.creature(
        name = "Test DFC Back",
        manaCost = ManaCost.ZERO,
        subtypes = setOf(Subtype("Werewolf")),
        power = 4,
        toughness = 4,
        oracleText = ""
    )

    /**
     * Front face of the DFC test pair — a 2/2 Human. Registering this card auto-registers
     * the back face via [com.wingedsheep.engine.registry.CardRegistry.register].
     */
    val TestDfcFront: CardDefinition = CardDefinition.doubleFacedCreature(
        frontFace = CardDefinition.creature(
            name = "Test DFC Front",
            manaCost = ManaCost.parse("{2}{G}"),
            subtypes = setOf(Subtype("Human")),
            power = 2,
            toughness = 2,
            oracleText = ""
        ),
        backFace = TestDfcBack
    )

    /**
     * Transform target creature — sorcery used to exercise [TransformEffect] end-to-end.
     */
    val TransformTargetCreature = CardDefinition.sorcery(
        name = "Transform Target Creature",
        manaCost = ManaCost.parse("{1}{U}"),
        oracleText = "Transform target creature.",
        script = CardScript.spell(
            effect = com.wingedsheep.sdk.scripting.effects.TransformEffect(
                target = EffectTarget.BoundVariable("target")
            ),
            TargetObject(filter = TargetFilter.Creature, id = "target")
        )
    )

    /**
     * "The legend rule doesn't apply to permanents you control." A test needing two copies of a
     * legendary permanent under one controller puts this out first. Otherwise the legend rule
     * (CR 704.5j) removes one copy the next time a player would receive priority.
     */
    val LegendRuleWaiver = com.wingedsheep.sdk.dsl.card("Legend Rule Waiver") {
        manaCost = "{3}"
        typeLine = "Artifact"
        staticAbility {
            ability = LegendRuleDoesNotApplyTo(GameObjectFilter.Permanent)
        }
    }

    // =========================================================================
    // All Test Cards
    // =========================================================================

    private val testOnlyCards: List<CardDefinition> = listOf(
        LegendRuleWaiver,
        // Creatures
        CentaurCourser,
        ForceOfNature,
        TestGoblinScout,
        SavannahLions,
        DeathTriggerTestCreature,
        ForestWalker,
        IslandWalker,
        PhantomWarrior,
        BladeOfTheNinthWatch,
        FirstStrikeKnight,
        BandingScout,
        FearCreature,
        ShadowCreature,
        ArtifactCreature,
        BlackCreature,
        TrampleBeast,
        DeathtouchRat,
        DeathtouchTrampler,
        TestCleric,
        // Mana Dorks
        LlanowarElves,
        PalladiumMyr,
        BirdsOfParadise,
        TestHastyProspector,
        // Morph Creatures
        MorphTestCreature,
        MorphWithTriggerTestCreature,
        // Cost Reduction Cards
        GhaltaPrimalHunger,
        FrogmiteTestCard,
        // Alternative Payment Cards
        GurmagAngler,
        StokeBrillianceToken,
        // Enchantments
        TestEnchantment,
        // Persist
        SafeholdElite,
        // Double-faced cards
        TestDfcFront,
        // Transform test helper
        TransformTargetCreature,
        // Instants
        LightningBolt,
        GiantGrowth,
        Counterspell,
        SpellPierce,
        TokenCopyInstant,
        // Sorceries
        DoomBlade,
        CarefulStudy,
        GoadSpell,
        // Vanguard avatar (Momir Basic) — registered so engine scenario tests can run the format.
        com.wingedsheep.mtg.sets.definitions.custom.MomirVigSimicVisionary,
    )

    /**
     * Every card in the catalog plus the test-only ones. `TestCards.all + myCard` is still a
     * [TestCardPool], so [GameTestDriver.registerCards] recognises it and layers a test's own cards
     * over [corpusRegistry] instead of indexing the whole corpus again.
     */
    val all: TestCardPool =
        TestCardPool(MtgSetCatalog.all.flatMap { it.cards + it.basicLands } + testOnlyCards, emptyList())

    /**
     * [all], indexed once per test JVM. Building this index takes ~15 ms, and nearly every test used
     * to build its own, which was about half of the engine suite's running time. Shared by every
     * test, so never register into it: layer over it with `CardRegistry(parent = …)`.
     */
    internal val corpusRegistry: CardRegistry by lazy { CardRegistry().apply { register(all.corpus) } }
}

/** [corpus] followed by the [extras] a test added to it; reads as the plain concatenation. */
class TestCardPool internal constructor(
    internal val corpus: List<CardDefinition>,
    internal val extras: List<CardDefinition>,
) : AbstractList<CardDefinition>() {
    override val size: Int get() = corpus.size + extras.size

    override fun get(index: Int): CardDefinition =
        if (index < corpus.size) corpus[index] else extras[index - corpus.size]

    operator fun plus(card: CardDefinition): TestCardPool = TestCardPool(corpus, extras + card)

    operator fun plus(cards: Iterable<CardDefinition>): TestCardPool = TestCardPool(corpus, extras + cards)
}
