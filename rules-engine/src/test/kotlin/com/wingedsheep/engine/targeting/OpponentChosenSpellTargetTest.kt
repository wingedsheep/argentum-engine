package com.wingedsheep.engine.targeting

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.Concede
import com.wingedsheep.engine.core.FinishFreeCastContinuation
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A **spell** whose target is "of an opponent's choice" (CR 601.7): the opponent picks while the
 * spell is being cast, after the caster's own targets (601.7b) and before anything is paid. With
 * several opponents the caster decides which one picks (601.7a).
 */
class OpponentChosenSpellTargetTest : FunSpec({

    /** Evangelize's shape. */
    val theirs = card("Their Choice Edict") {
        manaCost = "{1}{B}"
        typeLine = "Sorcery"
        spell {
            val creature = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
            effect = Effects.Destroy(creature)
        }
    }

    /** Volcanic Offering's shape: the caster's pick, then an opponent's from the same pool. */
    val offering = card("Two Pickers Offering") {
        manaCost = "{B}"
        typeLine = "Instant"
        spell {
            val mine = target(TargetFilter.Creature)
            val other = target(TargetFilter.Creature, chooser = TargetChooser.Opponent)
            effect = Effects.Tap(mine).then(Effects.Destroy(other))
        }
    }
    val bend = card("Their Choice Bend") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.SpellOrAbilityOnStack.withSingleTarget())
            effect = Effects.ChangeTarget()
        }
    }
    val taxed = card("Taxing Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        staticAbility {
            ability = ModifySpellCost(
                target = SpellCostTarget.OpponentsCastTargeting(GroupFilter.source()),
                modification = CostModification.IncreaseGeneric(2),
            )
        }
    }
    val lifeTaxed = card("Bleeding Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        staticAbility {
            ability = ModifySpellCost(
                target = SpellCostTarget.OpponentsCastTargeting(GroupFilter.source()),
                modification = CostModification.IncreaseLife(3),
            )
        }
    }
    val another = card("Another Pick Offering") {
        manaCost = "{B}"
        typeLine = "Instant"
        spell {
            val mine = target(TargetFilter.Creature)
            val other = target(TargetOther(TargetObject(filter = TargetFilter.Creature, chooser = TargetChooser.Opponent)))
            effect = Effects.Tap(mine).then(Effects.Destroy(other))
        }
    }
    val discoverer = card("Discovering Rock") {
        manaCost = "{3}"
        typeLine = "Artifact"
        triggeredAbility {
            trigger = Triggers.self.enters()
            effect = Effects.Discover(3)
        }
    }
    /** Simian Spirit Guide's mana: auto-pay never spends it, so a cast that could use it opens the mana window. */
    val guide = card("Hand Mana Guide") {
        manaCost = "{2}{R}"
        typeLine = "Creature — Ape Spirit"
        power = 2
        toughness = 2
        activatedAbility {
            cost = Costs.ExileSelf
            effect = Effects.AddMana(Color.RED)
            manaAbility = true
            activateFromZone = Zone.HAND
        }
    }
    val sacrificer = card("Bloody Price") {
        manaCost = "{1}{B}"
        typeLine = "Sorcery"
        additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Destroy(creature)
        }
    }
    val discounter = card("Target Discounter") {
        manaCost = "{1}{W}"
        typeLine = "Artifact"
        staticAbility {
            ability = ModifySpellCost(
                target = SpellCostTarget.YouCast(GameObjectFilter.Any),
                modification = CostModification.ReduceGenericBy(CostReductionSource.ChosenTargets()),
            )
        }
    }
    val slippery = card("Slippery Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        keywords(Keyword.HEXPROOF)
    }
    val cascader = card("Cascading Rock") {
        manaCost = "{3}"
        typeLine = "Artifact"
        keywords(Keyword.CASCADE)
        triggeredAbility {
            trigger = Triggers.self.isCast()
            effect = Effects.Cascade
        }
    }

    class Table(val driver: GameTestDriver, val players: List<EntityId>) {
        val me get() = players[0]
        val left get() = players[1]
        val right get() = players[2]

        fun creature(player: EntityId, name: String = "Grizzly Bears") = driver.putCreatureOnBattlefield(player, name)

        fun edict(mana: Int = 2): EntityId {
            driver.giveMana(me, Color.BLACK, mana)
            return driver.putCardInHand(me, "Their Choice Edict")
        }

        fun offers(card: EntityId) = driver.legalActions(me).filter { (it.action as? CastSpell)?.cardId == card }

        fun pickOpponent(expected: List<String>, index: Int) {
            val choice = driver.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            choice.playerId shouldBe me
            choice.options shouldContainExactly expected
            driver.submitDecision(me, OptionChosenResponse(choice.id, index)).error shouldBe null
        }

        fun question(chooser: EntityId): ChooseTargetsDecision {
            val question = driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
            question.playerId shouldBe chooser
            return question
        }

        fun resolve() {
            var guard = 0
            while (driver.stackSize > 0 && driver.pendingDecision == null && guard++ < 12) {
                driver.passPriority(driver.priorityPlayer!!)
            }
        }

        fun onBattlefield(id: EntityId) = id in driver.state.getBattlefield()
    }

    fun table(seats: Int = 3): Table {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(
            theirs, offering, another, bend, taxed, lifeTaxed, discounter, slippery, cascader, discoverer, guide, sacrificer
        ))
        val players = driver.initMultiplayer(decks = List(seats) { Deck.of("Forest" to 40) }, startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Table(driver, players)
    }

    test("the caster picks an opponent, who picks among their own creatures before the spell is paid for") {
        val t = table()
        val leftBear = t.creature(t.left)
        val rightBear = t.creature(t.right)
        val edict = t.edict()

        withClue("The caster is offered the spell with no target of their own to choose") {
            val offer = t.offers(edict).single()
            offer.requiresTargets shouldBe false
            offer.validTargets.shouldBeNull()
            offer.targetRequirements.shouldBeNull()
        }
        t.driver.castSpell(t.me, edict).error shouldBe null
        t.pickOpponent(listOf("Player 2", "Player 3"), 1)

        val question = t.question(t.right)
        question.legalTargets[0]!! shouldContainExactly listOf(rightBear)
        question.targetRequirements.single().description shouldBe "target creature you control"
        withClue("Not on the stack yet: targets come before payment (CR 601.2c, 601.2h)") {
            t.driver.stackSize shouldBe 0
        }
        t.driver.submitTargetSelection(t.right, listOf(rightBear)).error shouldBe null
        withClue("The caster keeps priority (CR 117.3c)") { t.driver.priorityPlayer shouldBe t.me }
        t.driver.stackSize shouldBe 1
        t.resolve()

        t.onBattlefield(rightBear) shouldBe false
        t.onBattlefield(leftBear) shouldBe true
    }

    test("an opponent with no creature can't be the one to choose, and with none anywhere the spell can't be cast") {
        val t = table()
        val edict = t.edict()
        t.offers(edict).size shouldBe 0
        t.driver.submitExpectFailure(CastSpell(t.me, edict))

        val rightBear = t.creature(t.right)
        t.offers(edict).size shouldBe 1
        t.driver.castSpell(t.me, edict).error shouldBe null
        t.question(t.right).legalTargets[0]!! shouldContainExactly listOf(rightBear)
    }

    test("a creature the caster can't target isn't the opponent's to pick") {
        val t = table(seats = 2)
        t.creature(t.left, "Slippery Bear")
        val edict = t.edict()
        t.offers(edict).size shouldBe 0

        val bear = t.creature(t.left)
        t.driver.castSpell(t.me, edict).error shouldBe null
        t.question(t.left).legalTargets[0]!! shouldContainExactly listOf(bear)
    }

    test("a target that moved to another opponent's control is illegal at resolution") {
        val t = table()
        t.creature(t.left)
        val rightBear = t.creature(t.right)
        t.driver.castSpell(t.me, t.edict()).error shouldBe null
        t.pickOpponent(listOf("Player 2", "Player 3"), 1)
        t.driver.submitTargetSelection(t.right, listOf(rightBear)).error shouldBe null

        t.driver.replaceState(t.driver.state.updateEntity(rightBear) { it.with(ControllerComponent(t.left)) })
        t.resolve()
        t.onBattlefield(rightBear) shouldBe true
    }

    test("changing the target offers only the choosing opponent's other creatures") {
        val t = table()
        t.creature(t.left)
        val rightBear = t.creature(t.right)
        val rightOther = t.creature(t.right, "Centaur Courser")
        t.driver.castSpell(t.me, t.edict()).error shouldBe null
        t.pickOpponent(listOf("Player 2", "Player 3"), 1)
        t.driver.submitTargetSelection(t.right, listOf(rightBear)).error shouldBe null

        val spell = t.driver.putCardInHand(t.me, "Their Choice Bend")
        t.driver.giveMana(t.me, Color.BLUE)
        t.driver.castSpellWithTargets(t.me, spell, listOf(ChosenTarget.Spell(t.driver.getTopOfStack()!!))).error shouldBe null
        t.resolve()
        t.driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldContainExactly listOf(rightOther)
        t.driver.submitCardSelection(t.me, listOf(rightOther)).error shouldBe null
        t.resolve()

        t.onBattlefield(rightBear) shouldBe true
        t.onBattlefield(rightOther) shouldBe false
    }

    test("the caster picks first, and each pick lands on its own target") {
        val t = table(seats = 2)
        val mine = t.creature(t.me)
        val bear = t.creature(t.left)
        val spell = t.driver.putCardInHand(t.me, "Two Pickers Offering")
        t.driver.giveMana(t.me, Color.BLACK)

        val offer = t.offers(spell).single()
        withClue("Only the caster's own target is theirs to choose") {
            offer.targetRequirements.shouldBeNull()
            offer.targetCount shouldBe 1
            offer.validTargets!! shouldContainExactlyInAnyOrder listOf(mine, bear)
        }
        t.driver.castSpell(t.me, spell, listOf(bear)).error shouldBe null
        val question = t.question(t.left)
        question.context.effectHint shouldBe "Player 1 targets Grizzly Bears"
        question.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(mine, bear)
        t.driver.submitTargetSelection(t.left, listOf(mine)).error shouldBe null
        t.resolve()

        t.driver.isTapped(bear) shouldBe true
        t.onBattlefield(bear) shouldBe true
        t.onBattlefield(mine) shouldBe false
    }

    test("a client can't send the opponent's target or name the opponent itself") {
        val t = table()
        val bear = t.creature(t.right)
        val edict = t.edict()
        t.driver.submitExpectFailure(CastSpell(t.me, edict, targets = listOf(ChosenTarget.Permanent(bear)))).error shouldBe
            "This spell's targets aren't chosen by its caster"
        t.driver.submitExpectFailure(
            CastSpell(t.me, edict, targets = listOf(ChosenTarget.Permanent(bear)), opponentTargetChooserId = t.right)
        ).error shouldBe "Internal resume flag cannot be set by a player"
    }

    test("a pick that makes the spell cost more than the caster can pay undoes the cast") {
        val t = table(seats = 2)
        val taxing = t.creature(t.left, "Taxing Bear")
        val edict = t.edict()
        t.driver.castSpell(t.me, edict).error shouldBe null
        t.driver.submitTargetSelection(t.left, listOf(taxing)).error shouldBe null

        withClue("Back to before the spell was proposed (CR 601.2, 734.1)") {
            t.driver.pendingDecision.shouldBeNull()
            t.driver.stackSize shouldBe 0
            t.driver.priorityPlayer shouldBe t.me
            (edict in t.driver.getHand(t.me)) shouldBe true
        }
        t.driver.giveMana(t.me, Color.BLACK, 2)
        t.driver.castSpell(t.me, edict).error shouldBe null
        t.driver.submitTargetSelection(t.left, listOf(taxing)).error shouldBe null
        t.resolve()
        t.onBattlefield(taxing) shouldBe false
    }

    test("a pick that costs life the caster doesn't have undoes the cast") {
        val t = table(seats = 2)
        val bleeding = t.creature(t.left, "Bleeding Bear")
        val edict = t.edict()
        t.driver.setLifeTotal(t.me, 2)
        t.driver.castSpell(t.me, edict).error shouldBe null
        t.driver.submitTargetSelection(t.left, listOf(bleeding)).error shouldBe null
        withClue("Life that isn't there can't be paid (CR 119.4)") {
            t.driver.stackSize shouldBe 0
            t.driver.getLifeTotal(t.me) shouldBe 2
            (edict in t.driver.getHand(t.me)) shouldBe true
        }

        t.driver.setLifeTotal(t.me, 5)
        t.driver.castSpell(t.me, edict).error shouldBe null
        t.driver.submitTargetSelection(t.left, listOf(bleeding)).error shouldBe null
        t.driver.getLifeTotal(t.me) shouldBe 2
        t.driver.stackSize shouldBe 1
    }

    test("lands picked before the opponent's target was known don't stop the caster paying its tax") {
        val t = table(seats = 2)
        val taxing = t.creature(t.left, "Taxing Bear")
        val swamps = List(4) { t.driver.putLandOnBattlefield(t.me, "Swamp") }
        val edict = t.driver.putCardInHand(t.me, "Their Choice Edict")
        t.driver.submit(CastSpell(t.me, edict, paymentStrategy = PaymentStrategy.Explicit(swamps.take(2)))).error shouldBe null
        t.driver.submitTargetSelection(t.left, listOf(taxing)).error shouldBe null
        t.driver.stackSize shouldBe 1
        swamps.count { t.driver.isTapped(it) } shouldBe 4
    }

    test("\"another target\" can't be the one the caster already chose") {
        val t = table(seats = 2)
        val mine = t.creature(t.me)
        val bear = t.creature(t.left)
        val spell = t.driver.putCardInHand(t.me, "Another Pick Offering")
        t.driver.giveMana(t.me, Color.BLACK)
        t.driver.castSpell(t.me, spell, listOf(bear)).error shouldBe null
        t.question(t.left).legalTargets[0]!! shouldContainExactly listOf(mine)
    }

    test("a discount for each target counts the target the opponent will pick") {
        val t = table(seats = 2)
        val bear = t.creature(t.left)
        t.driver.putPermanentOnBattlefield(t.me, "Target Discounter")
        val edict = t.edict(mana = 1)

        t.offers(edict).single().affordable shouldBe true
        t.driver.castSpell(t.me, edict).error shouldBe null
        t.driver.submitTargetSelection(t.left, listOf(bear)).error shouldBe null
        t.resolve()
        t.onBattlefield(bear) shouldBe false
    }

    test("cast for free while an ability resolves, the opponent still picks") {
        val t = table(seats = 2)
        val bear = t.creature(t.left)
        t.driver.putCardOnTopOfLibrary(t.me, "Their Choice Edict")
        val rock = t.driver.putCardInHand(t.me, "Cascading Rock")
        t.driver.giveColorlessMana(t.me, 3)
        t.driver.castSpell(t.me, rock).error shouldBe null
        t.driver.passPriority(t.me)
        t.driver.passPriority(t.left)
        t.driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        t.driver.submitYesNo(t.me, true).error shouldBe null

        t.question(t.left).legalTargets[0]!! shouldContainExactly listOf(bear)
        t.driver.submitTargetSelection(t.left, listOf(bear)).error shouldBe null
        t.resolve()
        t.onBattlefield(bear) shouldBe false
        withClue("The cascade finished and the artifact beneath resolved too") {
            t.driver.findPermanent(t.me, "Cascading Rock") shouldBe rock
        }
    }

    /** Cast [rock], accept its free cast of the edict on top of the library, and have the opponent pick a tax nobody can pay. */
    fun Table.freeCastPricedOut(rock: String): EntityId {
        val taxing = creature(left, "Taxing Bear")
        val edict = driver.putCardOnTopOfLibrary(me, "Their Choice Edict")
        driver.giveColorlessMana(me, 3)
        driver.castSpell(me, driver.putCardInHand(me, rock)).error shouldBe null
        resolve()
        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(me, true).error shouldBe null
        question(left)
        driver.submitTargetSelection(left, listOf(taxing)).error shouldBe null
        resolve()
        driver.findPermanent(me, rock).shouldNotBeNull()
        withClue("No free cast is left on the card") {
            driver.state.mayPlayPermissions.none { edict in it.cardIds } shouldBe true
            driver.state.getEntity(edict)!!.has<PlayWithoutPayingCostComponent>() shouldBe false
        }
        return edict
    }

    test("a cascade cast the opponent's pick prices out goes to the bottom of the library") {
        val t = table(seats = 2)
        val edict = t.freeCastPricedOut("Cascading Rock")
        t.driver.state.getLibrary(t.me).last() shouldBe edict
    }

    test("a cascade cast paid through the mana window stays cast") {
        val t = table(seats = 2)
        val taxing = t.creature(t.left, "Taxing Bear")
        val edict = t.driver.putCardOnTopOfLibrary(t.me, "Their Choice Edict")
        t.driver.putCardInHand(t.me, "Hand Mana Guide")
        t.driver.giveColorlessMana(t.me, 3)
        t.driver.castSpell(t.me, t.driver.putCardInHand(t.me, "Cascading Rock")).error shouldBe null
        t.resolve()
        t.driver.submitYesNo(t.me, true).error shouldBe null
        t.driver.submitTargetSelection(t.left, listOf(taxing)).error shouldBe null

        val window = t.driver.pendingDecision.shouldBeInstanceOf<SelectManaSourcesDecision>()
        t.driver.giveColorlessMana(t.me, 2)
        t.driver.submitDecision(t.me, ManaSourcesSelectedResponse(window.id)).error shouldBe null
        (edict in t.driver.state.stack) shouldBe true
        withClue("Nothing is left to settle once the edict has resolved") {
            t.driver.state.continuationStack.none { it is FinishFreeCastContinuation } shouldBe true
        }
        t.resolve()
        t.onBattlefield(taxing) shouldBe false
        (edict in t.driver.getGraveyard(t.me)) shouldBe true
    }

    test("a cascade cast whose life tax can't be paid is undone after its additional cost was chosen") {
        val t = table(seats = 2)
        val fodder = t.creature(t.me)
        val other = t.creature(t.me, "Centaur Courser")
        val bleeding = t.creature(t.left, "Bleeding Bear")
        val spell = t.driver.putCardOnTopOfLibrary(t.me, "Bloody Price")
        t.driver.setLifeTotal(t.me, 2)
        t.driver.giveColorlessMana(t.me, 3)
        t.driver.castSpell(t.me, t.driver.putCardInHand(t.me, "Cascading Rock")).error shouldBe null
        t.resolve()
        t.driver.submitYesNo(t.me, true).error shouldBe null
        t.driver.submitTargetSelection(t.me, listOf(bleeding)).error shouldBe null
        t.driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        t.driver.submitCardSelection(t.me, listOf(fodder)).error shouldBe null

        t.driver.pendingDecision.shouldBeNull()
        t.driver.getLifeTotal(t.me) shouldBe 2
        listOf(fodder, other, bleeding).all(t::onBattlefield) shouldBe true
        t.driver.state.getLibrary(t.me).last() shouldBe spell
    }

    test("when the choosing opponent leaves, the cascaded card is bottomed without its free cast") {
        val t = table()
        t.creature(t.left)
        val edict = t.driver.putCardOnTopOfLibrary(t.me, "Their Choice Edict")
        t.driver.giveColorlessMana(t.me, 3)
        t.driver.castSpell(t.me, t.driver.putCardInHand(t.me, "Cascading Rock")).error shouldBe null
        t.resolve()
        t.driver.submitYesNo(t.me, true).error shouldBe null
        t.question(t.left)
        t.driver.submitSuccess(Concede(t.left))

        t.driver.state.getLibrary(t.me).last() shouldBe edict
        t.driver.state.mayPlayPermissions.none { edict in it.cardIds } shouldBe true
    }

    test("a discover cast the opponent's pick prices out goes to hand") {
        val t = table(seats = 2)
        val edict = t.freeCastPricedOut("Discovering Rock")
        (edict in t.driver.getHand(t.me)) shouldBe true
    }
})
