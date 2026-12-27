package com.wingedsheep.rules.statics

import com.wingedsheep.engine.core.CoinFlipEvent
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
import com.wingedsheep.engine.core.*
import com.wingedsheep.sdk.dsl.mechanics.*
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

/** Static abilities about activating: what it costs, how often and when, and what may be equipped, crewed or looked at. */
class ActivationStaticsTest : RulesTest({
    section("Counters on the granting permanent") {
        fact("two copies on the same creature give separate choices") {
            val host = you.controls(creature(2, 2))
            val grant = aura {
                staticAbility {
                    ability = GrantActivatedAbility(grantedActivatedAbility {
                        cost = Costs.Tap
                        effect = Effects.AddCounters(CounterType.BLOOD, 1, EffectTarget.GrantingSource)
                    })
                }
            }
            val first = you.resolves(grant, host)
            val second = you.resolves(grant, host)
            you.activates(host, index = 1)
            resolve()
            advanceToNextTurn()
            advanceToNextTurn()
            you.activates(host, index = 0)
            resolve()
            first.counters(CounterType.BLOOD) shouldBe 1
            second.counters(CounterType.BLOOD) shouldBe 1
        }
    }


    val creatures = Filter.Creature
    val bear = creature(2, 2)
    fun engine(cost: String) = artifact { activatedAbility { this.cost = Costs.Mana(cost); effect = gainLife() } }

    section("Costs") {
        fact("a nonmana activation tax requires a land per source, even after a mana reduction") {
            val rock = you.controls(engine("{1}"))
            val tax = static(IncreaseActivatedAbilityCost(Group(Filter.Artifact), Amount.Fixed(0),
                additionalSacrifice = Filter.Land))
            opponent.controls(tax)
            opponent.controls(tax)
            you.controls(static(ReduceActivatedAbilityCost(Group(Filter.Artifact), Amount.Fixed(2))))
            val first = you.controls(land())
            illegal { you.activates(rock) { copy(costPayment = costs(sacrificing = listOf(first))) } }
            val second = you.controls(land())
            you.activates(rock) { copy(costPayment = costs(sacrificing = listOf(first, second))) }
            first.inGraveyard shouldBe true
            second.inGraveyard shouldBe true
            resolve()
            you.life shouldBe 21
        }

        fact("an added land sacrifice is on top of one the ability already asks for") {
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Sacrifice(Filter.Land); effect = gainLife() } })
            opponent.controls(static(IncreaseActivatedAbilityCost(Group(Filter.Artifact), Amount.Fixed(0),
                additionalSacrifice = Filter.Land)))
            val (first, second) = List(2) { you.controls(land()) }
            illegal { you.activates(rock) { copy(costPayment = costs(sacrificing = listOf(first))) } }
            you.activates(rock) { copy(costPayment = costs(sacrificing = listOf(first, second))) }
            (first.inGraveyard && second.inGraveyard) shouldBe true
        }
        fact("a mana ability taxed a land isn't used to pay automatically") {
            val rock = you.controls(artifact {
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }
            })
            opponent.controls(static(IncreaseActivatedAbilityCost(Group(Filter.Artifact), Amount.Fixed(0),
                additionalSacrifice = Filter.Land)))
            val land = you.controls(land())
            you.canCast(you.holds(spell(gainLife(), "{G}"))) shouldBe false
            you.activates(rock) { copy(costPayment = costs(sacrificing = listOf(land))) }
            you.pool.green shouldBe 1
            land.inGraveyard shouldBe true
        }
        fact("activated abilities cost less, but never less than the floor") {
            val rock = you.controls(engine("{3}"))
            you.controls(static(ReduceActivatedAbilityCost(Group(Filter.Artifact), Amount.Fixed(5), manaFloor = 1)))
            you.activates(rock, paying = "{1}")
        }
        fact("activated abilities cost more, whoever activates them or for opponents only") {
            val (mine, theirs) = you.controls(engine("{1}")) to opponent.controls(engine("{1}"))
            you.controls(static(IncreaseActivatedAbilityCost(Group(Filter.Artifact), Amount.Fixed(1))))
            you.controls(static(IncreaseActivatedAbilityCost(Group(Filter.Artifact), Amount.Fixed(1), reach = ActivatedAbilityReach.ACTIVATED_BY_OPPONENTS)))
            you.activates(mine, paying = "{2}")
            opponent.activates(theirs, paying = "{3}")
        }
        fact("activated abilities that cost no mana cost some, and aren't offered to a player without it") {
            val healer = opponent.controls(creature(1, 1) { activatedAbility { cost = Costs.Tap; effect = gainLife() } })
            givePriorityTo(opponent)
            fun offered() = opponent.legalActions.any { it is ActivateAbility }
            offered() shouldBe true
            you.controls(static(IncreaseActivatedAbilityCost(Group(creatures), Amount.Fixed(1), reach = ActivatedAbilityReach.ACTIVATED_BY_OPPONENTS)))
            offered() shouldBe false
            illegal { opponent.activates(healer) }
            opponent.activates(healer, paying = "{1}")
        }
        rule("606.4", "loyalty abilities cost an additional +1") {
            val walker = you.controls(planeswalker(3) { loyaltyAbility(-2) { effect = gainLife() } })
            you.controls(static(LoyaltyAbilitiesCostAdditional(1)))
            you.activates(walker)
            walker.counters(CounterType.LOYALTY) shouldBe 2
        }
        fact("echo costs nothing") {
            you.controls(static(FreeKeywordCosts(Keyword.ECHO)))
            val goblin = you.resolves(creature(2, 1) { echo(ManaCost.parse("{2}")) })
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            resolve()
            chooseOption(pending<ChooseOptionDecision>().options.indexOfFirst { "{0}" in it })
            resolve()
            goblin.onBattlefield shouldBe true
        }
        rule("702.29a", "cycling, and nothing else, for less") {
            you.controls(static(ReduceActivatedAbilityCost(
                Group(Filter.Any), DynamicAmounts.fixed(2), reach = ActivatedAbilityReach.ACTIVATED_BY_YOU, keyword = Keyword.CYCLING,
            )))
            val card = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.cycling("{2}")) })
            you.takes { CycleCard(it, card.id) }
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Mana("{2}"); effect = gainLife() } })
            illegal { you.activates(rock, paying = "") }
        }
    }

    section("How often, and when") {
        rule("606.3", "loyalty abilities, twice a turn and at instant speed") {
            val walker = you.controls(planeswalker(3) { loyaltyAbility(1) { effect = gainLife() } })
            val stax = you.controls(static(LoyaltyActivationPermission(times = 2)))
            repeat(2) { you.activates(walker); resolve() }
            illegal { you.activates(walker) }
            you.does(stax) { Effects.Destroy(it) }
            you.controls(static(LoyaltyActivationPermission(instantSpeed = true)))
            advanceTo(Step.UPKEEP, opponent)
            you.activates(walker)
        }
        fact("exhaust abilities, once more") {
            val racer = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Free; isExhaust = true; effect = gainLife() } })
            you.activates(racer)
            illegal { you.activates(racer) }
            you.controls(static(ExtraOnceOnlyActivations(OnceOnlyAbilityKind.EXHAUST, extraActivations = 1)))
            you.activates(racer)
            illegal { you.activates(racer) }
        }
    }

    section("Equipment") {
        rule("702.6a", "equip for less, for nothing once a turn, or at instant speed") {
            val (one, sword) = you.controls(bear) to you.controls(equipment("{3}"))
            you.controls(static(ReduceEquipCost(1)))
            you.activates(sword, one, paying = "{2}")
            resolve()
            you.controls(static(EquipAbilitiesAtInstantSpeed))
            advanceTo(Step.UPKEEP, opponent)
            you.controls(static(FreeFirstEquipEachTurn))
            val two = you.controls(bear)
            you.activates(sword, two)
            resolve()
            you.activates(sword, one, paying = "{2}")
        }
        fact("only onto some creatures") {
            val banner = you.controls(equipment { staticAbility { ability = EquipmentAttachRestriction(creatures.legendary()) } })
            val (commoner, lord) = you.controls(bear) to you.controls(creature(2, 2, type = "Legendary Creature"))
            you.activates(banner, lord)
            resolve()
            you.activates(banner, commoner)
            resolve()
            matching(StatePredicate.IsEquipped) shouldBe setOf(lord)
            // The restriction is an ability of the Equipment, and goes with it.
            you.does(banner) { Effects.RemoveAllAbilities(it) then Effects.AttachTargetEquipmentToCreature(it, EffectTarget.SpecificEntity(commoner.id)) }
            matching(StatePredicate.IsEquipped) shouldBe setOf(commoner)
        }
    }

    section("Vehicles and Stations") {
        fun vehicle(crew: Int, text: CardBuilder.() -> Unit = {}) =
            creature(4, 4, type = "Artifact — Vehicle") { keywordAbility(KeywordAbility.crew(crew)); text() }

        rule("702.122a", "crewed by a creature worth more, or by its toughness") {
            val ship = you.controls(vehicle(3))
            val pilot = you.controls(creature(1, 1) { staticAbility { ability = CrewSaddleContribution(modifier = 2) } })
            val wall = you.controls(creature(0, 3) { staticAbility { ability = CrewSaddleContribution(CrewSaddleCharacteristic.TOUGHNESS) } })
            you.takes { CrewVehicle(it, ship.id, listOf(pilot.id)) }
            you.takes { CrewVehicle(it, ship.id, listOf(wall.id)) }
        }
        rule("602.2b", "crew and saddle cost more when activated abilities do") {
            val (ship, horse) = you.controls(vehicle(1)) to you.controls(creature(3, 3) { keywordAbility(KeywordAbility.saddle(1)) })
            val riders = List(2) { you.controls(creature(1, 1)) }
            opponent.controls(static(IncreaseActivatedAbilityCost(Group(Filter.Any), Amount.Fixed(2))))
            illegal { you.takes { CrewVehicle(it, ship.id, listOf(riders[0].id)) } }
            you.takes("{2}") { CrewVehicle(it, ship.id, listOf(riders[0].id)) }
            resolve()
            illegal { you.takes { SaddleMount(it, horse.id, listOf(riders[1].id)) } }
            you.takes("{2}") { SaddleMount(it, horse.id, listOf(riders[1].id)) }
            you.floatingMana shouldBe 0
        }
        fact("a creature that can't crew may still saddle") {
            val (ship, horse) = you.controls(vehicle(2)) to you.controls(creature(1, 3) { keywordAbility(KeywordAbility.saddle(2)) })
            val wreck = you.controls(creature(2, 2) { staticAbility { ability = GrantKeyword(AbilityFlag.CANT_CREW.name, Group.source()) } })
            driver.legalActions(you.id).single { it.action is CrewVehicle }.affordable shouldBe false
            illegal { you.takes { CrewVehicle(it, ship.id, listOf(wreck.id)) } }
            you.takes { SaddleMount(it, horse.id, listOf(wreck.id)) }
        }
        rule("702.171a", "crewed, but not saddled, by a creature worth more for crewing only") {
            val (ship, horse) = you.controls(vehicle(3)) to you.controls(creature(3, 3) { keywordAbility(KeywordAbility.saddle(3)) })
            val pilot = you.controls(creature(1, 1) { staticAbility { ability = CrewSaddleContribution(modifier = 2, costs = setOf(CrewSaddleCost.CREW)) } })
            illegal { you.takes { SaddleMount(it, horse.id, listOf(pilot.id)) } }
            you.takes { CrewVehicle(it, ship.id, listOf(pilot.id)) }
        }
        fact("crewed with a counter from something else") {
            val heart = you.controls(vehicle(3) { staticAbility { ability = AlternativeCrewCost(CounterType.LOYALTY, Filter.Planeswalker) } })
            val walker = you.controls(planeswalker(3))
            you.takes { CrewVehicle(it, heart.id, emptyList(), alternativeCostFrom = walker.id) }
            resolve()
            heart.isCreature shouldBe true
            walker.counters(CounterType.LOYALTY) shouldBe 2
        }
        rule("702.184a", "stationed with power, or with a greater toughness") {
            val ship = you.controls(artifact { station() })
            val walls = List(2) { you.controls(creature(1, 4)) }
            you.activates(ship, with = { copy(costPayment = costs(tapping = walls.take(1))) })
            resolve()
            ship.counters(CounterType.CHARGE) shouldBe 1
            you.controls(static(StationUsingToughness))
            you.activates(ship, with = { copy(costPayment = costs(tapping = walls.drop(1))) })
            resolve()
            ship.counters(CounterType.CHARGE) shouldBe 5
        }
        rule("702.184a", "stationed, but not crewed, by a creature worth three times its power") {
            val (ship, car) = you.controls(artifact { station() }) to you.controls(vehicle(3))
            val pilot = you.controls(creature(2, 2) { staticAbility { ability = CrewSaddleContribution(multiplier = 3, costs = setOf(CrewSaddleCost.STATION)) } })
            illegal { you.takes { CrewVehicle(it, car.id, listOf(pilot.id)) } }
            you.activates(ship, with = { copy(costPayment = costs(tapping = listOf(pilot))) })
            resolve()
            ship.counters(CounterType.CHARGE) shouldBe 6
        }
    }

    section("Cards exiled with it") {
        /** A permanent that exiles [filter]'s target with itself when its ability is activated. */
        fun Game.keeperOf(card: Obj, ability: StaticAbility): Obj = you.controls(creature(2, 2) {
            staticAbility { this.ability = ability }
            activatedAbility {
                cost = Costs.Free
                val chosen = target(TargetFilter.CardInGraveyard)
                effect = Effects.ExileLinkedToSource(chosen)
            }
        }).also { you.activates(it, card); resolve() }

        fact("may be cast") {
            val stolen = opponent.hasInGraveyard(spell(gainLife(), "{1}"))
            keeperOf(stolen, GrantMayCastFromLinkedExile())
            you.casts(stolen, paying = "{1}")
        }
        rule("702.16a", "lend it protection from their types") {
            val golem = keeperOf(you.hasInGraveyard(spell(gainLife())), GrantProtectionFromLinkedExiledCardTypes())
            illegal { opponent.casts(destroySpell, golem) }
        }
        fact("lend it the abilities of the one chosen") {
            val donor = you.hasInGraveyard(creature(1, 1) { activatedAbility { cost = Costs.Free; effect = gainLife(5) } })
            val koh = you.controls(creature(6, 6) {
                activatedAbility {
                    cost = Costs.Free
                    val chosen = target(TargetFilter.CardInGraveyard)
                    effect = Effects.ExileLinkedToSource(chosen)
                }
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        val pile = gather(CardSource.FromLinkedExile())
                        val one = chooseExactly(1, from = pile)
                        run(Effects.RecordChosenLinkedExile(one))
                    }
                }
                staticAbility { ability = HasAbilitiesOfChosenLinkedExiledCard() }
            })
            you.activates(koh, donor)
            resolve()
            you.activates(koh, index = 1)
            resolve()
            you.activates(koh, index = 2)
            resolve()
            you.life shouldBe 25
        }
        fact("may be looked at") {
            val thief = you.controls(creature(2, 2) {
                staticAbility { ability = MayLookAtLinkedExile }
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        move(gather(CardSource.TopOfLibrary(Amount.Fixed(1), Player.EachOpponent)), CardDestination.ToZone(Zone.EXILE),
                            faceDown = FaceDownMode.HIDDEN, linkToSource = true)
                    }
                }
            })
            you.activates(thief)
            resolve()
            val hidden = opponent.exile.single()
            listOf(you.sees(hidden), opponent.sees(hidden)) shouldBe listOf(true, false)
        }
        rule("406.3", "may be looked at by who was allowed to, whoever has this by then") {
            val box = you.controls(artifact { activatedAbility {
                cost = Costs.Free
                effect = Effects.Pipeline {
                    move(gather(CardSource.TopOfLibrary(Amount.Fixed(1), Player.EachOpponent)), CardDestination.ToZone(Zone.EXILE),
                        faceDown = FaceDownMode.HIDDEN, linkToSource = true, lookableInExile = true)
                }
            } })
            you.activates(box)
            resolve()
            opponent.does(box) { Effects.GainControl(it) }
            box.controller shouldBe opponent
            val hidden = opponent.exile.single()
            (you.sees(hidden) to opponent.sees(hidden)) shouldBe (true to false)
        }
        rule("406.3", "your own hand, face down for the opponent's turn and back for yours") {
            you.controls(artifact {
                triggeredAbility {
                    trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
                    effect = Effects.Pipeline { exile(gather(Zone.HAND), faceDown = FaceDownMode.HIDDEN, linkToSource = true) }
                }
                triggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.UPKEEP)
                    effect = Effects.Pipeline { toHand(gather(CardSource.FromLinkedExile())) }
                }
            })
            val bolt = you.holds(spell(gainLife()))
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            (bolt.zone to opponent.sees(bolt)) shouldBe (Zone.EXILE to false)
            advanceTo(Step.DRAW, whose = you)
            bolt.zone shouldBe Zone.HAND
            you.resolves(bolt)
            you.life shouldBe 21
        }
    }

    section("Chosen as it enters, or lent to others") {
        rule("702.14a", "landwalk of the chosen type") {
            val walker = you.controls(creature(2, 2))
            you.casts(aura {
                replacementEffect(EntersWithChoice(ChoiceType.BASIC_LAND_TYPE))
                staticAbility { ability = GrantLandwalkOfChosenType() }
            }, walker)
            resolve()
            chooseOption("Island")
            walker has Keyword.ISLANDWALK shouldBe true
        }
        rule("614.1c", "a replacement effect for others") {
            val exiled = RedirectZoneChange(Zone.EXILE, EventPattern.ZoneChangeEvent(Filter.Any, to = Zone.GRAVEYARD), selfOnly = true)
            you.controls(static(GrantReplacementEffect(exiled, Group(creatures))))
            you.controls(bear).let { bear ->
                you.does(bear) { Effects.Destroy(it) }
                bear.zone shouldBe Zone.EXILE
            }
        }
        rule("708.2", "face-down creatures that can't be turned face up") {
            opponent.controls(static(CantBeTurnedFaceUp(Group(creatures))))
            val morph = you.resolves(creature(5, 5, cost = "{5}") { morph = "{0}" }, paying = "{3}", with = { copy(castFaceDown = true) })
            illegal { you.takes { TurnFaceUp(it, morph.id) } }
        }
        rule("508.1c", "an attached planeswalker that can't be attacked") {
            val spark = opponent.controls(permanent("Artifact Planeswalker — Equipment") {
                startingLoyalty = 4
                staticAbility { ability = CantBeAttackedWhileAttached }
                activatedAbility { cost = Costs.Free; val bearer = target(TargetFilter.Creature); effect = Effects.AttachEquipment(bearer) }
            })
            opponent.activates(spark, opponent.controls(bear))
            resolve()
            illegal { attack(you.controls(bear), defender = spark) }
        }
        rule("601.2f", "abilities of the chosen creature cost less, and of nothing else") {
            val (chosen, other) = List(2) { you.controls(creature(1, 1) { activatedAbility { cost = Costs.Mana("{2}"); effect = gainLife() } }) }
            you.casts(enchantment {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_ON_BATTLEFIELD))
                staticAbility { ability = ReduceActivatedAbilityCost(Group.chosenCreature(), Amount.Fixed(1)) }
            })
            resolve()
            choose(chosen)
            illegal { you.activates(other, paying = "{1}") }
            you.activates(chosen, paying = "{1}")
            resolve()
            you.life shouldBe 21
        }
    }

    section("Luck and dungeons") {
        rule("705.1", "flip two coins, ignore one") {
            you.controls(static(FlipAdditionalCoins(2)))
            you.does(Effects.FlipCoin(wonEffect = gainLife(), lostEffect = gainLife()))
            if (decision is YesNoDecision) yes() // two different sides: choose one
            driver.events.filterIsInstance<CoinFlipEvent>().map { it.ignored } shouldContainExactlyInAnyOrder listOf(false, true)
            you.life shouldBe 21
        }
        rule("706.2", "roll an extra die, ignore the lowest") {
            you.controls(static(RollAdditionalDice()))
            you.does(Effects.RollDice(sides = 20))
            val dice = driver.events.filterIsInstance<DieRolledEvent>()
            dice.map { it.ignored } shouldContainExactlyInAnyOrder listOf(false, true)
            dice.single { !it.ignored }.result shouldBe dice.maxOf { it.result }
        }
        rule("701.49a", "venture only once each turn, and its rooms trigger twice") {
            you.controls(static(AdditionalDungeonRoomTriggers))
            you.controls(static(RestrictVenturesPerTurn())) // which binds opponents
            you.does(Effects.VentureIntoTheDungeon())
            chooseOption("Tomb of Annihilation") // Trapped Entry: each player loses 1 life
            resolve()
            you.life shouldBe 18
            opponent.does(Effects.VentureIntoTheDungeon())
            chooseOption("Tomb of Annihilation")
            resolve()
            opponent.does(Effects.VentureIntoTheDungeon())
            decision shouldBe null
            you.life shouldBe 17
        }
        rule("706.6", "roll three dice, ignore all but the highest") {
            you.does(Effects.RollDice(count = Amount.Fixed(3), sides = 20, keepHighestOnly = true, storeTotalAs = "total") then Effects.GainLife(Amount.VariableReference("total")))
            val dice = driver.events.filterIsInstance<DieRolledEvent>()
            dice.size shouldBe 3
            dice.single { !it.ignored }.result shouldBe dice.maxOf { it.result }
            you.life shouldBe 20 + dice.maxOf { it.result }
        }
        rule("901.9", "a planar die rolls no number, and an extra one is no extra die for anything else") {
            you.controls(static(RollAdditionalDice(planarOnly = true)))
            you.does(Effects.RollPlanarDie())
            driver.events.filterIsInstance<DieRolledEvent>() shouldBe emptyList()
            you.does(Effects.RollDice(sides = 20))
            driver.events.filterIsInstance<DieRolledEvent>().size shouldBe 1
        }
    }
})
