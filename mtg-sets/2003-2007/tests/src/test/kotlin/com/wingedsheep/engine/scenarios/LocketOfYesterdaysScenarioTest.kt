package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.mechanics.mana.CostCalculator
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.core.ManaCost
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Locket of Yesterdays (TSP #258) — {1} Artifact.
 *
 * "Spells you cast cost {1} less to cast for each card with the same name as that spell in your
 *  graveyard."
 *
 * `CostReductionSource.CardsInGraveyardSharingNameWithSpell` — the count is a function of the
 * spell being priced. The tests pin the card's rulings: only generic mana is reduced, the spell
 * never counts itself even when cast from the graveyard (it is on the stack as its cost is
 * determined, CR 601.2a / 601.2f), and "same name" is CR 201.2a — one name in common, so a split
 * card in the graveyard counts toward a spell cast as either half.
 */
class LocketOfYesterdaysScenarioTest : ScenarioTestBase() {

    init {
        context("Locket of Yesterdays — {1} less per same-named card in your graveyard") {

            fun board(vararg graveyard: String, opponentGraveyard: List<String> = emptyList()): ScenarioBuilder {
                var b = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Locket of Yesterdays")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                graveyard.forEach { b = b.withCardInGraveyard(1, it) }
                opponentGraveyard.forEach { b = b.withCardInGraveyard(2, it) }
                repeat(3) { b = b.withCardInLibrary(1, "Island").withCardInLibrary(2, "Island") }
                return b
            }

            fun calculator() = CostCalculator(cardRegistry, predicateEvaluator = services.predicateEvaluator)

            fun cost(game: TestGame, spellName: String): ManaCost =
                calculator().calculateEffectiveCost(game.state, cardRegistry.requireCard(spellName), game.player1Id)

            test("two same-named cards in your graveyard make the spell {2} cheaper — cast for {U}") {
                val game = board("Divination", "Divination")
                    .withCardInHand(1, "Divination")
                    .withLandsOnBattlefield(1, "Island", 1)
                    .build()
                val divination = game.findCardsInHand(1, "Divination").single()

                val cast = game.execute(CastSpell(game.player1Id, divination, emptyList()))
                withClue("Divination {2}{U} with two Divinations in the graveyard costs {U}: ${cast.error}") {
                    cast.error shouldBe null
                }
                game.resolveStack()
                game.handSize(1) shouldBe 2
            }

            test("without enough same-named cards, the full cost is still owed") {
                val game = board("Divination")
                    .withCardInHand(1, "Divination")
                    .withLandsOnBattlefield(1, "Island", 1)
                    .build()
                val divination = game.findCardsInHand(1, "Divination").single()

                val cast = game.execute(CastSpell(game.player1Id, divination, emptyList()))
                withClue("one Divination in the graveyard leaves {1}{U}, and one Island can't pay it") {
                    cast.error shouldNotBe null
                }
            }

            test("cards with other names, and cards in an opponent's graveyard, don't count") {
                val game = board("Grizzly Bears", "Think Twice", opponentGraveyard = listOf("Divination")).build()
                withClue("Divination keeps its {2}") { cost(game, "Divination").genericAmount shouldBe 2 }
            }

            test("colored mana is never reduced — the generic part floors at {0}") {
                val game = board("Divination", "Divination", "Divination", "Divination").build()
                val priced = cost(game, "Divination")
                priced.genericAmount shouldBe 0
                priced.toString() shouldBe "{U}"
            }

            test("a spell cast from the graveyard doesn't count itself (flashback)") {
                val game = board("Think Twice", "Think Twice").build()
                val (casting, _) = game.findCardsInGraveyard(1, "Think Twice")
                val flashback = calculator().calculateEffectiveCost(
                    game.state,
                    cardRegistry.requireCard("Think Twice"),
                    game.player1Id,
                    fromZone = Zone.GRAVEYARD,
                    baseCost = ManaCost.parse("{2}{U}"),
                    spellId = casting,
                )
                withClue("flashback {2}{U}: only the *other* Think Twice reduces it, to {1}{U}") {
                    flashback.genericAmount shouldBe 1
                }
            }

            test("a split card in the graveyard shares a name with a spell cast as either half") {
                val game = board("Toil // Trouble").build()
                val toilTrouble = cardRegistry.requireCard("Toil // Trouble")
                listOf("Toil", "Trouble").forEach { half ->
                    val face = toilTrouble.cardFaces.single { it.name == half }
                    val priced = calculator().calculateFaceCastCost(game.state, toilTrouble, face, game.player1Id)
                    withClue("$half {2}{B/R} with Toil // Trouble in the graveyard costs one less") {
                        priced.genericAmount shouldBe 1
                    }
                }
            }

            test("an opponent's spells are not reduced") {
                val game = board(opponentGraveyard = listOf("Divination", "Divination")).build()
                val priced = calculator().calculateEffectiveCost(
                    game.state, cardRegistry.requireCard("Divination"), game.player2Id,
                )
                priced.genericAmount shouldBe 2
            }
        }
    }
}
