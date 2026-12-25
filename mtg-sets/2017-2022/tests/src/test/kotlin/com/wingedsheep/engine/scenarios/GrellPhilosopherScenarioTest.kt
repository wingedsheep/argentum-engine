package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.clb.cards.GrellPhilosopher
import com.wingedsheep.mtg.sets.definitions.mrd.cards.PyriteSpellbomb
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class GrellPhilosopherScenarioTest : FunSpec({
    val horror = card("Test red Horror") {
        manaCost = "{R}"
        typeLine = "Creature — Horror"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Mana("{R}")
            effect = Effects.GainLife(1)
        }
    }
    val filter = card("Test hybrid filter") {
        manaCost = "{1}"
        typeLine = "Artifact"
        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{R/G}"), Costs.Tap)
            manaAbility = true
            effect = Effects.AddMana(Color.WHITE)
        }
        activatedAbility {
            cost = Costs.Mana("{C}")
            effect = Effects.GainLife(1)
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(GrellPhilosopher, PyriteSpellbomb, horror, filter))
        initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.castGrell(donor: EntityId): EntityId {
        val grell = putCardInHand(player1, GrellPhilosopher.name)
        giveMana(player1, Color.BLUE, 3)
        castSpell(player1, grell).error shouldBe null
        bothPass()
        submitTargetSelection(player1, listOf(donor)).error shouldBe null
        bothPass()
        return grell
    }

    test("only the copied Spellbomb ability takes blue, and it sacrifices the Horror") {
        val d = driver()
        val me = d.player1
        val other = d.putCreatureOnBattlefield(me, horror.name)
        val bear = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val bomb = d.putPermanentOnBattlefield(d.player2, PyriteSpellbomb.name)
        val grell = d.castGrell(bomb)
        d.state.grantedActivatedAbilities.map { it.entityId }.toSet() shouldBe setOf(grell, other)
        val damage = d.state.grantedActivatedAbilities.single {
            it.entityId == other && it.ability.targetRequirements.isNotEmpty()
        }.ability.id
        val activation = ActivateAbility(me, other, damage, targets = listOf(ChosenTarget.Player(d.player2)))
        d.giveMana(me, Color.GREEN)
        d.submit(activation).error shouldNotBe null
        d.giveMana(me, Color.BLUE)
        d.submit(ActivateAbility(me, other, horror.activatedAbilities.single().id)).error shouldNotBe null
        d.legalActions(me).any {
            val action = it.action
            action is ActivateAbility && action.sourceId == other && action.abilityId == damage && it.affordable
        } shouldBe true
        d.submit(activation).error shouldBe null
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 18
        (other in d.getGraveyard(me)) shouldBe true
        (bear in d.getCreatures(me)) shouldBe true
        (bomb in d.getPermanents(d.player2)) shouldBe true
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.state.grantedActivatedAbilities.none { it.entityId == grell } shouldBe true
    }

    test("an Island pays a copied hybrid mana ability but cannot supply colorless") {
        val d = driver()
        val grell = d.castGrell(d.putPermanentOnBattlefield(d.player2, filter.name))
        d.removeSummoningSickness(grell)
        val island = d.putLandOnBattlefield(d.player1, "Island")
        val abilities = d.state.grantedActivatedAbilities.filter { it.entityId == grell }.map { it.ability }
        val mana = abilities.single { it.isManaAbility }
        val life = abilities.single { !it.isManaAbility }
        d.submit(ActivateAbility(d.player1, grell, life.id)).error shouldNotBe null
        d.legalActions(d.player1).any {
            val action = it.action
            action is ActivateAbility && action.sourceId == grell && action.abilityId == mana.id && it.affordable
        } shouldBe true
        d.submit(ActivateAbility(d.player1, grell, mana.id)).error shouldBe null
        d.isTapped(island) shouldBe true
        d.isTapped(grell) shouldBe true
        d.state.getEntity(d.player1)?.get<ManaPoolComponent>()?.white shouldBe 1
    }

    test("a new controller keeps the copied ability but cannot use the original controller's permission") {
        val d = driver()
        val grell = d.castGrell(d.putPermanentOnBattlefield(d.player2, PyriteSpellbomb.name))
        val damage = d.state.grantedActivatedAbilities.single { it.ability.targetRequirements.isNotEmpty() }.ability.id
        d.addComponent(grell, ControllerComponent(d.player2))
        d.passPriority(d.player1)
        val activation = ActivateAbility(d.player2, grell, damage, targets = listOf(ChosenTarget.Player(d.player1)))
        d.giveMana(d.player2, Color.BLUE)
        d.submit(activation).error shouldNotBe null
        d.giveMana(d.player2, Color.RED)
        d.submit(activation).error shouldBe null
    }
})
