package com.wingedsheep.rules.designations

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.battlefield.playerModes
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.GameRng
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantHexproofToController
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.ScaleCounterPlacement
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.VariantEventKind
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

class VariantDeckTest : RulesTest({
    val plane = card("Quiet Plane") {
        typeLine = "Plane — Far Away"
        triggeredAbility {
            trigger = VariantTriggers.planeswalkTo()
            effect = Effects.GainLife(2)
        }
        triggeredAbility {
            trigger = VariantTriggers.chaos()
            effect = Effects.GainLife(3)
        }
    }
    val phenomenon = card("Brief Encounter") {
        typeLine = "Phenomenon"
        triggeredAbility {
            trigger = VariantTriggers.encounter()
            effect = Effects.GainLife(5)
        }
    }
    val scheme = card("Sudden Advantage") {
        typeLine = "Scheme"
        triggeredAbility {
            trigger = VariantTriggers.setInMotion()
            effect = Effects.GainLife(4)
        }
    }
    val ongoing = card("Lingering Advantage") {
        typeLine = "Ongoing Scheme"
        triggeredAbility {
            trigger = Triggers.you.beginningOf(Step.END)
            effect = VariantEffects.abandonScheme()
        }
    }

    fun Game.start(planes: List<CardDefinition> = emptyList(), schemes: List<CardDefinition> = emptyList()) {
        (planes + schemes).distinct().forEach(::register)
        val library = Deck(you.library.map { it.name!! })
        val config = GameConfig(
            players = seats.map { PlayerConfig("Seat ${it.id}", library) },
            startingPlayerIndex = 0, startingHandSize = 0, skipMulligans = true, seed = 17,
            planarDeck = planes.map { it.name }, schemeDeck = schemes.map { it.name }
        )
        val game = GameInitializer(driver.cardRegistry).initializeGame(config)
        driver.replaceState(ActionProcessor(driver.services).beginGame(game.state, game.events).state)
        driver.passEmptyOpeningHands()
        advanceTo(Step.PRECOMBAT_MAIN)
    }

    fun Game.roll(face: Int) {
        val rng = generateSequence(0L) { it + 1 }.map { GameRng.seeded(it) }.first { it.nextInt(6).first == face }
        driver.replaceState(state.copy(rng = rng))
        val action = driver.legalActions(activePlayer.id).single { it.action is TakePlayerAction && it.affordable }
        submit(action.action)
    }

    section("Planechase") {
        fact("each player records their own answer on the current plane") {
            val choices = card("Changing Choices") {
                typeLine = "Plane — Far Away"
                triggeredAbility {
                    trigger = VariantTriggers.chaos()
                    effect = VariantEffects.recordMode("sky")
                }
            }
            start(listOf(choices))
            val id = state.faceUpVariants.single()
            you.does(VariantEffects.chaos())
            state.getEntity(id)!!.playerModes() shouldBe mapOf(you.id to "sky")
            advanceToNextTurn()
            opponent.does(VariantEffects.chaos())
            state.getEntity(id)!!.playerModes() shouldBe mapOf(you.id to "sky", opponent.id to "sky")
        }
        fact("an invitation to planeswalk has no effect outside Planechase") {
            you.does(Effects.May(VariantEffects.planeswalk()))
            decision shouldBe null
            state.variants shouldBe null
        }

        rule("901.5", "the starting plane does not trigger and never becomes a permanent") {
            start(listOf(phenomenon, plane))
            val id = state.faceUpVariants.single()
            obj(id).name shouldBe plane.name
            obj(id).zone shouldBe Zone.COMMAND
            state.getBattlefield().contains(id) shouldBe false
            you.life shouldBe 20
            plane.typeLine.subtypes.single().value shouldBe "Far Away"
            you.does(VariantEffects.chaos())
            you.life shouldBe 23
            advanceToNextTurn()
            state.projectedState.getController(id) shouldBe opponent.id
            opponent.does(VariantEffects.chaos())
            opponent.life shouldBe 23
        }
        rule("901.7", "a plane reduces the cost of matching spells from the command zone") {
            val cheap = card("Low Gravity") {
                typeLine = "Plane — Far Away"
                staticAbility {
                    ability = ModifySpellCost(
                        SpellCostTarget.AnyCaster(GameObjectFilter.Creature), CostModification.ReduceGeneric(2)
                    )
                }
            }
            start(listOf(cheap))
            you.resolves(creature(1, 1, cost = "{3}"), paying = "{1}").onBattlefield shouldBe true
        }
        rule("901.7", "a plane grants ascend without contributing to the permanent count") {
            val high = card("High Ground") {
                typeLine = "Plane — Far Away"
                keywords(Keyword.ASCEND)
            }
            start(listOf(high))
            repeat(9) { you.controls(land()) }
            you.does(Effects.If(Conditions.YouHaveCitysBlessing, Effects.GainLife(1)))
            you.life shouldBe 20
            you.resolves(artifact())
            you.does(Effects.If(Conditions.YouHaveCitysBlessing, Effects.GainLife(1)))
            you.life shouldBe 21
        }
        rule("901.7", "a plane can hold creatures phased out until a player planeswalks") {
            val mist = card("Passing Mist") {
                typeLine = "Plane — Far Away"
                triggeredAbility {
                    trigger = VariantTriggers.chaos()
                    effect = Effects.Pipeline {
                        val all = gather(GameObjectFilter.Creature)
                        run(Effects.ForEachInCollection(all, Effects.PhaseOutUntilLeaves(EffectTarget.IterationEntity)))
                    }
                }
            }
            start(listOf(mist, mist))
            val bear = you.controls(creature(2, 2))
            you.does(VariantEffects.chaos())
            state.getBattlefield().contains(bear.id) shouldBe false
            you.does(VariantEffects.planeswalk())
            state.getBattlefield().contains(bear.id) shouldBe true
        }
        rule("702.26a", "a plane's phase-in lock ends on departure even if the return trigger is countered") {
            val fog = card("Lingering Fog") {
                typeLine = "Plane — Far Away"
                triggeredAbility {
                    trigger = VariantTriggers.chaos()
                    effect = Effects.Pipeline {
                        val all = gather(GameObjectFilter.Creature)
                        run(Effects.ForEachInCollection(all, Effects.PhaseOutUntilLeaves(
                            EffectTarget.IterationEntity, returnsByAbility = true,
                        )))
                    }
                }
                triggeredAbility {
                    trigger = VariantTriggers.planeswalkAway()
                    effect = Effects.PhaseInLinkedToSource()
                }
            }
            start(listOf(fog, fog))
            val bear = opponent.controls(creature(2, 2))
            you.does(VariantEffects.chaos())
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            (bear in opponent.battlefield) shouldBe false
            opponent.casts(spell(VariantEffects.planeswalk()))
            resolveTop()
            stackSize shouldBe 1
            you.resolves(targeting(TargetFilter.ActivatedOrTriggeredAbilityOnStack) {
                Effects.CounterAbility()
            }, obj(state.stack.last()))
            (bear in opponent.battlefield) shouldBe false
            advanceToNextTurn()
            advanceToNextTurn()
            (bear in opponent.battlefield) shouldBe true
        }
        rule("901.7", "a plane replaces damage and counters for both players") {
            val double = card("Mirror World") {
                typeLine = "Plane — Far Away"
                replacementEffect(DoubleDamage(appliesTo = EventPattern.DamageEvent()))
                replacementEffect(ScaleCounterPlacement(
                    appliesTo = EventPattern.CounterPlacementEvent(counterType = null, recipient = Recipient.AnyPermanent),
                    effectsOnly = true
                ))
            }
            start(listOf(double))
            val theirs = opponent.controls(creature(1, 1))
            you.does(theirs) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
            theirs.counters() shouldBe 2
            you.resolves(damageSpell(3), opponent)
            opponent.life shouldBe 14
        }
        fact("adding a plane keeps the current plane while merging replaces the whole group") {
            val still = card("Still Water") { typeLine = "Plane — Far Away" }
            start(List(4) { still })
            val start = state.faceUpVariants.single()
            you.does(VariantEffects.addPlane())
            val pair = state.faceUpVariants
            pair.size shouldBe 2
            (start in pair) shouldBe true
            you.does(VariantEffects.mergePlanes())
            state.faceUpVariants.size shouldBe 2
            state.faceUpVariants.any { it in pair } shouldBe false
            state.variants!!.planarDeck.size shouldBe 2
        }

        fact("chaos on the next plane skips phenomena and leaves the current plane in play") {
            val still = card("Still Water") { typeLine = "Plane — Far Away" }
            start(listOf(still))
            register(plane)
            register(phenomenon)
            val start = state.faceUpVariants.single()
            driver.replaceState(state.copy(variants = state.variants!!.copy(
                planarDeck = listOf(phenomenon.name, plane.name, still.name)
            )))
            you.casts(spell(VariantEffects.chaosOnNextPlane()))
            resolveTop()
            pending<OrderObjectsDecision>().let { answer(OrderedResponse(it.id, it.objects.reversed())) }
            resolve()
            you.life shouldBe 23
            state.faceUpVariants.single() shouldBe start
            state.variants!!.planarDeck shouldBe listOf(still.name, plane.name, phenomenon.name)
        }

        fact("a blank can cause chaos until a player leaves that plane") {
            start(listOf(plane, plane))
            you.does(VariantEffects.blanksAreChaos())
            roll(3)
            resolve()
            you.life shouldBe 23
            you.does(VariantEffects.planeswalk())
            you.life shouldBe 25
            you.addMana("{1}")
            roll(3)
            stackSize shouldBe 0
            you.life shouldBe 25
        }

        fact("replacing a rolled planeswalk with chaos leaves other planeswalks intact") {
            start(listOf(plane, plane))
            val start = state.faceUpVariants.single()
            you.does(VariantEffects.replacePlaneswalkWithChaosUntilNextTurn())
            roll(0)
            resolve()
            state.faceUpVariants.single() shouldBe start
            you.life shouldBe 23
            you.does(VariantEffects.planeswalk())
            you.life shouldBe 25
            advanceToNextTurn()
            advanceToNextTurn()
            state.variants!!.replaceRollWalkUntil shouldBe null
        }

        fact("a roll trigger fires on both symbols and blanks") {
            val watch = card("Roll Watcher") {
                typeLine = "Plane — Far Away"
                triggeredAbility {
                    trigger = VariantTriggers.planarDieRolled()
                    effect = Effects.GainLife(1)
                }
            }
            start(listOf(watch))
            roll(1)
            resolve()
            you.life shouldBe 21
            you.addMana("{1}")
            roll(3)
            resolve()
            you.life shouldBe 22
        }

        fact("a blank trigger ignores the chaos symbol") {
            val watch = card("Blank Watcher") {
                typeLine = "Plane — Far Away"
                triggeredAbility {
                    trigger = VariantTriggers.planarDieBlank()
                    effect = Effects.GainLife(1)
                }
            }
            start(listOf(watch))
            roll(1)
            stackSize shouldBe 0
            you.addMana("{1}")
            roll(3)
            resolve()
            you.life shouldBe 21
        }

        rule("901.7", "a land tapped by hand makes the extra mana a plane adds") {
            val fertile = card("Fertile Ground") {
                typeLine = "Plane — Far Away"
                staticAbility { ability = AdditionalManaOnSourceTap(GameObjectFilter.Land) }
            }
            start(listOf(fertile))
            val source = you.controls(land {
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }
            })
            you.activates(source)
            you.pool.green shouldBe 2
        }
        rule("608.2h", "an ability on the stack reads the counters of the plane it left") {
            val volcano = card("Rumbling Peak") {
                typeLine = "Plane — Far Away"
                triggeredAbility {
                    trigger = VariantTriggers.chaos()
                    effect = Effects.GainLife(DynamicAmounts.countersOnSelf(CounterType.CHARGE))
                }
            }
            start(listOf(volcano, volcano))
            val left = obj(state.faceUpVariants.single()).withCounters(CounterType.CHARGE, 3)
            you.casts(spell(VariantEffects.chaos()))
            resolveTop()
            stackSize shouldBe 1
            you.casts(spell(VariantEffects.planeswalk()))
            resolveTop()
            (left.id in state.faceUpVariants) shouldBe false
            resolve()
            you.life shouldBe 23
            obj(state.faceUpVariants.single()).counters(CounterType.CHARGE) shouldBe 0
        }
        rule("901.11", "the starting plane was not planeswalked to this turn") {
            val fresh = card("New Shore") {
                typeLine = "Plane — Far Away"
                triggeredAbility {
                    trigger = VariantTriggers.chaos()
                    interveningIf = Conditions.SourceEnteredThisTurn
                    effect = Effects.GainLife(1)
                }
            }
            start(listOf(fresh, fresh))
            you.does(VariantEffects.chaos())
            you.life shouldBe 20
            you.does(VariantEffects.planeswalk())
            you.does(VariantEffects.chaos())
            you.life shouldBe 21
        }
        rule("901.11", "adding a plane is planeswalking, so what was phased out until then returns") {
            val mist = card("Rolling Mist") {
                typeLine = "Plane — Far Away"
                triggeredAbility {
                    trigger = VariantTriggers.chaos()
                    effect = Effects.Pipeline {
                        val all = gather(GameObjectFilter.Creature)
                        run(Effects.ForEachInCollection(all, Effects.PhaseOutUntilLeaves(EffectTarget.IterationEntity)))
                    }
                }
            }
            start(listOf(mist, mist))
            val bear = you.controls(creature(2, 2))
            you.does(VariantEffects.chaos())
            (bear in you.battlefield) shouldBe false
            you.does(VariantEffects.addPlane())
            state.faceUpVariants.size shouldBe 2
            (bear in you.battlefield) shouldBe true
        }
        fact("the planar controller orders the revealed cards on the bottom") {
            val other = card("Second Encounter") { typeLine = "Phenomenon" }
            val still = card("Still Water") { typeLine = "Plane — Far Away" }
            start(listOf(still))
            listOf(phenomenon, other, plane).forEach(::register)
            driver.replaceState(state.copy(variants = state.variants!!.copy(
                planarDeck = listOf(phenomenon.name, other.name, plane.name, still.name)
            )))
            you.casts(spell(VariantEffects.addPlane()))
            resolveTop()
            val asked = pending<OrderObjectsDecision>()
            asked.playerId shouldBe you.id
            asked.objects.map { asked.cardInfo!![it]!!.name } shouldBe listOf(phenomenon.name, other.name)
            answer(OrderedResponse(asked.id, asked.objects.reversed()))
            state.variants!!.planarDeck shouldBe listOf(still.name, other.name, phenomenon.name)
            resolve()
            you.life shouldBe 22
        }

        rule("901.9", "the first roll is free, the next costs one, and a new turn resets the count") {
            start(listOf(plane, plane))
            roll(1)
            stackSize shouldBe 1
            resolve()
            you.life shouldBe 23
            state.variants!!.rolls shouldBe 1
            driver.legalActions(you.id).any { it.action is TakePlayerAction && it.affordable } shouldBe false
            you.addMana("{1}")
            roll(3)
            stackSize shouldBe 0
            state.variants!!.rolls shouldBe 2
            advanceToNextTurn()
            state.variants!!.rolls shouldBe 0
            roll(2)
        }
        rule("312.7", "the die uses the stack and a phenomenon waits for its encounter ability") {
            start(listOf(plane, phenomenon))
            val first = state.faceUpVariants.single()
            roll(0)
            state.faceUpVariants.single() shouldBe first
            resolveTop()
            obj(state.faceUpVariants.single()).name shouldBe phenomenon.name
            resolve()
            obj(state.faceUpVariants.single()).name shouldBe plane.name
            you.life shouldBe 27
        }
    }

    section("Schemes") {
        rule("904.8", "a face-up scheme protects its controller only until it is abandoned") {
            val shield = card("Temporary Shield") {
                typeLine = "Ongoing Scheme"
                staticAbility { ability = GrantHexproofToController }
                triggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.END)
                    effect = VariantEffects.abandonScheme()
                }
            }
            start(schemes = listOf(shield))
            illegal { opponent.casts(damageSpell(1), you) }
            you.resolves(damageSpell(1), you)
            you.life shouldBe 19
            advanceTo(Step.END)
            resolve()
            opponent.resolves(damageSpell(1), you)
            you.life shouldBe 18
        }
        rule("701.32b", "setting a face-up scheme in motion again repeats its trigger without drawing another scheme") {
            val echo = card("Echo") {
                typeLine = "Ongoing Scheme"
                triggeredAbility {
                    trigger = VariantTriggers.nonOngoingSchemeSetInMotion()
                    effect = VariantEffects.abandonScheme() then VariantEffects.repeatScheme()
                }
            }
            start(schemes = listOf(echo))
            register(scheme)
            driver.replaceState(state.copy(variants = state.variants!!.copy(schemeDeck = listOf(scheme.name))))
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            if (decision is OrderTriggersDecision) {
                answer(TriggerOrderResponse(pending<OrderTriggersDecision>().id, listOf(0, 1)))
            }
            resolve()
            you.life shouldBe 28
            state.faceUpVariants.size shouldBe 0
            state.variants!!.schemeDeck shouldBe listOf(echo.name, scheme.name)
        }
        rule("701.32c", "a scheme revealed second only sees the third scheme set in motion") {
            val instant = card("No Effect") { typeLine = "Scheme" }
            val observer = card("Witness") {
                typeLine = "Ongoing Scheme"
                triggeredAbility {
                    trigger = VariantTriggers.nonOngoingSchemeSetInMotion()
                    effect = Effects.GainLife(1)
                }
            }
            start(schemes = listOf(instant))
            register(observer)
            driver.replaceState(state.copy(variants = state.variants!!.copy(
                schemeDeck = listOf(instant.name, observer.name, instant.name)
            )))
            you.does(VariantEffects.tripleNextScheme())
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            state.faceUpVariants.size shouldBe 3
            stackSize shouldBe 1
            resolve()
            you.life shouldBe 21
            obj(state.faceUpVariants.single()).name shouldBe observer.name
            state.variants!!.pendingSchemeTriples shouldBe 0
        }
        rule("616.1f", "two effects that triple the next scheme set five in motion") {
            start(schemes = List(6) { scheme })
            resolve()
            repeat(2) { you.does(VariantEffects.tripleNextScheme()) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            state.faceUpVariants.size shouldBe 5
            state.variants!!.pendingSchemeTriples shouldBe 0
        }
        rule("904.10", "the scheme waits for its trigger before returning to the bottom") {
            start(schemes = listOf(scheme))
            stackSize shouldBe 1
            obj(state.faceUpVariants.single()).zone shouldBe Zone.COMMAND
            resolve()
            you.life shouldBe 24
            state.faceUpVariants.size shouldBe 0
            state.variants!!.schemeDeck shouldBe listOf(scheme.name)
            driver.events.filterIsInstance<VariantDeckEvent>().last().kind shouldBe VariantEventKind.COMPLETE
            advanceToNextTurn()
            stackSize shouldBe 0
        }
        rule("904.11", "an ongoing scheme has abilities until it is abandoned") {
            start(schemes = listOf(ongoing))
            state.faceUpVariants.size shouldBe 1
            advanceTo(Step.END)
            resolve()
            state.faceUpVariants.size shouldBe 0
            state.variants!!.schemeDeck shouldBe listOf(ongoing.name)
            driver.events.filterIsInstance<VariantDeckEvent>().last().kind shouldBe VariantEventKind.ABANDON
        }
    }
})
