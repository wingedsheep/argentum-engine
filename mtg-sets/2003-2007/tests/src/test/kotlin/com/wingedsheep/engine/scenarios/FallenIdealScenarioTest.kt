package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.FallenIdeal
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Fallen Ideal (TSP #109) — {2}{B} Enchantment — Aura.
 *
 *   Enchanted creature has flying and "Sacrifice a creature: This creature gets +2/+1 until end of turn."
 *   When this Aura is put into a graveyard from the battlefield, return it to its owner's hand.
 *
 * The ability is the creature's, so its controller activates it, and the creature may be its own
 * sacrifice.
 */
class FallenIdealScenarioTest : ScenarioTestBase() {

    private val sacrificeAbility = FallenIdeal.staticAbilities
        .filterIsInstance<GrantActivatedAbility>()
        .single()
        .ability.id

    private fun activate(player: EntityId, source: EntityId, sacrificed: EntityId) = ActivateAbility(
        playerId = player,
        sourceId = source,
        abilityId = sacrificeAbility,
        costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(sacrificed)),
    )

    init {
        test("sacrificing another creature gives the flying enchanted creature +2/+1") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(1, "Fallen Ideal", "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.hasKeyword(giant, Keyword.FLYING) shouldBe true

            game.execute(activate(game.player1Id, giant, bears)).error shouldBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.resolveStack()

            game.state.projectedState.getPower(giant) shouldBe 5
            game.state.projectedState.getToughness(giant) shouldBe 4
            game.isOnBattlefield("Fallen Ideal") shouldBe true
        }

        test("sacrificing the enchanted creature to itself returns the Aura to hand") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(1, "Fallen Ideal", "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!

            game.execute(activate(game.player1Id, giant, giant)).error shouldBe null
            val results = game.resolveStack()

            withClue("the +2/+1 ability resolves harmlessly without its source") {
                results.mapNotNull { it.error } shouldBe emptyList()
                game.state.stack.size shouldBe 0
            }
            game.isInGraveyard(1, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Fallen Ideal") shouldBe false
            game.isInHand(1, "Fallen Ideal") shouldBe true
        }

        test("on an opponent's creature only that opponent can activate, and the Aura returns to its owner") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Fallen Ideal", "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            withClue("the Aura's controller doesn't control the ability") {
                game.execute(activate(game.player1Id, giant, bears)).error shouldNotBe null
            }
            game.passPriority().error shouldBe null

            withClue("the creature's controller can't sacrifice a creature they don't control") {
                game.execute(activate(game.player2Id, giant, bears)).error shouldNotBe null
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe true

            game.execute(activate(game.player2Id, giant, giant)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInHand(2, "Fallen Ideal") shouldBe false
            game.isInHand(1, "Fallen Ideal") shouldBe true
        }
    }
}
