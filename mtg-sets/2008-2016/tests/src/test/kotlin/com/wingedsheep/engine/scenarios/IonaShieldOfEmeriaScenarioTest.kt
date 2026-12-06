package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.chosenColor
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.lea.cards.GrizzlyBears
import com.wingedsheep.mtg.sets.definitions.lea.cards.LightningBolt
import com.wingedsheep.mtg.sets.definitions.rav.cards.LightningHelix
import com.wingedsheep.mtg.sets.definitions.zen.cards.IonaShieldOfEmeria
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Iona, Shield of Emeria (ZEN #13) — "As Iona enters, choose a color. Your opponents can't cast
 * spells of the chosen color."
 *
 * First card to scope [com.wingedsheep.sdk.scripting.PlayersCantCastSpells] by the source's
 * as-enters chosen color, so this pins that the cast check reads the color off Iona: a spell of
 * that color (including a multicolored one) is locked for opponents, other colors and Iona's
 * controller are not.
 */
class IonaShieldOfEmeriaScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(IonaShieldOfEmeria)
        cardRegistry.register(LightningBolt)
        cardRegistry.register(LightningHelix)
        cardRegistry.register(GrizzlyBears)

        test("the color is chosen as Iona enters, and opponents can't cast spells of it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Iona, Shield of Emeria")
                .withLandsOnBattlefield(1, "Plains", 9)
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Iona, Shield of Emeria").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision()
            withClue("Iona asks for a color as it enters") {
                (decision is ChooseColorDecision) shouldBe true
            }
            game.submitDecision(ColorChosenResponse(decision!!.id, Color.RED))

            val iona = game.findPermanent("Iona, Shield of Emeria")!!
            game.state.getEntity(iona)?.chosenColor() shouldBe Color.RED

            game.passPriority()
            withClue("the opponent can't cast a red spell") {
                game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldNotBe null
            }
        }

        test("a multicolored spell including the chosen color is locked; other colors are not") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Iona, Shield of Emeria")
                .withCardInHand(2, "Lightning Helix")
                .withCardInHand(2, "Grizzly Bears")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withLandsOnBattlefield(2, "Plains", 1)
                .withLandsOnBattlefield(2, "Forest", 2)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val iona = game.findPermanent("Iona, Shield of Emeria")!!
            game.state = game.state.updateEntity(iona) {
                it.withCastChoice(ChoiceSlot.COLOR, ChoiceValue.ColorChoice(Color.RED))
            }

            withClue("Lightning Helix is red and white, so it shares the chosen color") {
                game.castSpellTargetingPlayer(2, "Lightning Helix", 1).error shouldNotBe null
            }
            withClue("a green spell can still be cast") {
                game.castSpell(2, "Grizzly Bears").error shouldBe null
            }
        }

        test("Iona's controller can still cast spells of the chosen color") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Iona, Shield of Emeria")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val iona = game.findPermanent("Iona, Shield of Emeria")!!
            game.state = game.state.updateEntity(iona) {
                it.withCastChoice(ChoiceSlot.COLOR, ChoiceValue.ColorChoice(Color.RED))
            }

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
        }
    }
}
