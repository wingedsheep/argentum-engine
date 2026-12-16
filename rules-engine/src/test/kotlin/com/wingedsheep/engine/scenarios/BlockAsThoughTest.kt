package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.mechanics.combat.rules.BlockAsThough
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.BlockingAssumption
import com.wingedsheep.sdk.scripting.CanBlockAsThough
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContainIgnoringCase

/**
 * [CanBlockAsThough] — a block permission scoped by the attacker.
 *
 * Reach: "This creature can block Dragons as though it had reach" (Dragon Hunter). A creature with
 * flying can't be blocked except by creatures with flying and/or reach (CR 702.9b / 702.17b); the
 * static answers that reach question for the attackers its filter names and nothing else — the
 * blocker doesn't gain reach, and other flyers still evade it.
 *
 * Shadow: shadow and non-shadow creatures can't block one another (CR 702.28b). "… as though it had
 * shadow" (Heartwood Dryad) pretends the blocker has shadow; "… as though they didn't have shadow"
 * (Aetherflame Wall) pretends the attacker lacks it — so a Wall that itself has shadow blocks
 * nothing at all (Aetherflame Wall's ruling), while a Dryad with shadow still blocks shadow.
 */
class BlockAsThoughTest : FunSpec({

    val asThoughReach = BlockingAssumption.BlockerHas(Keyword.REACH)
    val shadowCreatures = GameObjectFilter.Creature.withKeyword(Keyword.SHADOW)

    val dragonHunter = card("Test Dragon Hunter") {
        manaCost = "{W}"
        typeLine = "Creature — Human Warrior"
        power = 2
        toughness = 1
        staticAbility { ability = CanBlockAsThough(GameObjectFilter.Creature.withSubtype("Dragon"), asThoughReach) }
    }

    // Battlefield scope: "Creatures you control can block Dragons as though they had reach."
    val dragonNets = card("Test Dragon Nets") {
        manaCost = "{1}{G}"
        typeLine = "Enchantment"
        staticAbility {
            ability = CanBlockAsThough(
                GameObjectFilter.Creature.withSubtype("Dragon"),
                asThoughReach,
                GroupFilter(GameObjectFilter.Creature.youControl())
            )
        }
    }

    val flyingDragon = card("Test Flying Dragon") {
        manaCost = "{3}{R}"
        typeLine = "Creature — Dragon"
        power = 3
        toughness = 3
        keywords(Keyword.FLYING)
    }

    val flyingBird = card("Test Flying Bird") {
        manaCost = "{1}{U}"
        typeLine = "Creature — Bird"
        power = 2
        toughness = 2
        keywords(Keyword.FLYING)
    }

    // "Can't be blocked except by creatures with flying" — reach doesn't answer it (Treetop
    // Rangers' ruling: creatures with reach don't actually have flying), so neither does this.
    val skyDragon = card("Test Sky-Only Dragon") {
        manaCost = "{2}{U}"
        typeLine = "Creature — Dragon"
        power = 2
        toughness = 2
        staticAbility { ability = CantBeBlockedExceptBy(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)) }
    }

    val reachSpider = card("Test Reach Spider") {
        manaCost = "{3}{G}"
        typeLine = "Creature — Spider"
        power = 2
        toughness = 4
        keywords(Keyword.REACH)
    }

    // A changeling is every creature type — a Dragon only through its characteristics.
    val flyingChangeling = card("Test Flying Changeling") {
        manaCost = "{3}{U}"
        typeLine = "Creature — Shapeshifter"
        power = 2
        toughness = 2
        keywords(Keyword.CHANGELING, Keyword.FLYING)
    }

    val mute = card("Test Mute") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { val t = target(TargetFilter.Permanent); effect = Effects.RemoveAllAbilities(t) }
    }

    val dragonSight = card("Test Dragon Sight") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.GrantStaticAbility(
                CanBlockAsThough(GameObjectFilter.Creature.withSubtype("Dragon"), asThoughReach), t
            )
        }
    }

    fun shadowBlocker(name: String, assumption: BlockingAssumption, hasShadow: Boolean) = card(name) {
        manaCost = "{2}{R}"
        typeLine = "Creature — Wall"
        power = 0
        toughness = 4
        if (hasShadow) keywords(Keyword.SHADOW)
        staticAbility { ability = CanBlockAsThough(shadowCreatures, assumption) }
    }

    // "Can block creatures with shadow as though they didn't have shadow" (Aetherflame Wall).
    val aetherflameWall = shadowBlocker("Test Aetherflame Wall", BlockingAssumption.AttackerLacks(Keyword.SHADOW), false)
    val shadowAetherflameWall = shadowBlocker("Test Shadow Aetherflame Wall", BlockingAssumption.AttackerLacks(Keyword.SHADOW), true)
    // "Can block creatures with shadow as though it had shadow" (Heartwood Dryad).
    val heartwoodDryad = shadowBlocker("Test Heartwood Dryad", BlockingAssumption.BlockerHas(Keyword.SHADOW), false)
    val shadowHeartwoodDryad = shadowBlocker("Test Shadow Heartwood Dryad", BlockingAssumption.BlockerHas(Keyword.SHADOW), true)

    val shadowKnight = card("Test Shadow Knight") {
        manaCost = "{1}{B}"
        typeLine = "Creature — Knight"
        power = 2
        toughness = 2
        keywords(Keyword.SHADOW)
    }

    val shadowSight = card("Test Shadow Sight") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.GrantStaticAbility(
                CanBlockAsThough(shadowCreatures, BlockingAssumption.AttackerLacks(Keyword.SHADOW)), t
            )
        }
    }

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        listOf(
            dragonHunter, dragonNets, flyingDragon, flyingBird, skyDragon, flyingChangeling, reachSpider, mute, dragonSight,
            aetherflameWall, shadowAetherflameWall, heartwoodDryad, shadowHeartwoodDryad, shadowKnight, shadowSight
        )
            .forEach(driver::registerCard)
        driver.initMirrorMatch(
            deck = Deck.of("Forest" to 20, "Island" to 10, "Grizzly Bears" to 10),
            skipMulligans = true
        )
        return driver
    }

    fun GameTestDriver.toPlayer1(step: Step) {
        passPriorityUntil(step)
        var safety = 0
        while (activePlayer != player1 && safety < 50) {
            bothPass()
            passPriorityUntil(step)
            safety++
        }
    }

    /**
     * Player 1 attacks with [attackerName]; player 2 blocks with [blockerName]. [beforeCombat] runs
     * in player 1's main phase with both creatures in play.
     */
    fun GameTestDriver.attackAndBlock(
        attackerName: String,
        blockerName: String,
        setup: GameTestDriver.() -> Unit = {},
        beforeCombat: GameTestDriver.(attacker: EntityId, blocker: EntityId) -> Unit = { _, _ -> }
    ): ExecutionResult {
        val attacker = putCreatureOnBattlefield(player1, attackerName)
        removeSummoningSickness(attacker)
        val blocker = putCreatureOnBattlefield(player2, blockerName)
        removeSummoningSickness(blocker)
        setup()
        toPlayer1(Step.PRECOMBAT_MAIN)
        beforeCombat(attacker, blocker)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(attacker), player2).outcome shouldBe Outcome.Done
        bothPass()
        currentStep shouldBe Step.DECLARE_BLOCKERS
        return submit(DeclareBlockers(player2, mapOf(blocker to listOf(attacker))))
    }

    test("it can block a flying Dragon") {
        val driver = createDriver()
        driver.attackAndBlock("Test Flying Dragon", "Test Dragon Hunter").error shouldBe null
    }

    test("it still can't block a flyer that isn't a Dragon") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Flying Bird", "Test Dragon Hunter")
        result.outcome shouldNotBe Outcome.Done
        result.error shouldContainIgnoringCase "flying"
    }

    test("it can't block a Dragon that can't be blocked except by creatures with flying") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Sky-Only Dragon", "Test Dragon Hunter")
        result.outcome shouldNotBe Outcome.Done
        result.error shouldContainIgnoringCase "can't be blocked except by"
    }

    test("a creature with reach can't block one that can't be blocked except by creatures with flying") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Sky-Only Dragon", "Test Reach Spider")
        result.outcome shouldNotBe Outcome.Done
    }

    test("it can block a flying changeling — a Dragon through its characteristics") {
        val driver = createDriver()
        driver.attackAndBlock("Test Flying Changeling", "Test Dragon Hunter").error shouldBe null
    }

    test("it doesn't gain reach") {
        val driver = createDriver()
        val hunter = driver.putCreatureOnBattlefield(driver.player2, "Test Dragon Hunter")
        driver.state.projectedState.hasKeyword(hunter, Keyword.REACH) shouldBe false
    }

    test("a creature without the permission can't block the flying Dragon") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Flying Dragon", "Grizzly Bears")
        result.outcome shouldNotBe Outcome.Done
        result.error shouldContainIgnoringCase "flying"
    }

    test("having lost all its abilities, it can't block the flying Dragon") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Flying Dragon", "Test Dragon Hunter") { _, blocker ->
            val spell = putCardInHand(player1, "Test Mute")
            castSpell(player1, spell, listOf(blocker)).error shouldBe null
            bothPass()
        }
        result.outcome shouldNotBe Outcome.Done
    }

    test("a battlefield-scoped grant covers its controller's creatures") {
        val driver = createDriver()
        driver.attackAndBlock("Test Flying Dragon", "Grizzly Bears", setup = {
            putPermanentOnBattlefield(player2, "Test Dragon Nets")
        }).error shouldBe null
    }

    test("a battlefield-scoped grant doesn't cover the opponent's creatures") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Flying Dragon", "Grizzly Bears", setup = {
            putPermanentOnBattlefield(player1, "Test Dragon Nets")
        })
        result.outcome shouldNotBe Outcome.Done
    }

    test("an until-end-of-turn grant lets the creature block the flying Dragon") {
        val driver = createDriver()
        driver.attackAndBlock("Test Flying Dragon", "Grizzly Bears") { _, blocker ->
            val spell = putCardInHand(player1, "Test Dragon Sight")
            castSpell(player1, spell, listOf(blocker)).error shouldBe null
            bothPass()
        }.error shouldBe null
    }

    test("the shared reader answers per attacker") {
        val driver = createDriver()
        val hunter = driver.putCreatureOnBattlefield(driver.player2, "Test Dragon Hunter")
        val dragon = driver.putCreatureOnBattlefield(driver.player1, "Test Flying Dragon")
        val bird = driver.putCreatureOnBattlefield(driver.player1, "Test Flying Bird")
        val evaluator = com.wingedsheep.engine.handlers.PredicateEvaluator(driver.cardRegistry)
        BlockAsThough.blockerHas(driver.state, hunter, dragon, Keyword.REACH, driver.cardRegistry, evaluator) shouldBe true
        BlockAsThough.blockerHas(driver.state, hunter, bird, Keyword.REACH, driver.cardRegistry, evaluator) shouldBe false
    }

    // ── Shadow (CR 702.28b) ──────────────────────────────────────────────

    test("a creature without shadow or a permission can't block a shadow creature") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Shadow Knight", "Grizzly Bears")
        result.outcome shouldNotBe Outcome.Done
        result.error shouldContainIgnoringCase "shadow"
    }

    test("as though they didn't have shadow: it can block a shadow creature") {
        val driver = createDriver()
        driver.attackAndBlock("Test Shadow Knight", "Test Aetherflame Wall").error shouldBe null
    }

    test("as though they didn't have shadow: it still blocks creatures without shadow") {
        val driver = createDriver()
        driver.attackAndBlock("Grizzly Bears", "Test Aetherflame Wall").error shouldBe null
    }

    test("as though they didn't have shadow: with shadow itself it can't block a shadow creature") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Shadow Knight", "Test Shadow Aetherflame Wall")
        result.outcome shouldNotBe Outcome.Done
        result.error shouldContainIgnoringCase "shadow"
    }

    test("as though they didn't have shadow: with shadow itself it can't block a creature without shadow") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Grizzly Bears", "Test Shadow Aetherflame Wall")
        result.outcome shouldNotBe Outcome.Done
    }

    test("as though it had shadow: it can block a shadow creature") {
        val driver = createDriver()
        driver.attackAndBlock("Test Shadow Knight", "Test Heartwood Dryad").error shouldBe null
    }

    test("as though it had shadow: it still blocks creatures without shadow") {
        val driver = createDriver()
        driver.attackAndBlock("Grizzly Bears", "Test Heartwood Dryad").error shouldBe null
    }

    test("as though it had shadow: with shadow itself it still blocks a shadow creature, but not one without") {
        val driver = createDriver()
        driver.attackAndBlock("Test Shadow Knight", "Test Shadow Heartwood Dryad").error shouldBe null
        val other = createDriver()
        other.attackAndBlock("Grizzly Bears", "Test Shadow Heartwood Dryad").outcome shouldNotBe Outcome.Done
    }

    test("the shadow permission doesn't gain or remove the keyword") {
        val driver = createDriver()
        val wall = driver.putCreatureOnBattlefield(driver.player2, "Test Aetherflame Wall")
        val knight = driver.putCreatureOnBattlefield(driver.player1, "Test Shadow Knight")
        driver.state.projectedState.hasKeyword(wall, Keyword.SHADOW) shouldBe false
        driver.state.projectedState.hasKeyword(knight, Keyword.SHADOW) shouldBe true
    }

    test("having lost all its abilities, it can't block the shadow creature") {
        val driver = createDriver()
        val result = driver.attackAndBlock("Test Shadow Knight", "Test Aetherflame Wall") { _, blocker ->
            val spell = putCardInHand(player1, "Test Mute")
            castSpell(player1, spell, listOf(blocker)).error shouldBe null
            bothPass()
        }
        result.outcome shouldNotBe Outcome.Done
    }

    test("an until-end-of-turn shadow grant lets the creature block the shadow creature") {
        val driver = createDriver()
        driver.attackAndBlock("Test Shadow Knight", "Grizzly Bears") { _, blocker ->
            val spell = putCardInHand(player1, "Test Shadow Sight")
            castSpell(player1, spell, listOf(blocker)).error shouldBe null
            bothPass()
        }.error shouldBe null
    }

    test("the shared reader answers each side per pair") {
        val driver = createDriver()
        val wall = driver.putCreatureOnBattlefield(driver.player2, "Test Aetherflame Wall")
        val dryad = driver.putCreatureOnBattlefield(driver.player2, "Test Heartwood Dryad")
        val knight = driver.putCreatureOnBattlefield(driver.player1, "Test Shadow Knight")
        val evaluator = com.wingedsheep.engine.handlers.PredicateEvaluator(driver.cardRegistry)
        val registry = driver.cardRegistry
        BlockAsThough.attackerHas(driver.state, knight, wall, Keyword.SHADOW, registry, evaluator) shouldBe false
        BlockAsThough.attackerHas(driver.state, knight, dryad, Keyword.SHADOW, registry, evaluator) shouldBe true
        BlockAsThough.blockerHas(driver.state, dryad, knight, Keyword.SHADOW, registry, evaluator) shouldBe true
        BlockAsThough.blockerHas(driver.state, wall, knight, Keyword.SHADOW, registry, evaluator) shouldBe false
    }

    test("an assumption about a keyword no blocking rule reads is rejected") {
        io.kotest.assertions.throwables.shouldThrow<IllegalArgumentException> {
            BlockingAssumption.AttackerLacks(Keyword.FLYING)
        }
        io.kotest.assertions.throwables.shouldThrow<IllegalArgumentException> {
            BlockingAssumption.BlockerHas(Keyword.HORSEMANSHIP)
        }
    }
})
