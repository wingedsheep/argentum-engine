package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.DuergarAssailant
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Duergar Assailant (EVE #136) — {R/W} Creature — Dwarf Soldier 1/1.
 *
 *   Sacrifice this creature: It deals 1 damage to target attacking or blocking creature.
 */
class DuergarAssailantScenarioTest : ScenarioTestBase() {

    private val abilityId = DuergarAssailant.activatedAbilities.first().id

    init {
        test("sacrifices itself to deal 1 damage to a blocker, and can't target a creature out of combat") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Duergar Assailant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val assailant = game.findPermanent("Duergar Assailant")!!
            val lions = game.findPermanent("Savannah Lions")!!
            val elves = game.findPermanent("Llanowar Elves")!!
            fun sacrificeAt(target: com.wingedsheep.sdk.model.EntityId) = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = assailant,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(target)),
                )
            )

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Savannah Lions" to listOf("Grizzly Bears"))).error shouldBe null
            game.passPriority() // the defender passes; the attacker gets priority in the same step

            withClue("Llanowar Elves is neither attacking nor blocking") {
                sacrificeAt(elves).error shouldNotBe null
                game.isOnBattlefield("Duergar Assailant") shouldBe true
            }

            sacrificeAt(lions).error shouldBe null
            game.isInGraveyard(1, "Duergar Assailant") shouldBe true
            game.resolveStack()

            game.isInGraveyard(2, "Savannah Lions") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }
    }
}
