package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Karplusan Strider — {3}{G} Creature — Yeti 3/4 (CSP #112).
 *
 * "This creature can't be the target of blue or black spells."
 *
 * Unlike Fiendslayer Paladin's lock, this one isn't limited to opponents: its controller's own blue
 * or black spells can't target it either. Abilities from blue sources and spells of other colours
 * may still target it.
 */
class KarplusanStriderScenarioTest : ScenarioTestBase() {

    private fun TestGame.targetsOffered(player: Int, spell: String): List<EntityId> {
        return getLegalActions(player).firstOrNull { it.description.contains(spell) }?.let { action ->
            action.targetRequirements?.firstOrNull()?.validTargets ?: action.validTargets.orEmpty()
        }.orEmpty()
    }

    init {
        test("an opponent's black spell can't target it") {
            val game = scenario()
                .withPlayers("Strider", "Opponent")
                .withCardOnBattlefield(1, "Karplusan Strider")
                .withCardInHand(2, "Doom Blade")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val strider = game.findPermanent("Karplusan Strider")!!

            game.targetsOffered(2, "Doom Blade") shouldNotContain strider
            game.castSpell(2, "Doom Blade", strider).error shouldNotBe null
            game.isOnBattlefield("Karplusan Strider") shouldBe true
        }

        test("its controller's own blue spell can't target it either") {
            val game = scenario()
                .withPlayers("Strider", "Opponent")
                .withCardOnBattlefield(1, "Karplusan Strider")
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val strider = game.findPermanent("Karplusan Strider")!!

            withClue("the lock binds every player's blue spells, not just the opponents'") {
                game.targetsOffered(1, "Unsummon") shouldNotContain strider
            }
            game.castSpell(1, "Unsummon", strider).error shouldNotBe null
            game.isOnBattlefield("Karplusan Strider") shouldBe true
        }

        test("a spell of another colour may target it") {
            val game = scenario()
                .withPlayers("Strider", "Opponent")
                .withCardOnBattlefield(1, "Karplusan Strider")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val strider = game.findPermanent("Karplusan Strider")!!

            game.targetsOffered(1, "Giant Growth") shouldContain strider
            game.castSpell(1, "Giant Growth", strider).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(strider) shouldBe 6
        }

        test("an ability from a blue source may target it") {
            val game = scenario()
                .withPlayers("Strider", "Opponent")
                .withCardOnBattlefield(1, "Karplusan Strider")
                .withCardOnBattlefield(2, "Prodigal Sorcerer")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val strider = game.findPermanent("Karplusan Strider")!!
            val sorcerer = game.findPermanent("Prodigal Sorcerer")!!
            val abilityId = cardRegistry.getCard("Prodigal Sorcerer")!!.script.activatedAbilities[0].id

            game.execute(
                ActivateAbility(
                    playerId = game.player2Id,
                    sourceId = sorcerer,
                    abilityId = abilityId,
                    targets = listOf(entityIdToChosenTarget(game.state, strider))
                )
            ).error shouldBe null
            game.resolveStack()
            game.state.getEntity(strider)?.get<DamageComponent>().shouldNotBeNull().amount shouldBe 1
        }
    }
}
