package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Lord of Shatterskull Pass (ROE #156) — {3}{R} 3/3, Level up {1}{R}.
 * LEVEL 1-5 — 6/6. LEVEL 6+ — 6/6, "Whenever this creature attacks, it deals 6 damage to each
 * creature defending player controls."
 *
 * The level 6 attack trigger is granted by the striation, so it must fire only from level 6 on, and
 * its "defending player" must resolve to the attacked player — the Lord's own creatures are spared.
 */
class LordOfShatterskullPassScenarioTest : ScenarioTestBase() {

    private fun TestGame.addLevels(id: EntityId, n: Int) {
        state = state.updateEntity(id) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.LEVEL, n))
        }
    }

    private fun TestGame.pt(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }

    /** The Lord at [levels] level counters, in its controller's declare attackers step. */
    private fun board(levels: Int): TestGame {
        val game = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Lord of Shatterskull Pass", summoningSickness = false)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Craw Wurm")
            .withCardOnBattlefield(2, "Hill Giant")
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain")
            .withActivePlayer(1)
            .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            .build()
        val lord = game.findPermanent("Lord of Shatterskull Pass").shouldNotBeNull()
        if (levels > 0) game.addLevels(lord, levels)
        return game
    }

    init {
        test("power and toughness follow the level striations") {
            val game = board(levels = 0)
            val lord = game.findPermanent("Lord of Shatterskull Pass")!!
            game.pt(lord) shouldBe (3 to 3)
            game.addLevels(lord, 1)
            game.pt(lord) shouldBe (6 to 6)
            game.addLevels(lord, 5)
            game.pt(lord) shouldBe (6 to 6)
        }

        test("level 6: attacking deals 6 damage to each creature the defending player controls") {
            val game = board(levels = 6)

            game.declareAttackers(mapOf("Lord of Shatterskull Pass" to 2)).error shouldBe null
            game.resolveStack()

            withClue("the defending player's creatures are destroyed by the 6 damage") {
                game.isInGraveyard(2, "Craw Wurm") shouldBe true
                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }
            withClue("the attacking player's own creatures are not hit") {
                game.findPermanent("Grizzly Bears").shouldNotBeNull()
                game.findPermanent("Lord of Shatterskull Pass").shouldNotBeNull()
            }
            game.getLifeTotal(2) shouldBe 20
        }

        test("level 5: attacking does not trigger") {
            val game = board(levels = 5)

            game.declareAttackers(mapOf("Lord of Shatterskull Pass" to 2)).error shouldBe null
            game.resolveStack()

            game.findPermanent("Craw Wurm").shouldNotBeNull()
            game.findPermanent("Hill Giant").shouldNotBeNull()
        }
    }
}
