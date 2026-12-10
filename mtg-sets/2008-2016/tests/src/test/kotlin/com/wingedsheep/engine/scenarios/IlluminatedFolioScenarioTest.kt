package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.IlluminatedFolio
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Illuminated Folio (SHM #254) — "{1}, {T}, Reveal two cards from your hand that share a color:
 * Draw a card."
 *
 * The reveal is `CostAtom.RevealFromHand(count = 2, sharedColor = true)`: the player picks the two
 * cards, which must have a color in common (a multicolored card shares each of its colors; a
 * colorless card shares none), they stay in hand, and the reveal is published as a
 * `CardsRevealedEvent`. Without two same-colored cards the ability isn't affordable.
 */
class IlluminatedFolioScenarioTest : ScenarioTestBase() {

    private val abilityId = IlluminatedFolio.activatedAbilities.single().id

    private fun folioActions(game: ScenarioTestBase.TestGame) = game.getLegalActions(1)
        .filter { (it.action as? ActivateAbility)?.sourceId == game.findPermanent("Illuminated Folio") && it.isAffordable }

    private fun activate(game: ScenarioTestBase.TestGame) = game.execute(
        ActivateAbility(playerId = game.player1Id, sourceId = game.findPermanent("Illuminated Folio")!!, abilityId = abilityId)
    )

    init {
        context("Illuminated Folio") {

            test("reveals two same-colored cards, keeps them in hand, and draws") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Illuminated Folio")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInHand(1, "Giant Growth")
                    .withCardInHand(1, "Shock")
                    .withCardInLibrary(1, "Island")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findCardsInHand(1, "Grizzly Bears").single()
                val growth = game.findCardsInHand(1, "Giant Growth").single()

                activate(game).error shouldBe null
                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<SelectCardsDecision>()
                withClue("only the two green cards can pay; the lone red Shock can't pair with anything") {
                    decision.options shouldContainExactlyInAnyOrder listOf(bears, growth)
                    decision.minSelections shouldBe 2
                    decision.maxSelections shouldBe 2
                    decision.selectionGroups.shouldNotBeNull()
                }

                val paid = game.selectCards(listOf(bears, growth))
                paid.error shouldBe null
                withClue("the reveal is published") {
                    paid.events.filterIsInstance<CardsRevealedEvent>().single().cardIds shouldContainExactlyInAnyOrder
                        listOf(bears, growth)
                }

                game.resolveStack()
                withClue("revealed cards stay in hand, and the Folio draws a card") {
                    game.handSize(1) shouldBe 4
                    game.isInHand(1, "Island") shouldBe true
                    game.isInHand(1, "Grizzly Bears") shouldBe true
                    game.isInHand(1, "Giant Growth") shouldBe true
                }
            }

            test("a multicolored card pairs with either of its colors, but the pair must share one") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Illuminated Folio")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardInHand(1, "Watchwolf")
                    .withCardInHand(1, "Savannah Lions")
                    .withCardInHand(1, "Giant Growth")
                    .withCardInLibrary(1, "Island")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val wolf = game.findCardsInHand(1, "Watchwolf").single()
                val lions = game.findCardsInHand(1, "Savannah Lions").single()
                val growth = game.findCardsInHand(1, "Giant Growth").single()

                activate(game).error shouldBe null
                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<SelectCardsDecision>()
                decision.options shouldContainExactlyInAnyOrder listOf(wolf, lions, growth)
                withClue("one selection group per color; the Watchwolf sits in both") {
                    decision.selectionGroups!!.map { it.toSet() } shouldContainExactlyInAnyOrder
                        listOf(setOf(wolf, growth), setOf(wolf, lions))
                }

                withClue("a white card and a green card share no color") {
                    game.selectCards(listOf(lions, growth)).error shouldNotBe null
                }
                withClue("the green-white Watchwolf shares white with the Lions") {
                    game.selectCards(listOf(wolf, lions)).error shouldBe null
                }
                game.resolveStack()
                game.isInHand(1, "Island") shouldBe true
            }

            test("two cards of different colors, or two colorless cards, can't pay it") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Illuminated Folio")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInHand(1, "Shock")
                    .withCardInHand(1, "Ornithopter")
                    .withCardInHand(1, "Ornithopter")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                folioActions(game).shouldBeEmpty()
            }

            test("a hand of exactly two same-colored cards is the forced payment, no prompt") {
                val game = scenario()
                    .withPlayers("Alice", "Bob")
                    .withCardOnBattlefield(1, "Illuminated Folio")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInHand(1, "Giant Growth")
                    .withCardInLibrary(1, "Island")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                folioActions(game).size shouldBe 1
                val paid = activate(game)
                paid.error shouldBe null
                game.hasPendingDecision() shouldBe false
                paid.events.filterIsInstance<CardsRevealedEvent>().single().cardIds.size shouldBe 2

                game.resolveStack()
                game.handSize(1) shouldBe 3
            }
        }
    }
}
