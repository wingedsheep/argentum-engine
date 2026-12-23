package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.shouldBe

class PatronOfTheNezumiScenarioTest : ScenarioTestBase() {
    init {
        test("offering subtracts both black symbols and permits combat timing") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Relentless Rats")
                .withCardInHand(1, "Patron of the Nezumi")
                .withLandsOnBattlefield(1, "Forest", 4)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.castSpellWithEmerge(1, "Patron of the Nezumi", "Relentless Rats").error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Relentless Rats") shouldBe true
            game.isOnBattlefield("Patron of the Nezumi") shouldBe true
        }

        test("offering from the command zone includes commander tax during combat") {
            val game = scenario().withPlayers()
                .withFormat(Format.Commander())
                .withCardOnBattlefield(1, "Relentless Rats")
                .withCardInCommandZone(1, "Patron of the Nezumi")
                .withLandsOnBattlefield(1, "Forest", 6)
                .inPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                .build()
            val patron = game.state.getZone(game.player1Id, Zone.COMMAND).single()
            game.state = game.state.updateEntity(patron) {
                it.with(CommanderComponent(game.player1Id, castsFromCommandZone = 1))
            }
            val rat = game.findPermanent("Relentless Rats")!!
            val offering = game.getLegalActions(1).single {
                val cast = it.action as? CastSpell
                cast != null && cast.cardId == patron && cast.alternativeCostType == AlternativeCostType.EMERGE
            }
            offering.additionalCostInfo!!.costAfterSacrifice[rat] shouldBe "{6}"
            val cast = (offering.action as CastSpell).copy(
                additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = listOf(rat)),
            )
            game.execute(cast).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Relentless Rats") shouldBe true
            game.isOnBattlefield("Patron of the Nezumi") shouldBe true
            game.state.getEntity(patron)!!.get<CommanderComponent>()!!.castsFromCommandZone shouldBe 2
        }
    }
}
