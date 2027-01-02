package com.wingedsheep.rules.effects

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

/** Effects that gather some cards or permanents, narrow them down, and then act on what is left. */
class CollectionTest : RulesTest({

    /** An artifact that exiles what [source] gathers. */
    fun exiler(source: CardSource, cost: AbilityCost = Costs.Free) = artifact {
        activatedAbility {
            this.cost = cost
            effect = Effects.Pipeline { exile(gather(source)) }
        }
    }

    section("One for each") {
        fact("creature it holds true for") {
            val (small, large) = you.controls(creature(2, 2)) to opponent.controls(creature(3, 3))
            you.does(Effects.Pipeline {
                val (noted) = forEachInGroupCollecting(Group(Filter.Creature)) {
                    listOf(storeEntity(onlyIf = Conditions.CompareAmounts(DynamicAmounts.powerOf(EffectTarget.IterationEntity), ComparisonOperator.LTE, 2)))
                }
                destroy(noted)
            })
            (small.onBattlefield to large.onBattlefield) shouldBe (false to true)
        }
        rule("400.3", "library its cards belong to, which is then shuffled") {
            val stolen = opponent.controls(creature(2, 2))
            you.does(stolen) { Effects.GainControl(it) }
            stolen.controller shouldBe you
            val order = opponent.library
            you.does(Effects.Pipeline { move(gather(Filter.Creature), CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled)) })
            (stolen in opponent.library) shouldBe true
            (opponent.library - stolen) shouldNotBe order
        }
    }
    section("What was used to pay") {
        fact("the creatures tapped") {
            val pair = List(2) { you.controls(creature(1, 1)) }
            you.activates(you.controls(exiler(CardSource.TappedAsCost, Costs.TapPermanents(2, Filter.Creature)))) {
                copy(costPayment = costs(tapping = pair))
            }
            resolve()
            you.exile.toSet() shouldBe pair.toSet()
        }
        fact("the permanents sacrificed") {
            val bear = you.controls(creature(1, 1))
            you.activates(you.controls(exiler(CardSource.SacrificedThisWay, Costs.Sacrifice(Filter.Creature)))) {
                copy(costPayment = costs(sacrificing = listOf(bear)))
            }
            resolve()
            bear.zone shouldBe Zone.EXILE
        }
        fact("the cards exiled") {
            val card = you.hasInGraveyard(land())
            you.activates(you.controls(artifact {
                activatedAbility {
                    cost = Costs.ExileFromGraveyard(1)
                    effect = Effects.Pipeline { toHand(gather(CardSource.ExiledAsCost)) }
                }
            })) { copy(costPayment = costs(exiling = listOf(card))) }
            resolve()
            card.zone shouldBe Zone.HAND
        }
        rule("702.51c", "the creatures that convoked the spell") {
            val bear = you.controls(creature(1, 1))
            you.casts(instant("{1}", text = { keywords(Keyword.CONVOKE) }) {
                effect = Effects.Pipeline { exile(gather(CardSource.CreaturesThatConvokedSource)) }
            }, paying = "") {
                copy(alternativePayment = AlternativePaymentChoice(convokedCreatures = mapOf(bear.id to ConvokePayment())))
            }
            resolve()
            bear.zone shouldBe Zone.EXILE
        }
        rule("702.122a", "the creatures that crewed a Vehicle") {
            val pilot = you.controls(creature(3, 3))
            val vehicle = you.controls(creature(4, 4, type = "Artifact — Vehicle") {
                keywordAbility(KeywordAbility.crew(3))
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline { exile(gather(CardSource.CreaturesThatCrewedOrSaddledSource)) }
                }
            })
            you.takes { CrewVehicle(it, vehicle.id, listOf(pilot.id)) }
            resolve()
            you.activates(vehicle)
            resolve()
            pilot.zone shouldBe Zone.EXILE
        }
        rule("702.167c", "the materials a permanent was crafted from") {
            val landmark = you.controls(
                CardDefinition.doubleFacedPermanent(
                    frontFace = artifact { craft(Filter.Artifact, "{2}", count = 1) },
                    backFace = artifact {
                        activatedAbility {
                            cost = Costs.Free
                            effect = Effects.Pipeline { toHand(gather(CardSource.CraftedMaterials)) }
                        }
                    },
                )
            )
            val material = you.hasInGraveyard(artifact())
            you.activates(landmark, paying = "{2}") { copy(costPayment = costs(exiling = listOf(material))) }
            resolve()
            you.takes { ActivateAbility(it, landmark.id, driver.legalActions(it).map { a -> a.action }.filterIsInstance<ActivateAbility>().single { a -> a.sourceId == landmark.id }.abilityId) }
            resolve()
            material.zone shouldBe Zone.HAND
        }
        rule("702.66a", "cards exiled for delve, remembered by the creature they paid for") {
            val whale = creature(3, 3, cost = "{2}") {
                keywords(Keyword.DELVE)
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { toHand(gather(CardSource.FromLinkedExile())) } }
            }
            val (paid, other) = you.hasInGraveyard(land()) to you.hasInExile(land())
            val cast = you.resolves(whale, paying = "{1}", with = { copy(alternativePayment = AlternativePaymentChoice(delvedCards = listOf(paid.id))) })
            you.activates(cast)
            resolve()
            (paid.zone to other.zone) shouldBe (Zone.HAND to Zone.EXILE)
        }
    }

    section("Where they are") {
        fact("a player's permanents, or those attached to one") {
            val bear = you.controls(creature(1, 1))
            val theirs = opponent.controls(creature(1, 1))
            val sword = you.controls(equipment())
            you.activates(sword, bear)
            resolve()
            you.does(bear) { Effects.Pipeline { exile(gather(CardSource.AttachedTo(it))) } }
            sword.zone shouldBe Zone.EXILE
            you.does(Effects.Pipeline { exile(gather(CardSource.ControlledPermanents(Player.You))) })
            listOf(bear.zone, theirs.zone) shouldBe listOf(Zone.EXILE, Zone.BATTLEFIELD)
        }
        fact("a multi-zone gather counts a creature spell on the shared stack only once") {
            you.hasInGraveyard(creature(1, 1))
            opponent.hasInGraveyard(creature(1, 1))
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.casts(Filter.Creature)
                effect = Effects.Pipeline {
                    val creatures = gather(CardSource.FromMultipleZones(
                        listOf(Zone.STACK, Zone.GRAVEYARD), Player.Each, Filter.Creature
                    ))
                    run(Effects.GainLife(creatures.count))
                }
            } })
            you.resolves(creature(2, 2))
            you.life shouldBe 23
        }
        fact("several zones at once") {
            val cards = listOf(you.holds(creature(1, 1)), you.hasInGraveyard(creature(1, 1)))
            val land = you.hasInGraveyard(land())
            you.does(Effects.Pipeline {
                exile(gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), filter = Filter.Creature)))
            })
            you.exile.toSet() shouldBe cards.toSet()
            land.inGraveyard shouldBe true
        }
        fact("creatures of either color return once from all graveyards under their owners' control") {
            val red = you.hasInGraveyard(creature(1, 1, cost = "{R}"))
            val black = opponent.hasInGraveyard(creature(1, 1, cost = "{B}"))
            val both = opponent.hasInGraveyard(creature(1, 1, cost = "{B}{R}") {
                countsEach(Triggers.self.enters())
            })
            val green = you.hasInGraveyard(creature(1, 1, cost = "{G}"))
            val rock = opponent.hasInGraveyard(artifact("{R}"))
            you.does(Effects.Pipeline {
                val cards = gather(CardSource.FromZone(
                    Zone.GRAVEYARD, Player.Each, Filter.Creature.withAnyColor(Color.BLACK, Color.RED)
                ))
                move(cards, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
            })
            you.creatures shouldBe listOf(red)
            opponent.creatures shouldContainExactlyInAnyOrder listOf(black, both)
            opponent.counters(CounterType.ENERGY) shouldBe 1
            (green.inGraveyard to rock.inGraveyard) shouldBe (true to true)
        }
        fact("the bottom of a library") {
            val bottom = you.library.last()
            you.does(Effects.Pipeline { exile(gather(CardSource.BottomOfLibrary(Amount.Fixed(1)))) })
            bottom.zone shouldBe Zone.EXILE
        }
        fact("the targets") {
            val bear = opponent.controls(creature(1, 1))
            you.does(bear) { Effects.Pipeline { exile(gather(CardSource.ChosenTargets)) } }
            bear.zone shouldBe Zone.EXILE
        }
        rule("608.2h", "an effect can identify the last controller of a permanent it just exiled") {
            val stolen = opponent.controls(creature(2, 2))
            you.does(stolen) { Effects.GainControl(it) }
            you.does(stolen) { Effects.Pipeline {
                exile(gather(CardSource.ChosenTargets))
                val mine = filter(gather(CardSource.ChosenTargets), Filter.Any.youControl().currentlyIn(Zone.EXILE))
                run(Effects.GainLife(mine.count))
            } }
            stolen.zone shouldBe Zone.EXILE
            you.life shouldBe 21
        }
        fact("what this effect put onto the battlefield") {
            val bear = you.controls(creature(1, 1))
            you.does(
                Patterns.Library.manifestDread(markEntered = true) then Effects.Pipeline {
                    run(Effects.AddCountersToCollection(gather(CardSource.EnteredViaThisResolution), CounterType.PLUS_ONE_PLUS_ONE, 1))
                }
            )
            choose((decision as SelectCardsDecision).options.first().let(::obj))
            you.creatures.map { it.power }.toSet() shouldBe setOf(1, 3)
            bear.counters() shouldBe 0
        }
        fact("what a named earlier step collected") {
            val card = you.hasInGraveyard(land())
            you.does(Effects.Pipeline {
                gather(Zone.GRAVEYARD, name = "found")
                toHand(gather(CardSource.FromVariable("found")))
            })
            card.zone shouldBe Zone.HAND
        }
        fact("everything attached to them too, or all but the chosen targets") {
            val host = you.controls(creature(2, 2))
            val sword = you.controls(equipment())
            you.activates(sword, host)
            resolve()
            val bystander = you.controls(artifact())
            you.does(Effects.DestroyAllAndAttached(Filter.Creature))
            listOf(host, sword, bystander).map { it.inGraveyard } shouldBe listOf(true, true, false)
            val (kept, lost) = List(2) { opponent.controls(creature(1, 1)) }
            you.does(kept) { Effects.Pipeline { destroy(gather(CardSource.BattlefieldMatching(Filter.Creature, excludeChosenTargets = true))) } }
            listOf(kept, lost).map { it.onBattlefield } shouldBe listOf(true, false)
        }
        fact("what a player could sacrifice, or a graveyard without what was just sacrificed") {
            opponent.controls(static(CantBeSacrificed(Group(Filter.Creature))))
            opponent.controls(creature(1, 1))
            you.does(opponent) { Effects.Pipeline {
                ifNotEmpty(gather(CardSource.ControlledPermanents(Player.TargetPlayer, Filter.Creature, forSacrifice = true))) { run(gainLife()) } orElse { run(gainLife(5)) }
            } }
            you.life shouldBe 25
            val old = you.hasInGraveyard(artifact())
            val paid = you.controls(artifact())
            you.does(Effects.SacrificeOwn(Filter.Artifact) then Effects.Pipeline {
                toHand(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, Filter.Artifact, excludeSacrificedThisWay = true)))
            })
            listOf(old.zone, paid.zone) shouldBe listOf(Zone.HAND, Zone.GRAVEYARD)
        }
        fact("a hand and library handled without anyone looking stay hidden") {
            val held = opponent.holds(creature(1, 1))
            val cards = List(2) { opponent.hasOnTopOfLibrary(land()) }
            you.does(opponent) { Effects.Pipeline {
                val all = gather(
                    CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.LIBRARY), Player.TargetPlayer),
                    lookAudience = LookAudience.None,
                )
                val top = gather(CardSource.TopOfLibrary(1, Player.TargetPlayer), lookAudience = LookAudience.None)
                exile(exclude(all, exclude(all, top)))
            } }
            cards.map { it.zone } shouldBe listOf(Zone.LIBRARY, Zone.EXILE)
            (listOf(held) + opponent.library).filter(you::sees) shouldBe emptyList()
        }
    }

    section("As it last was") {
        rule("608.2h", "a hand filter counts the source's counters just before it left") {
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Patterns.Hand.putFromHand(
                        filter = Filter.Creature.manaValueEqualsDynamic(DynamicAmounts.countersOnSelf(CounterType.CHARGE))
                    )
                }
            }).withCounters(CounterType.CHARGE, 1)
            val match = you.holds(creature(2, 2, cost = "{2}"))
            you.holds(creature(1, 1, cost = "{1}"))
            you.holds(creature(1, 1))
            you.holds(artifact(cost = "{2}"))
            you.activates(source)
            opponent.casts(destroySpell, source)
            you.does(source) { Effects.AddCounters(CounterType.CHARGE, 1, it) }
            source.inGraveyard shouldBe true
            pending<SelectCardsDecision>().options shouldBe listOf(match.id)
            choose(match)
            resolve()
            match.onBattlefield shouldBe true
        }
        rule("608.2h", "creatures that were fighting it") {
            val attacker = opponent.controls(creature(3, 3))
            val jelly = you.controls(creature(0, 3) {
                activatedAbility {
                    cost = Costs.SacrificeSelf
                    effect = Effects.Pipeline { exile(gather(CardSource.LastKnownCombatPairedWithSource)) }
                }
            })
            advanceTo(Step.DECLARE_ATTACKERS, opponent)
            attack(attacker)
            advanceTo(Step.DECLARE_BLOCKERS)
            block(jelly to attacker)
            you.activates(jelly)
            resolve()
            attacker.zone shouldBe Zone.EXILE
        }
        rule("608.2h", "Equipment that was attached to it") {
            val hero = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.SacrificeSelf
                    effect = Effects.Pipeline { exile(gather(CardSource.LastKnownEquipmentAttachedToSource)) }
                }
            })
            val sword = you.controls(equipment())
            you.activates(sword, hero)
            resolve()
            you.activates(hero)
            resolve()
            sword.zone shouldBe Zone.EXILE
        }
        fact("the objects an earlier ability of this permanent marked") {
            val (marked, other) = List(2) { opponent.controls(creature(1, 1)) }
            val tomb = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    target(TargetFilter.Creature)
                    effect = Effects.Pipeline { run(Effects.RecordSourceObjects(gather(CardSource.ChosenTargets), "marked")) }
                }
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline { exile(gather(CardSource.SourceLinkedBattlefield("marked"))) }
                }
            })
            you.activates(tomb, marked)
            resolve()
            you.activates(tomb, index = 1)
            resolve()
            listOf(marked.zone, other.zone) shouldBe listOf(Zone.EXILE, Zone.BATTLEFIELD)
        }
    }

    section("Narrowing") {
        /** What [narrow] leaves of three creatures: a 1/3 for {1}, a 2/2 for {2} and a 3/1 for {3}. */
        fun Section.keeps(words: String, vararg kept: Int, narrow: PipelineBuilder.(CollectionSlot) -> CollectionSlot) = fact(words) {
            val creatures = List(3) { you.controls(creature(it + 1, 3 - it, cost = "{${it + 1}}")) }
            you.does(Effects.Pipeline { exile(narrow(gather(Filter.Creature))) })
            creatures.indices.filter { creatures[it].zone == Zone.EXILE } shouldBe kept.toList()
        }
        keeps("matching a filter", 1, 2) { filter(it, Filter.Creature.powerAtLeast(2)) }
        keeps("the greatest power", 2) { filter(it, CollectionFilter.GreatestPower) }
        keeps("the greatest mana value", 2) { filter(it, CollectionFilter.GreatestManaValue) }
        keeps("the least mana value", 0) { filter(it, CollectionFilter.LeastManaValue) }
        fact("the least mana value keeps ties and ignores ineligible cards") {
            val tied = listOf(you, opponent).map { it.controls(creature(2, 2, cost = "{2}")) }
            val bigger = you.controls(creature(4, 4, cost = "{4}"))
            val land = opponent.controls(land())
            you.does(Effects.Pipeline {
                exile(filter(gather(Filter.Permanent), CollectionFilter.LeastManaValue, matching = Filter.Creature))
            })
            tied.map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE)
            listOf(bigger.zone, land.zone) shouldBe listOf(Zone.BATTLEFIELD, Zone.BATTLEFIELD)
        }
        keeps("the least toughness", 2) { filter(it, CollectionFilter.LeastToughness) }
        keeps("all but another collection", 0) { exclude(it, filter(it, Filter.Creature.powerAtLeast(2))) }

        fact("all but one object") {
            val (first, second) = List(2) { you.controls(creature(1, 1)) }
            you.does(first) {
                Effects.Pipeline { exile(filter(gather(Filter.Creature), CollectionFilter.ExcludeEntity(it as EffectTarget.SingleEntity))) }
            }
            listOf(first.zone, second.zone) shouldBe listOf(Zone.BATTLEFIELD, Zone.EXILE)
        }
        fact("the last one put there") {
            val (old, new) = List(2) { you.hasInGraveyard(land()) }
            you.does(Effects.Pipeline { exile(filter(gather(Zone.GRAVEYARD), CollectionFilter.LastAdded)) })
            listOf(old.zone, new.zone) shouldBe listOf(Zone.GRAVEYARD, Zone.EXILE)
        }
        fact("those that share a creature type with the sacrificed one") {
            val elf = you.controls(creature(1, 1, type = "Creature — Elf"))
            val (kin, stranger) = opponent.controls(creature(1, 1, type = "Creature — Elf")) to opponent.controls(creature(1, 1, type = "Creature — Goblin"))
            val altar = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Sacrifice(Filter.Creature)
                    effect = Effects.Pipeline { exile(filter(gather(Filter.Creature), CollectionFilter.SharesSubtypeWithSacrificed)) }
                }
            })
            you.activates(altar) { copy(costPayment = costs(sacrificing = listOf(elf))) }
            resolve()
            listOf(kin.zone, stranger.zone) shouldBe listOf(Zone.EXILE, Zone.BATTLEFIELD)
        }
        fact("the bottom card of a graveyard") {
            val (bottom, top) = List(2) { you.hasInGraveyard(land()) }
            you.does(Effects.Pipeline { exile(filter(gather(Zone.GRAVEYARD), CollectionFilter.FirstAdded)) })
            (bottom.zone to top.zone) shouldBe (Zone.EXILE to Zone.GRAVEYARD)
        }
        fact("lands that could make mana of a type another could") {
            val forest = you.controls(land("Basic Land — Forest", name = "Forest"))
            val grove = you.controls(land("Land — Forest Island"))
            val island = you.controls(land("Basic Land — Island", name = "Island"))
            you.does(forest) {
                Effects.Pipeline {
                    val lands = gather(Filter.Land)
                    run(Effects.TapCollection(filter(lands, CollectionFilter.SharesManaTypeWith(EffectTarget.ContextTarget(0)))))
                }
            }
            listOf(forest, grove, island).map { it.isTapped } shouldBe listOf(true, true, false)
        }
        fact("when all of them, or enough of them, differ or agree in card type") {
            fun Game.gains(vararg cards: String): Int {
                val before = you.life
                cards.forEach { you.hasOnTopOfLibrary(permanent(it)) }
                you.does(Effects.Pipeline {
                    val top = gather(CardSource.TopOfLibrary(cards.size))
                    run(Effects.If(Conditions.AllInCollectionShareCardType(top), then = gainLife(1)))
                    ifNotEmpty(top, minSize = 2, countDistinctCardTypes = true) { run(gainLife(10)) }
                })
                return you.life - before
            }
            gains("Artifact", "Artifact Land") shouldBe 11
            gains("Artifact", "Artifact") shouldBe 1
            gains("Artifact", "Enchantment") shouldBe 10
            gains("Artifact") shouldBe 1
            gains() shouldBe 0
        }
        // Every player sees whether a question is pending, so skipping one may not tell what a hidden card is.
        fact("hidden cards down to none still asks, and public ones don't") {
            /** Whether you are asked to pick from what [pool] leaves of your cards. */
            fun Game.asked(pool: PipelineBuilder.() -> CollectionSlot): Boolean {
                you.does(Effects.Pipeline { toHand(chooseUpTo(1, from = pool())) })
                if (decision == null) return false
                pending<SelectCardsDecision>().options shouldBe emptyList()
                choose()
                return true
            }
            you.hasOnTopOfLibrary(creature(1, 1))
            you.holds(creature(1, 1))
            you.hasInGraveyard(creature(1, 1))
            val planeswalkers = Filter.Planeswalker
            val top = CardSource.TopOfLibrary(1)

            asked { filter(gather(top), planeswalkers) } shouldBe true
            asked { filter(gather(Zone.HAND), planeswalkers) } shouldBe true
            asked { filterSplit(gather(top), Filter.Creature).rest } shouldBe true
            asked { filter(filter(gather(top), planeswalkers), Filter.Any) } shouldBe true
            asked { gather(top).let { exclude(it, filter(it, Filter.Creature)) } } shouldBe true

            asked { filter(gather(Zone.GRAVEYARD), planeswalkers) } shouldBe false
            asked { filter(gather(Zone.HAND), Filter.Any.currentlyIn(Zone.GRAVEYARD)) } shouldBe false
            asked { filter(gather(top, revealed = true), planeswalkers) } shouldBe false
            you.does(opponent.controls(creature(1, 1))) { Effects.TurnFaceDown(it) }
            asked { filter(gather(Filter.Creature), planeswalkers) } shouldBe false
        }
        fact("only what this very permanent exiled can be its target") {
            val sage = you.controls(artifact {
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter.CardInGraveyard); effect = Effects.ExileLinkedToSource(it) }
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter(Filter.Any.exiledWithSource(), zone = Zone.EXILE)); effect = Effects.ReturnToHand(it) }
            })
            val (kept, other) = you.hasInGraveyard(creature(1, 1)) to you.hasInExile(creature(1, 1))
            you.activates(sage, kept)
            resolve()
            illegal { you.activates(sage, other, index = 1) }
            you.activates(sage, kept, index = 1)
            resolve()
            kept.zone shouldBe Zone.HAND
        }
        rule("701.21a", "all sacrificed together, except what can't be") {
            val (bear, rooted) = you.controls(creature(1, 1)) to you.controls(creature(1, 1) { staticAbility { ability = CantBeSacrificed(Group.source()) } })
            you.does(Effects.SacrificeAll(Filter.Creature))
            (bear.inGraveyard to rooted.onBattlefield) shouldBe (true to true)
        }
        fact("one chosen opponent picks across categories in another player's pool") {
            val first = you.controls(creature(1, 1))
            val second = you.controls(creature(2, 2))
            val relic = you.controls(artifact())
            you.does(Effects.Pipeline {
                val cards = gather(Zone.BATTLEFIELD)
                val chosen = chooseOnePerCategory(
                    cards, listOf(Filter.Creature, Filter.Artifact),
                    distinctPicks = true, chooser = Player.AnOpponent
                )
                toHand(chosen)
            })
            pending<SelectCardsDecision>().playerId shouldBe opponent.id
            choose(first)
            listOf(first, second, relic).map { it.zone } shouldBe listOf(Zone.HAND, Zone.BATTLEFIELD, Zone.HAND)
        }

        fact("a forced sacrifice remembers power when the player controls a borrowed creature") {
            val borrowed = opponent.controls(creature(4, 4))
            you.does(borrowed) { Effects.GainControl(it) }
            val altar = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Sacrifice(Filter.Creature)
                    effect = Effects.GainLife(DynamicAmounts.sacrificedPower())
                }
            })
            val before = you.life
            you.activates(altar)
            resolve()
            borrowed.zone shouldBe Zone.GRAVEYARD
            you.life shouldBe before + 4
        }

        fact("color matching sees the sacrificed creature as it last existed") {
            val victim = you.controls(creature(1, 1, cost = "{G}"))
            val red = you.controls(creature(1, 1, cost = "{R}"))
            val green = you.controls(creature(1, 1, cost = "{G}"))
            you.does(victim) { Effects.ChangeColor(it, setOf(Color.RED)) }
            val spell = instant(text = {
                additionalCost(Costs.additional.SacrificePermanent(Filter.Creature))
            }) {
                effect = Effects.Pipeline {
                    val pool = gather(Zone.BATTLEFIELD)
                    toHand(filter(pool, Filter.Creature.sharingColorWith(EffectTarget.SacrificedAsCost())))
                }
            }
            you.resolves(spell, with = { copy(additionalCostPayment = costs(sacrificing = listOf(victim))) })
            red.zone shouldBe Zone.HAND
            green.zone shouldBe Zone.BATTLEFIELD
        }

        fact("one for each player, without asking a player who has just one") {
            val (mine, theirs) = you.controls(creature(1, 1)) to opponent.controls(creature(1, 1))
            val extra = opponent.controls(creature(2, 2))
            you.casts(instant { effect = Effects.Pipeline {
                val pool = gather(Filter.Creature)
                val kept = chooseOnePerCategory(pool, listOf(Filter.Creature))
                toHand(exclude(pool, kept))
            } })
            resolve()
            pending<SelectCardsDecision>().playerId shouldBe opponent.id
            choose(theirs)
            listOf(mine, theirs, extra).map { it.zone } shouldBe listOf(Zone.BATTLEFIELD, Zone.BATTLEFIELD, Zone.HAND)
        }
        rule("101.4", "one from each graveyard, chosen in turn order, all entering together", players = 3) {
            fun watcher() = creature(2, 2, cost = "{3}") { countsEach(Triggers.another(Filter.Creature).enters()) }
            val (mine, theirs) = listOf(you, opponent).map { seat -> List(2) { seat.hasInGraveyard(watcher()) } }
            thirdPlayer.hasInGraveyard(creature(1, 1, cost = "{4}"))
            you.does(Effects.Pipeline {
                val chosen = collectFrom(Player.ActivePlayerFirst) {
                    chooseExactly(1, gather(Zone.GRAVEYARD, filter = Filter.Creature.manaValueAtMost(3)))
                }
                move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
            })
            for ((player, cards) in listOf(you to mine, opponent to theirs)) {
                seat(decision!!.playerId) shouldBe player
                battlefield shouldBe emptyList()
                choose(cards[1])
            }
            resolve()
            seats.map { it.battlefield } shouldBe listOf(listOf(mine[1]), listOf(theirs[1]), emptyList())
            seats.map { it.counters(CounterType.ENERGY) } shouldBe listOf(1, 1, 0)
        }
    }

    section("Choosing") {
        fact("comparing a target with an object chosen during resolution uses both projected colors") {
            val gold = opponent.controls(creature(2, 2, cost = "{G}{W}"))
            val white = you.controls(creature(1, 1, cost = "{W}"))
            val blue = you.controls(creature(1, 1, cost = "{U}"))
            val compare = instant {
                val subject = target(TargetFilter.Creature)
                effect = Effects.Pipeline {
                    val selected = chooseExactly(1, gather(Filter.Creature.youControl()), useTargetingUI = true)
                    ifThen(Conditions.TargetMatchesFilter(Filter.Any.sharingColorWith(selected.asTarget), subject)) {
                        run(gainLife())
                    }
                }
            }
            you.resolves(compare, gold)
            choose(white)
            you.life shouldBe 21
            you.does(gold) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            you.resolves(compare, gold)
            choose(white)
            you.life shouldBe 21
            you.resolves(compare, gold)
            choose(blue)
            you.life shouldBe 22
        }
        fact("any number, none included") {
            val cards = List(3) { you.hasInGraveyard(land()) }
            you.does(Effects.Pipeline { exile(chooseAnyNumber(gather(Zone.GRAVEYARD, filter = Filter.Land))) })
            choose(cards[0], cards[2])
            you.exile.toSet() shouldBe setOf(cards[0], cards[2])
        }
        fact("all of them, without asking") {
            repeat(3) { you.hasInGraveyard(land()) }
            you.does(Effects.Pipeline { exile(selectAll(gather(Zone.GRAVEYARD, filter = Filter.Land))) })
            you.exile.size shouldBe 3
        }
        fact("at random, without asking") {
            repeat(3) { you.hasInGraveyard(land()) }
            you.does(Effects.Pipeline { exile(chooseRandom(2, gather(Zone.GRAVEYARD, filter = Filter.Land))) })
            you.exile.size shouldBe 2
        }
        fact("at random from another player's hand, all of them revealed but only some discarded") {
            val fall = instant {
                val player = target(Targets.Player)
                effect = Effects.Pipeline {
                    val revealed = chooseRandom(2, from = gather(Zone.HAND, player.asPlayer))
                    reveal(revealed)
                    discard(filter(revealed, Filter.Nonland), player.asPlayer)
                }
            }
            val (swamp, bear) = opponent.holds(land()) to opponent.holds(creature(1, 1))
            fun revealed(): List<Obj> {
                you.resolves(fall, opponent)
                return driver.events.filterIsInstance<CardsRevealedEvent>().last().cardIds.map(::obj)
            }
            revealed().toSet() shouldBe setOf(swamp, bear)
            (swamp.zone to bear.zone) shouldBe (Zone.HAND to Zone.GRAVEYARD)
            repeat(3) { opponent.holds(creature(1, 1)) }
            val pair = revealed()
            pair.size shouldBe 2
            opponent.graveyard.toSet() shouldBe (pair + bear - swamp).toSet()
        }
        rule("701.24d", "up to so many from outside the game, shuffled into a library that is shuffled even for none") {
            val research = spell(Effects.Pipeline {
                move(chooseUpTo(2, from = gather(Zone.SIDEBOARD)), CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
            })
            val card = creature(1, 1).also(::register)
            val outside = List(3) { obj(driver.putCardInSideboard(you.id, card.name)) }
            driver.putCardInSideboard(opponent.id, card.name)
            fun shuffles() = driver.events.count { it is LibraryShuffledEvent && it.playerId == you.id }
            val before = shuffles()
            you.resolves(research)
            pending<SelectCardsDecision>().let { it.options.toSet() to it.maxSelections } shouldBe (outside.map { it.id }.toSet() to 2)
            choose(outside[0], outside[2])
            shuffles() - before shouldBe 1
            you.resolves(research)
            choose()
            shuffles() - before shouldBe 2
            outside.map { it.zone } shouldBe listOf(Zone.LIBRARY, Zone.SIDEBOARD, Zone.LIBRARY)
        }
        fact("one player can choose the same land for two basic land types before destruction") {
            val island = you.controls(land("Basic Land — Island", name = "Island"))
            val forest = opponent.controls(land("Basic Land — Forest", name = "Forest"))
            val dual = opponent.controls(land("Land — Forest Island"))
            you.does(Effects.Pipeline {
                val lands = gather(Filter.Land)
                destroy(chooseOnePerCategory(
                    lands, Filters.BasicLandTypes, chooser = Player.You, purpose = CategoryPickPurpose.DESTROY
                ))
            })
            repeat(2) {
                val choice = pending<SelectCardsDecision>()
                choice.playerId shouldBe you.id
                choice.prompt.endsWith("to destroy") shouldBe true
                dual.onBattlefield shouldBe true
                choose(dual)
            }
            listOf(island, forest, dual).map { it.inGraveyard } shouldBe listOf(false, false, true)
        }
        fact("one of each kind asked for") {
            val lands = listOf("Forest", "Forest", "Island").map { you.controls(land("Basic Land — $it", name = it)) }
            you.does(Effects.Pipeline {
                val all = gather(Filter.Land)
                sacrifice(exclude(all, chooseOnePerCategory(all, Filters.BasicLandTypes)))
            })
            choose(lands[0])
            lands.map { it.onBattlefield } shouldBe listOf(true, false, true)
        }

        /** With [restriction], [together] may not all be chosen, but any one of them may. */
        fun Section.limits(words: String, restriction: SelectionRestriction, vararg together: CardDefinition) = fact(words) {
            val cards = together.map { you.controls(it) }
            you.does(Effects.Pipeline {
                exile(chooseUpTo(together.size, gather(Zone.BATTLEFIELD), restrictions = listOf(restriction)))
            })
            illegal { choose(*cards.toTypedArray()) }
            choose(cards[0])
            you.exile shouldBe listOf(cards[0])
        }
        limits("no two with the same name", SelectionRestriction.OnePerCardName, land(name = "Twin"), land(name = "Twin"))
        limits("no two of the same card type", SelectionRestriction.OnePerCardType, artifact(), artifact())
        limits("no two of one basic land type", SelectionRestriction.OnePerBasicLandType, land("Land — Forest"), land("Land — Forest"))
        limits("no two of the same color", SelectionRestriction.OnePerColor(), creature(1, 1, cost = "{G}"), creature(1, 1, cost = "{G}"))
        limits("no two with the same mana value", SelectionRestriction.OnePerManaValue, artifact("{2}"), creature(1, 1, cost = "{2}"))
        limits("no two with the same power", SelectionRestriction.OnePerPower, creature(2, 1), creature(2, 2))
        limits("up to a total mana value", SelectionRestriction.TotalManaValueAtMost(3), artifact("{2}"), artifact("{2}"))
        limits("up to a total power", SelectionRestriction.TotalPowerAtMost(3), creature(2, 1), creature(2, 2))
        fact("at least so many card types among them") {
            val golem = you.hasInGraveyard(creature(1, 1, type = "Artifact Creature — Golem"))
            val aura = you.hasInGraveyard(enchantment())
            you.hasInGraveyard(artifact())
            you.does(Effects.Pipeline {
                exile(chooseAnyNumber(gather(Zone.GRAVEYARD), restrictions = listOf(SelectionRestriction.DistinctCardTypesAtLeast(3))))
            })
            illegal { choose(golem) }
            choose(golem, aura)
            you.exile shouldContainExactlyInAnyOrder listOf(golem, aura)
        }
        fact("one card for each type or color it has, so a card with two can stand next to a card with one") {
            val cards = listOf(you.controls(artifact()), you.controls(creature(1, 1, type = "Artifact Creature — Golem")))
            you.does(Effects.Pipeline {
                exile(chooseUpTo(2, gather(Zone.BATTLEFIELD), restrictions = listOf(SelectionRestriction.OnePerCardType)))
            })
            choose(cards[0], cards[1])
            you.exile.size shouldBe 2
        }
        fact("at least a total power, or nothing") {
            val (small, big) = you.controls(creature(1, 1)) to you.controls(creature(3, 3))
            you.does(Effects.Pipeline {
                exile(chooseAnyNumber(gather(Zone.BATTLEFIELD), restrictions = listOf(SelectionRestriction.TotalPowerAtLeast(4))))
            })
            illegal { choose(big) }
            choose(small, big)
            you.exile.size shouldBe 2
        }
        fact("fewer cards, if they include the right one") {
            val (plains, bear) = you.holds(land()) to you.holds(creature(1, 1))
            you.holds(land())
            you.does(Effects.Pipeline {
                discard(chooseExactly(2, gather(Zone.HAND), restrictions = listOf(SelectionRestriction.ReducedMinimumIfMatches(1, Filter.Creature))))
            })
            illegal { choose(plains) }
            choose(bear)
            you.graveyard.count { it == bear || it == plains } shouldBe 1
        }
        fact("no more than can be paid for") {
            val cards = List(3) { you.hasInGraveyard(land()) }
            you.life = 9
            you.does(Effects.Pipeline {
                exile(chooseAnyNumber(gather(Zone.GRAVEYARD, filter = Filter.Land), restrictions = listOf(SelectionRestriction.MaxAffordablePayment(lifePerSelected = 4))))
            })
            illegal { choose(*cards.toTypedArray()) }
            choose(cards[0], cards[1])
            you.exile.size shouldBe 2
        }
        fact("shown among all the cards looked at, one for each color you have") {
            val (red, green) = you.hasOnTopOfLibrary(creature(1, 1, cost = "{R}")) to you.hasOnTopOfLibrary(creature(1, 1, cost = "{G}"))
            you.controls(creature(1, 1, cost = "{R}"))
            you.does(Effects.Pipeline {
                exile(chooseUpTo(3, from = gather(CardSource.TopOfLibrary(3)), showAllCards = true, filter = Filter.Creature, alwaysPrompt = true,
                    restrictions = listOf(SelectionRestriction.OnePerColor(matchControllerPermanentColors = true))))
            })
            choose(red)
            listOf(red, green).map { it.zone } shouldBe listOf(Zone.EXILE, Zone.LIBRARY)
        }
        rule("701.23a", "a library searched for no cards is still looked through, and nothing in it is failed to be found") {
            you.hasOnTopOfLibrary(creature(1, 1))
            you.does(Effects.Pipeline {
                chooseUpTo(0, from = gather(CardSource.FromZone(Zone.LIBRARY), search = true), showAllCards = true)
            })
            val look = pending<SelectCardsDecision>()
            look.options shouldBe emptyList()
            look.nonSelectableOptions.size shouldBe you.library.size
            (look.librarySearch to look.declineLabel) shouldBe (false to null)
            choose()
        }
        /** "Search target opponent's library for a card and exile it. You gain life equal to its mana value. Then that player shuffles." */
        val seek = instant {
            val player = target(Targets.Opponent)
            effect = Effects.Pipeline {
                val library = gather(CardSource.FromZone(Zone.LIBRARY, player.asPlayer), search = true)
                val found = chooseExactly(1, from = library)
                move(found, CardDestination.ToZone(Zone.EXILE, player.asPlayer))
                run(Effects.GainLife(DynamicAmounts.manaValueOf(found)))
                run(Effects.ShuffleLibrary(player))
            }
        }
        rule("701.23d", "a search for just a card has to find one, whichever it is") {
            val card = opponent.hasOnTopOfLibrary(artifact("{3}"))
            you.resolves(seek, opponent)
            val search = pending<SelectCardsDecision>()
            search.playerId shouldBe you.id
            search.options.toSet() shouldBe opponent.library.map { it.id }.toSet()
            Triple(search.minSelections, search.maxSelections, search.declineLabel) shouldBe Triple(1, 1, null)
            illegal { choose() }
            choose(card)
            (card.zone to you.life) shouldBe (Zone.EXILE to 23)
        }
        rule("709.4b", "a split card that is found has the mana value of both halves") {
            val split = opponent.hasOnTopOfLibrary(card("Near // Far") {
                layout = CardLayout.SPLIT
                for ((half, cost) in listOf("Near" to "{1}{U}", "Far" to "{2}{R}{R}")) {
                    face(half) { manaCost = cost; typeLine = "Instant"; spell { effect = gainLife() } }
                }
            })
            you.resolves(seek, opponent)
            choose(split)
            (split.zone to you.life) shouldBe (Zone.EXILE to 26)
        }
        rule("701.23b", "a search for a card with a stated quality may find none, though one is there") {
            val card = you.hasOnTopOfLibrary(artifact())
            you.does(Patterns.Library.searchLibrary(Filter.Artifact))
            val search = pending<SelectCardsDecision>()
            (search.options to search.minSelections) shouldBe (listOf(card.id) to 0)
            choose()
            card.zone shouldBe Zone.LIBRARY
        }
        rule("709.4a", "a card with the chosen name, or the name of a revealed card, by either half of a split card") {
            val split = card("Near // Far") {
                layout = CardLayout.SPLIT
                for (half in listOf("Near", "Far")) face(half) { manaCost = "{0}"; typeLine = "Instant"; spell { effect = gainLife() } }
            }
            val pry = instant {
                val player = target(Targets.Player)
                effect = Effects.Pipeline {
                    val name = chooseCardName(pool = CardNamePool.NONLAND)
                    discard(gather(Zone.HAND, player.asPlayer, Filter.Any.namedFromVariable(name)), player.asPlayer)
                }
            }
            opponent.holds(creature(1, 1))
            for (half in listOf("Near", "Far")) {
                val held = opponent.holds(split)
                you.resolves(pry, opponent)
                pending<ChooseOptionDecision>().options.contains("Near // Far") shouldBe false
                chooseOption(half)
                (held.zone to opponent.hand.size) shouldBe (Zone.GRAVEYARD to 1)
            }
            you.holds(split)
            val twin = you.hasOnTopOfLibrary(split)
            you.does(Effects.Pipeline {
                val name = storeCardName(gather(Zone.HAND))
                val named = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, Filter.Any.namedFromVariable(name)), search = true)
                toHand(chooseUpTo(1, from = named), revealed = true)
            })
            pending<SelectCardsDecision>().options shouldBe listOf(twin.id)
            choose(twin)
            twin.zone shouldBe Zone.HAND
        }
        fact("a search showing an opposing library still shows the cards when none match") {
            opponent.hasOnTopOfLibrary(creature(1, 1))
            you.does(Effects.Pipeline {
                val cards = gather(CardSource.FromZone(Zone.LIBRARY, Player.AnOpponent), search = true)
                chooseUpTo(1, cards, filter = Filter.Artifact, showAllCards = true)
            })
            val look = pending<SelectCardsDecision>()
            look.options shouldBe emptyList()
            look.nonSelectableOptions.size shouldBe opponent.library.size
            look.librarySearch shouldBe true
            choose()
        }
        fact("one of each kind asked for, or none of a kind you don't care for") {
            val (relic, bear) = you.controls(artifact()) to you.controls(creature(1, 1))
            you.does(Effects.Pipeline { exile(chooseOnePerCategory(gather(Zone.BATTLEFIELD), listOf(Filter.Artifact, Filter.Creature), optional = true)) })
            choose()
            choose(bear)
            listOf(relic, bear).map { it.zone } shouldBe listOf(Zone.BATTLEFIELD, Zone.EXILE)
        }
        fact("a target from among the cards just exiled") {
            val (old, fresh) = you.hasInExile(creature(1, 1)) to you.hasInGraveyard(creature(1, 1))
            you.does(Effects.Pipeline {
                val exiled = moveTracked(gather(Zone.GRAVEYARD, filter = Filter.Creature), CardDestination.ToZone(Zone.EXILE))
                ifNotEmpty(exiled) {
                    run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                        val card = target(TargetFilter(Filter.Creature.inCollection(exiled), zone = Zone.EXILE), optional = true)
                        effect = Effects.PutOntoBattlefield(card)
                    })
                }
            })
            illegal { chooseTargets(old) }
            chooseTargets(fresh)
            resolve()
            (old.zone to fresh.zone) shouldBe (Zone.EXILE to Zone.BATTLEFIELD)
        }
    }

    section("Sorting into piles") {
        fact("count spells and abilities causing guesses or piles once per resolution, across players, until cleanup") {
            val count = Effects.GainLife(DynamicAmounts.guessesOrPilesThisTurn())
            val guess = Effects.PlayerGuessesCondition(Conditions.YouAttackedThisTurn, "Did I attack?")
            you.does(guess then guess)
            yes()
            no()
            you.does(count)
            you.life shouldBe 21

            val cards = List(3) { opponent.hasOnTopOfLibrary(land()) }
            opponent.does(Effects.Pipeline {
                val (hidden, open) = chooseAnyNumberSplit(gather(CardSource.TopOfLibrary(3)), alwaysPrompt = true)
                exile(hidden, faceDown = FaceDownMode.HIDDEN)
                exile(open)
                val (taken, _) = choosePile(open, hidden, chooser = Chooser.Opponent)
                toHand(taken)
            })
            choose(cards.first())
            decision!!.playerId shouldBe you.id
            chooseOption(1)
            cards.first().zone shouldBe Zone.HAND
            cards.last().zone shouldBe Zone.EXILE
            you.does(count)
            you.life shouldBe 23

            you.hasOnTopOfLibrary(land())
            you.does(Effects.Pipeline { exile(gather(CardSource.TopOfLibrary(1)), asPile = true) })
            you.does(count)
            you.life shouldBe 26
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            you.does(count)
            you.life shouldBe 26
        }
        fact("defenders still form piles if the last attacker leaves before it would choose one") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.attacks()
                    effect = Effects.Pipeline {
                        val (left, right) = forEachPlayerCollecting(Player.EachDefendingPlayer) {
                            val defenders = gather(CardSource.BattlefieldMatching(Filter.Creature.youControl()))
                            val piles = chooseAnyNumberSplit(defenders, asPile = true)
                            listOf(piles.selected, piles.remainder)
                        }
                        run(Effects.ForEachInGroup(Group(Filter.Creature.youControl().attacking()),
                            Effects.Pipeline { choosePile(left, right) }))
                    }
                }
            })
            val attacker = you.controls(creature(1, 1))
            val defender = opponent.controls(creature(2, 2))
            attack(attacker)
            opponent.does(attacker) { Effects.Destroy(it) }
            pending<SelectCardsDecision>().options shouldBe listOf(defender.id)
            choose()
            decision shouldBe null
            you.does(Effects.GainLife(DynamicAmounts.guessesOrPilesThisTurn()))
            you.life shouldBe 21
        }
        fact("one player splits, another picks a pile") {
            val cards = List(3) { you.hasOnTopOfLibrary(land()) }
            you.does(Effects.Pipeline {
                val (a, b) = chooseAnyNumberSplit(gather(CardSource.TopOfLibrary(3)), alwaysPrompt = true)
                val (taken, rest) = choosePile(a, b, chooser = Chooser.Opponent)
                toHand(taken)
                toGraveyard(rest)
            })
            choose(cards[0])
            decision!!.playerId shouldBe opponent.id
            chooseOption(1)
            cards.map { it.zone } shouldBe listOf(Zone.GRAVEYARD, Zone.HAND, Zone.HAND)
        }
        fact("a shuffled graveyard keeps its new order when one card is picked at random") {
            repeat(6) { you.hasInGraveyard(land()) }
            val source = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        val pile = shufflePile(listOf(gather(Zone.GRAVEYARD)))
                        exile(chooseRandom(1, from = pile, chooser = Chooser.Opponent))
                    }
                }
            })
            you.activates(source)
            val (order, afterShuffle) = state.rng.shuffle(state.getGraveyard(you.id))
            val picked = afterShuffle.shuffle(order).first.first()
            resolve()
            decision shouldBe null
            driver.events.filterIsInstance<PlayerActionTakenEvent>().single { it.randomChoice }.playerId shouldBe opponent.id
            you.exile.single().id shouldBe picked
            state.getGraveyard(you.id) shouldBe (order - picked)
        }
        fact("a face-down pile, shuffled so nobody knows which is which") {
            val cards = List(2) { you.hasInGraveyard(creature(3, 3)) }
            you.does(Effects.Pipeline {
                val pile = shufflePile(listOf(gather(Zone.GRAVEYARD, filter = Filter.Creature)))
                move(pile, CardDestination.ToZone(Zone.BATTLEFIELD), faceDown = FaceDownMode.MANIFEST)
            })
            cards.map { it.stats } shouldBe listOf(2 to 2, 2 to 2)
        }
        rule("701.40a", "an Aura put onto the battlefield face down, which is a creature and enchants nothing") {
            you.controls(creature(1, 1))
            val card = you.hasOnTopOfLibrary(aura())
            you.does(Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1), lookAudience = LookAudience.None)
                move(top, CardDestination.ToZone(Zone.BATTLEFIELD), faceDown = FaceDownMode.MANIFEST)
            })
            decision shouldBe null
            card.stats shouldBe (2 to 2)
        }
        rule("614.6", "an Aura exiled instead of entering, which asks for nothing to enchant") {
            you.controls(creature(1, 1))
            you.controls(replacing(RedirectZoneChange(Zone.EXILE, EventPattern.ZoneChangeEvent(from = Zone.GRAVEYARD, to = Zone.BATTLEFIELD))))
            val card = you.hasInGraveyard(aura())
            you.does(Effects.Pipeline { move(gather(Zone.GRAVEYARD, filter = Filter.Enchantment), CardDestination.ToZone(Zone.BATTLEFIELD)) })
            decision shouldBe null
            card.zone shouldBe Zone.EXILE
        }
        fact("a pile picked at random, or without seeing the cards") {
            val cards = List(4) { you.hasOnTopOfLibrary(land()) }
            you.does(Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(4), lookAudience = LookAudience.None)
                val (a, b) = chooseAnyNumberSplit(top, alwaysPrompt = true)
                val (gone, kept) = choosePile(a, b, atRandom = true)
                toGraveyard(gone)
                exile(kept)
            })
            choose(cards[0], cards[1])
            cards.map { it.zone }.toSet() shouldBe setOf(Zone.GRAVEYARD, Zone.EXILE)
            you.does(Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(2), lookAudience = LookAudience.None)
                val (a, b) = chooseAnyNumberSplit(top, chooser = Chooser.Opponent, alwaysPrompt = true)
                val (gone, kept) = choosePile(a, b, faceDown = true)
                exile(gone)
                toHand(kept)
            })
            choose()
            val pile = decision!!
            pile.playerId shouldBe you.id
            chooseOption(0)
            you.hand.size shouldBe 2
        }
        fact("one of each kind, to be sacrificed") {
            val both = opponent.controls(permanent("Artifact Creature — Golem") { power = 1; toughness = 1 })
            val land = opponent.controls(land())
            val rock = opponent.controls(artifact())
            you.does(opponent) { Effects.Pipeline {
                val doomed = chooseOnePerCategory(
                    gather(CardSource.ControlledPermanents(Player.TargetPlayer, Filter.Permanent)),
                    listOf(Filter.Artifact, Filter.Creature), purpose = CategoryPickPurpose.SACRIFICE, distinctPicks = true,
                )
                sacrifice(doomed)
            } }
            // The creature has to be the Golem, so the artifact has to be the other one.
            listOf(land, both, rock).map { it.inGraveyard } shouldBe listOf(false, true, true)
        }
    }

    section("Acting on them") {
        fact("tapped or untapped together") {
            val pair = List(2) { opponent.controls(creature(1, 1)) }
            you.does(Effects.Pipeline { run(Effects.TapCollection(gather(Filter.Creature))) })
            pair.map { it.isTapped } shouldBe listOf(true, true)
        }
        fact("back to the zone each was exiled from") {
            val (dead, held) = you.hasInGraveyard(creature(1, 1)) to you.holds(creature(1, 1))
            val vault = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        exile(gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), filter = Filter.Creature)), linkToSource = true)
                    }
                }
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline { move(gather(CardSource.FromLinkedExile()), CardDestination.ToZoneExiledFrom()) }
                }
            })
            you.activates(vault)
            resolve()
            you.activates(vault, index = 1)
            resolve()
            listOf(dead.zone, held.zone) shouldBe listOf(Zone.GRAVEYARD, Zone.HAND)
        }
        fact("damage split among them as you choose") {
            val target = opponent.controls(creature(1, 9))
            val pack = List(2) { you.controls(creature(1, 9, type = "Creature — Wolf")) }
            you.does(target) { Effects.Pipeline { run(Effects.DistributeDamageAmongCollection(Amount.Fixed(3), gather(Filter.Creature.withSubtype("Wolf")), it)) } }
            distribute(pack[0] to 1, pack[1] to 2)
            pack.map { it.damage } shouldBe listOf(1, 2)
        }
        fact("something for each controller, counted as they were before") {
            repeat(2) { opponent.controls(artifact()) }
            you.controls(artifact())
            you.does(Effects.Pipeline {
                val relics = gather(Filter.Artifact)
                val controllers = captureControllers(relics)
                destroy(relics)
                forEachCaptured(relics, relics, controllers) { count -> run(Effects.LoseLife(count.amount, EffectTarget.Controller)) }
            })
            listOf(you.life, opponent.life) shouldBe listOf(19, 18)
        }
        fact("whether any match, or share a card type") {
            val cards = listOf(creature(1, 1), creature(2, 2)).map { you.hasInGraveyard(it) }
            you.does(Effects.Pipeline {
                val found = gather(Zone.GRAVEYARD, filter = Filter.Creature)
                run(Effects.If(Conditions.CollectionContainsMatch(found.key, Filter.Land), gainLife(5)))
                run(Effects.If(Conditions.CollectionContainsMatch(found.key, Filter.Creature), gainLife(1)))
                run(Effects.If(Conditions.CollectionSharesCardType(found.key), gainLife(1)))
            })
            you.life shouldBe 22
            cards.all { it.inGraveyard } shouldBe true
        }
        fact("revealed where they are") {
            val card = you.hasOnTopOfLibrary(land())
            you.does(Effects.Pipeline { reveal(gather(CardSource.TopOfLibrary(1))) })
            driver.events.filterIsInstance<CardsRevealedEvent>().single().cardIds shouldBe listOf(card.id)
            card.zone shouldBe Zone.LIBRARY
        }
        fact("a reveal limit includes the match and stops even when nothing matched") {
            val below = you.hasOnTopOfLibrary(artifact())
            val hit = you.hasOnTopOfLibrary(artifact())
            val first = you.hasOnTopOfLibrary(land())
            fun dig(n: Int) = you.does(Effects.Pipeline {
                val (match, seen) = gatherUntilMatch(Filter.Artifact, maxCards = DynamicAmounts.fixed(n))
                toHand(match)
                toGraveyard(exclude(seen, match))
            })
            dig(0)
            first.zone shouldBe Zone.LIBRARY
            dig(1)
            first.zone shouldBe Zone.GRAVEYARD
            hit.zone shouldBe Zone.LIBRARY
            dig(2)
            hit.zone shouldBe Zone.HAND
            below.zone shouldBe Zone.LIBRARY
        }
        fact("dug for until one matches") {
            val spare = you.hasOnTopOfLibrary(creature(1, 1))
            val passed = you.hasOnTopOfLibrary(land())
            you.does(Effects.Pipeline {
                val (match, revealed) = gatherUntilMatch(Filter.Creature)
                toHand(match)
                toGraveyard(exclude(revealed, match))
            })
            listOf(spare.zone, passed.zone) shouldBe listOf(Zone.HAND, Zone.GRAVEYARD)
        }
        fact("revealed card by card until one matches, which the reveal tells apart from the rest") {
            val found = you.hasOnTopOfLibrary(creature(1, 1))
            val passed = you.hasOnTopOfLibrary(land())
            you.does(Effects.Pipeline { reveal(gatherUntilMatch(Filter.Creature).revealed) })
            val reveal = driver.events.filterIsInstance<CardsRevealedEvent>().last()
            (reveal.cardIds to reveal.soughtIds) shouldBe (listOf(passed.id, found.id) to listOf(found.id))
        }
        fact("other permanents with the same name") {
            val rat = creature(1, 1)
            val rats = List(2) { opponent.controls(rat) }
            val cat = opponent.controls(creature(1, 1))
            you.does(rats[0]) {
                Effects.Pipeline { destroy(gather(Filter.Any.namedFromVariable(storeCardName(gather(CardSource.ChosenTargets))))) }
            }
            (rats + cat).map { it.onBattlefield } shouldBe listOf(false, false, true)
        }
        fact("cards that share a creature type with each of them") {
            val crew = listOf("Elf", "Goblin").map { you.controls(creature(1, 1, type = "Creature — $it")) }
            val (hybrid, elf) = you.holds(creature(1, 1, type = "Creature — Elf Goblin")) to you.holds(creature(1, 1, type = "Creature — Elf"))
            you.does(Effects.Pipeline {
                val types = gatherSubtypes(gather(Filter.Creature))
                move(gather(Zone.HAND, filter = Filter.Creature.withSubtypeInEachStoredGroup(types)), CardDestination.ToZone(Zone.BATTLEFIELD))
            })
            listOf(hybrid.zone, elf.zone) shouldBe listOf(Zone.BATTLEFIELD, Zone.HAND)
            crew.all { it.onBattlefield } shouldBe true
        }
        rule("701.23i", "controllers choose in turn order before any chosen lands enter") {
            you.controls(creature(1, 1))
            repeat(2) { opponent.controls(creature(1, 1)) }
            val ours = you.hasOnTopOfLibrary(land("Basic Land — Forest"))
            val theirs = List(2) { opponent.hasOnTopOfLibrary(land("Basic Land — Island")) }
            you.does(Effects.Pipeline {
                val all = gather(Filter.Creature)
                val controllers = captureControllers(all)
                val exiled = moveTracked(all, CardDestination.ToZone(Zone.EXILE))
                val (lands, searchers) = forEachCapturedCollecting(exiled, all, controllers) { count ->
                    val basics = gather(CardSource.FromZone(Zone.LIBRARY, filter = Filter.BasicLand), search = true)
                    listOf(chooseUpTo(count.amount, basics), storePlayer())
                }
                move(lands, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped), underOwnersControl = true)
                forEachPlayer(searchers.asPlayers) { run(Effects.GainLife(1)) }
            })
            choose(ours)
            ours.zone shouldBe Zone.LIBRARY
            choose(theirs[0], theirs[1])
            ours.controller shouldBe you
            theirs.map { it.controller } shouldBe listOf(opponent, opponent)
            listOf(you.life, opponent.life) shouldBe listOf(21, 21)
            (theirs + ours).all { it.onBattlefield && it.isTapped } shouldBe true
        }

        fact("exiled, with a count and a total of power for each controller") {
            you.controls(creature(2, 2)); you.controls(creature(3, 3))
            opponent.controls(creature(0, 1))
            you.does(Effects.Pipeline {
                val creatures = gather(Filter.Creature)
                val controllers = captureControllers(creatures, capturePower = true)
                val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE))
                forEachCaptured(exiled, creatures, controllers, includeEmpty = true) { total ->
                    run(Effects.GainLife(total.amount + 1))
                }
            })
            listOf(you.life, opponent.life) shouldBe listOf(26, 21)
        }
        fact("untapped together") {
            val lands = List(2) { you.controls(land(), tapped = true) }
            you.does(Effects.Pipeline { run(Effects.TapCollection(gather(Filter.Land), tap = false)) })
            lands.map { it.isTapped } shouldBe listOf(false, false)
        }
        fact("no longer kept with it") {
            val dead = List(2) { you.hasInGraveyard(creature(1, 1)) }
            val purgatory = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(Zone.GRAVEYARD, filter = Filter.Creature), linkToSource = true) } }
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline { move(chooseExactly(1, from = gather(CardSource.FromLinkedExile())), CardDestination.ToZone(Zone.BATTLEFIELD), unlinkFromSource = true) }
                }
            })
            you.activates(purgatory)
            resolve()
            you.activates(purgatory, index = 1)
            resolve()
            choose(dead[0])
            you.does(dead[0]) { Effects.Exile(it) }
            you.activates(purgatory, index = 1)
            resolve()
            decision shouldBe null
            dead.map { it.zone } shouldBe listOf(Zone.EXILE, Zone.BATTLEFIELD)
        }
        fact("revealed to the others only") {
            val cards = List(2) { you.hasOnTopOfLibrary(land()) }
            you.does(Effects.Pipeline { move(gather(CardSource.TopOfLibrary(1)), CardDestination.ToZone(Zone.HAND), revealed = true, revealToSelf = false) })
            you.does(Effects.Pipeline { reveal(gather(CardSource.TopOfLibrary(1)), revealToSelf = false) })
            cards.map { it.zone } shouldBe listOf(Zone.LIBRARY, Zone.HAND)
            opponent.sees(cards[1]) shouldBe true
        }
    }

    section("Doing it again for each") {
        fact("choosing the whole order before counting earlier selections") {
            val last = you.controls(creature(1, 1))
            val first = you.controls(creature(1, 1))
            val middle = you.controls(creature(1, 1))
            you.does(Effects.Pipeline {
                val creatures = gather(Filter.Creature.youControl())
                val ordered = forEachInCollectionAccumulating(creatures) { prior ->
                    chooseExactly(1, from = exclude(creatures, prior))
                }
                forEachInCollectionAccumulating(ordered) { prior ->
                    run(Effects.ModifyStats(prior.count, prior.count, EffectTarget.IterationEntity))
                    storeEntity()
                }
            })
            choose(first)
            choose(middle)
            if (decision != null) choose(last)
            first.stats shouldBe (1 to 1)
            middle.stats shouldBe (2 to 2)
            last.stats shouldBe (3 to 3)
            advanceToNextTurn()
            last.stats shouldBe (1 to 1)
        }
        rule("608.2c", "target") {
            val pair = List(2) { opponent.controls(creature(1, 1)) }
            you.resolves(instant {
                targets(TargetFilter.Creature, count = 2)
                effect = Effects.ForEachTarget(Effects.Exile(EffectTarget.ContextTarget(0)))
            }, *pair.toTypedArray())
            opponent.exile.toSet() shouldBe pair.toSet()
        }
        rule("608.2c", "target of one group, leaving the other alone") {
            val (first, second, third) = List(3) { opponent.controls(creature(1, 1)) }
            you.resolves(instant {
                val exiled = targets(TargetFilter.Creature, count = 2)
                target(TargetFilter.Creature)
                effect = Effects.ForEachTargetOf(exiled, Effects.Exile(EffectTarget.IterationEntity))
            }, first, second, third)
            listOf(first.zone, second.zone, third.zone) shouldBe listOf(Zone.EXILE, Zone.EXILE, Zone.BATTLEFIELD)
        }
        fact("color of an object") {
            val gold = you.controls(creature(1, 1, cost = "{G}{W}"))
            you.does(gold) { Effects.ForEachColorOf(it as EffectTarget.SingleEntity, gainLife()) }
            you.life shouldBe 22
        }
        fact("each color survives a nested group iteration and is fixed when protection is granted") {
            val gold = you.controls(creature(1, 1, cost = "{G}{W}"))
            val bear = you.controls(creature(2, 2))
            you.does(gold) {
                Effects.ForEachColorOf(it as EffectTarget.SingleEntity, Effects.ForEachInGroup(
                    Group.AllCreaturesYouControl,
                    Effects.GrantProtectionFromChosenColor(EffectTarget.IterationEntity)
                ))
            }
            you.does(gold) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            illegal { you.casts(damageSpell(1, "{G}"), bear) }
            illegal { you.casts(damageSpell(1, "{W}"), bear) }
            you.casts(damageSpell(1, "{U}"), bear)
        }
        rule("708.2", "color of a spell, which has none while it is face down") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.casts(Filter.Creature)
                effect = Effects.ForEachColorOf(EffectTarget.TriggeringEntity, gainLife())
            } })
            fun gold() = creature(1, 1, cost = "{G}{W}") { keywordAbility(KeywordAbility.morph("{1}")) }
            you.casts(gold(), paying = "{3}") { copy(castFaceDown = true) }
            resolve()
            you.life shouldBe 20
            you.casts(gold(), paying = "{G}{W}")
            resolve()
            you.life shouldBe 22
        }
        fact("kind of counter among some permanents") {
            you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            you.controls(creature(1, 1)).withCounters(CounterType.CHARGE, 1).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.does(Effects.ForEachCounterKindAmong(Group(Filter.Creature), gainLife()))
            you.life shouldBe 22
        }
        fact("number of times") {
            you.does(Effects.Repeat(Amount.Fixed(3), gainLife()))
            you.life shouldBe 23
        }
        fact("time a condition still holds") {
            repeat(3) { you.holds(land()) }
            you.does(Effects.RepeatWhile(
                Effects.Discard(1, EffectTarget.Controller),
                RepeatCondition.WhileCondition(Conditions.CardsInHandAtLeast(1)),
            ))
            while (decision != null) choose(you.hand.first())
            you.hand.size shouldBe 0
        }
        fact("time a player says so") {
            you.does(Effects.RepeatWhile(gainLife(), RepeatCondition.PlayerChooses(EffectTarget.Controller, "Again?")))
            yes()
            no()
            you.life shouldBe 22
        }
    }
})
