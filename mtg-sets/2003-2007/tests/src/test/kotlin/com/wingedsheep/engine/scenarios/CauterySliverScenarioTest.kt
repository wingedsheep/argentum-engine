package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Scenario tests for Cautery Sliver (PLC #154) — {R}{W} Creature — Sliver 2/2.
 *
 * "All Slivers have '{1}, Sacrifice this permanent: This permanent deals 1 damage to any target.'
 *  All Slivers have '{1}, Sacrifice this permanent: Prevent the next 1 damage that would be dealt to
 *  target player, planeswalker, or Sliver creature this turn.'"
 */
class CauterySliverScenarioTest : ScenarioTestBase() {

    private val granted by lazy {
        cardRegistry.getCard("Cautery Sliver")!!.staticAbilities
            .filterIsInstance<GrantActivatedAbility>().map { it.ability.id }
    }
    private val damageAbility get() = granted[0]
    private val preventAbility get() = granted[1]

    private fun board() = scenario().withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Cautery Sliver")
        .withCardOnBattlefield(1, "Heart Sliver")
        .withCardOnBattlefield(2, "Metallic Sliver")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardOnBattlefield(2, "Jace Beleren")
        .withCardInHand(1, "Shock")
        .withLandsOnBattlefield(1, "Mountain", 3)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.activate(sliver: String, prevent: Boolean, target: ChosenTarget): ExecutionResult =
        execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent(sliver)!!,
                abilityId = if (prevent) preventAbility else damageAbility,
                targets = listOf(target)
            )
        )

    private fun TestGame.permanent(name: String) = ChosenTarget.Permanent(findPermanent(name)!!)

    init {
        test("the damage can target any creature, the prevention only Sliver creatures") {
            val game = board()
            val heart = game.findPermanent("Heart Sliver")!!
            val giant = game.findPermanent("Hill Giant")!!
            val shared = listOf(
                game.player1Id, game.player2Id,
                game.findPermanent("Metallic Sliver")!!, game.findPermanent("Jace Beleren")!!
            )
            fun targetsOf(prevent: Boolean) = game.getLegalActions(1).single {
                val action = it.action as? ActivateAbility
                val wanted = if (prevent) preventAbility else damageAbility
                action != null && action.sourceId == heart && action.abilityId == wanted
            }.validTargets!!

            targetsOf(prevent = false) shouldContainAll shared + giant
            targetsOf(prevent = true) shouldContainAll shared
            targetsOf(prevent = true) shouldNotContain giant

            withClue("a hand-built activation on a non-Sliver creature is rejected too") {
                game.activate("Heart Sliver", prevent = true, game.permanent("Hill Giant")).error shouldNotBe null
                game.isOnBattlefield("Heart Sliver") shouldBe true
            }
        }

        test("the prevention shields a Sliver from the damage Cautery Sliver deals by sacrificing itself") {
            val game = board()
            game.activate("Heart Sliver", prevent = true, game.permanent("Metallic Sliver")).error shouldBe null
            game.isInGraveyard(1, "Heart Sliver") shouldBe true
            game.isInGraveyard(1, "Cautery Sliver") shouldBe false
            game.resolveStack()

            game.activate("Cautery Sliver", prevent = false, game.permanent("Metallic Sliver")).error shouldBe null
            game.isInGraveyard(1, "Cautery Sliver") shouldBe true
            game.resolveStack()

            game.isOnBattlefield("Metallic Sliver") shouldBe true
            (game.state.getEntity(game.findPermanent("Metallic Sliver")!!)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
        }

        test("the damage is dealt after the Sliver with the ability was sacrificed") {
            val game = board()
            game.activate("Cautery Sliver", prevent = false, game.permanent("Metallic Sliver")).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Metallic Sliver") shouldBe true
        }

        test("on a player only the next 1 damage is prevented") {
            val game = board()
            game.activate("Heart Sliver", prevent = true, ChosenTarget.Player(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Shock", 2).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 19
        }

        test("a planeswalker can be shielded") {
            val game = board()
            val jace = game.findPermanent("Jace Beleren")!!
            fun loyalty() = game.state.getEntity(jace)!!.get<CountersComponent>()!!.getCount(CounterType.LOYALTY)
            val before = loyalty()
            game.activate("Heart Sliver", prevent = true, ChosenTarget.Permanent(jace)).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Shock", jace).error shouldBe null
            game.resolveStack()
            loyalty() shouldBe before - 1
        }
    }
}
