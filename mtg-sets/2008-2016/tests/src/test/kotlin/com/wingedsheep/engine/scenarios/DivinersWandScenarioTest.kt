package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lgn.cards.FugitiveWizard
import com.wingedsheep.mtg.sets.definitions.mor.cards.DivinersWand
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Diviner's Wand (MOR #142) — "Equipped creature has "Whenever you draw a card, this creature gets
 * +1/+1 and gains flying until end of turn" and "{4}: Draw a card." / Whenever a Wizard creature
 * enters, you may attach this Equipment to it. / Equip {3}"
 *
 * Pins the granted draw trigger: it pumps the host on its controller's draws (including the one the
 * granted {4} ability makes), the pump ends at end of turn, an opponent's draws don't fire it, and on
 * an opponent's Wizard "you" is that opponent — only they can activate the {4} and their draw pumps it.
 */
class DivinersWandScenarioTest : FunSpec({

    fun grantedDrawAbilityId() =
        DivinersWand.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability.id

    fun newGame(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(DivinersWand, FugitiveWizard))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (pendingDecision == null && stackSize > 0 && guard++ < 20) {
            passPriority(state.priorityPlayerId!!)
        }
    }

    /** [caster] casts Fugitive Wizard (1/1 Human Wizard) and the Wand's controller [wandOwner] attaches the Wand. */
    fun GameTestDriver.castWizardAndAttach(caster: EntityId, wandOwner: EntityId, wand: EntityId): EntityId {
        val wizard = putCardInHand(caster, "Fugitive Wizard")
        giveMana(caster, Color.BLUE, 1)
        castSpell(caster, wizard).error shouldBe null
        resolveStack()
        pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe wandOwner
        submitYesNo(wandOwner, true)
        resolveStack()
        state.getEntity(wand)?.get<AttachedToComponent>()?.targetId shouldBe wizard
        return wizard
    }

    test("the granted {4} draws a card and that draw pumps the host +1/+1 with flying until end of turn") {
        val driver = newGame()
        val me = driver.player1
        val opponent = driver.player2
        val wand = driver.putPermanentOnBattlefield(me, "Diviner's Wand")
        val wizard = driver.castWizardAndAttach(me, me, wand)

        withClue("Equipped but nothing drawn yet: still a 1/1 without flying") {
            driver.state.projectedState.getPower(wizard) shouldBe 1
            driver.state.projectedState.hasKeyword(wizard, Keyword.FLYING) shouldBe false
        }

        val handBefore = driver.getHandSize(me)
        driver.giveColorlessMana(me, 4)
        driver.submit(
            ActivateAbility(playerId = me, sourceId = wizard, abilityId = grantedDrawAbilityId())
        ).outcome shouldBe Outcome.Done
        driver.resolveStack()

        withClue("{4}: Draw a card drew for the Wizard's controller, and the draw trigger pumped it") {
            driver.getHandSize(me) shouldBe handBefore + 1
            driver.state.projectedState.getPower(wizard) shouldBe 2
            driver.state.projectedState.getToughness(wizard) shouldBe 2
            driver.state.projectedState.hasKeyword(wizard, Keyword.FLYING) shouldBe true
        }

        // Into the opponent's turn: the pump wears off, and the opponent's draw-step draw doesn't fire it.
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)
        withClue("The pump ended at end of turn, and the opponent's draw didn't trigger the Wand") {
            driver.state.projectedState.getPower(wizard) shouldBe 1
            driver.state.projectedState.getToughness(wizard) shouldBe 1
            driver.state.projectedState.hasKeyword(wizard, Keyword.FLYING) shouldBe false
        }
    }

    test("on an opponent's Wizard, only that opponent can use the {4}, and their draw pumps it") {
        val driver = newGame()
        val me = driver.player1
        val opponent = driver.player2
        val wand = driver.putPermanentOnBattlefield(me, "Diviner's Wand")
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, opponent)

        val wizard = driver.castWizardAndAttach(opponent, me, wand)
        driver.getController(wand) shouldBe me

        val handBefore = driver.getHandSize(opponent)
        driver.giveColorlessMana(opponent, 4)
        driver.submit(
            ActivateAbility(playerId = opponent, sourceId = wizard, abilityId = grantedDrawAbilityId())
        ).outcome shouldBe Outcome.Done
        driver.resolveStack()

        withClue("\"You\" in the granted abilities is the Wizard's controller: the opponent draws and it pumps") {
            driver.getHandSize(opponent) shouldBe handBefore + 1
            driver.state.projectedState.getPower(wizard) shouldBe 2
            driver.state.projectedState.hasKeyword(wizard, Keyword.FLYING) shouldBe true
        }

        withClue("The Wand's controller can't activate an ability granted to a creature they don't control") {
            driver.giveColorlessMana(me, 4)
            driver.submit(
                ActivateAbility(playerId = me, sourceId = wizard, abilityId = grantedDrawAbilityId())
            ).outcome shouldNotBe Outcome.Done
        }
    }
})
