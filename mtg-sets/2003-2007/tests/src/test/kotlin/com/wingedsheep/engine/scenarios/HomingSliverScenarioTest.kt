package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.TypecycleCard
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Scenario tests for Homing Sliver (FUT #118) — {2}{R} Creature — Sliver 2/2.
 *
 * "Each Sliver card in each player's hand has slivercycling {3}. Slivercycling {3}"
 *
 * Covers the typecycling, every-player form of `GrantCyclingToCardsInHand`: who may activate it, what
 * it fetches, how it sits beside printed typecycling, and that it counts as cycling.
 */
class HomingSliverScenarioTest : ScenarioTestBase() {

    private fun TestGame.typecycles(player: Int, cardId: EntityId) =
        getLegalActions(player).filter { (it.action as? TypecycleCard)?.cardId == cardId }

    private fun board(active: Int, homingController: Int? = 1, homings: Int = 1) = scenario()
        .withPlayers("Player", "Opponent")
        .apply { if (homingController != null) repeat(homings) { withCardOnBattlefield(homingController, "Homing Sliver") } }
        .withActivePlayer(active)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private val swampcyclingSliver = card("Swampcycling Test Sliver") {
        manaCost = "{4}{B}"
        typeLine = "Creature — Sliver"
        power = 3
        toughness = 3
        keywordAbility(KeywordAbility.typecycling("Swamp", "{1}"))
    }

    init {
        cardRegistry.register(swampcyclingSliver)

        test("a Sliver card in your hand slivercycles for {3} and fetches a Sliver card") {
            val game = board(active = 1)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(1, "Muscle Sliver")
                .withCardInHand(1, "Grizzly Bears")
                .withCardInLibrary(1, "Winged Sliver")
                .withCardInLibrary(1, "Hill Giant")
                .build()
            val homing = game.findPermanent("Homing Sliver")!!
            val sliver = game.findCardsInHand(1, "Muscle Sliver").single()

            val offered = game.typecycles(1, sliver).single()
            offered.manaCostString shouldBe "{3}"
            offered.description shouldBe "Slivercycling Muscle Sliver"
            (offered.action as TypecycleCard).grantedBy shouldBe homing
            withClue("slivercycling doesn't draw, so it isn't offered as plain cycling") {
                game.getLegalActions(1).filter { it.action is CycleCard }.shouldBeEmpty()
            }
            withClue("a non-Sliver card gains nothing") {
                game.typecycles(1, game.findCardsInHand(1, "Grizzly Bears").single()).shouldBeEmpty()
            }

            game.execute(offered.action).error shouldBe null
            game.isInGraveyard(1, "Muscle Sliver") shouldBe true
            game.resolveStack()
            val fetched = game.findCardsInLibrary(1, "Winged Sliver").single()
            withClue("only Sliver cards can be found") {
                game.selectCards(game.findCardsInLibrary(1, "Hill Giant")).error shouldNotBe null
            }
            game.selectCards(listOf(fetched)).error shouldBe null
            game.isInHand(1, "Winged Sliver") shouldBe true
        }

        test("an opponent's Sliver cards gain slivercycling too, and that opponent activates it") {
            val game = board(active = 2)
                .withLandsOnBattlefield(2, "Forest", 3)
                .withCardInHand(2, "Muscle Sliver")
                .withCardInHand(1, "Winged Sliver")
                .withCardInLibrary(2, "Winged Sliver")
                .build()
            val sliver = game.findCardsInHand(2, "Muscle Sliver").single()
            val offered = game.typecycles(2, sliver).single()

            withClue("Homing Sliver's controller can't cycle a card in someone else's hand") {
                game.execute((offered.action as TypecycleCard).copy(playerId = game.player1Id)).error shouldNotBe null
            }
            game.execute(offered.action).error shouldBe null
            game.isInGraveyard(2, "Muscle Sliver") shouldBe true
        }

        test("a Homing Sliver in hand has its printed slivercycling alone, and one option beside another in play") {
            listOf(null, 1).forEach { controller ->
                val game = board(active = 1, homingController = controller)
                    .withLandsOnBattlefield(1, "Mountain", 3)
                    .withCardInHand(1, "Homing Sliver")
                    .withCardInHand(1, "Muscle Sliver")
                    .build()
                val inHand = game.findCardsInHand(1, "Homing Sliver").single()
                withClue("Homing Sliver on the battlefield: $controller") {
                    game.typecycles(1, inHand).map { (it.action as TypecycleCard).grantedBy } shouldBe listOf(null)
                    game.typecycles(1, game.findCardsInHand(1, "Muscle Sliver").single()).size shouldBe
                        if (controller == null) 0 else 1
                }
            }
        }

        test("two Homing Slivers offer one slivercycling, though the card has two abilities") {
            val game = board(active = 1, homings = 2).withCardInHand(1, "Muscle Sliver").build()
            val sliver = game.findCardsInHand(1, "Muscle Sliver").single()
            game.typecycles(1, sliver).size shouldBe 1
            fun hasAtLeast(count: Int) = services.predicateEvaluator.matchesStatePredicate(
                game.state, sliver, StatePredicate.HasActivatedAbilities(count, false)
            )
            hasAtLeast(2) shouldBe true
            hasAtLeast(3) shouldBe false
        }

        test("a Sliver card with printed typecycling keeps it beside the granted one") {
            val game = board(active = 1)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(1, swampcyclingSliver.name)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(1, "Winged Sliver")
                .build()
            val homing = game.findPermanent("Homing Sliver")!!
            val sliver = game.findCardsInHand(1, swampcyclingSliver.name).single()

            val offered = game.typecycles(1, sliver)
            offered.map { it.manaCostString to (it.action as TypecycleCard).grantedBy } shouldContainExactlyInAnyOrder
                listOf("{1}" to null, "{3}" to homing)
            game.execute(offered.single { it.manaCostString == "{3}" }.action).error shouldBe null
            game.resolveStack()
            withClue("the granted ability searches for a Sliver, not a Swamp") {
                game.selectCards(game.findCardsInLibrary(1, "Swamp")).error shouldNotBe null
                game.selectCards(game.findCardsInLibrary(1, "Winged Sliver")).error shouldBe null
            }
        }

        test("a changeling card is a Sliver card in hand") {
            val game = board(active = 1).withCardInHand(1, "Amoeboid Changeling").build()
            game.typecycles(1, game.findCardsInHand(1, "Amoeboid Changeling").single()).size shouldBe 1
        }

        test("slivercycling is cycling: it fires cycle triggers and Stabilizer stops it") {
            val game = board(active = 1)
                .withCardOnBattlefield(1, "Warped Researcher")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Muscle Sliver")
                .withCardInLibrary(1, "Winged Sliver")
                .build()
            val researcher = game.findPermanent("Warped Researcher")!!
            val offered = game.typecycles(1, game.findCardsInHand(1, "Muscle Sliver").single()).single()
            game.execute(offered.action).error shouldBe null
            game.resolveStack()
            game.selectCards(game.findCardsInLibrary(1, "Winged Sliver")).error shouldBe null
            game.resolveStack()
            withClue("\"Whenever a player cycles a card, this creature gains flying and shroud\"") {
                game.state.projectedState.hasKeyword(researcher, Keyword.FLYING) shouldBe true
            }

            val locked = board(active = 1)
                .withCardOnBattlefield(2, "Stabilizer")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardInHand(1, "Muscle Sliver")
                .build()
            val sliver = locked.findCardsInHand(1, "Muscle Sliver").single()
            locked.typecycles(1, sliver).shouldBeEmpty()
            locked.execute(
                TypecycleCard(locked.player1Id, sliver, grantedBy = locked.findPermanent("Homing Sliver")!!)
            ).error shouldNotBe null
        }

        test("the grant ends when Homing Sliver leaves, and a stale activation is refused") {
            val game = board(active = 1)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Muscle Sliver")
                .build()
            val homing = game.findPermanent("Homing Sliver")!!
            val sliver = game.findCardsInHand(1, "Muscle Sliver").single()
            val offered = game.typecycles(1, sliver).single().action

            game.castSpell(1, "Lightning Bolt", homing).error shouldBe null
            game.resolveStack()

            game.typecycles(1, sliver).shouldBeEmpty()
            game.execute(offered).error shouldNotBe null
        }
    }
}
