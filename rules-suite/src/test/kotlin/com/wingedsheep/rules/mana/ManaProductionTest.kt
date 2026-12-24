package com.wingedsheep.rules.mana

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

/** Making mana: which colors, how much, and what it does to the spell it pays for. */
class ManaProductionTest : RulesTest({

    val creatures = Filter.Creature
    val idle = Effects.Composite(emptyList())

    fun Seat.pays(vararg mana: String): Boolean = mana.all { cost ->
        pool.let { p -> when (cost) {
            "W" -> p.white; "U" -> p.blue; "B" -> p.black; "R" -> p.red; "G" -> p.green; else -> p.colorless
        } } > 0
    }

    section("Which colors") {
        /** "Add one mana of any color among [set]" offers exactly [colors]. */
        fun Section.offers(words: String, set: ManaColorSet, vararg colors: Color, board: Game.() -> Unit = {}) = fact(words) {
            board()
            you.casts(spell(Effects.AddManaOfChoice(set)))
            resolve()
            if (colors.size == 1) {
                you.floatingMana shouldBe 1
                you.pays(colors.single().symbol.toString()) shouldBe true
            } else {
                pending<ChooseColorDecision>().availableColors shouldBe colors.toSet()
                chooseColor(colors.last())
                you.pays(colors.last().symbol.toString()) shouldBe true
            }
        }
        offers("any color", ManaColorSet.AnyColor, *Color.entries.toTypedArray())
        offers("one of two colors", ManaColorSet.Specific(setOf(Color.RED, Color.GREEN)), Color.RED, Color.GREEN)
        offers("a color among your permanents", ManaColorSet.AmongPermanents(creatures.youControl()), Color.BLUE, Color.BLACK) {
            you.controls(creature(1, 1, cost = "{U}{B}")); opponent.controls(creature(1, 1, cost = "{R}"))
        }
        offers("a color among cards in your graveyard", ManaColorSet.AmongCardsInGraveyard(creatures), Color.GREEN) {
            you.hasInGraveyard(creature(1, 1, cost = "{G}")); you.hasInGraveyard(instant("{R}") { effect = idle })
        }
        offers("a color your opponents' lands could produce", ManaColorSet.LandsCouldProduce(LandControllerScope.OPPONENTS), Color.BLUE) {
            opponent.controls(land("Basic Land — Island")); you.controls(land("Basic Land — Forest"))
        }
        offers("either of two sets", ManaColorSet.Union(listOf(
            ManaColorSet.Specific(setOf(Color.WHITE)), ManaColorSet.Specific(setOf(Color.RED)))), Color.WHITE, Color.RED)
        fact("the colors of one object") {
            val bear = you.controls(creature(1, 1, cost = "{G}{W}"))
            you.resolves(targeting(TargetFilter.Creature) { Effects.AddManaOfChoice(ManaColorSet.ColorsOf(it)) }, bear)
            pending<ChooseColorDecision>().availableColors shouldBe setOf(Color.GREEN, Color.WHITE)
            chooseColor(Color.GREEN)
        }
        fact("the color chosen as it entered") {
            val lotus = you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                activatedAbility {
                    cost = Costs.Tap; manaAbility = true
                    effect = Effects.AddManaOfChoice(ManaColorSet.SourceChosenColor)
                }
            })
            resolve()
            chooseColor(Color.BLACK)
            you.activates(lotus)
            you.pays("B") shouldBe true
        }
        rule("903.4", "a color in your commander's color identity", format = Format.Commander(), commander = creature(2, 2, cost = "{B}", type = "Legendary Creature — Bear")) {
            you.casts(spell(Effects.AddManaOfChoice(ManaColorSet.CommanderIdentity)))
            resolve()
            you.pays("B") shouldBe true
        }
        fact("a color other than the chosen one, and different colors") {
            you.resolves(spell(ChooseColorThenEffect(Effects.AddManaOfChoice(ManaColorSet.ExceptChosenColor()))))
            chooseColor(Color.RED)
            pending<ChooseColorDecision>().availableColors shouldBe Color.entries.toSet() - Color.RED
            chooseColor(Color.BLUE)
            you.pays("U") shouldBe true
        }
        fact("a color of a card exiled with it") {
            you.hasInGraveyard(creature(1, 1, cost = "{R}"))
            val pit = you.controls(land {
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(Zone.GRAVEYARD), linkToSource = true) } }
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddManaOfColorAmongLinkedExile() }
            })
            you.activates(pit)
            resolve()
            you.activates(pit, index = 1)
            you.pool.red shouldBe 1
        }
        fact("a type the land sacrificed or untapped for it could make") {
            val (forest, island) = listOf("Forest", "Island").map { you.controls(land("Basic Land — $it", name = it), tapped = it == "Island") }
            fun explorer(cost: AbilityCost, colors: ManaColorSet) = you.controls(artifact { activatedAbility { this.cost = cost; manaAbility = true; effect = Effects.AddManaOfChoice(colors) } })
            you.activates(explorer(Costs.Sacrifice(Filter.Land), ManaColorSet.SacrificedLand())) { copy(costPayment = costs(sacrificing = listOf(forest))) }
            you.pool.green shouldBe 1
            you.activates(explorer(Costs.UntapPermanents(1, Filter.Land), ManaColorSet.UntappedLand())) { copy(costPayment = costs(tapping = listOf(island))) }
            you.pool.blue shouldBe 1
        }
    }

    section("Mana symbols") {
        rule("107.4c", "colorless mana pays {C}, and nothing else does") {
            val eldrazi = creature(1, 1, cost = "{C}")
            illegal { you.casts(eldrazi, paying = "{W}") }
            you.casts(eldrazi, paying = "{C}")
        }
        rule("107.4e", "a hybrid symbol is paid with either half, a monocolored one with two generic") {
            you.resolves(creature(1, 1, cost = "{R/G}"), paying = "{G}")
            you.resolves(creature(1, 1, cost = "{2/W}"), paying = "{W}")
            you.resolves(creature(1, 1, cost = "{2/W}"), paying = "{B}{B}")
            illegal { you.casts(creature(1, 1, cost = "{2/W}"), paying = "{B}") }
            you.addMana("{B}")
            you.controls(land("Basic Land — Island", name = "Island"))
            you.takes { CastSpell(it, you.holds(creature(1, 1, cost = "{2/W}")).id) }
            (you.floatingMana to you.battlefield.count { it.isTapped }) shouldBe (0 to 1)
        }
        rule("107.4f", "a hybrid Phyrexian symbol is paid with either color") {
            you.casts(creature(1, 1, cost = "{G/U/P}"), paying = "{U}")
        }
        rule("107.4h", "{S} is paid only with mana from a snow source") {
            val snow = you.controls(land("Basic Snow Land — Forest"))
            val bear = creature(1, 1, cost = "{S}")
            illegal { you.casts(bear, paying = "{G}") }
            you.activates(snow)
            you.takes { CastSpell(it, you.holds(bear).id, paymentStrategy = PaymentStrategy.FromPool) }
            you.floatingMana shouldBe 0
        }
        rule("500.5", "unspent mana is lost as each step or phase ends") {
            you.addMana("{G}")
            advanceTo(Step.BEGIN_COMBAT)
            you.floatingMana shouldBe 0
        }
    }

    section("What the mana does to the spell it pays for") {
        fun Game.making(rider: ManaSpellRider) = you.resolves(spell(Effects.AddMana(Color.RED, 1, riders = setOf(rider))))
        fun Game.spendingItOn(card: CardDefinition): Obj =
            you.holds(card).also { obj -> you.takes { CastSpell(it, obj.id, paymentStrategy = PaymentStrategy.FromPool) } }

        fact("it can't be countered") {
            making(ManaSpellRider.MakesSpellUncounterable())
            val bear = spendingItOn(creature(1, 1, cost = "{1}"))
            opponent.resolves(counterSpell, bear)
            bear.onBattlefield shouldBe true
        }
        fact("it enters with counters") {
            making(ManaSpellRider.EntersWithCountersWhenSpent(creatures, count = DynamicAmounts.fixed(2)))
            val bear = spendingItOn(creature(1, 1, cost = "{1}"))
            resolve()
            bear.stats shouldBe (3 to 3)
        }
        fact("it gains a keyword") {
            making(ManaSpellRider.GrantsKeywordWhenSpent(Keyword.HASTE.name, creatures))
            val bear = spendingItOn(creature(1, 1, cost = "{1}"))
            resolve()
            (bear has Keyword.HASTE) shouldBe true
        }
        fact("something triggers, but only for the right spell") {
            making(ManaSpellRider.TriggersWhenSpent(creatures, gainLife()))
            spendingItOn(artifact("{1}"))
            resolve()
            you.life shouldBe 20
            making(ManaSpellRider.TriggersWhenSpent(creatures, gainLife()))
            spendingItOn(creature(1, 1, cost = "{1}"))
            resolve()
            you.life shouldBe 21
        }
    }

    section("More than one color at a time") {
        fact("two different colors") {
            you.does(Effects.AddManaOfDifferentColors())
            while (decision != null) {
                when (val ask = decision) {
                    is ChooseColorDecision -> chooseColor(ask.availableColors.first())
                    else -> error("Unexpected $ask")
                }
            }
            with(you.pool) { listOf(white, blue, black, red, green) }.sorted() shouldBe listOf(0, 0, 0, 1, 1)
        }
        fact("the mana noted when it was charged") {
            val amulet = you.controls(artifact {
                activatedAbility { cost = Costs.Mana("{1}"); effect = Effects.NoteManaSpent() }
                activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddNotedMana() }
            })
            you.activates(amulet, paying = "{R}")
            resolve()
            you.activates(amulet, index = 1)
            you.pool.red shouldBe 1
        }
    }
})
