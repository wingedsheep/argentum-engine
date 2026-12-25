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
        fact("none, from two lands that copy each other's colors") {
            val pools = List(2) { you.controls(land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU) } }) }
            you.activates(pools[0])
            (decision to you.floatingMana) shouldBe (null to 0)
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
        rule("107.4e", "a colorless hybrid symbol is paid with that color or with {C}, and nothing else") {
            fun card() = creature(1, 1, cost = "{C/W}")
            listOf("{C}", "{W}").forEach { you.resolves(card(), paying = it).onBattlefield shouldBe true }
            listOf("{B}", "{B}{B}").forEach { illegal { you.casts(card(), paying = it) } }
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
            you.does(bear) { Effects.ReturnToHand(it) }
            you.casts(bear, paying = "{1}")
            opponent.resolves(counterSpell, bear)
            bear.inGraveyard shouldBe true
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
        fact("something triggers for an ability too, if it says so") {
            for ((too, life) in listOf(false to 21, true to 27)) {
                making(ManaSpellRider.TriggersWhenSpent(anything, gainLife(5), alsoOnActivation = too))
                val source = you.controls(artifact { activatedAbility { cost = Costs.Mana("{1}"); effect = gainLife() } })
                you.takes { ActivateAbility(it, source.id, source.printed.activatedAbilities.first().id, paymentStrategy = PaymentStrategy.FromPool) }
                resolve()
                you.life shouldBe life
            }
        }
        fact("nothing for a spell of another kind") {
            you.controls(land { activatedAbility {
                cost = Costs.Tap; manaAbility = true
                effect = Effects.AddColorlessMana(1, riders = setOf(ManaSpellRider.MakesSpellUncounterable(Filter.InstantOrSorcery)))
            } }).let(you::activates)
            val bear = you.casts(creature(2, 2, cost = "{1}"), paying = "")
            opponent.does(bear) { Effects.CounterSpell() }
            bear.inGraveyard shouldBe true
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
        fact("one of the mana noted, or all of it for the card it was noted for") {
            val amulet = you.controls(artifact {
                activatedAbility { cost = Costs.Mana("{2}"); effect = Effects.NoteManaSpent() }
                activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddNotedMana(justOne = true) }
            })
            you.activates(amulet, paying = "{R}{R}")
            resolve()
            you.activates(amulet, index = 1)
            you.pool.red shouldBe 1
            val cauldron = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Mana("{1}")
                    effect = Effects.Pipeline {
                        val kept = chooseExactly(1, from = gather(Zone.HAND))
                        exile(kept, linkToSource = true)
                        run(Effects.GrantMayPlayFromExile(kept, expiry = MayPlayExpiry.Permanent))
                        run(Effects.NoteManaSpent(kept))
                    }
                }
                activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddNotedMana(onlyToCastLinkedCard = true) }
            })
            advanceTo(Step.BEGIN_COMBAT)
            val spell = you.holds(spell(gainLife(), "{G}"))
            you.activates(cauldron, paying = "{G}")
            resolve()
            you.activates(cauldron, index = 1)
            val other = you.holds(spell(gainLife(), "{G}"))
            illegal { you.casts(other, paying = "") }
            you.casts(spell, paying = "")
        }
        fact("any combination of colors") {
            you.does(Effects.AddManaInAnyCombination(2))
            while (decision is ChooseColorDecision) chooseColor(Color.RED)
            if (decision != null) error("Unexpected $decision")
            you.pool.red shouldBe 2
        }
        fact("some of one color and the rest of another") {
            you.does(Effects.AddManaInAnyCombination(3, setOf(Color.RED, Color.GREEN)))
            chooseNumber(1)
            (you.pool.red to you.pool.green) shouldBe (1 to 2)
        }
        fact("a color another player chooses, for themselves") {
            val light = you.controls(artifact { activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.ChoosePlayerThenTheyAddManaOfAnyColor() } })
            you.activates(light)
            if (decision is ChooseOptionDecision) chooseOption("Player 2") else choose(opponent)
            decision!!.playerId shouldBe opponent.id
            chooseColor(Color.BLUE)
            (opponent.pool.blue to you.floatingMana) shouldBe (1 to 0)
        }
    }

    section("Basic land types") {
        rule("305.6", "a land that spells out its type's mana ability has it once") {
            val forest = you.controls(land("Basic Land — Forest") { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) } })
            you.legalActions.count { it is ActivateAbility && it.sourceId == forest.id } shouldBe 1
        }
    }

    section("Extra mana, and mana that lasts") {
        fun Game.taps(type: String): Obj = you.controls(land(type)).also { you.activates(it) }
        fact("of any color, or of the chosen color only") {
            val forest = you.controls(land("Basic Land — Forest"))
            you.resolves(aura(enchants = TargetFilter.Land) { staticAbility { ability = AdditionalManaOnTap(amount = DynamicAmounts.fixed(1), anyColor = true) } }, forest)
            you.activates(forest)
            if (decision != null) chooseColor(Color.BLUE)
            (you.pool.green to you.pool.blue) shouldBe (1 to 1)
            you.casts(artifact {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                staticAbility { ability = AdditionalManaOnSourceTap(Filter.BasicLand, whenProducing = TappedForManaType.CHOSEN_COLOR, recipient = BonusManaRecipient.PERMANENT_CONTROLLER) }
            })
            resolveTop()
            chooseColor(Color.RED)
            taps("Basic Land — Mountain")
            taps("Basic Land — Island")
            (you.pool.red to you.pool.blue) shouldBe (2 to 2)
        }
        fact("more colorless from what makes colorless") {
            you.controls(static(AdditionalManaOnSourceTap(Filter.Permanent.youControl(), whenProducing = TappedForManaType.COLORLESS)))
            you.activates(you.controls(land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(1) } }))
            taps("Basic Land — Forest")
            (you.pool.colorless to you.pool.green) shouldBe (2 to 1)
        }
        fact("any part of it, if you like") {
            you.controls(static(AdditionalManaOnSourceTap(Filter.Land, Color.BLUE, DynamicAmounts.fixed(2), optional = true, recipient = BonusManaRecipient.PERMANENT_CONTROLLER)))
            taps("Basic Land — Forest")
            yes()
            you.pool.blue shouldBe 2
        }
        fact("until end of turn") {
            you.does(Effects.AddMana(Color.RED, 1, expiry = ManaExpiry.KEPT_UNTIL_END_OF_TURN))
            you.addMana("{G}")
            advanceTo(Step.POSTCOMBAT_MAIN)
            (you.floatingMana to you.pool.green) shouldBe (1 to 0)
            you.casts(spell(idle, "{R}"), paying = "")
            advanceToNextTurn()
            you.floatingMana shouldBe 0
        }
        fact("another color instead, but colorless mana stays colorless") {
            you.controls(static(ReplaceLandManaColor(Filter.Land, ManaSymbol.R, coloredOnly = true)))
            taps("Basic Land — Forest")
            you.activates(you.controls(land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(1) } }))
            (you.pool.red to you.pool.colorless) shouldBe (1 to 1)
        }
        fact("any type your other lands, or the land given up, could make") {
            val waste = land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(1) } }
            opponent.controls(land("Basic Land — Forest"))
            you.controls(land("Basic Land — Island"))
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU) } }))
            if (decision != null) chooseColor(Color.BLUE)
            you.pool.blue shouldBe 1
            val (mine, theirs) = you.controls(waste) to opponent.controls(waste, tapped = true)
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Sacrifice(Filter.Land); manaAbility = true; effect = Effects.AddManaOfChoice(ManaColorSet.SacrificedLand(includeColorless = true)) } })) {
                copy(costPayment = costs(sacrificing = listOf(mine)))
            }
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.UntapPermanents(1, Filter.Land.opponentControls()); manaAbility = true; effect = Effects.AddManaOfChoice(ManaColorSet.UntappedLand(includeColorless = true)) } })) {
                copy(costPayment = costs(tapping = listOf(theirs)))
            }
            you.pool.colorless shouldBe 2
        }
        fact("for your devotion to a color you choose") {
            you.controls(creature(1, 1, cost = "{G}{G}{R}"))
            val nykthos = you.controls(land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddAnyColorMana(DynamicAmounts.devotionToChosenColor()) } })
            you.activates(nykthos)
            chooseColor(Color.GREEN)
            you.pool.green shouldBe 2
        }
        rule("702.167c", "of each color among the cards it was crafted from") {
            val back = artifact(cost = "") { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddOneManaOfEachCraftedMaterialColor() } }
            val bird = you.controls(CardDefinition.doubleFacedPermanent(artifact { craft(Filter.Creature, "{5}", count = 1) }, back))
            val fuel = you.hasInGraveyard(creature(1, 1, cost = "{R}{G}"))
            you.activates(bird, paying = "{5}") { copy(costPayment = costs(exiling = listOf(fuel))) }
            resolve()
            you.activates(bird)
            (you.pool.red to you.pool.green) shouldBe (1 to 1)
        }
        fact("more of any color you choose") {
            you.controls(static(AdditionalManaOnSourceTap(Filter.Land.youControl(), anyColor = true)))
            taps("Basic Land — Forest")
            chooseColor(Color.BLUE)
            (you.pool.green to you.pool.blue) shouldBe (1 to 1)
        }
    }

    section("Spent as though it were something else") {
        rule("609.4b", "mana as any color, but {C} still needs colorless") {
            you.controls(static(SpendAnyManaTypeForSpells(Filter.Creature, asThoughAnyColor = true)))
            you.casts(creature(1, 1, cost = "{G}"), paying = "{R}")
            illegal { you.casts(creature(1, 1, cost = "{C}"), paying = "{R}") }
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Mana("{B}"); effect = gainLife() }; activatedAbility { cost = Costs.Mana("{C}"); effect = gainLife() } })
            you.controls(static(SpendAnyManaTypeForActivatedAbilities(GroupFilter(Filter.Artifact), asThoughAnyColor = true)))
            you.activates(rock, paying = "{W}")
            illegal { you.activates(rock, index = 1, paying = "{W}") }
        }
        rule("609.4b", "only snow mana as any color") {
            you.controls(static(MayPlayCardsFromExile(anything, spendAsAnyColor = ManaSpentAsAnyColor.SNOW)))
            val snow = you.controls(land("Basic Snow Land — Forest"))
            val exiled = you.hasInExile(spell(idle, "{B}"))
            val colorless = you.hasInExile(spell(idle, "{C}"))
            fun cast(card: Obj) = you.takes { CastSpell(it, card.id, paymentStrategy = PaymentStrategy.FromPool) }
            you.addMana("{G}")
            illegal { cast(exiled) }
            you.activates(snow)
            illegal { cast(colorless) }
            cast(exiled)
            you.floatingMana shouldBe 1
        }
        rule("609.4b", "white as any color, and the rest only as colorless") {
            you.controls(static(SpendManaAsColor(Color.WHITE, null, otherManaOnlyAsColorless = true)))
            you.casts(spell(idle, "{G}"), paying = "{W}")
            illegal { you.casts(spell(idle, "{G}"), paying = "{G}") }
            you.casts(spell(idle, "{1}"), paying = "{G}")
        }
        rule("107.4f", "a spell with a Phyrexian symbol") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.casts(anything.hasPhyrexianManaSymbol()); effect = gainLife() } })
            you.casts(spell(Effects.DrawCards(1), "{R/P}"), paying = "{R}")
            you.casts(spell(Effects.DrawCards(1), "{R}"))
            resolve()
            you.life shouldBe 21
        }
        fact("counted by the ability it paid for") {
            val fixer = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Mana("{1}"); effect = Effects.GainLife(DynamicAmounts.manaSpentFromSubtype(Subtype.TREASURE, ManaPayment.ACTIVATION)) }
            })
            you.does(Effects.CreateTreasure(1))
            you.activates(you.tokens.single()) 
            if (decision != null) chooseColor(Color.RED)
            you.activates(fixer)
            resolve()
            you.life shouldBe 21
        }
    }

    section("Asked for as something resolves") {
        fact("so much for each of something") {
            opponent.controls(artifact())
            val shard = you.controls(creature(1, 1))
            opponent.does(shard) { Effects.MayPay(Effects.PayDynamicMana(DynamicAmounts.battlefield(Player.You, Filter.Artifact).count()), then = Effects.Destroy(it)) }
            decision shouldBe null
            shard.onBattlefield shouldBe true
        }
        rule("701.67a", "waterbend, by tapping what you have") {
            val helpers = List(2) { you.controls(artifact()) }
            repeat(2) { you.holds(land()) }
            you.does(Effects.UnlessYouWaterbend(amount = 2, otherwise = Effects.Discard(1)))
            pay(tapping = helpers)
            helpers.map { it.isTapped } shouldBe listOf(true, true)
            you.hand.size shouldBe 2
        }
    }
})
