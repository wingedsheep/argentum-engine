package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ChameleonBlur
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Chameleon Blur (TSP #192) — "Prevent all damage that creatures would deal to players this turn."
 *
 * Both players are shielded, from creature permanents only: a spell, damage to a creature, and a
 * creature *card* acting from a graveyard all get through; a creature sacrificed to pay for its own
 * ability is judged as it last existed.
 */
class ChameleonBlurScenarioTest : FunSpec({

    // "Sacrifice this creature: It deals 3 damage to any target."
    val martyr = card("Test Martyr") {
        manaCost = "{R}"
        typeLine = "Creature — Goblin"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.SacrificeSelf
            val any = target(Targets.Any)
            effect = Effects.DealDamage(3, any)
        }
    }

    // A creature card whose ability works from the graveyard, where it is no creature permanent.
    val ghoul = card("Test Ghoul") {
        manaCost = "{B}"
        typeLine = "Creature — Zombie"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Mana("{B}")
            activateFromZone = Zone.GRAVEYARD
            val any = target(Targets.Any)
            effect = Effects.DealDamage(2, any)
        }
    }

    fun blurred(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ChameleonBlur, martyr, ghoul))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castBlur() {
        giveMana(player1, Color.GREEN, 4)
        castSpell(player1, putCardInHand(player1, "Chameleon Blur")).outcome shouldBe Outcome.Done
        bothPass()
    }

    fun GameTestDriver.activate(player: EntityId, source: EntityId, ability: com.wingedsheep.sdk.scripting.AbilityId, target: ChosenTarget) {
        submit(ActivateAbility(playerId = player, sourceId = source, abilityId = ability, targets = listOf(target)))
            .outcome shouldBe Outcome.Done
        bothPass()
    }

    test("combat damage to a player is prevented, combat damage to a creature isn't") {
        val d = blurred()
        val opp = d.getOpponent(d.player1)
        val unblocked = d.putCreatureOnBattlefield(d.player1, "Centaur Courser").also(d::removeSummoningSickness)
        val blocked = d.putCreatureOnBattlefield(d.player1, "Centaur Courser").also(d::removeSummoningSickness)
        val blocker = d.putCreatureOnBattlefield(opp, "Force of Nature")
        d.castBlur()

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(unblocked, blocked), opp).outcome shouldBe Outcome.Done
        d.bothPass()
        d.declareBlockers(opp, mapOf(blocker to listOf(blocked))).outcome shouldBe Outcome.Done
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        d.assertLifeTotal(opp, 20)
        d.state.getEntity(blocker)?.get<DamageComponent>()?.amount shouldBe 3
    }

    test("a creature that left the battlefield to pay for its ability is still a creature source") {
        val d = blurred()
        val opp = d.getOpponent(d.player1)
        val source = d.putCreatureOnBattlefield(d.player1, "Test Martyr")
        d.castBlur()

        d.activate(d.player1, source, martyr.activatedAbilities[0].id, ChosenTarget.Player(opp))
        d.assertLifeTotal(opp, 20)
    }

    test("the caster is shielded too, and the shield ends with the turn") {
        val d = blurred()
        val opp = d.getOpponent(d.player1)
        val first = d.putCreatureOnBattlefield(opp, "Test Martyr")
        val second = d.putCreatureOnBattlefield(opp, "Test Martyr")
        d.castBlur()

        d.passPriority(d.player1)
        d.activate(opp, first, martyr.activatedAbilities[0].id, ChosenTarget.Player(d.player1))
        d.assertLifeTotal(d.player1, 20)

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, activePlayer = opp)
        d.activate(opp, second, martyr.activatedAbilities[0].id, ChosenTarget.Player(d.player1))
        d.assertLifeTotal(d.player1, 17)
    }

    test("a spell and a creature card in a graveyard are not creatures") {
        val d = blurred()
        val opp = d.getOpponent(d.player1)
        val inGraveyard = d.putCardInGraveyard(d.player1, "Test Ghoul")
        d.castBlur()

        d.giveMana(d.player1, Color.RED, 1)
        d.castSpellWithTargets(d.player1, d.putCardInHand(d.player1, "Lightning Bolt"), listOf(ChosenTarget.Player(opp)))
        d.bothPass()
        withClue("Lightning Bolt") { d.assertLifeTotal(opp, 17) }

        d.giveMana(d.player1, Color.BLACK, 1)
        d.activate(d.player1, inGraveyard, ghoul.activatedAbilities[0].id, ChosenTarget.Player(opp))
        withClue("the graveyard ability") { d.assertLifeTotal(opp, 15) }
    }
})
