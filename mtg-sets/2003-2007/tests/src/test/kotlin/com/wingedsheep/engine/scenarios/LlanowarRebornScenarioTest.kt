package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Llanowar Reborn (FUT #171) — "This land enters tapped. {T}: Add {G}. Graft 1."
 *
 * Graft 1 (CR 702.58a) on a land: it enters with a +1/+1 counter, and whenever another creature
 * enters — anyone's — if it still has a +1/+1 counter, you may move one onto that creature. The
 * counter-presence check is an intervening "if", so an empty land doesn't trigger at all.
 */
class LlanowarRebornScenarioTest : ScenarioTestBase() {

    init {
        fun plusOne(game: TestGame, id: EntityId): Int =
            game.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

        /** Seed the graft counter on a land placed directly onto the battlefield. */
        fun addPlusOne(game: TestGame, id: EntityId, count: Int) {
            game.state = game.state.updateEntity(id) { container ->
                val existing = container.get<CountersComponent>() ?: CountersComponent()
                container.with(existing.withAdded(CounterType.PLUS_ONE_PLUS_ONE, count))
            }
        }

        context("Llanowar Reborn") {

            test("enters tapped with one +1/+1 counter") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardInHand(1, "Llanowar Reborn")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val inHand = game.findCardsInHand(1, "Llanowar Reborn").single()
                game.execute(PlayLand(game.player1Id, inHand)).error shouldBe null
                game.resolveStack()

                val land = game.findPermanent("Llanowar Reborn")!!
                withClue("enters tapped") {
                    game.state.getEntity(land)?.has<TappedComponent>() shouldBe true
                }
                withClue("graft 1: enters with a +1/+1 counter") {
                    plusOne(game, land) shouldBe 1
                }
            }

            test("moves its counter onto your creature, then stops triggering once empty") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Llanowar Reborn")
                    .withLandsOnBattlefield(1, "Forest", 4)
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardInHand(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val land = game.findPermanent("Llanowar Reborn")!!
                addPlusOne(game, land, 1)

                game.castSpell(1, "Grizzly Bears").error shouldBe null
                game.resolveStack()

                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(true).error shouldBe null
                game.resolveStack()

                val firstBears = game.findPermanent("Grizzly Bears")!!
                withClue("the counter moved from the land onto the Bears") {
                    plusOne(game, land) shouldBe 0
                    plusOne(game, firstBears) shouldBe 1
                }

                game.castSpell(1, "Grizzly Bears").error shouldBe null
                game.resolveStack()

                withClue("no +1/+1 counter left: the intervening 'if' stops the trigger") {
                    game.getPendingDecision() shouldBe null
                    game.state.stack.size shouldBe 0
                    game.findAllPermanents("Grizzly Bears").sumOf { plusOne(game, it) } shouldBe 1
                }
            }

            test("triggers on an opponent's creature too, and declining keeps the counter") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Llanowar Reborn")
                    .withLandsOnBattlefield(2, "Forest", 2)
                    .withCardInHand(2, "Grizzly Bears")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val land = game.findPermanent("Llanowar Reborn")!!
                addPlusOne(game, land, 1)

                game.castSpell(2, "Grizzly Bears").error shouldBe null
                game.resolveStack()

                game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
                game.answerYesNo(false).error shouldBe null
                game.resolveStack()

                val bears = game.findPermanent("Grizzly Bears")!!
                withClue("declined: the counter stays on the land") {
                    plusOne(game, land) shouldBe 1
                    plusOne(game, bears) shouldBe 0
                }
            }
        }
    }
}
