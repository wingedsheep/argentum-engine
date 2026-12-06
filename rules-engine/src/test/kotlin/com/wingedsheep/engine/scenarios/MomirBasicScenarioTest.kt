package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.DoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Scenario tests for the Momir Basic Vanguard format (Phase 1 engine core).
 *
 * Exercises the avatar's command-zone activated ability end to end through the real
 * [com.wingedsheep.engine.core.ActionProcessor]: enumeration, X-cost affordability, the
 * random-creature-by-mana-value token effect, determinism, the empty-pool no-op, sorcery-speed
 * gating, and the once-each-turn restriction.
 */
class MomirBasicScenarioTest : ScenarioTestBase() {

    private val avatar = "Momir Vig, Simic Visionary"

    /** The avatar's command-zone activated ability for player 1, augmented with X + a discard. */
    private fun com.wingedsheep.engine.support.ScenarioTestBase.TestGame.momirAction(
        xValue: Int,
        discard: Boolean = true,
    ): ActivateAbility {
        val base = getLegalActions(1)
            .map { it.action }
            .filterIsInstance<ActivateAbility>()
            .firstOrNull { state.getEntity(it.sourceId)?.get<CardComponent>()?.name == avatar }
            ?: error("Momir avatar ability not offered")
        val discardId = state.getZone(player1Id, Zone.HAND).firstOrNull()
        return base.copy(
            xValue = xValue,
            costPayment = if (discard && discardId != null) {
                AdditionalCostPayment(discardedCards = listOf(discardId))
            } else null
        )
    }

    init {
        test("avatar ability is offered at sorcery speed with X affordability = available mana") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Savannah Lions")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            val action = game.getLegalActions(1).firstOrNull {
                val a = it.action
                a is ActivateAbility &&
                    game.state.getEntity(a.sourceId)?.get<CardComponent>()?.name == avatar
            }
            action.shouldNotBeNull()
            action.hasXCost.shouldBeTrue()
            // {X} with 6 available mana ⇒ X up to 6 (1 mana per point of X).
            action.maxAffordableX shouldBe 6
            action.availableManaSources.shouldNotBeNull() shouldHaveSize 6
        }

        test("activating with X=1 creates a token copy of a mana-value-1 creature") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Savannah Lions")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            game.execute(game.momirAction(xValue = 1)).error shouldBe null
            game.resolveStack()

            val tokens = game.findPermanents("Savannah Lions")
            tokens shouldHaveSize 1
            val token = game.state.getEntity(tokens.first())!!
            token.has<TokenComponent>().shouldBeTrue()
            token.get<ControllerComponent>()?.playerId shouldBe game.player1Id
        }

        test("ETB draw trigger fires for the minted token") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Elvish Visionary")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardsInHand(1, "Mountain", 2)
                .withCardInLibrary(1, "Plains")
                .build()

            val handBefore = game.state.getZone(game.player1Id, Zone.HAND).size
            // Elvish Visionary is mana value 2; X=2 picks it.
            game.execute(game.momirAction(xValue = 2)).error shouldBe null
            game.resolveStack()

            game.findPermanents("Elvish Visionary") shouldHaveSize 1
            // ETB: "When Elvish Visionary enters the battlefield, draw a card."
            // Hand: started at 2, discarded 1 for the cost, +1 from the ETB draw = 2.
            game.state.getZone(game.player1Id, Zone.HAND).size shouldBe handBefore
        }

        test("a minted token copy of a double-faced card can transform") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Test DFC Front")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Island", 5)
                .withCardInHand(1, "Mountain")
                .withCardInHand(1, "Transform Target Creature")
                .build()

            game.execute(game.momirAction(xValue = 3)).error shouldBe null
            game.resolveStack()

            val tokenId = game.findPermanents("Test DFC Front").single()
            val token = game.state.getEntity(tokenId)!!
            token.has<TokenComponent>().shouldBeTrue()
            token.get<DoubleFacedComponent>()?.currentFace shouldBe DoubleFacedComponent.Face.FRONT

            game.castSpell(1, "Transform Target Creature", tokenId).error shouldBe null
            game.resolveStack()

            val transformed = game.state.getEntity(tokenId)!!
            transformed.get<CardComponent>()?.name shouldBe "Test DFC Back"
            transformed.get<DoubleFacedComponent>()?.currentFace shouldBe DoubleFacedComponent.Face.BACK
            transformed.has<TokenComponent>().shouldBeTrue()
        }

        test("search-library ETB (Wood Elves) fires for the minted token") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Wood Elves")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Plains", 6)
                .withCardsInHand(1, "Mountain", 2)
                .withCardInLibrary(1, "Forest")
                .build()

            // Wood Elves is mana value 3.
            game.execute(game.momirAction(xValue = 3)).error shouldBe null
            game.resolveStack()

            game.findPermanents("Wood Elves") shouldHaveSize 1
            // The ETB trigger fired and is asking which card to search for.
            val forestId = game.findCardsInLibrary(1, "Forest").single()
            game.selectCards(listOf(forestId))
            game.resolveStack()
            game.isOnBattlefield("Forest").shouldBeTrue()
        }

        test("targeting ETB (Flametongue Kavu) fires for the minted token") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Flametongue Kavu")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardsInHand(1, "Plains", 2)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()

            // Flametongue Kavu is mana value 4.
            game.execute(game.momirAction(xValue = 4)).error shouldBe null
            game.resolveStack()

            game.findPermanents("Flametongue Kavu") shouldHaveSize 1
            // The ETB trigger fired and is asking for a target creature.
            val bearsId = game.findPermanent("Grizzly Bears")!!
            game.selectTargets(listOf(bearsId))
            game.resolveStack()
            // ETB: deals 4 damage to the only creature -> Grizzly Bears (2/2) dies.
            game.isInGraveyard(2, "Grizzly Bears").shouldBeTrue()
        }

        test("an 'enters tapped' minted token enters tapped (Diregraf Ghoul)") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Diregraf Ghoul")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Swamp", 6)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            // Diregraf Ghoul is mana value 1.
            game.execute(game.momirAction(xValue = 1)).error shouldBe null
            game.resolveStack()

            val token = game.findPermanents("Diregraf Ghoul").single()
            // As-enters replacement (CR 614): "This creature enters tapped."
            game.state.getEntity(token)!!.has<TappedComponent>().shouldBeTrue()
        }

        test("a minted token applies its own enters-with-counters (Servant of the Scale)") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Servant of the Scale")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            // Servant of the Scale is mana value 1; a 0/0 that enters with a +1/+1 counter.
            game.execute(game.momirAction(xValue = 1)).error shouldBe null
            game.resolveStack()

            val token = game.findPermanents("Servant of the Scale").single()
            // The +1/+1 counter made it a 1/1 in the projected state.
            game.state.projectedState.getPower(token) shouldBe 1
            game.state.projectedState.getToughness(token) shouldBe 1
        }

        test("a minted saga token applies its own enters effects (Summon: Knights of Round)") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Summon: Knights of Round")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Plains", 8)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            game.execute(game.momirAction(xValue = 8)).error shouldBe null
            game.resolveStack()

            val token = game.findPermanents("Summon: Knights of Round").single()
            game.state.projectedState.getPower(token) shouldBe 3
            game.state.projectedState.getToughness(token) shouldBe 3
            // The saga's on-enter chapter I trigger fired, creating three 2/2 white Knight tokens.
            game.findPermanents("Knight Token") shouldHaveSize 3
        }

        test("a minted token prompts its as-enters choice and becomes the chosen color (Alloy Golem)") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Alloy Golem")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Mountain", 8)
                .withCardsInHand(1, "Forest", 2)
                .build()

            // Alloy Golem is mana value 6.
            game.execute(game.momirAction(xValue = 6)).error shouldBe null
            game.resolveStack()

            // As-enters replacement (CR 614.12): "As this creature enters, choose a color."
            // The minted token must surface the color prompt — the bug was that it never did.
            val decision = game.getPendingDecision()
            decision.shouldNotBeNull()
            (decision is ChooseColorDecision).shouldBeTrue()

            game.submitDecision(ColorChosenResponse(decision.id, Color.RED))
            game.resolveStack()

            val token = game.findPermanents("Alloy Golem").single()
            // "This creature is the chosen color." (still an artifact, which is colorless by default).
            game.state.projectedState.getColors(token) shouldContain "RED"
        }

        test("a minted devour token prompts for the sacrifice and enters with the counters") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Predator Dragon")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardsInHand(1, "Forest", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Runeclaw Bear")
                .build()

            // Predator Dragon is mana value 6: a 4/4 with "Devour 2".
            game.execute(game.momirAction(xValue = 6)).error shouldBe null
            game.resolveStack()

            // As-enters replacement (CR 702.82): "As this creature enters, you may sacrifice any
            // number of creatures. It enters with twice that many +1/+1 counters on it." The
            // minted token must surface the sacrifice prompt — the bug was that it never did, so
            // the token entered with no devour counters at all.
            val decision = game.getPendingDecision()
            decision.shouldNotBeNull()

            val bears = listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Runeclaw Bear")!!)
            game.selectCards(bears)
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears").shouldBeTrue()
            game.isInGraveyard(1, "Runeclaw Bear").shouldBeTrue()

            val token = game.findPermanents("Predator Dragon").single()
            // 4/4 base + 2 creatures x devour 2 = four +1/+1 counters -> 8/8.
            game.state.projectedState.getPower(token) shouldBe 8
            game.state.projectedState.getToughness(token) shouldBe 8
        }

        test("a minted devour token sacrificing nothing enters with no counters") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Predator Dragon")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardsInHand(1, "Forest", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .build()

            game.execute(game.momirAction(xValue = 6)).error shouldBe null
            game.resolveStack()

            // CR 702.82a: devour lets you sacrifice *any number*, zero included.
            game.getPendingDecision().shouldNotBeNull()
            game.skipSelection()
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears").shouldBeTrue()
            val token = game.findPermanents("Predator Dragon").single()
            game.state.projectedState.getPower(token) shouldBe 4
            game.state.projectedState.getToughness(token) shouldBe 4
        }

        test("a minted devour token with nothing to sacrifice never prompts") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Predator Dragon")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withCardsInHand(1, "Forest", 2)
                .build()

            game.execute(game.momirAction(xValue = 6)).error shouldBe null
            game.resolveStack()

            // No creatures to devour -> no decision, and the token still enters (with no counters).
            game.getPendingDecision() shouldBe null
            val token = game.findPermanents("Predator Dragon").single()
            game.state.projectedState.getPower(token) shouldBe 4
        }

        test("devour land on a minted token sacrifices lands and feeds its own ETB (Famished Worldsire)") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Famished Worldsire")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 8)
                .withCardsInHand(1, "Mountain", 2)
                .withCardInLibrary(1, "Plains")
                .build()

            // Famished Worldsire is mana value 8: a 0/0 with "Devour land 3".
            game.execute(game.momirAction(xValue = 8)).error shouldBe null
            game.resolveStack()

            // The devour *land* variant offers lands, not creatures.
            val decision = game.getPendingDecision()
            decision.shouldNotBeNull()

            val forests = game.findPermanents("Forest").take(2)
            forests shouldHaveSize 2
            game.selectCards(forests)
            game.resolveStack()

            val token = game.findPermanents("Famished Worldsire").single()
            // 0/0 base + 2 lands x devour land 3 = six +1/+1 counters -> 6/6. Without the counters
            // the token would be a 0/0 that state-based actions bin the moment it arrives.
            game.state.projectedState.getPower(token) shouldBe 6
            game.state.projectedState.getToughness(token) shouldBe 6
            game.state.getZone(game.player1Id, Zone.GRAVEYARD).size shouldBe 3 // 2 Forests + the discard

            // Its own ETB reads that power: "look at the top X cards of your library, where X is
            // this creature's power" — so the trigger only has cards to offer because devour ran.
            game.getPendingDecision().shouldNotBeNull()
        }

        test("the random copy is filtered to the chosen mana value") {
            // Pool has a mana-value-1 and a mana-value-4 creature; X=1 must only ever pick the 1.
            val game = scenario()
                .withPlayers()
                .withFormat(
                    Format.MomirBasic(
                        eligibleCreatureNames = listOf("Savannah Lions", "Phantom Warrior")
                    )
                )
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            game.execute(game.momirAction(xValue = 1)).error shouldBe null
            game.resolveStack()

            game.findPermanents("Savannah Lions") shouldHaveSize 1
            game.findPermanents("Phantom Warrior") shouldHaveSize 0
        }

        test("X=0 never flips a creature with no mana cost, only a printed {0}") {
            // Hanweir, the Writhing Township is a meld result (CR 701.42): no mana cost at all, so
            // its mana value is 0 (CR 202.1b) even though it can never be cast (CR 118.6). It must
            // not be reachable at X=0; Ornithopter's printed "{0}" is a payable cost and must be.
            val game = scenario()
                .withPlayers()
                .withFormat(
                    Format.MomirBasic(
                        eligibleCreatureNames = listOf(
                            "Hanweir, the Writhing Township",
                            "Ornithopter",
                        )
                    )
                )
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            game.execute(game.momirAction(xValue = 0)).error shouldBe null
            game.resolveStack()

            game.findPermanents("Hanweir, the Writhing Township") shouldHaveSize 0
            game.findPermanents("Ornithopter") shouldHaveSize 1
        }

        test("a pool of only no-mana-cost creatures makes nothing at X=0") {
            // With the meld results excluded there is no candidate left, so the ability resolves
            // doing nothing (CR 608.2g) — the discard is still paid.
            val game = scenario()
                .withPlayers()
                .withFormat(
                    Format.MomirBasic(
                        eligibleCreatureNames = listOf(
                            "Hanweir, the Writhing Township",
                            "Chittering Host",
                            "Brisela, Voice of Nightmares",
                        )
                    )
                )
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            val handBefore = game.state.getZone(game.player1Id, Zone.HAND).size
            game.execute(game.momirAction(xValue = 0)).error shouldBe null
            game.resolveStack()

            game.state.getBattlefield()
                .mapNotNull { game.state.getEntity(it) }
                .filter { it.has<TokenComponent>() } shouldHaveSize 0
            game.state.getZone(game.player1Id, Zone.HAND).size shouldBe handBefore - 1
        }

        test("no creature of the chosen mana value: no token, but the cost is still paid") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Savannah Lions")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            val handBefore = game.state.getZone(game.player1Id, Zone.HAND).size
            // X=2: pool's only creature is mana value 1, so nothing is created.
            game.execute(game.momirAction(xValue = 2)).error shouldBe null
            game.resolveStack()

            game.findPermanents("Savannah Lions") shouldHaveSize 0
            // Cost paid: a card was discarded (CR 608.2g — the ability still resolves, doing nothing).
            game.state.getZone(game.player1Id, Zone.HAND).size shouldBe handBefore - 1
            game.isInGraveyard(1, "Mountain").shouldBeTrue()
        }

        test("the random pick is deterministic: same seed + same pool picks the same creature") {
            fun runWithSeed(seed: Long): String {
                val game = scenario()
                    .withPlayers()
                    .withFormat(
                        Format.MomirBasic(
                            // Both mana value 1, so the choice is genuinely between two candidates.
                            eligibleCreatureNames = listOf("Savannah Lions", "Test Goblin Scout")
                        )
                    )
                    .withCardInCommandZone(1, avatar)
                    .withLandsOnBattlefield(1, "Forest", 3)
                    .withCardsInHand(1, "Mountain", 2)
                    .withRngSeed(seed)
                    .build()
                game.execute(game.momirAction(xValue = 1))
                game.resolveStack()
                return game.state.getBattlefield()
                    .mapNotNull { game.state.getEntity(it) }
                    .filter { it.has<TokenComponent>() }
                    .mapNotNull { it.get<CardComponent>()?.name }
                    .single()
            }

            val first = runWithSeed(424242L)
            val second = runWithSeed(424242L)
            second shouldBe first
            listOf("Savannah Lions", "Test Goblin Scout") shouldContain first
        }

        test("the avatar ability can be activated only once each turn") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Savannah Lions")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardsInHand(1, "Mountain", 2)
                .build()

            game.execute(game.momirAction(xValue = 1)).error shouldBe null
            game.resolveStack()

            // Second activation this turn is no longer offered (OncePerTurn).
            val offeredAgain = game.getLegalActions(1).any {
                val a = it.action
                a is ActivateAbility &&
                    game.state.getEntity(a.sourceId)?.get<CardComponent>()?.name == avatar
            }
            offeredAgain shouldBe false
        }

        test("the avatar ability is sorcery-speed only (not offered outside the main phase)") {
            val game = scenario()
                .withPlayers()
                .withFormat(Format.MomirBasic(eligibleCreatureNames = listOf("Savannah Lions")))
                .withCardInCommandZone(1, avatar)
                .withLandsOnBattlefield(1, "Forest", 6)
                .withCardsInHand(1, "Mountain", 2)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()

            val offered = game.getLegalActions(1).any {
                val a = it.action
                a is ActivateAbility &&
                    game.state.getEntity(a.sourceId)?.get<CardComponent>()?.name == avatar
            }
            offered shouldBe false
        }
    }
}
