package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Exile X target creature cards from your graveyard. For each creature card exiled this way,
 * create a 2/2 black Zombie creature token" (Midnight Ritual): a pipeline that gathers its chosen
 * targets from our own graveyard and exiles them only to count them. The exile is the price of the
 * tokens — the single-card exile from our own graveyard (Patchwork Crawler) on every slot — so the
 * slot reads [TargetPolarity.HARMFUL] instead of unread, and the AI casts the ritual on its own
 * creature cards.
 */
class OwnGraveyardExileFuelAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("the creature cards exiled from our own graveyard read as the price, not unread") {
            val spell = cardRegistry.getCard("Midnight Ritual")!!.script
            intents.effectTargetPolarities(spell.spellEffect!!, spell.targetRequirements) shouldBe
                listOf(TargetPolarity.HARMFUL)
        }

        test("the AI exiles its own creature cards for a Zombie each") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Midnight Ritual")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Hill Giant")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = AIPlayer.create(cardRegistry, game.player1Id).chooseAction(game.state).shouldBeInstanceOf<CastSpell>()
            game.state.getEntity(cast.cardId)?.get<CardComponent>()?.name shouldBe "Midnight Ritual"
            withClue("X = 2: both creature cards in our graveyard become Zombies") {
                cast.xValue shouldBe 2
                cast.targets.map { (it as ChosenTarget.Card).cardId }.toSet() shouldBe
                    game.state.getGraveyard(game.player1Id).toSet()
            }
            withClue("the cast it chose is legal") { game.execute(cast).error shouldBe null }
        }
    }
}
