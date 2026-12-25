package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.khc.cards.SerpentsSoulJar
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SerpentsSoulJarScenarioTest : FunSpec({
    test("an Elf goes to linked exile and can be cast after paying two life") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Plains" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val p = d.activePlayer!!
        val jar = d.putPermanentOnBattlefield(p, "Serpent's Soul-Jar")
        val elf = d.putCreatureOnBattlefield(p, "Llanowar Elves")
        d.giveMana(p, Color.RED)
        d.castSpell(p, d.putCardInHand(p, "Lightning Bolt"), listOf(elf)).error shouldBe null
        d.bothPass()
        d.bothPass()
        (elf in d.getExile(p)) shouldBe true
        d.giveMana(p, Color.GREEN)
        d.submitExpectFailure(CastSpell(p, elf))
        d.submitSuccess(ActivateAbility(p, jar, SerpentsSoulJar.activatedAbilities.single().id))
        d.bothPass()
        d.getLifeTotal(p) shouldBe 18
        d.submitSuccess(CastSpell(p, elf))
        d.bothPass()
        (elf in d.getCreatures(p)) shouldBe true
    }
})
