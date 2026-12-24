package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.clb.cards.ZevlorElturelExile
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ZevlorElturelExileScenarioTest : FunSpec({
    test("an opponent-only spell is copied once for the other opponent") {
        val curse = card("Test Zevlor Curse") {
            typeLine = "Sorcery"
            manaCost = "{1}"
            spell {
                val opponent = target(Targets.Opponent)
                effect = Effects.LoseLife(2, opponent)
            }
        }
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ZevlorElturelExile, curse))
        val players = d.initMultiplayer(List(3) { Deck.of("Island" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        val opponents = players.filter { it != me }
        val zevlor = d.putCreatureOnBattlefield(me, ZevlorElturelExile.name)
        val before = players.associateWith { d.getLifeTotal(it) }
        fun resolveOne() = repeat(3) { d.passPriority(d.state.priorityPlayerId!!) }
        d.giveColorlessMana(me, 2)
        d.submit(ActivateAbility(me, zevlor, ZevlorElturelExile.script.activatedAbilities.single().id)).error shouldBe null
        resolveOne()
        d.giveColorlessMana(me, 1)
        d.castSpell(me, d.putCardInHand(me, curse.name), listOf(opponents.first())).error shouldBe null
        d.state.stack.size shouldBe 2
        resolveOne()
        d.state.stack.size shouldBe 2
        resolveOne()
        resolveOne()
        opponents.forEach { d.getLifeTotal(it) shouldBe before.getValue(it) - 2 }
        d.getLifeTotal(me) shouldBe before.getValue(me)
    }
})
