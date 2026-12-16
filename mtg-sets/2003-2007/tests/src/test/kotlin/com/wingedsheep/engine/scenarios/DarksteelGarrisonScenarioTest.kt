package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.DarksteelGarrison
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Darksteel Garrison (FUT #167) — "Fortified land has indestructible. Whenever fortified land becomes
 * tapped, target creature gets +1/+1 until end of turn. Fortify {3}"
 *
 * The first Fortification whose static grant reaches the land it's attached to, and the first
 * cause-agnostic becomes-tapped trigger through a Fortification: a mana tap and a tap by a spell
 * both fire it.
 */
class DarksteelGarrisonScenarioTest : FunSpec({

    val stoneRain = card("Garrison Test Stone Rain") {
        manaCost = "{R}"; typeLine = "Sorcery"
        spell { effect = Effects.Destroy(target(TargetFilter.Land)) }
    }
    val tapLand = card("Garrison Test Tap") {
        manaCost = "{U}"; typeLine = "Instant"
        spell { effect = Effects.Tap(target(TargetFilter.Land)) }
    }

    val fortifyId = DarksteelGarrison.activatedAbilities.single { it.isFortifyAbility }.id

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(DarksteelGarrison, stoneRain, tapLand))
        initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.fortify(you: EntityId, garrison: EntityId, land: EntityId) {
        giveColorlessMana(you, 3)
        submit(
            ActivateAbility(
                playerId = you, sourceId = garrison, abilityId = fortifyId,
                targets = listOf(ChosenTarget.Permanent(land)), paymentStrategy = PaymentStrategy.FromPool,
            )
        ).error shouldBe null
        bothPass()
        state.getEntity(garrison)!!.get<AttachedToComponent>()?.targetId shouldBe land
    }

    fun GameTestDriver.chooseTargetIfAsked(you: EntityId, creature: EntityId) {
        if (pendingDecision is ChooseTargetsDecision) submitTargetSelection(you, listOf(creature)).error shouldBe null
    }

    test("fortified land has indestructible and survives a destroy effect; an unfortified land doesn't") {
        val d = driver()
        val you = d.player1
        val garrison = d.putPermanentOnBattlefield(you, "Darksteel Garrison")
        val fortified = d.putLandOnBattlefield(you, "Forest")
        val other = d.putLandOnBattlefield(you, "Forest")
        d.fortify(you, garrison, fortified)

        d.state.projectedState.hasKeyword(fortified, Keyword.INDESTRUCTIBLE) shouldBe true
        d.state.projectedState.hasKeyword(other, Keyword.INDESTRUCTIBLE) shouldBe false
        d.state.projectedState.hasKeyword(garrison, Keyword.INDESTRUCTIBLE) shouldBe false

        d.giveMana(you, Color.RED, 1)
        d.castSpell(you, d.putCardInHand(you, stoneRain.name), listOf(fortified)).error shouldBe null
        d.bothPass()
        (fortified in d.getLands(you)) shouldBe true

        d.giveMana(you, Color.RED, 1)
        d.castSpell(you, d.putCardInHand(you, stoneRain.name), listOf(other)).error shouldBe null
        d.bothPass()
        (other in d.getLands(you)) shouldBe false
    }

    test("tapping the fortified land for mana gives target creature +1/+1 until end of turn") {
        val d = driver()
        val you = d.player1
        val garrison = d.putPermanentOnBattlefield(you, "Darksteel Garrison")
        val forest = d.putLandOnBattlefield(you, "Forest")
        val bear = d.putCreatureOnBattlefield(you, "Grizzly Bears")
        d.fortify(you, garrison, forest)

        val manaAbility = d.cardRegistry.requireCard("Forest").activatedAbilities[0].id
        d.submit(ActivateAbility(playerId = you, sourceId = forest, abilityId = manaAbility)).error shouldBe null
        d.chooseTargetIfAsked(you, bear)
        d.stackSize shouldBe 1
        d.bothPass()

        d.state.projectedState.getPower(bear) shouldBe 3
        d.state.projectedState.getToughness(bear) shouldBe 3
    }

    test("a tap that isn't for mana triggers it too; tapping an unfortified land doesn't") {
        val d = driver()
        val you = d.player1
        val garrison = d.putPermanentOnBattlefield(you, "Darksteel Garrison")
        val fortified = d.putLandOnBattlefield(you, "Forest")
        val other = d.putLandOnBattlefield(you, "Forest")
        val bear = d.putCreatureOnBattlefield(you, "Grizzly Bears")
        d.fortify(you, garrison, fortified)

        d.giveMana(you, Color.BLUE, 1)
        d.castSpell(you, d.putCardInHand(you, tapLand.name), listOf(other)).error shouldBe null
        d.bothPass()
        d.isTapped(other) shouldBe true
        d.stackSize shouldBe 0

        d.giveMana(you, Color.BLUE, 1)
        d.castSpell(you, d.putCardInHand(you, tapLand.name), listOf(fortified)).error shouldBe null
        d.bothPass()
        d.isTapped(fortified) shouldBe true
        d.chooseTargetIfAsked(you, bear)
        d.stackSize shouldBe 1
        d.bothPass()

        d.state.projectedState.getPower(bear) shouldBe 3
    }
})
