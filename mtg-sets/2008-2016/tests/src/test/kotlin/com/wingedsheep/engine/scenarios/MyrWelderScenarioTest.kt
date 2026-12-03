package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mbs.cards.MyrWelder
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Myr Welder — {3} Artifact Creature — Myr (MBS #118).
 *
 * "Imprint — {T}: Exile target artifact card from a graveyard.
 *  This creature has all activated abilities of all cards exiled with it."
 *
 * The welded card's abilities are activated with Myr Welder as their source (its {T} taps the
 * Welder), mana abilities included, and only artifact cards can be welded.
 */
class MyrWelderScenarioTest : FunSpec({

    val lamp = card("Welder Test Lamp") {
        manaCost = "{2}"
        typeLine = "Artifact"
        oracleText = "{T}: You gain 2 life."
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.GainLife(2)
        }
    }
    val lampAbilityId = lamp.activatedAbilities[0].id

    val talisman = card("Welder Test Talisman") {
        manaCost = "{1}"
        typeLine = "Artifact"
        oracleText = "{T}: Add {G}."
        activatedAbility {
            cost = Costs.Tap
            manaAbility = true
            effect = Effects.AddMana(Color.GREEN)
        }
    }
    val talismanAbilityId = talisman.activatedAbilities[0].id

    val weldAbilityId = MyrWelder.activatedAbilities[0].id

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(MyrWelder, lamp, talisman))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun resolveStack(driver: GameTestDriver) {
        var guard = 0
        while (driver.state.stack.isNotEmpty() && driver.state.pendingDecision == null && guard++ < 20) {
            driver.bothPass()
        }
    }

    fun weld(driver: GameTestDriver, you: EntityId, welder: EntityId, card: EntityId, owner: EntityId) {
        driver.submitSuccess(
            ActivateAbility(
                playerId = you,
                sourceId = welder,
                abilityId = weldAbilityId,
                targets = listOf(ChosenTarget.Card(card, owner, Zone.GRAVEYARD)),
            )
        )
        resolveStack(driver)
        driver.untapPermanent(welder)
    }

    test("welding an artifact from an opponent's graveyard lends its ability, and its {T} taps the Welder") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        val welder = driver.putPermanentOnBattlefield(you, "Myr Welder")
        driver.removeSummoningSickness(welder)
        val lampCard = driver.putCardInGraveyard(opponent, "Welder Test Lamp")

        // Nothing welded yet: the Welder has no borrowed ability.
        driver.submitExpectFailure(ActivateAbility(playerId = you, sourceId = welder, abilityId = lampAbilityId))

        weld(driver, you, welder, lampCard, opponent)
        driver.state.getZone(opponent, Zone.EXILE).contains(lampCard) shouldBe true

        val lifeBefore = driver.getLifeTotal(you)
        driver.submitSuccess(ActivateAbility(playerId = you, sourceId = welder, abilityId = lampAbilityId))
        resolveStack(driver)

        driver.getLifeTotal(you) shouldBe lifeBefore + 2
        driver.state.getEntity(welder)?.has<TappedComponent>() shouldBe true
    }

    test("a welded mana ability is a mana ability of the Welder") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val welder = driver.putPermanentOnBattlefield(you, "Myr Welder")
        driver.removeSummoningSickness(welder)
        val talismanCard = driver.putCardInGraveyard(you, "Welder Test Talisman")

        weld(driver, you, welder, talismanCard, you)

        driver.submitSuccess(ActivateAbility(playerId = you, sourceId = welder, abilityId = talismanAbilityId))
        driver.state.getEntity(you)?.get<ManaPoolComponent>()!!.getAmount(Color.GREEN) shouldBe 1
    }

    test("a nonartifact card in a graveyard can't be welded") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val welder = driver.putPermanentOnBattlefield(you, "Myr Welder")
        driver.removeSummoningSickness(welder)
        val forest = driver.putCardInGraveyard(you, "Forest")

        driver.submitExpectFailure(
            ActivateAbility(
                playerId = you,
                sourceId = welder,
                abilityId = weldAbilityId,
                targets = listOf(ChosenTarget.Card(forest, you, Zone.GRAVEYARD)),
            )
        )
    }
})
