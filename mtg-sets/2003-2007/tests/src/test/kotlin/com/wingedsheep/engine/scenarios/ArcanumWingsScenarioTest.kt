package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.fut.cards.ArcanumWings
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Arcanum Wings (FUT #48) — "Enchanted creature has flying. Aura swap {2}{U} ({2}{U}: Exchange this
 * Aura with an Aura card in your hand.)"
 *
 * Aura swap is composed rather than a keyword: the hand's Aura cards that could enchant the
 * enchanted permanent are offered, the chosen one enters attached to it, and only then does
 * Wings return to hand. Pins the exchange, the "can't enchant it" filter, declining, and
 * CR 702.65b's "an Aura you control but don't own does nothing".
 */
class ArcanumWingsScenarioTest : ScenarioTestBase() {

    private val auraSwap = ArcanumWings.activatedAbilities.single().id

    private fun board(handAuras: List<String> = listOf("Holy Strength", "Erosion")) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardAttachedTo(1, "Arcanum Wings", "Grizzly Bears")
        .withLandsOnBattlefield(1, "Island", 3)
        .apply { handAuras.forEach { withCardInHand(1, it) } }
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.swap() = execute(
        ActivateAbility(playerId = player1Id, sourceId = findPermanent("Arcanum Wings")!!, abilityId = auraSwap)
    )

    init {
        context("Arcanum Wings") {

            test("enchanted creature has flying") {
                val game = board().build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
            }

            test("aura swap puts an Aura that could enchant the creature onto it and returns Wings to hand") {
                val game = board().build()
                val bears = game.findPermanent("Grizzly Bears")!!
                val holyStrength = game.findCardsInHand(1, "Holy Strength").single()

                game.swap().error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<SelectCardsDecision>()
                withClue("Erosion (enchant land) couldn't enchant the Bears, so it isn't offered") {
                    decision.options shouldBe listOf(holyStrength)
                }
                game.selectCards(listOf(holyStrength)).error shouldBe null
                game.resolveStack()

                withClue("Holy Strength entered attached to the Bears") {
                    val aura = game.findPermanent("Holy Strength")!!
                    game.state.getEntity(aura)!!.get<AttachedToComponent>()!!.targetId shouldBe bears
                    game.state.projectedState.getPower(bears) shouldBe 3
                    game.state.projectedState.getToughness(bears) shouldBe 4
                }
                withClue("Wings went back to hand, taking flying with it") {
                    game.isOnBattlefield("Arcanum Wings") shouldBe false
                    game.isInHand(1, "Arcanum Wings") shouldBe true
                    game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe false
                    game.isInHand(1, "Erosion") shouldBe true
                }
            }

            test("declining the swap leaves both Auras where they are") {
                val game = board().build()

                game.swap().error shouldBe null
                game.resolveStack()
                game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                game.skipSelection().error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Arcanum Wings") shouldBe true
                game.isInHand(1, "Holy Strength") shouldBe true
            }

            test("with no Aura in hand that could enchant the creature, nothing happens") {
                val game = board(handAuras = listOf("Erosion")).build()

                game.swap().error shouldBe null
                game.resolveStack()
                // The hand is hidden, so the empty choice is still asked: skipping it would tell
                // the opponent no Aura in hand fits.
                val prompt = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
                prompt.options shouldBe emptyList()
                game.skipSelection().error shouldBe null
                game.resolveStack()

                withClue("half the exchange can't be completed, so Wings stays (CR 702.65b)") {
                    game.getPendingDecision() shouldBe null
                    game.isOnBattlefield("Arcanum Wings") shouldBe true
                    game.isInHand(1, "Arcanum Wings") shouldBe false
                    game.isInHand(1, "Erosion") shouldBe true
                }
            }

            test("an Arcanum Wings you control but don't own can't be exchanged") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(2, "Arcanum Wings", "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Island", 3)
                    .withCardInHand(1, "Holy Strength")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                val wings = game.findPermanent("Arcanum Wings")!!
                game.state = game.state.updateEntity(wings) { it.with(ControllerComponent(game.player1Id)) }

                game.swap().error shouldBe null
                game.resolveStack()

                withClue("Bob owns Wings, so Alice's swap has no effect (CR 702.65b)") {
                    game.getPendingDecision() shouldBe null
                    game.isOnBattlefield("Arcanum Wings") shouldBe true
                    game.isInHand(1, "Holy Strength") shouldBe true
                    game.isOnBattlefield("Holy Strength") shouldBe false
                }
            }
        }
    }
}
