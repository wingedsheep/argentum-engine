package com.wingedsheep.rules.costs

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/**
 * What the engine asks when an ability is activated without saying how to pay for it, and what else an
 * ability's own text can say about being activated.
 */
class ActivationChoicesTest : RulesTest({
    val bear = creature(2, 2)

    /** Activates the only ability of an artifact with [cost], which gains you X life or, without X, 1. */
    fun Game.uses(cost: AbilityCost, mana: String = "", ability: ActivatedAbilityBuilder.() -> Unit = { effect = Effects.GainLife(DynamicAmounts.xValue()) }) {
        val source = you.controls(artifact { activatedAbility { this.cost = cost; ability() } })
        you.addMana(mana)
        you.activates(source)
    }
    val oneLife: ActivatedAbilityBuilder.() -> Unit = { effect = gainLife() }

    section("X is asked for") {
        fact("and then what to tap for it") {
            val bears = List(3) { you.controls(bear) }
            uses(Costs.TapXPermanents())
            chooseNumber(2)
            choose(bears[0], bears[2])
            resolve()
            (you.life to bears.map { it.isTapped }) shouldBe (22 to listOf(true, false, true))
        }
        fact("when it is mana, and what it buys is exiled from the graveyard") {
            val cards = List(3) { you.hasInGraveyard(bear) }
            uses(Costs.Composite(Costs.Mana("{X}"), Costs.ExileXFromGraveyard()), mana = "{2}")
            if (decision is ChooseNumberDecision) chooseNumber(2)
            if (decision != null) choose(cards[0], cards[1])
            resolve()
            (you.life to you.graveyard) shouldBe (22 to listOf(cards[2]))
        }
        fact("as the cards discarded") {
            val cards = List(3) { you.holds(bear) }
            uses(Costs.DiscardX())
            choose(cards[0], cards[1])
            resolve()
            (you.life to you.hand) shouldBe (22 to listOf(cards[2]))
        }
        fact("as the mana value of the card discarded, before a target it bounds") {
            val (small, large) = opponent.controls(creature(1, 1, cost = "{1}")) to opponent.controls(creature(5, 5, cost = "{5}"))
            val card = you.holds(artifact("{2}"))
            you.holds(artifact("{4}"))
            uses(Costs.DiscardCardWithManaValueX()) {
                target(TargetFilter.Creature.manaValueAtMostX())
                effect = Effects.Destroy(EffectTarget.ContextTarget(0))
            }
            choose(card)
            pending<ChooseTargetsDecision>().legalTargets.values.flatten() shouldBe listOf(small.id)
            chooseTargets(small)
            resolve()
            (small.onBattlefield to large.onBattlefield) shouldBe (false to true)
        }
        fact("as the permanents sacrificed, returned or exiled") {
            val bears = List(3) { you.controls(bear) }
            uses(Costs.SacrificePermanents(Filter.Creature))
            choose(bears[0], bears[1])
            resolve()
            (you.life to bears.map { it.onBattlefield }) shouldBe (22 to listOf(false, false, true))
        }
    }

    section("X is how many cards are revealed from hand") {
        fun Game.reveals(ability: ActivatedAbilityBuilder.() -> Unit = { effect = Effects.GainLife(DynamicAmounts.xValue()) }): Obj {
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{1}"), Costs.RevealX(Filter.Creature), Costs.SacrificeSelf)
                    ability()
                }
            })
            you.addMana("{1}")
            you.activates(source)
            return source
        }
        fact("which stay there, seen by every player") {
            val cards = List(3) { you.holds(bear) }
            val land = you.holds(land())
            val source = reveals()
            pending<SelectCardsDecision>().run {
                options shouldBe cards.map { it.id }
                (minSelections to maxSelections) shouldBe (0 to 3)
                prompt.contains("reveal") shouldBe true
            }
            (source.onBattlefield to you.floatingMana) shouldBe (true to 1)
            choose(cards[0], cards[1])
            (source.onBattlefield to you.floatingMana) shouldBe (false to 0)
            cards.map { opponent.sees(it) } shouldBe listOf(true, true, false)
            resolve()
            (you.life to you.hand) shouldBe (22 to cards + land)
        }
        fact("even if one is gone when it resolves") {
            val cards = List(2) { you.holds(bear) }
            reveals()
            choose(cards[0], cards[1])
            uses(Costs.DiscardHand, ability = oneLife)
            you.hand shouldBe emptyList()
            resolve()
            you.life shouldBe 23
        }
        fact("which may be none, asked even when nothing in hand could be revealed") {
            you.holds(land())
            reveals()
            pending<SelectCardsDecision>().options shouldBe emptyList()
            choose()
            resolve()
            you.life shouldBe 20
        }
        fact("which an empty hand makes 0") {
            val source = reveals()
            decision shouldBe null
            source.onBattlefield shouldBe false
            resolve()
            you.life shouldBe 20
        }
        fact("before the up to X targets it allows, which may be none") {
            val cards = List(2) { you.holds(bear) }
            val dead = List(3) { opponent.hasInGraveyard(bear) }
            val exileUpToX: ActivatedAbilityBuilder.() -> Unit = {
                targets(TargetFilter.CardInGraveyard, optional = true, dynamicMaxCount = DynamicAmounts.xValue())
                effect = Effects.ForEachTarget(Effects.Move(EffectTarget.ContextTarget(0), Zone.EXILE))
            }
            reveals(exileUpToX)
            choose(cards[0], cards[1])
            pending<ChooseTargetsDecision>().targetRequirements.single().run { (minTargets to maxTargets) shouldBe (0 to 2) }
            chooseTargets(dead[0], dead[2])
            resolve()
            opponent.graveyard shouldBe listOf(dead[1])
            reveals(exileUpToX)
            choose(cards[0])
            chooseTargets()
            decision shouldBe null
            resolve()
            opponent.graveyard shouldBe listOf(dead[1])
        }
        fact("and never one that doesn't match, or a different number than was announced") {
            val card = you.holds(bear)
            val land = you.holds(land())
            val source = you.controls(artifact { activatedAbility { cost = Costs.RevealX(Filter.Creature); effect = gainLife() } })
            illegal { you.activates(source, x = 1) { copy(costPayment = costs(revealing = listOf(land))) } }
            illegal { you.activates(source, x = 0) { copy(costPayment = costs(revealing = listOf(card))) } }
            illegal { you.activates(source, x = 2) { copy(costPayment = costs(revealing = listOf(card, card))) } }
            you.activates(source) { copy(costPayment = costs(revealing = listOf(card))) }
            resolve()
            you.life shouldBe 21
        }
        fact("unless mana already says") {
            val cards = List(3) { you.holds(bear) }
            uses(Costs.Composite(Costs.Mana("{X}"), Costs.RevealX(Filter.Creature)), mana = "{2}")
            chooseNumber(2)
            pending<SelectCardsDecision>().run { (minSelections to maxSelections) shouldBe (2 to 2) }
            choose(cards[0], cards[1])
            resolve()
            you.life shouldBe 22
        }
    }

    section("What to pay with is asked for when there is a choice") {
        fun asks(words: String, cost: AbilityCost, candidates: Game.() -> List<Obj>, paid: (Obj) -> Boolean) = fact(words) {
            val (first, second) = candidates()
            uses(cost, ability = oneLife)
            choose(second)
            resolve()
            Triple(you.life, paid(first), paid(second)) shouldBe Triple(21, false, true)
        }
        asks("a permanent to sacrifice", Costs.Sacrifice(Filter.Creature), { List(2) { you.controls(bear) } }) { it.inGraveyard }
        asks("a card to exile from a graveyard", Costs.ExileFromGraveyard(1), { List(2) { you.hasInGraveyard(bear) } }) { it.zone == Zone.EXILE }
        asks("a card to exile from hand", Costs.ExileFromHand(1), { List(2) { you.holds(bear) } }) { it.zone == Zone.EXILE }
        fact("a Swamp and a Forest, never one land for both") {
            val both = you.controls(land("Land — Swamp Forest"))
            val swamps = List(2) { you.controls(land("Land — Swamp")) }
            uses(Costs.Composite(Costs.Sacrifice(Filter.Land.withSubtype("Swamp")), Costs.Sacrifice(Filter.Land.withSubtype("Forest"))), ability = oneLife)
            choose(swamps[1])
            resolve()
            (you.life to listOf(both, swamps[0], swamps[1]).map { it.onBattlefield }) shouldBe (21 to listOf(false, true, false))
        }
    }

    section("X is given") {
        rule("601.2b", "an opponent is chosen before X is paid, without targeting", players = 3) {
            opponent.holds(bear)
            repeat(3) { thirdPlayer.holds(bear) }
            val stone = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Mana("{X}")
                    xDefinedAs = DynamicAmounts.cardsInYourHand()
                    xPlayerChoices = Player.EachOpponent
                    effect = Effects.GainLife(DynamicAmounts.xValue())
                }
            })
            you.addMana("{3}")
            illegal { you.activates(stone) { copy(xPlayerId = you.id) } }
            you.activates(stone)
            pending<ChooseOptionDecision>().options.size shouldBe 2
            you.floatingMana shouldBe 3
            legal {
                answer(CancelDecisionResponse(pending<ChooseOptionDecision>().id))
                listOf(decision, stackSize, you.floatingMana) shouldBe listOf(null, 0, 3)
            }
            chooseOption("X = 3")
            you.floatingMana shouldBe 0
            resolve()
            you.life shouldBe 23
        }
        fact("by the ability") {
            repeat(2) { you.holds(bear) }
            val stone = you.controls(artifact { activatedAbility { cost = Costs.Mana("{X}"); xDefinedAs = DynamicAmounts.cardsInYourHand(); effect = gainLife() } })
            illegal { you.activates(stone, paying = "{1}") }
            you.activates(stone, paying = "{2}")
            resolve()
            you.life shouldBe 21
        }
        fact("a least value") {
            val stone = you.controls(artifact { activatedAbility { cost = Costs.Mana("{X}"); minimumXValue = 2; effect = gainLife() } })
            illegal { you.activates(stone, x = 1, paying = "{X}") }
            you.activates(stone, x = 2, paying = "{X}")
        }
        fact("a color to be paid with") {
            val stone = you.controls(artifact { activatedAbility { cost = Costs.Mana("{X}"); xManaRestriction = setOf(Color.RED); effect = gainLife() } })
            illegal { you.activates(stone, x = 1, paying = "{G}") }
            you.activates(stone, x = 1, paying = "{R}")
        }
        fact("a color to be paid with, which bounds the X offered and asked for") {
            val stone = you.controls(artifact { activatedAbility { cost = Costs.Mana("{X}{1}"); xManaRestriction = setOf(Color.RED); effect = Effects.GainLife(DynamicAmounts.xValue()) } })
            you.addMana("{R}{R}{G}{G}{G}")
            driver.legalActions(you.id).single { (it.action as? ActivateAbility)?.sourceId == stone.id }.maxAffordableX shouldBe 2
            you.activates(stone)
            (decision as ChooseNumberDecision).maxValue shouldBe 2
            chooseNumber(2)
            resolve()
            you.life shouldBe 22
        }
    }

    section("A cheaper activation") {
        fact("for each of something") {
            val codex = you.controls(artifact { activatedAbility { cost = Costs.Mana("{3}"); genericCostReduction = DynamicAmounts.creaturesYouControl(); effect = gainLife() } })
            repeat(2) { you.controls(bear) }
            you.activates(codex, paying = "{1}")
        }
        fact("for something about its second target") {
            val pit = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Mana("{4}")
                    val mine = target(TargetFilter.CreatureYouControl)
                    val theirs = target(TargetFilter.CreatureOpponentControls)
                    genericCostReduction = DynamicAmounts.targetPower(1)
                    effect = Effects.Fight(mine, theirs)
                }
            })
            val champion = you.controls(creature(1, 9))
            val (small, large) = opponent.controls(creature(1, 9)) to opponent.controls(creature(3, 9))
            illegal { you.activates(pit, champion, small, paying = "{1}") }
            you.activates(pit, champion, large, paying = "{1}")
            resolve()
            champion.damage shouldBe 3
        }
        fact("under a condition") {
            val codex = you.controls(artifact { activatedAbility { cost = Costs.Mana("{3}"); costsLessIf("{2}", Conditions.YouControl(Filter.Creature)); effect = gainLife() } })
            illegal { you.activates(codex, paying = "{1}") }
            you.controls(bear)
            you.activates(codex, paying = "{1}")
        }
        rule("702.51a", "by tapping creatures, if it has convoke") {
            val epic = you.controls(artifact { activatedAbility { cost = Costs.Mana("{2}"); hasConvoke = true; effect = gainLife() } })
            val helper = you.controls(bear)
            you.activates(epic, paying = "{1}") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(helper.id to ConvokePayment(null))))
            }
            helper.isTapped shouldBe true
        }
    }

    section("Its own limits") {
        rule("702.142a", "boast: once each turn, only if it attacked") {
            val raider = you.controls(creature(1, 1) { activatedAbility { isBoast = true; cost = Costs.Free; effect = gainLife() } })
            illegal { you.activates(raider) }
            attack(raider)
            you.activates(raider)
            resolve()
            illegal { you.activates(raider) }
        }
        fact("power-up: only once") {
            val brawler = you.controls(creature(1, 1) { activatedAbility { isPowerUp = true; cost = Costs.Free; effect = gainLife() } })
            you.activates(brawler)
            resolve()
            illegal { you.activates(brawler) }
        }
        fact("can't be copied") {
            val source = you.controls(artifact { activatedAbility { cost = Costs.Free; cantBeCopied = true; effect = gainLife() } })
            you.activates(source)
            val ability = obj(state.stack.last())
            you.resolves(targeting(TargetFilter.ActivatedAbilityOnStack) { Effects.CopyTargetSpellOrAbility(it) }, ability)
            you.life shouldBe 21
        }
        fact("a mana ability that costs a discard and sacrificing its source offers the cards to discard") {
            val source = you.controls(creature(1, 2) {
                activatedAbility {
                    cost = Costs.Composite(Costs.DiscardCard, Costs.SacrificeSelf)
                    manaAbility = true
                    timing = TimingRule.ManaAbility
                    effect = Effects.AddMana(Color.BLACK, 3)
                }
            })
            fun offers() = driver.legalActions(you.id).filter { it.affordable && (it.action as? ActivateAbility)?.sourceId == source.id }
            offers().isEmpty() shouldBe true
            val kept = you.holds(bear)
            val discarded = you.holds(bear)
            val info = offers().single().additionalCostInfo!!
            info.discardCount shouldBe 1
            info.validDiscardTargets.toSet() shouldBe setOf(kept.id, discarded.id)
            you.activates(source) { copy(costPayment = costs(discarding = listOf(discarded))) }
            you.hand shouldBe listOf(kept)
            you.graveyard.toSet() shouldBe setOf(discarded, source)
            you.pool.black shouldBe 3
        }
        fact("a mana ability only while its player has priority") {
            val diamond = you.controls(artifact { activatedAbility { cost = Costs.SacrificeSelf; manaAbility = true; requiresPriority = true; effect = Effects.AddMana(Color.RED, 3) } })
            you.activates(diamond)
            you.pool.red shouldBe 3
        }
        fact("mana of one color") {
            val throne = you.controls(artifact { activatedAbility { cost = Costs.Mana("{2}"); payOnlyWithManaOf = ManaColorSet.Specific(setOf(Color.RED)); effect = gainLife() } })
            illegal { you.activates(throne, paying = "{R}{G}") }
            you.activates(throne, paying = "{R}{R}")
        }
    }

    section("Doing it again") {
        fact("several times at once, each its own ability on the stack") {
            val pump = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Mana("{1}"); effect = Effects.ModifyStats(1, 0, EffectTarget.Self) } })
            you.activates(pump, paying = "{3}") { copy(repeatCount = 3) }
            stackSize shouldBe 3
            resolve()
            pump.stats shouldBe (4 to 1)
        }
    }
})
