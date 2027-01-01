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
        fact("an exiled creature sets the amount of restricted mana, before or after choosing a color") {
            val source = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.ExilePermanentsFixed(filter = creatures)
                    manaAbility = true
                    effect = Effects.AddAnyColorMana(
                        amount = DynamicAmounts.manaValueOf(EffectTarget.ExiledAsCost()) + 1,
                        restriction = ManaRestriction.CreatureSpellsOnly
                    )
                }
            })
            val theirs = opponent.controls(creature(3, 3, cost = "{2}{G}"))
            you.legalActions.none { it is ActivateAbility && it.sourceId == source.id } shouldBe true
            illegal { you.activates(source) { copy(costPayment = costs(exiling = listOf(theirs))) } }

            val small = you.controls(creature(1, 1, cost = "{G}"))
            you.does(theirs) { Effects.GainControl(it) }
            you.activates(source) { copy(manaColorChoice = Color.BLUE) }
            pending<SelectCardsDecision>().options.toSet() shouldBe setOf(small.id, theirs.id)
            choose(theirs)
            theirs.zone shouldBe Zone.EXILE
            small.onBattlefield shouldBe true
            you.pool.restrictedMana.map { it.color to it.restriction } shouldBe
                List(4) { Color.BLUE to ManaRestriction.CreatureSpellsOnly }

            you.activates(source)
            chooseColor(Color.RED)
            small.zone shouldBe Zone.EXILE
            you.pool.restrictedMana.count { it.color == Color.RED } shouldBe 2
            you.floatingMana shouldBe 6
            val trick = you.holds(instant("{U}") { effect = idle })
            illegal { you.takes { CastSpell(it, trick.id, paymentStrategy = PaymentStrategy.FromPool) } }
            val giant = you.holds(creature(6, 6, cost = "{4}{U}{R}"))
            you.takes { CastSpell(it, giant.id, paymentStrategy = PaymentStrategy.FromPool) }
            you.floatingMana shouldBe 0
        }
        fact("restricted mana still to be made affords only what it may pay for") {
            you.controls(enchantment {
                activatedAbility {
                    cost = Costs.ExilePermanentsFixed(filter = creatures)
                    manaAbility = true
                    effect = Effects.AddAnyColorMana(1, restriction = ManaRestriction.CreatureSpellsOnly)
                }
            })
            you.controls(creature(2, 2))
            val (trick, elf) = you.holds(instant("{U}") { effect = idle }) to you.holds(creature(1, 1, cost = "{G}"))
            fun affordable(card: Obj) = driver.legalActions(you.id).any { it.affordable && (it.action as? CastSpell)?.cardId == card.id }
            listOf(affordable(trick), affordable(elf)) shouldBe listOf(false, true)
        }
        /** The colors an artifact of yours offers that makes a color one of your lands could produce. */
        fun Game.reflected(): Set<Color> {
            val before = state
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU) } }))
            val offered = (decision as? ChooseColorDecision)?.availableColors ?: Color.entries.filter { you.pays(it.symbol.toString()) }.toSet()
            driver.replaceState(before)
            return offered
        }
        fun makes(colors: ManaColorSet) = land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddManaOfChoice(colors) } }
        rule("106.7", "a land could produce only the colors in the commander's identity", format = Format.Commander(), commander = creature(2, 2, cost = "{B}", type = "Legendary Creature — Bear")) {
            you.controls(makes(ManaColorSet.CommanderIdentity))
            reflected() shouldBe setOf(Color.BLACK)
        }
        rule("106.7", "without a commander that land produces nothing, and one reading permanents only their colors") {
            you.controls(makes(ManaColorSet.CommanderIdentity))
            reflected() shouldBe emptySet()
            you.controls(makes(ManaColorSet.AmongPermanents(creatures.youControl())))
            you.controls(creature(1, 1, cost = "{G}"))
            reflected() shouldBe setOf(Color.GREEN)
        }
        rule("106.7", "a land whose mana depends on a condition could produce what it would now") {
            you.controls(land {
                activatedAbility {
                    cost = Costs.Tap; manaAbility = true
                    effect = Effects.If(Conditions.YouPlayedLandThisTurn(), Effects.AddMana(Color.BLACK), Effects.AddMana(Color.BLUE))
                }
            })
            reflected() shouldBe setOf(Color.BLUE)
            you.plays(you.holds(land()))
            reflected() shouldBe setOf(Color.BLACK)
        }
        fact("none, from two lands that copy each other's colors") {
            val pools = List(2) { you.controls(land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU) } }) }
            you.activates(pools[0])
            (decision to you.floatingMana) shouldBe (null to 0)
        }
    }

    section("Colored symbols of a mill cost") {
        val pendant = artifact {
            activatedAbility {
                cost = Costs.Composite(Costs.Tap, Costs.MillCard)
                effect = Effects.AddManaForMilledSymbols()
            }
        }
        fact("the payment supplies repeated colored symbols but no generic mana") {
            val source = you.controls(pendant)
            you.hasOnTopOfLibrary(creature(1, 1, cost = "{3}{U}{U}{B}"))
            you.activates(source)
            stackSize shouldBe 1
            you.floatingMana shouldBe 0
            resolve()
            listOf(you.pool.blue, you.pool.black, you.floatingMana) shouldBe listOf(2, 1, 3)
        }
        fact("each hybrid supplies just one of its colors, then production continues") {
            val source = you.controls(pendant)
            you.hasOnTopOfLibrary(creature(1, 1, cost = "{U/R}{G}{W/B}"))
            you.activates(source)
            stackSize shouldBe 1
            you.floatingMana shouldBe 0
            resolve()
            pending<ChooseColorDecision>().availableColors shouldBe setOf(Color.BLUE, Color.RED)
            chooseColor(Color.RED)
            pending<ChooseColorDecision>().availableColors shouldBe setOf(Color.WHITE, Color.BLACK)
            chooseColor(Color.WHITE)
            listOf(you.pool.red, you.pool.green, you.pool.white, you.floatingMana) shouldBe listOf(1, 1, 1, 3)
        }
        fact("a Phyrexian or monocolored hybrid symbol is a symbol of its one color") {
            val source = you.controls(pendant)
            you.hasOnTopOfLibrary(creature(1, 1, cost = "{G/P}{2/W}"))
            you.activates(source)
            resolve()
            listOf(you.pool.green, you.pool.white, you.floatingMana) shouldBe listOf(1, 1, 2)
        }
        fact("the milled card's mana cost is read beside another instruction") {
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Composite(Costs.Tap, Costs.MillCard)
                    effect = Effects.GainLife(1) then Effects.AddManaForMilledSymbols()
                }
            })
            you.hasOnTopOfLibrary(creature(1, 1, cost = "{1}{R}{R}"))
            you.activates(source)
            resolve()
            you.life shouldBe 21
            you.pool.red shouldBe 2
        }
        fact("a basic land is still milled and produces nothing") {
            val source = you.controls(pendant)
            you.hasOnTopOfLibrary(land("Basic Land — Forest"))
            you.activates(source)
            stackSize shouldBe 1
            you.floatingMana shouldBe 0
            resolve()
            you.floatingMana shouldBe 0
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

    section("Mana granted by a card in a graveyard") {
        val colors = setOf(Color.GREEN, Color.WHITE)
        val lands = GroupFilter(Filter.Land.youControl())
        val grant = land {
            staticAbility {
                activeZones = setOf(Zone.GRAVEYARD)
                val tap = grantedActivatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddManaOfChoice(ManaColorSet.Specific(colors))
                }
                ability = GrantStaticAbility(GrantActivatedAbility(tap, GroupFilter.source()), lands)
            }
        }

        fact("only the owner's lands gain the ability, and only while the card stays there") {
            val island = you.controls(land("Basic Land — Island"))
            val green = you.holds(spell(idle, "{G}"))
            opponent.hasInGraveyard(grant)
            you.canCast(green) shouldBe false
            val mine = you.hasInGraveyard(grant)
            you.canCast(green) shouldBe true
            you.canCast(you.holds(spell(idle, "{G}{U}"))) shouldBe false
            you.does(mine) { Effects.Exile(it, fromZone = Zone.GRAVEYARD) }
            you.canCast(green) shouldBe false
            you.legalActions.count { it is ActivateAbility && it.sourceId == island.id } shouldBe 1
            you.activates(island)
            you.pool.blue shouldBe 1
        }
        fact("auto-pay and effects looking at what lands could produce see both colors") {
            you.hasInGraveyard(grant)
            val islands = List(2) { you.controls(land("Basic Land — Island")) }
            you.resolves(spell(gainLife(), "{G}{W}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            islands.map { it.isTapped } shouldBe listOf(true, true)
            you.life shouldBe 21
            you.activates(you.controls(artifact {
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU)
                }
            }))
            pending<ChooseColorDecision>().availableColors shouldBe (colors + Color.BLUE)
            chooseColor(Color.WHITE)
            you.pool.white shouldBe 1
        }
        fact("mana a player may pay to stop is still mana the land could produce, multiply and replace") {
            fun Seat.cave() = controls(land {
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.ChooseColorThen(
                        Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{1}"), Effects.AddAnyColorMana())
                    )
                }
            })
            you.cave()
            you.activates(you.controls(artifact {
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU)
                }
            }))
            pending<ChooseColorDecision>().availableColors shouldBe Color.entries.toSet()
            chooseColor(Color.WHITE)
            you.controls(static(MultiplyManaOnSourceTap(Filter.Land, 2)))
            you.activates(you.cave())
            chooseColor(Color.BLUE)
            no() // the floating mana could pay
            you.pool.blue shouldBe 2
            you.controls(static(ReplaceLandManaColor(Filter.Land, ManaSymbol.B)))
            you.activates(you.cave())
            chooseColor(Color.GREEN)
            no() // the floating mana could pay
            listOf(you.pool.green, you.pool.black) shouldBe listOf(0, 2)
        }
        fact("a granted tap and the printed two-color tap are alternatives") {
            you.hasInGraveyard(grant)
            you.controls(land {
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddMana(Color.RED) then Effects.AddMana(Color.GREEN)
                }
            })
            fun payable(cost: String) = you.canCast(you.holds(spell(idle, cost)))
            payable("{W}{G}") shouldBe false
            payable("{G}{G}") shouldBe false
            payable("{G}{R}") shouldBe true
            you.controls(static(AdditionalManaOnSourceTap(Filter.Land.youControl())))
            payable("{W}{G}") shouldBe false
            payable("{G}{G}{R}") shouldBe true
            you.resolves(spell(gainLife(), "{W}{W}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            you.floatingMana shouldBe 0
        }
        fact("a free grant of either color does not waive the cost of making both") {
            you.hasInGraveyard(grant)
            you.controls(land {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
                    manaAbility = true
                    effect = Effects.AddMana(Color.GREEN) then Effects.AddMana(Color.WHITE)
                }
            })
            you.canCast(you.holds(spell(idle, "{G}{W}"))) shouldBe false
            you.canCast(you.holds(spell(idle, "{W}"))) shouldBe true
        }
        fact("a land whose only tap is the grant gets the same multiplier") {
            you.hasInGraveyard(grant)
            you.controls(land())
            you.controls(static(MultiplyManaOnSourceTap(Filter.Land, 2)))
            you.canCast(you.holds(spell(idle, "{G}{G}"))) shouldBe true
        }
        fact("the granted tap avoids a printed life cost for the same color") {
            you.hasInGraveyard(grant)
            you.controls(land {
                activatedAbility {
                    cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
                    manaAbility = true
                    effect = Effects.AddMana(Color.GREEN)
                }
            })
            you.resolves(spell(gainLife(), "{G}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            you.life shouldBe 21
        }
        fact("the granted tap does not waive the price of a larger tap of the same color") {
            you.hasInGraveyard(grant)
            you.controls(creature(1, 1, cost = "{G}{G}{G}{G}"))
            val shrine = you.controls(land {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
                    manaAbility = true
                    effect = Effects.AddAnyColorMana(DynamicAmounts.devotionToChosenColor())
                }
            })
            you.canCast(you.holds(spell(idle, "{G}"))) shouldBe true
            you.canCast(you.holds(spell(idle, "{G}{G}"))) shouldBe false
            val lands = List(2) { you.controls(land("Basic Land — Island")) }
            you.resolves(spell(gainLife(), "{G}{G}{G}{G}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            (lands + shrine).all { it.isTapped } shouldBe true
            you.floatingMana shouldBe 0
        }
        fact("the additional color of one tap cannot join a larger tap of the same color") {
            you.controls(land {
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddMana(Color.BLUE, 2)
                }
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddMana(Color.BLUE) then Effects.AddMana(Color.BLACK)
                }
            })
            you.canCast(you.holds(spell(idle, "{U}{U}{B}"))) shouldBe false
            you.canCast(you.holds(spell(idle, "{U}{B}"))) shouldBe true
            you.canCast(you.holds(spell(idle, "{U}{U}"))) shouldBe true
        }
        fact("a land can still tap by hand for mana granted by another permanent") {
            val red = ActivatedAbility(AbilityId("red"), Costs.Tap, Effects.AddMana(Color.RED),
                timing = TimingRule.ManaAbility, isManaAbility = true)
            you.controls(static(GrantActivatedAbility(red, lands)))
            val first = you.controls(land())
            val second = you.controls(land())
            you.hasInGraveyard(grant)
            fun taps(source: Obj) = you.legalActions.filterIsInstance<ActivateAbility>().filter { it.sourceId == source.id }
            taps(first).size shouldBe 2
            you.takes { taps(first).single { it.abilityId == red.id } }
            you.pool.red shouldBe 1
            you.takes { taps(second).single { it.abilityId != red.id } }
            pending<ChooseColorDecision>().availableColors shouldBe colors
            chooseColor(Color.GREEN)
            you.pool.green shouldBe 1
        }
    }

    section("Extra mana of a type the source produced") {
        val mirror = static(AdditionalManaOnSourceTap(Filter.Land.youControl()))
        fun producer(mana: Effect) = land {
            activatedAbility {
                cost = Costs.Tap
                manaAbility = true
                effect = mana
            }
        }
        val both = producer(Effects.AddMana(Color.WHITE) then Effects.AddMana(Color.BLUE))
        val mixed = producer(Effects.AddColorlessMana(1) then Effects.AddMana(Color.BLUE))

        val filterLand = land {
            activatedAbility {
                cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
                manaAbility = true
                effect = Effects.AddAnyColorMana(1)
            }
        }

        fact("a copy can pay an instant while the land's own mana stays creature-only") {
            val land = you.controls(producer(Effects.AddManaOfChoice(restriction = ManaRestriction.CreatureSpellsOnly)))
            val instant = you.holds(spell(gainLife(), "{U}"))
            you.canCast(instant) shouldBe false
            you.controls(mirror)
            you.canCast(instant) shouldBe true
            you.canCast(you.holds(spell(idle, "{U}{U}"))) shouldBe false
            submit(CastSpell(you.id, instant.id, paymentStrategy = PaymentStrategy.AutoPay))
            land.isTapped shouldBe true
            driver.events.filterIsInstance<ManaSpentEvent>().last().blue shouldBe 1
            you.pool.blue shouldBe 0
            you.pool.restrictedMana.single().color shouldBe Color.BLUE
            you.pool.restrictedMana.single().restriction shouldBe ManaRestriction.CreatureSpellsOnly
            resolve()
            you.canCast(you.holds(spell(idle, "{U}"))) shouldBe false
            you.canCast(you.holds(creature(1, 1, cost = "{U}"))) shouldBe true
        }
        for ((cost, payCopy) in mapOf<String, Game.() -> Unit>(
            "a fixed optional cost" to {
                you.does(Effects.MayPay(ManaCost.parse("{U}"), gainLife()))
                yes()
                pay()
            },
            "an optional X cost" to {
                you.does(Effects.MayPayX(Effects.GainLife(DynamicAmounts.xValue())))
                yes()
                pending<ChooseNumberDecision>().maxValue shouldBe 1
                chooseNumber(1)
            },
            "a required cost" to { you.does(Effects.PayMana("{U}") then gainLife()) },
            "ward" to {
                val victim = opponent.controls(creature(1, 1) { keywordAbility(KeywordAbility.Ward(WardCost.Mana("{U}"))) })
                you.casts(targeting(TargetFilter.Creature) { gainLife() }, victim)
                resolveTop()
                if (decision is YesNoDecision) yes()
                pay()
                resolve()
            },
        )) fact("paying $cost with the copy leaves the land's own mana creature-only") {
            val land = you.controls(producer(Effects.AddMana(Color.BLUE, restriction = ManaRestriction.CreatureSpellsOnly)))
            you.controls(mirror)
            payCopy()
            land.isTapped shouldBe true
            you.life shouldBe 21
            you.pool.blue shouldBe 0
            val left = you.pool.restrictedMana.single()
            left.source?.sourceId shouldBe land.id
            left.restriction shouldBe ManaRestriction.CreatureSpellsOnly
            you.canCast(you.holds(spell(idle, "{U}"))) shouldBe false
            you.canCast(you.holds(creature(1, 1, cost = "{U}"))) shouldBe true
        }
        fact("manual selection can spend the copy without lifting the land's own restriction") {
            val land = you.controls(producer(Effects.AddMana(Color.BLUE, restriction = ManaRestriction.CreatureSpellsOnly)))
            you.controls(mirror)
            you.does(Effects.MayPay(ManaCost.parse("{U}"), gainLife()))
            yes()
            payWith(land)
            land.isTapped shouldBe true
            you.life shouldBe 21
            you.pool.blue shouldBe 0
            val left = you.pool.restrictedMana.single()
            left.source?.sourceId shouldBe land.id
            left.restriction shouldBe ManaRestriction.CreatureSpellsOnly
        }
        for (method in listOf("manual", "automatic")) fact("a restriction on colorless leaves both blue units usable with $method payment") {
            val restricted = Effects.AddColorlessMana(1, restriction = ManaRestriction.CreatureSpellsOnly)
            you.controls(mirror)
            val land = you.controls(producer(restricted then Effects.AddMana(Color.BLUE)))
            you.canCast(you.holds(spell(idle, "{C}{C}"))) shouldBe false
            if (method == "manual") {
                you.does(Effects.MayPay(ManaCost.parse("{U}{U}"), gainLife()))
                yes()
                payWith(land)
            } else {
                val spell = you.holds(spell(gainLife(), "{U}{U}"))
                submit(CastSpell(you.id, spell.id, paymentStrategy = PaymentStrategy.AutoPay))
                resolve()
            }
            you.life shouldBe 21
            val left = you.pool.restrictedMana.single()
            left.color shouldBe null
            left.source?.sourceId shouldBe land.id
            left.restriction shouldBe ManaRestriction.CreatureSpellsOnly
        }
        fact("the first output's restriction does not bind the second or the copy") {
            val restricted = Effects.AddMana(Color.BLUE, restriction = ManaRestriction.CreatureSpellsOnly)
            you.controls(mirror)
            you.controls(producer(restricted then Effects.AddMana(Color.WHITE)))
            you.canCast(you.holds(spell(idle, "{U}{U}"))) shouldBe false
            submit(CastSpell(you.id, you.holds(spell(gainLife(), "{W}{U}")).id, paymentStrategy = PaymentStrategy.AutoPay))
            you.pool.restrictedMana.single().color shouldBe Color.BLUE
            you.pool.blue shouldBe 0
            resolve()
        }
        fact("auto-pay may spend only the copy when one output is restricted") {
            val restricted = Effects.AddMana(Color.BLUE, restriction = ManaRestriction.CreatureSpellsOnly)
            you.controls(mirror)
            you.controls(producer(Effects.AddMana(Color.WHITE) then restricted))
            you.canCast(you.holds(spell(idle, "{U}{U}"))) shouldBe false
            submit(CastSpell(you.id, you.holds(spell(gainLife(), "{W}{U}")).id, paymentStrategy = PaymentStrategy.AutoPay))
            you.pool.restrictedMana.size shouldBe 1
            you.pool.blue shouldBe 0
            resolve()
        }
        fact("the largest X offered includes the extra mana and can be paid") {
            you.controls(mirror)
            val forest = you.controls(land("Basic Land — Forest"))
            you.does(Effects.MayPayX(Effects.GainLife(DynamicAmounts.xValue())))
            yes()
            pending<ChooseNumberDecision>().maxValue shouldBe 2
            chooseNumber(2)
            forest.isTapped shouldBe true
            you.life shouldBe 22
            you.floatingMana shouldBe 0
        }
        val paidFilter = land {
            activatedAbility {
                cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
                manaAbility = true
                effect = Effects.AddMana(Color.GREEN) then Effects.AddMana(Color.WHITE)
            }
        }
        fact("the largest X accounts for the activation cost of a doubled filter") {
            you.controls(mirror)
            you.controls(land("Basic Land — Forest"))
            you.controls(paidFilter)
            you.does(Effects.MayPayX(Effects.GainLife(DynamicAmounts.xValue())))
            yes()
            pending<ChooseNumberDecision>().maxValue shouldBe 4
            chooseNumber(4)
            you.life shouldBe 24
            you.floatingMana shouldBe 0
        }
        for ((prompt, payment) in listOf(
            "may pay" to Effects.MayPay(ManaCost.parse("{3}"), gainLife()),
            "pay or suffer" to Effects.PayOrSuffer(Costs.pay.Mana("{3}"), Effects.LoseLife(1, EffectTarget.Controller))
        )) fact("$prompt requires paying to activate a filter even with extra mana") {
            you.controls(mirror)
            val forest = you.controls(land("Basic Land — Forest"))
            val filter = you.controls(paidFilter)
            you.does(payment)
            yes()
            val option = pending<SelectManaSourcesDecision>().availableSources.single()
            option.entityId shouldBe forest.id
            option.manaAmount shouldBe 2
            illegal { payWith(filter) }
            forest.isTapped shouldBe false
            filter.isTapped shouldBe false
            you.activates(forest)
            you.activates(filter)
            chooseColor(Color.WHITE)
            pay()
            you.floatingMana shouldBe 1
            you.life shouldBe if (prompt == "may pay") 21 else 20
        }
        fact("a source with a paid filter can still tap directly for its free colorless mode") {
            you.controls(mirror)
            val source = you.controls(land {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
                    manaAbility = true
                    effect = Effects.AddAnyColorMana(1)
                }
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddColorlessMana(1)
                }
            })
            you.does(Effects.MayPay(ManaCost.parse("{1}"), gainLife()))
            yes()
            pending<SelectManaSourcesDecision>().availableSources.single().producesColors.isEmpty() shouldBe true
            payWith(source)
            you.life shouldBe 21
            you.pool.colorless shouldBe 1
        }
        fact("a direct tap credits the extra mana shown in the menu exactly once") {
            you.controls(mirror)
            val forest = you.controls(land("Basic Land — Forest"))
            you.does(Effects.MayPay(ManaCost.parse("{2}"), gainLife()))
            yes()
            pending<SelectManaSourcesDecision>().availableSources.single().manaAmount shouldBe 2
            payWith(forest)
            you.life shouldBe 21
            you.floatingMana shouldBe 0
        }
        fact("two activations cannot fund each other with their future bonuses") {
            you.controls(mirror)
            repeat(2) { you.controls(filterLand) }
            you.canCast(you.holds(spell(idle, "{R}{U}"))) shouldBe false
        }
        fact("a bonus spent activating a filter is not returned to the pool") {
            you.controls(mirror)
            you.controls(land("Basic Land — Forest"))
            you.controls(filterLand)
            val sink = you.controls(artifact {
                activatedAbility { cost = Costs.Mana("{G}{U}"); effect = gainLife() }
            })
            you.activates(sink) { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            resolve()
            you.life shouldBe 21
            you.floatingMana shouldBe 1
            you.pool.blue shouldBe 1
        }
        fact("a borrowed land triggers the tapper's bonus, excluding the land controller's") {
            val forest = opponent.controls(land("Basic Land — Forest"))
            opponent.controls(mirror)
            you.does(Effects.TapForManaPermanentsYouDontControl())
            val doubleGreen = you.holds(spell(idle, "{G}{G}"))
            you.canCast(doubleGreen) shouldBe false
            you.controls(mirror)
            you.canCast(doubleGreen) shouldBe true
            you.activates(forest)
            you.pool.green shouldBe 2
            opponent.floatingMana shouldBe 0
        }
        fact("each bonus copies a type the tap produced, excluding other bonuses") {
            you.controls(mirror)
            you.controls(mirror)
            you.controls(static(AdditionalManaOnSourceTap(Filter.Land, Color.RED)))
            you.activates(you.controls(both))
            for (color in listOf(Color.BLUE, Color.WHITE)) {
                pending<ChooseColorDecision>().availableColors shouldBe setOf(Color.WHITE, Color.BLUE)
                chooseColor(color)
            }
            (you.pool.white to you.pool.blue) shouldBe (2 to 2)
            you.pool.red shouldBe 1
        }
        fact("auto-pay can double either color of a two-color tap, and no other type") {
            you.controls(mirror)
            val source = you.controls(both)
            you.canCast(you.holds(spell(idle, "{W}{W}{U}"))) shouldBe true
            you.canCast(you.holds(spell(idle, "{W}{U}{G}"))) shouldBe false
            you.canCast(you.holds(spell(idle, "{U}{U}{U}"))) shouldBe false
            you.resolves(spell(gainLife(), "{U}{U}{W}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            source.isTapped shouldBe true
            you.life shouldBe 21
            you.floatingMana shouldBe 0
        }
        fact("the bonus can copy restricted mana without inheriting the restriction") {
            val restricted = Effects.AddMana(Color.BLUE, restriction = ManaRestriction.CreatureSpellsOnly)
            you.controls(mirror)
            you.activates(you.controls(producer(Effects.AddMana(Color.WHITE) then restricted)))
            chooseColor(Color.BLUE)
            you.pool.restrictedMana.size shouldBe 1
            you.pool.blue shouldBe 1
        }
        fact("a source offering either color makes just its chosen color twice") {
            you.controls(mirror)
            val source = you.controls(producer(Effects.AddManaOfChoice(ManaColorSet.Specific(setOf(Color.WHITE, Color.BLUE)))))
            you.canCast(you.holds(spell(idle, "{U}{W}"))) shouldBe false
            you.canCast(you.holds(spell(idle, "{U}{U}"))) shouldBe true
            you.activates(source)
            chooseColor(Color.BLUE)
            decision shouldBe null
            you.pool.blue shouldBe 2
        }
        fact("a mixed tap can copy colorless too") {
            you.controls(mirror)
            val source = you.controls(mixed)
            you.canCast(you.holds(spell(idle, "{C}{U}{U}"))) shouldBe true
            you.canCast(you.holds(spell(idle, "{U}{C}{C}"))) shouldBe true
            you.activates(source)
            pending<ChooseOptionDecision>().options.toSet() shouldBe setOf("Blue", "Colorless")
            chooseOption("Colorless")
            (you.pool.colorless to you.pool.blue) shouldBe (2 to 1)
        }
        fact("the order of the colored and colorless effects does not matter") {
            you.controls(mirror)
            you.controls(producer(Effects.AddMana(Color.BLUE) then Effects.AddColorlessMana(1)))
            you.resolves(spell(gainLife(), "{C}{C}{U}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            val spent = driver.events.filterIsInstance<ManaSpentEvent>().last()
            (spent.colorless to spent.blue) shouldBe (2 to 1)
            you.life shouldBe 21
            you.floatingMana shouldBe 0
        }
        fact("the chosen bonus also pays an activated ability through the pool") {
            you.controls(mirror)
            you.controls(both)
            val sink = you.controls(artifact {
                activatedAbility { cost = Costs.Mana("{W}{U}{U}"); effect = gainLife() }
            })
            you.activates(sink) { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            resolve()
            you.life shouldBe 21
            you.floatingMana shouldBe 0
        }
        fact("a replacement that leaves only colorless removes the choice") {
            you.controls(mirror)
            you.controls(static(DampLandManaProduction))
            val source = you.controls(both)
            you.canCast(you.holds(spell(idle, "{C}{C}"))) shouldBe true
            you.canCast(you.holds(spell(idle, "{U}"))) shouldBe false
            you.activates(source)
            decision shouldBe null
            you.pool.colorless shouldBe 2
        }
    }

    section("Extra mana, and mana that lasts") {
        fun Game.taps(type: String): Obj = you.controls(land(type)).also { you.activates(it) }
        fact("a borrowed land gives the extra mana and color choices to its controller") {
            val forest = opponent.controls(land("Basic Land — Forest"))
            you.resolves(aura(enchants = TargetFilter.Land) {
                staticAbility { ability = AdditionalManaOnTap(amount = DynamicAmounts.fixed(2), anyColor = true) }
            }, forest)
            you.does(Effects.TapForManaPermanentsYouDontControl())
            you.canCast(you.holds(spell(idle, "{G}{U}"))) shouldBe false
            you.activates(forest)
            for (color in listOf(Color.BLUE, Color.RED)) {
                pending<ChooseColorDecision>().playerId shouldBe opponent.id
                chooseColor(color)
            }
            you.floatingMana shouldBe 1
            (opponent.pool.blue to opponent.pool.red) shouldBe (1 to 1)
        }
        fact("a borrowed land tapped automatically still gives its controller the extra mana, and asks for its colors after the payment") {
            val forest = opponent.controls(land("Basic Land — Forest"))
            for (bonus in listOf(AdditionalManaOnTap(amount = DynamicAmounts.fixed(2), anyColor = true), AdditionalManaOnTap(Color.WHITE, DynamicAmounts.fixed(1))))
                you.resolves(aura(enchants = TargetFilter.Land) { staticAbility { ability = bonus } }, forest)
            you.does(Effects.TapForManaPermanentsYouDontControl())
            you.casts(spell(gainLife(), "{G}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            for (color in listOf(Color.BLUE, Color.RED)) {
                pending<ChooseColorDecision>().playerId shouldBe opponent.id
                chooseColor(color)
            }
            (forest.isTapped to you.floatingMana) shouldBe (true to 0)
            Triple(opponent.pool.blue, opponent.pool.red, opponent.pool.white) shouldBe Triple(1, 1, 1)
            resolve()
            you.life shouldBe 21
        }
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

    section("Auto-pay and lands that hurt you") {
        fun taps(effect: Effect, text: CardBuilder.() -> Unit = {}) = land {
            activatedAbility { cost = Costs.Tap; manaAbility = true; this.effect = effect }
            text()
        }
        val black = Effects.AddMana(Color.BLACK)
        val hurtsYou = Effects.DealDamage(1, EffectTarget.Controller)
        val ogre = Conditions.ControlPermanentOfType(Subtype("Ogre"))
        /** Auto-pays {B} with [painful] and a painless land that makes any color, and says whether [painful] was tapped. */
        fun Game.tapsForBlack(painful: CardDefinition, painfulFirst: Boolean): Boolean {
            val painless = taps(Effects.AddAnyColorMana())
            val lands = (if (painfulFirst) listOf(painful, painless) else listOf(painless, painful)).map { you.controls(it) }
            you.casts(spell(idle, "{B}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            resolve()
            lands.count { it.isTapped } shouldBe 1
            return lands[if (painfulFirst) 0 else 1].isTapped
        }
        val painful = mapOf(
            "damage to its controller" to taps(black then hurtsYou),
            "damage to you" to taps(black then Effects.DealDamage(1, EffectTarget.PlayerRef(Player.You))),
            "life loss" to taps(black then Effects.LoseLife(1, EffectTarget.PlayerRef(Player.Each))),
            "damage while a condition holds" to taps(black then Effects.If(Conditions.Not(ogre), hurtsYou)),
            "damage when it becomes tapped" to taps(black) {
                triggeredAbility { trigger = Triggers.self.becomesTapped(); effect = hurtsYou }
            },
        )
        for ((how, card) in painful) for (first in listOf(true, false)) {
            fact("$how: the painless land is tapped, ${if (first) "even with the painful one first" else "with the painful one last"}") {
                tapsForBlack(card, first) shouldBe false
                you.life shouldBe 20
            }
        }
        fact("a land that would hurt you only without an Ogre is an ordinary land with one") {
            you.controls(creature(1, 1, type = "Creature — Ogre"))
            tapsForBlack(painful.getValue("damage while a condition holds"), painfulFirst = false) shouldBe true
            you.life shouldBe 20
        }
        fact("damage to someone else is no reason to spare the land") {
            tapsForBlack(taps(black then Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent))), painfulFirst = false) shouldBe true
        }
        fact("the painful land still pays when nothing else can") {
            val land = you.controls(painful.getValue("damage while a condition holds"))
            you.resolves(spell(idle, "{B}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            (land.isTapped to you.life) shouldBe (true to 19)
        }
    }

    section("Equal to an object's mana cost") {
        fun Seat.mana(): String = pool.let {
            "W".repeat(it.white) + "U".repeat(it.blue) + "B".repeat(it.black) + "R".repeat(it.red) + "G".repeat(it.green) + "C".repeat(it.colorless)
        }
        fun ofTarget(filter: TargetFilter = TargetFilter.Permanent) = instant { effect = Effects.AddManaEqualToManaCost(target(filter)) }
        fun resonance(enchants: TargetFilter = TargetFilter.Permanent) = aura(enchants = enchants) {
            triggeredAbility {
                trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
                effect = Effects.AddManaEqualToManaCost(EffectTarget.EnchantedPermanent)
            }
        }
        /** Everything [cost] can add, by the options it asks about; a single outcome asks nothing. */
        fun Section.adds(cr: String, behaviour: String, cost: String, vararg outcomes: String) = rule(cr, behaviour) {
            for ((index, outcome) in outcomes.withIndex()) {
                you.does(Effects.LoseUnspentMana())
                you.resolves(ofTarget(), you.controls(creature(1, 1, cost = cost)))
                if (outcomes.size > 1) {
                    pending<ChooseOptionDecision>().options.size shouldBe outcomes.size
                    chooseOption(index)
                }
                decision shouldBe null
                you.mana() shouldBe outcome
            }
        }
        adds("106.10", "generic mana as colorless, and each colored symbol its color", "{2}{W}{U}{U}", "WUUCC")
        adds("107.4c", "a colorless symbol as colorless", "{1}{C}{B}", "BCC")
        adds("107.3g", "X as nothing", "{X}{X}{G}", "G")
        adds("107.4d", "nothing for {0}", "{0}", "")
        adds("106.9", "a Phyrexian symbol as its color", "{1}{G/P}", "GC")
        adds("106.11", "a snow symbol as colorless", "{S}{S}{R}", "RCC")
        adds("106.8", "either half of a hybrid symbol", "{1}{W/U}", "WC", "UC")
        adds("106.8", "either half of each of several alike, asked once", "{W/U}{W/U}", "WW", "WU", "UU")
        adds("106.8", "either half of each of several unlike, asked once", "{W/U}{U/B}", "WU", "WB", "UU", "UB")
        adds("106.8", "one of a color, or the generic half as colorless", "{2/W}{2/W}", "WW", "WCC", "CCCC")
        adds("106.8", "one of a color, or one colorless", "{C/R}", "R", "C")
        adds("106.8", "either color of a hybrid Phyrexian symbol", "{R/G/P}", "R", "G")
        fact("the choice names the mana it adds") {
            you.resolves(ofTarget(), you.controls(creature(1, 1, cost = "{2/W}{2/W}")))
            with(pending<ChooseOptionDecision>()) {
                playerId shouldBe you.id
                prompt shouldBe "Choose the mana to add"
                options shouldBe listOf("Add {W}{W}", "Add {W}{C}{C}", "Add {C}{C}{C}{C}")
            }
            chooseOption(1)
            driver.events.filterIsInstance<ManaAddedEvent>().map { it.playerId to (it.white to it.colorless) } shouldBe
                listOf(you.id to (1 to 0), you.id to (0 to 2))
        }
        fact("many kinds of hybrid symbols are asked about a few at a time") {
            you.resolves(ofTarget(), you.controls(creature(1, 1, cost = "{2/W}{2/U}{2/B}{2/R}{2/G}")))
            pending<ChooseOptionDecision>().options.size shouldBe 8
            chooseOption("Add {W}{U}{B}")
            pending<ChooseOptionDecision>().options.size shouldBe 4
            chooseOption("Add {R}{C}{C}")
            you.mana() shouldBe "WUBRCC"
        }
        fact("halves that come out the same are no choice") {
            you.controls(static(ReplaceColoredMana(Color.BLACK)))
            you.resolves(ofTarget(), you.controls(creature(1, 1, cost = "{1}{W/U}{W/U}")))
            you.mana() shouldBe "BBC"
        }
        rule("202.1b", "an object with no mana cost adds nothing") {
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Saproling")))
            for (thing in listOf(you.controls(land("Basic Land — Forest")), you.tokens.single())) {
                you.resolves(ofTarget(), thing)
                you.floatingMana shouldBe 0
            }
        }
        rule("708.2a", "nor does a face-down one, not even once it has left") {
            val spy = you.controls(creature(5, 5, cost = "{3}{R}"))
            you.does(spy) { Effects.TurnFaceDown(it) }
            you.resolves(ofTarget(), spy)
            you.floatingMana shouldBe 0
            you.resolves(resonance(), spy)
            advanceToNextTurn(); advanceToNextTurn()
            you.casts(destroySpell, spy)
            resolve()
            (spy.inGraveyard to you.floatingMana) shouldBe (true to 0)
        }
        rule("707.2", "a copy has the cost it copied, a token or not") {
            val model = you.controls(creature(3, 3, cost = "{1}{B}{G}"))
            you.does(model) { Effects.CreateTokenCopyOfTarget(it) }
            you.resolves(ofTarget(), you.tokens.single())
            you.mana() shouldBe "BGC"
            val other = you.controls(creature(1, 1, cost = "{W}"))
            you.does(model) { Effects.EachPermanentBecomesCopyOfTarget(it, affected = EffectTarget.SpecificEntity(other.id)) }
            you.resolves(ofTarget(), other)
            you.mana() shouldBe "BBGGCC"
        }
        fact("a transformed permanent uses the face that is up") {
            val wolf = you.controls(CardDefinition.doubleFacedPermanent(creature(1, 1, cost = "{1}{G}"), creature(2, 2, cost = "")))
            you.does(wolf) { Effects.Transform(it) }
            you.resolves(ofTarget(), wolf)
            you.mana() shouldBe ""
            you.does(wolf) { Effects.Transform(it) }
            you.resolves(ofTarget(), wolf)
            you.mana() shouldBe "GC"
        }
        rule("716.4", "a creature with an Adventure uses its own cost") {
            you.resolves(ofTarget(), you.controls(creature(1, 1, cost = "{1}{R}") {
                adventure("Quest") { manaCost = "{U}"; typeLine = "Sorcery — Adventure"; spell { effect = idle } }
            }))
            you.mana() shouldBe "RC"
        }
        rule("709.5", "a Room uses the cost of what is unlocked") {
            val room = you.casts(card("Shed // Cellar") {
                layout = CardLayout.SPLIT
                face("Shed") { manaCost = "{1}{W}"; typeLine = "Enchantment — Room" }
                face("Cellar") { manaCost = "{3}{B}"; typeLine = "Enchantment — Room" }
            }, paying = "{1}{W}") { copy(faceIndex = 0) }
            resolve()
            you.resolves(ofTarget(), room)
            you.mana() shouldBe "WC"
        }
        rule("709.4b", "a split card elsewhere uses both halves together") {
            val card = you.hasInGraveyard(card("Give // Take") {
                layout = CardLayout.SPLIT
                face("Give") { manaCost = "{G}"; typeLine = "Sorcery"; spell { effect = idle } }
                face("Take") { manaCost = "{1}{U}"; typeLine = "Sorcery"; spell { effect = idle } }
            })
            you.resolves(ofTarget(TargetFilter.CardInGraveyard), card)
            you.mana() shouldBe "UGC"
        }
        rule("107.3a", "a spell on the stack counts the X announced for it") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(Filter.Instant)
                    effect = Effects.AddManaEqualToManaCost(EffectTarget.TriggeringEntity)
                }
            })
            you.casts(instant("{X}{R}") { effect = idle }, x = 3)
            resolveTop()
            you.mana() shouldBe "RCCC"
        }

        rule("505.1a", "from an Aura, at the first main phase of its controller's turn only") {
            val theirs = opponent.controls(creature(2, 2, cost = "{1}{G}"))
            you.resolves(resonance(), theirs)
            advanceToNextTurn()
            (stackSize to opponent.floatingMana) shouldBe (0 to 0)
            advanceToNextTurn()
            stackSize shouldBe 1
            you.floatingMana shouldBe 0
            resolve()
            (you.mana() to opponent.mana()) shouldBe ("GC" to "")
            advanceTo(Step.POSTCOMBAT_MAIN)
            (stackSize to you.floatingMana) shouldBe (0 to 0)
        }
        rule("605.1b", "using the stack, as no mana ability triggered it") {
            val host = you.controls(creature(2, 2, cost = "{1}{G}"))
            you.resolves(resonance(), host)
            advanceToNextTurn(); advanceToNextTurn()
            opponent.casts(targeting(TargetFilter.TriggeredAbilityOnStack) { Effects.CounterAbility() }, obj(state.stack.last()))
            resolve()
            you.floatingMana shouldBe 0
        }
        rule("106.4", "what isn't spent is lost as the phase ends") {
            you.resolves(resonance(), you.controls(creature(2, 2, cost = "{1}{G}")))
            advanceToNextTurn(); advanceToNextTurn()
            resolve()
            you.floatingMana shouldBe 2
            advanceTo(Step.BEGIN_COMBAT)
            you.floatingMana shouldBe 0
        }
        fact("a hybrid cost asks again every turn") {
            you.resolves(resonance(), opponent.controls(creature(2, 2, cost = "{W/U}")))
            for ((option, mana) in listOf("Add {W}" to "W", "Add {U}" to "U")) {
                advanceToNextTurn(); advanceToNextTurn()
                resolve()
                pending<ChooseOptionDecision>().playerId shouldBe you.id
                chooseOption(option)
                you.mana() shouldBe mana
            }
        }
        rule("608.2h", "the permanent as it last existed, if it and the Aura have left") {
            for (leaves in listOf<(EffectTarget) -> Effect>({ Effects.Destroy(it) }, { Effects.ReturnToHand(it) })) {
                val host = opponent.controls(creature(2, 2, cost = "{1}{G}"))
                val aura = you.resolves(resonance(), host)
                advanceToNextTurn(); advanceToNextTurn()
                you.casts(targeting(TargetFilter.Permanent) { leaves(it) }, host)
                resolve()
                (host.onBattlefield to aura.inGraveyard) shouldBe (false to true)
                you.mana() shouldBe "GC"
            }
        }
        rule("608.2h", "a copy that left still counts the cost it had copied") {
            val model = opponent.controls(creature(3, 3, cost = "{B}{B}"))
            val copy = opponent.controls(creature(1, 1, cost = "{W}"))
            you.does(model) { Effects.EachPermanentBecomesCopyOfTarget(it, affected = EffectTarget.SpecificEntity(copy.id)) }
            you.does(model) { Effects.CreateTokenCopyOfTarget(it) }
            you.resolves(resonance(), copy)
            you.resolves(resonance(), you.tokens.single())
            advanceToNextTurn(); advanceToNextTurn()
            you.casts(spell(Effects.DestroyAll(creatures)))
            resolve()
            you.mana() shouldBe "BBBB"
        }
        fact("only the Aura has left: the permanent as it is") {
            val host = you.controls(creature(2, 2, cost = "{1}{G}"))
            val aura = you.resolves(resonance(), host)
            advanceToNextTurn(); advanceToNextTurn()
            you.casts(destroySpell, aura)
            resolve()
            you.mana() shouldBe "GC"
        }
    }

    section("Replacing colored mana from spells and abilities") {
        val convert = Effects.GrantStaticAbility(ReplaceColoredMana(Color.WHITE), EffectTarget.Controller)
        fact("a printed replacement applies while its permanent has the ability") {
            you.controls(static(ReplaceColoredMana(Color.BLUE)))
            you.does(Effects.AddMana(Color.GREEN))
            you.pool.blue shouldBe 1
        }
        fact("only newly produced colored mana changes, including abilities without a tap cost") {
            you.addMana("{R}")
            you.does(convert)
            you.does(Effects.AddMana(Color.GREEN, 2) then Effects.AddColorlessMana(1))
            you.activates(you.controls(land("Basic Land — Forest")))
            you.activates(you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    manaAbility = true
                    effect = Effects.AddMana(Color.BLUE)
                }
            }))
            you.pool.red shouldBe 1
            you.pool.white shouldBe 4
            you.pool.colorless shouldBe 1
            opponent.does(Effects.AddMana(Color.GREEN))
            opponent.pool.green shouldBe 1
            advanceToNextTurn()
            you.does(Effects.AddMana(Color.GREEN))
            you.pool.green shouldBe 1
        }
        fact("the spell controller determines replacement even when someone else gets the mana") {
            you.does(convert)
            you.does(opponent) { recipient ->
                Effects.AddManaOfChoice(ManaColorSet.Specific(setOf(Color.RED)), recipient = recipient)
            }
            opponent.pool.white shouldBe 1
        }
        fact("mana another player lost is added in the new color, colorless mana as it was") {
            opponent.addMana("{U}{U}{C}")
            you.does(convert)
            you.does(opponent) { Effects.LoseUnspentMana(it, transferTo = EffectTarget.Controller) }
            (you.pool.white to you.pool.colorless) shouldBe (2 to 1)
            (you.pool.blue to opponent.floatingMana) shouldBe (0 to 0)
        }
        fact("the amount can depend on the chosen color before the output changes") {
            you.controls(creature(1, 1, cost = "{G}{G}"))
            you.does(convert)
            you.does(Effects.AddAnyColorMana(DynamicAmounts.devotionToChosenColor()))
            chooseColor(Color.GREEN)
            you.pool.white shouldBe 2
        }
        fact("automatic payment can use converted sources of different kinds") {
            you.controls(land("Basic Land — Forest"))
            you.controls(artifact {
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddMana(Color.BLUE, 2)
                }
            })
            you.does(convert)
            you.resolves(spell(gainLife(), "{W}{W}{W}"), paying = "") { copy(paymentStrategy = PaymentStrategy.AutoPay) }
            you.life shouldBe 21
        }
        fact("a separate spending permission lets converted mana pay another color") {
            you.does(convert then Effects.GrantStaticAbility(SpendManaAsColor(Color.WHITE, null), EffectTarget.Controller))
            you.does(Effects.AddMana(Color.BLACK))
            you.resolves(spell(gainLife(), "{U}"), paying = "")
            you.floatingMana shouldBe 0
            you.life shouldBe 21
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
        rule("716.3a", "as any color for an Adventure, judged by that half alone") {
            you.controls(static(SpendAnyManaTypeForSpells(Filter.Sorcery, asThoughAnyColor = true)))
            val knight = you.holds(creature(1, 1, cost = "{G}") {
                adventure("Quest") { manaCost = "{G}"; typeLine = "Sorcery — Adventure"; spell { effect = gainLife() } }
            })
            illegal { you.casts(knight, paying = "{R}") }
            you.resolves(knight, paying = "{R}") { copy(faceIndex = 0) }
            you.life shouldBe 21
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
