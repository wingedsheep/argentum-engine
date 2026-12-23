package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TorrentOfLavaScenarioTest : FunSpec({
    test("the granted prevention ability saves one creature and disappears with the spell") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val bears = d.putCreatureOnBattlefield(b, "Grizzly Bears")
        d.removeSummoningSickness(bears)
        d.putCreatureOnBattlefield(a, "Grizzly Bears")
        val spell = d.putCardInHand(a, "Torrent of Lava")
        d.giveMana(a, Color.RED, 4)
        d.castXSpell(a, spell, 2).outcome shouldBe Outcome.Done
        d.passPriority(a)
        val permissions = d.services.castPermissionUtils
        val tap = permissions.getStaticGrantedActivatedAbilities(bears, d.state).single()
        d.submit(ActivateAbility(b, bears, tap.id)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.bothPass()
        d.findPermanent(a, "Grizzly Bears") shouldBe null
        d.findPermanent(b, "Grizzly Bears") shouldBe bears
        permissions.getStaticGrantedActivatedAbilities(bears, d.state).size shouldBe 0
    }
})
