package com.wingedsheep.engine.mechanics.stack

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetCreatureOrPlaneswalker
import com.wingedsheep.sdk.scripting.targets.TargetCreatureOrPlayer
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetPermanentOrPlayer
import com.wingedsheep.sdk.scripting.targets.TargetPlayerOrPlaneswalker
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.targets.TargetSpellOrPermanent
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * CR 608.2b for targets on the stack, and for every kind of target requirement: a target is
 * re-checked against its requirement's own filter at resolution, not only for still being where it
 * was. An ability's source that has left is read through its last-known information meanwhile.
 */
class ResolutionStackTargetFilterTest : FunSpec({

    // An artifact that can animate itself; its {T} ability gains life.
    val gem = card("Recheck Test Gem") {
        manaCost = "{1}"
        typeLine = "Artifact"
        oracleText = "{1}: This artifact becomes a 2/2 creature until end of turn.\n{T}: You gain 3 life."
        activatedAbility {
            cost = Costs.Mana("{1}")
            effect = Effects.BecomeCreature(EffectTarget.Self, power = 2, toughness = 2)
        }
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.GainLife(3)
        }
    }

    val hush = card("Recheck Test Hush") {
        manaCost = "{U}"
        typeLine = "Instant"
        oracleText = "Counter target activated ability from a creature source."
        spell {
            target(TargetFilter.ActivatedAbilityOnStack.abilitySourceMatches(GameObjectFilter.Creature))
            effect = Effects.CounterAbility()
        }
    }

    val protect = card("Recheck Test Protect") {
        manaCost = "{U}"
        typeLine = "Instant"
        oracleText = "Counter target spell that targets a creature."
        spell {
            target(TargetFilter.SpellOnStack.targetsMatching(GameObjectFilter.Creature))
            effect = Effects.CounterSpell()
        }
    }

    fun setup(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(gem, hush, protect))
        initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.stillLegal(requirement: TargetRequirement, target: ChosenTarget): Boolean =
        ResolutionTargetValidator(PredicateEvaluator(cardRegistry)).validateTargets(
            state = state,
            targets = listOf(target),
            controllerId = activePlayer!!,
            targetRequirements = listOf(requirement),
            targetingSourceType = TargetingSourceType.TRIGGERED_ABILITY,
        ) == listOf(target)

    fun GameTestDriver.activateGem(me: EntityId, id: EntityId, index: Int) = submitSuccess(
        ActivateAbility(me, id, cardRegistry.requireCard("Recheck Test Gem").activatedAbilities[index].id)
    )

    fun GameTestDriver.leaveFor(id: EntityId, zone: Zone) = replaceState(zones.moveToZone(state, id, zone).state)

    /** The active player's Lightning Bolt is on the stack, aimed at their Grizzly Bears; returns both. */
    fun GameTestDriver.boltCreature(me: EntityId): Pair<EntityId, EntityId> {
        val bears = putCreatureOnBattlefield(me, "Grizzly Bears")
        val bolt = putCardInHand(me, "Lightning Bolt")
        giveMana(me, Color.RED)
        castSpellWithTargets(me, bolt, listOf(ChosenTarget.Permanent(bears)))
        return getTopOfStack()!! to bears
    }

    test("a spell that stopped matching \"that targets a creature\" isn't countered") {
        for (leaves in listOf(false, true)) {
            val d = setup()
            val me = d.activePlayer!!
            val (bolt, bears) = d.boltCreature(me)
            val counter = d.putCardInHand(me, "Recheck Test Protect")
            d.giveMana(me, Color.BLUE)
            d.castSpellWithTargets(me, counter, listOf(ChosenTarget.Spell(bolt)))
            if (leaves) d.leaveFor(bears, Zone.HAND)
            d.bothPass()

            withClue("creature left in response: $leaves") { (bolt in d.state.stack) shouldBe leaves }
        }
    }

    test("\"target spell or permanent\" re-checks the half the target belongs to") {
        val d = setup()
        val me = d.activePlayer!!
        val (bolt, bears) = d.boltCreature(me)
        val red = GameObjectFilter.Any.withColor(Color.RED)
        fun requirement(spell: GameObjectFilter?, permanent: GameObjectFilter?) =
            TargetSpellOrPermanent(spellFilter = spell, permanentFilter = permanent)

        d.stillLegal(requirement(red, GameObjectFilter.Artifact), ChosenTarget.Spell(bolt)) shouldBe true
        d.stillLegal(requirement(GameObjectFilter.Artifact, red), ChosenTarget.Spell(bolt)) shouldBe false
        d.stillLegal(requirement(red, GameObjectFilter.Creature), ChosenTarget.Permanent(bears)) shouldBe true
        d.stillLegal(requirement(null, red), ChosenTarget.Permanent(bears)) shouldBe false
        d.stillLegal(requirement(null, null), ChosenTarget.Permanent(bears)) shouldBe true
    }

    test("a permanent is re-checked under every kind of requirement that can name one") {
        val d = setup()
        val me = d.activePlayer!!
        val gemId = d.putPermanentOnBattlefield(me, "Recheck Test Gem")
        val target = ChosenTarget.Permanent(gemId)
        val requirements = listOf(
            TargetOther(TargetObject(filter = TargetFilter.Creature)),
            TargetCreatureOrPlayer(),
            TargetCreatureOrPlaneswalker(),
            TargetPermanentOrPlayer(permanentFilter = TargetFilter.Creature),
        )
        fun verdicts() = requirements.map { d.stillLegal(it, target) }

        verdicts() shouldBe requirements.map { false }
        d.stillLegal(TargetPlayerOrPlaneswalker(), target) shouldBe false

        d.giveColorlessMana(me, 1)
        d.activateGem(me, gemId, 0)
        d.bothPass()
        verdicts() shouldBe requirements.map { true }
    }

    test("an ability's source that left is judged as it last existed, at targeting and at resolution") {
        for (leavesFirst in listOf(false, true)) {
            val d = setup()
            val me = d.activePlayer!!
            val gemId = d.putPermanentOnBattlefield(me, "Recheck Test Gem")
            d.removeSummoningSickness(gemId)
            d.giveColorlessMana(me, 1)
            d.activateGem(me, gemId, 0)
            d.bothPass()
            d.activateGem(me, gemId, 1)
            val ability = d.getTopOfStack()!!
            val hushId = d.putCardInHand(me, "Recheck Test Hush")
            d.giveMana(me, Color.BLUE)

            if (leavesFirst) d.leaveFor(gemId, Zone.GRAVEYARD)
            d.castSpellWithTargets(me, hushId, listOf(ChosenTarget.Spell(ability))).error shouldBe null
            if (!leavesFirst) d.leaveFor(gemId, Zone.GRAVEYARD)
            d.bothPass()

            withClue("the animated artifact was a creature source; left before targeting: $leavesFirst") {
                (ability in d.state.stack) shouldBe false
                d.getLifeTotal(me) shouldBe 20
            }
        }
    }
})
