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
        fact("none, from two lands that copy each other's colors") {
            val pools = List(2) { you.controls(land { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddManaOfColorLandsCouldProduce(LandControllerScope.YOU) } }) }
            you.activates(pools[0])
            (decision to you.floatingMana) shouldBe (null to 0)
        }
    }

    section("Mana equal to an enchanted permanent's mana cost") {
        fact("the mana cost is still known when the host dies in response") {
            val host = you.controls(creature(2, 2, cost = "{2}{U}"))
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
                    effect = Effects.AddEnchantedManaCost()
                }
            }, host)
            advanceToNextTurn()
            advanceToNextTurn()
            stackSize shouldBe 1
            opponent.resolves(damageSpell(2), host)
            host.onBattlefield shouldBe false
            (you.pool.blue to you.pool.colorless) shouldBe (1 to 2)
        }
        fact("X is zero, generic mana is colorless and each hybrid gives its own choice") {
            val creature = you.controls(creature(2, 2, cost = "{X}{2}{W}{G/P}{U/R}{U/R}{2/B}"))
            you.resolves(aura {
                triggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
                    effect = Effects.AddEnchantedManaCost()
                }
            }, creature)
            advanceToNextTurn()
            advanceToNextTurn()
            stackSize shouldBe 1
            resolve()
            chooseColor(Color.RED)
            chooseColor(Color.BLUE)
            chooseOption(0)
            listOf(you.pool.white, you.pool.green, you.pool.red, you.pool.blue, you.pool.colorless) shouldBe listOf(1, 1, 1, 1, 4)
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
