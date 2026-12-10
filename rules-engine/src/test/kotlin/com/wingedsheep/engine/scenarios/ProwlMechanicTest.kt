package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.player.ProwlDamageTypesThisTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Prowl (CR 702.76a): "You may pay [cost] rather than pay this spell's mana cost if a player was
 * dealt combat damage this turn by a source that, at the time it dealt that damage, was under your
 * control and had any of this spell's creature types." It follows the ordinary alternative-cost
 * rules (601.2b, 601.2f–h), and its linked "if its prowl cost was paid" riders read
 * `Conditions.ProwlCostWasPaid`.
 */
class ProwlMechanicTest : FunSpec({

    val rogue = card("Prowl Test Rogue") {
        manaCost = "{1}"
        typeLine = "Creature — Human Rogue"
        power = 2
        toughness = 2
    }
    val zeroPowerRogue = card("Prowl Test Harmless Rogue") {
        manaCost = "{1}"
        typeLine = "Creature — Human Rogue"
        power = 0
        toughness = 2
    }
    val goblin = card("Prowl Test Goblin Warrior") {
        manaCost = "{1}"
        typeLine = "Creature — Goblin Warrior"
        power = 2
        toughness = 2
    }
    val shapeshifter = card("Prowl Test Shapeshifter") {
        manaCost = "{1}"
        typeLine = "Creature — Shapeshifter"
        power = 1
        toughness = 1
        keywords(Keyword.CHANGELING)
    }

    // Maskwood Nexus's static: creature cards you own outside the battlefield are every creature type.
    val nexus = card("Prowl Test Nexus") {
        manaCost = "{4}"
        typeLine = "Artifact"
        staticAbility {
            ability = com.wingedsheep.sdk.scripting.IsAllCreatureTypes(
                filter = com.wingedsheep.sdk.scripting.filters.unified.GroupFilter.AllCreaturesYouControl,
                includeControlledSpells = true,
                includeOwnedCardsOutsideBattlefield = true
            )
        }
    }

    // A Faerie Rogue whose enters trigger reads the rider: gain 3 life if the prowl cost was paid.
    val prowlCreature = card("Prowl Test Faerie") {
        manaCost = "{3}{U}"
        typeLine = "Creature — Faerie Rogue"
        power = 3
        toughness = 1
        keywordAbility(KeywordAbility.prowl("{U}"))
        triggeredAbility {
            trigger = Triggers.self.enters()
            interveningIf = Conditions.ProwlCostWasPaid
            effect = Effects.GainLife(3)
        }
    }

    // A Kindred Rogue sorcery whose own resolving rider reads the condition off the spell.
    val prowlSorcery = card("Prowl Test Theft") {
        manaCost = "{2}{B}{B}"
        typeLine = "Kindred Sorcery — Rogue"
        keywordAbility(KeywordAbility.prowl("{B}"))
        spell {
            effect = Effects.GainLife(1) then
                Effects.If(Conditions.ProwlCostWasPaid, then = Effects.GainLife(10))
        }
    }

    fun createDriver(): GameTestDriver = GameTestDriver().apply {
        registerCards(
            TestCards.all + listOf(nexus, rogue, zeroPowerRogue, goblin, shapeshifter, prowlCreature, prowlSorcery)
        )
    }

    fun prowlCast(player: EntityId, cardId: EntityId) =
        CastSpell(
            playerId = player,
            cardId = cardId,
            useAlternativeCost = true,
            alternativeCostType = AlternativeCostType.PROWL,
            paymentStrategy = PaymentStrategy.FromPool,
        )

    fun GameTestDriver.prowlOffer(player: EntityId, cardId: EntityId) =
        legalActions(player).firstOrNull { it.actionType == "CastWithProwl" && (it.action as? CastSpell)?.cardId == cardId }

    /** Attack the opponent with [attackerName] unblocked and move on to the postcombat main phase. */
    fun GameTestDriver.attackUnblockedWith(player: EntityId, attackerName: String): EntityId {
        val attacker = putCreatureOnBattlefield(player, attackerName)
        removeSummoningSickness(attacker)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player, listOf(attacker), getOpponent(player))
        bothPass()
        declareNoBlockers(getOpponent(player))
        bothPass()
        passPriorityUntil(Step.POSTCOMBAT_MAIN)
        return attacker
    }

    fun startedDriver(): Pair<GameTestDriver, EntityId> {
        val driver = createDriver()
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to driver.activePlayer!!
    }

    test("prowl is neither offered nor accepted before any combat damage this turn") {
        val (driver, player) = startedDriver()
        val cardId = driver.putCardInHand(player, "Prowl Test Faerie")
        driver.giveMana(player, Color.BLUE, 1)

        driver.prowlOffer(player, cardId) shouldBe null
        driver.submitExpectFailure(prowlCast(player, cardId))
        driver.findPermanent(player, "Prowl Test Faerie") shouldBe null
    }

    test("after a Rogue deals combat damage to a player, the Faerie Rogue is cast for its prowl cost and its rider fires") {
        val (driver, player) = startedDriver()
        driver.attackUnblockedWith(player, "Prowl Test Rogue")
        driver.getLifeTotal(driver.getOpponent(player)) shouldBe 18
        val cardId = driver.putCardInHand(player, "Prowl Test Faerie")
        driver.giveMana(player, Color.BLUE, 1)

        val offer = driver.prowlOffer(player, cardId)
        offer shouldNotBe null
        offer!!.affordable shouldBe true
        offer.manaCostString shouldBe "{U}"

        driver.submit(prowlCast(player, cardId)).outcome shouldBe Outcome.Done
        driver.bothPass() // creature resolves
        driver.bothPass() // enters trigger resolves
        val permanent = driver.findPermanent(player, "Prowl Test Faerie")!!
        withClue("the permanent carries the prowl flag for its linked riders") {
            driver.state.getEntity(permanent)!!.get<CastChoicesComponent>()?.chosen?.containsKey(ChoiceSlot.PROWL_CAST) shouldBe true
        }
        driver.getLifeTotal(player) shouldBe 23
    }

    test("a Kindred Rogue sorcery prowls off a Rogue's damage and its own rider reads the prowl cost as it resolves") {
        val (driver, player) = startedDriver()
        driver.attackUnblockedWith(player, "Prowl Test Rogue")
        val cardId = driver.putCardInHand(player, "Prowl Test Theft")
        driver.giveMana(player, Color.BLACK, 1)

        driver.prowlOffer(player, cardId) shouldNotBe null
        driver.submit(prowlCast(player, cardId)).outcome shouldBe Outcome.Done
        driver.bothPass()
        driver.getLifeTotal(player) shouldBe 31
    }

    test("the normal cast of a prowl card doesn't count as paying its prowl cost, even when prowl was available") {
        val (driver, player) = startedDriver()
        driver.attackUnblockedWith(player, "Prowl Test Rogue")
        val cardId = driver.putCardInHand(player, "Prowl Test Faerie")
        driver.giveMana(player, Color.BLUE, 4)

        driver.submit(CastSpell(player, cardId, paymentStrategy = PaymentStrategy.FromPool)).outcome shouldBe Outcome.Done
        driver.bothPass()
        val permanent = driver.findPermanent(player, "Prowl Test Faerie")!!
        (driver.state.getEntity(permanent)!!.get<CastChoicesComponent>()?.chosen?.containsKey(ChoiceSlot.PROWL_CAST) == true) shouldBe false
        driver.assertStackSize(0, "no rider trigger without the prowl cost")
        driver.getLifeTotal(player) shouldBe 20
    }

    test("combat damage by a creature sharing none of the spell's creature types doesn't enable prowl") {
        val (driver, player) = startedDriver()
        driver.attackUnblockedWith(player, "Prowl Test Goblin Warrior")
        driver.getLifeTotal(driver.getOpponent(player)) shouldBe 18
        val cardId = driver.putCardInHand(player, "Prowl Test Faerie")
        driver.giveMana(player, Color.BLUE, 1)

        driver.prowlOffer(player, cardId) shouldBe null
        driver.submitExpectFailure(prowlCast(player, cardId))
    }

    test("a Rogue that attacks unblocked but deals no damage doesn't enable prowl") {
        val (driver, player) = startedDriver()
        driver.attackUnblockedWith(player, "Prowl Test Harmless Rogue")
        val cardId = driver.putCardInHand(player, "Prowl Test Faerie")
        driver.giveMana(player, Color.BLUE, 1)

        driver.prowlOffer(player, cardId) shouldBe null
    }

    test("a changeling source has every creature type when it deals the damage, so it enables any prowl spell") {
        val (driver, player) = startedDriver()
        driver.attackUnblockedWith(player, "Prowl Test Shapeshifter")
        val faerie = driver.putCardInHand(player, "Prowl Test Faerie")
        val theft = driver.putCardInHand(player, "Prowl Test Theft")

        driver.prowlOffer(player, faerie) shouldNotBe null
        driver.prowlOffer(player, theft) shouldNotBe null
    }

    test("a cross-zone 'every creature type' grant on the card in hand counts as the spell's creature types") {
        val (driver, player) = startedDriver()
        driver.putPermanentOnBattlefield(player, "Prowl Test Nexus")
        driver.attackUnblockedWith(player, "Prowl Test Goblin Warrior")
        val cardId = driver.putCardInHand(player, "Prowl Test Faerie")
        driver.giveMana(player, Color.BLUE, 1)

        driver.prowlOffer(player, cardId) shouldNotBe null
        driver.submit(prowlCast(player, cardId)).outcome shouldBe Outcome.Done
    }

    test("the source counts as it was when it dealt the damage, even after it leaves the battlefield") {
        val (driver, player) = startedDriver()
        val attacker = driver.attackUnblockedWith(player, "Prowl Test Rogue")
        driver.moveToGraveyard(attacker)
        val cardId = driver.putCardInHand(player, "Prowl Test Faerie")
        driver.giveMana(player, Color.BLUE, 1)

        driver.prowlOffer(player, cardId) shouldNotBe null
    }

    test("the damage is recorded only for the source's controller, and forgotten at end of turn") {
        val (driver, player) = startedDriver()
        val opponent = driver.getOpponent(player)
        driver.attackUnblockedWith(player, "Prowl Test Rogue")
        withClue("the attacker's controller can prowl; the damaged player can't") {
            driver.state.getEntity(player)!!.get<ProwlDamageTypesThisTurnComponent>()?.creatureTypes shouldBe setOf("Human", "Rogue")
            driver.state.getEntity(opponent)!!.get<ProwlDamageTypesThisTurnComponent>() shouldBe null
        }

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, activePlayer = opponent)
        driver.state.getEntity(player)!!.get<ProwlDamageTypesThisTurnComponent>() shouldBe null
    }
})
