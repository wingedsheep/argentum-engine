package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.CollectionContainsMatch
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CaptureControllersEffect
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.ConditionalOnCollectionEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect
import com.wingedsheep.sdk.scripting.effects.ForEachCapturedControllerEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.StorePlayerEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.RevealCollectionEffect
import com.wingedsheep.sdk.scripting.effects.RevealHandEffect
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.ShuffleLibraryEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.serialization.CardSerialization
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The `pipeline { }` builder must compile to the *exact* `CompositeEffect` tree the
 * raw step constructors produce by hand — same types, same keys, same JSON — so the
 * engine, the linter, and the snapshot goldens can't tell the difference between a
 * hand-built pipeline and a builder-built one (`backlog/archived/inline-pipeline-dsl.md` §2).
 */
class PipelineBuilderTest : DescribeSpec({

    fun jsonOf(effect: Effect): String =
        CardSerialization.compactJson.encodeToString(Effect.serializer(), effect)

    describe("collection filters") {
        it("combines a candidate filter and a ranking in one step and shares one index per split") {
            val creatures = GameObjectFilter.Creature
            val greatest = CollectionFilter.GreatestManaValue
            val pipeline = Effects.Pipeline {
                val pool = gather(Zone.HAND)
                filter(pool, creatures)
                filter(pool, greatest, matching = creatures)
                filterSplit(pool, creatures, name = "bodies")
                filterSplit(pool, greatest, restName = "others", matching = creatures)
                filterSplit(pool, greatest)
            } as CompositeEffect
            pipeline.effects.drop(1) shouldBe listOf(
                FilterCollectionEffect("gathered0", creatures, storeMatching = "matching1"),
                FilterCollectionEffect("gathered0", creatures, greatest, "matching2"),
                FilterCollectionEffect("gathered0", creatures, storeMatching = "bodies", storeNonMatching = "rest3"),
                FilterCollectionEffect("gathered0", creatures, greatest, "matching4", "others"),
                FilterCollectionEffect("gathered0", GameObjectFilter.Any, greatest, "matching5", "rest5"),
            )
        }
    }

    describe("impulse draw") {
        it("keeps consecutive grants separate and returns the original slot for a rider") {
            val concise = Effects.Pipeline {
                val first = impulse()
                impulse(DynamicAmounts.xValue(), MayPlayExpiry.UntilEndOfNextTurn)
                run(Effects.GrantPlayWithoutPayingCost(first))
            }
            val explicit = Effects.Pipeline {
                val first = gather(CardSource.TopOfLibrary(1))
                exile(first)
                run(Effects.GrantMayPlayFromExile(first))
                val second = gather(CardSource.TopOfLibrary(DynamicAmounts.xValue()))
                exile(second)
                run(Effects.GrantMayPlayFromExile(second, MayPlayExpiry.UntilEndOfNextTurn))
                run(Effects.GrantPlayWithoutPayingCost(first))
            }
            jsonOf(concise) shouldBe jsonOf(explicit)
        }

        it("rejects a pooled grant and allows a separate grant for each opponent") {
            shouldThrow<IllegalArgumentException> { Patterns.Exile.impulse(player = Player.EachOpponent) }
            shouldThrow<IllegalArgumentException> {
                Effects.Pipeline { impulse(player = Player.InCollection("players")) }
            }
            val separate = Effects.Pipeline { forEachPlayer(Player.EachOpponent) { impulse() } }
            val explicit = Effects.Pipeline {
                forEachPlayer(Player.EachOpponent) {
                    val top = gather(CardSource.TopOfLibrary(1))
                    exile(top)
                    run(Effects.GrantMayPlayFromExile(top))
                }
            }
            jsonOf(separate) shouldBe jsonOf(explicit)
        }

        it("preserves the pattern's named slot and grants play to the player whose library was used") {
            val pattern = Patterns.Exile.impulse(2, player = Player.TriggeringPlayer)
            val explicit = Effects.Pipeline {
                val cards = gather(CardSource.TopOfLibrary(2, Player.TriggeringPlayer), name = "impulseExiled")
                exile(cards)
                run(Effects.GrantMayPlayFromExile(cards, recipient = EffectTarget.PlayerRef(Player.TriggeringPlayer)))
            }
            jsonOf(pattern) shouldBe jsonOf(explicit)
        }
    }

    describe("casting spells for free") {
        it("uses the same caster for face selection and casting, with a fresh slot per spell") {
            val concise = Effects.Pipeline {
                val pool = gather(Zone.EXILE)
                castOneForFree(pool, GameObjectFilter.Instant, caster = Chooser.ChosenOpponent, showAllCards = true)
                castOneForFree(pool, required = true)
            }
            val explicit = Effects.Pipeline {
                val pool = gather(Zone.EXILE)
                val offered = chooseSpell(
                    pool, chooser = Chooser.ChosenOpponent, filter = GameObjectFilter.Instant,
                    selectedLabel = "Cast for free", showAllCards = true,
                )
                run(Effects.CastFromCollectionWithoutPayingCost(offered, caster = Chooser.ChosenOpponent))
                val forced = chooseSpell(pool, required = true)
                run(Effects.CastFromCollectionWithoutPayingCost(forced))
            }
            jsonOf(concise) shouldBe jsonOf(explicit)
        }

        it("rejects a caster that can change between selecting the face and casting it") {
            for (caster in listOf(Chooser.Opponent, Chooser.ControllerOfSelection)) {
                shouldThrow<IllegalArgumentException> {
                    Effects.Pipeline { castOneForFree(gather(Zone.EXILE), caster = caster) }
                }
            }
        }

        it("preserves the existing effect and output keys") {
            val concise = Effects.Pipeline {
                val pool = gather(Zone.HAND)
                castSpellsForFree(pool, maxCasts = 2, maxTotalManaValue = 6, insteadOfGraveyard = AfterResolveDestination.EXILE)
                castSpellsForFree(pool, maxTotalManaValue = 0)
                reveal(castSpellsForFreeTracked(pool))
            }
            val explicit = Effects.Pipeline {
                val pool = gather(Zone.HAND)
                run(Effects.CastUpToNFromCollectionWithoutPayingCost(pool, 2, 6, AfterResolveDestination.EXILE))
                run(Effects.CastWithTotalManaValueFromCollectionWithoutPayingCost(pool, 0))
                reveal(runStoringCollection { Effects.CastAnyNumberFromCollectionWithoutPayingCost(pool, it) })
            }
            jsonOf(concise) shouldBe jsonOf(explicit)
        }

        it("rejects invalid limits with or without a tracked result") {
            shouldThrow<IllegalArgumentException> {
                Effects.Pipeline { castSpellsForFree(gather(Zone.HAND), maxCasts = 0) }
            }
            shouldThrow<IllegalArgumentException> {
                Effects.Pipeline { castSpellsForFreeTracked(gather(Zone.HAND), maxTotalManaValue = -1) }
            }
        }
    }

    describe("gathering from a zone") {
        it("keeps the source, chooser and result name independent") {
            val concise = Effects.Pipeline {
                val hand = gather(Zone.HAND, Player.ChosenOpponent, GameObjectFilter.Creature, name = "eligible")
                exile(chooseExactly(1, hand), Player.ChosenOpponent)
            }
            val explicit = Effects.Pipeline {
                val source = CardSource.FromZone(Zone.HAND, Player.ChosenOpponent, GameObjectFilter.Creature)
                exile(chooseExactly(1, gather(source, name = "eligible")), Player.ChosenOpponent)
            }
            jsonOf(concise) shouldBe jsonOf(explicit)
        }

        it("discardTogether exposes each batch independently for later payoffs") {
            val concise = Effects.Pipeline {
                val all = discardTogether(Player.Each)
                val others = discardTogether(Player.EachOtherPlayer, 2)
                run(Effects.DrawCards(all.count))
                run(Effects.DrawCards(others.count))
            }
            val explicit = Effects.Pipeline {
                val all = collectFrom(Player.ActivePlayerFirst) {
                    chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card to discard")
                }
                discard(all)
                val others = collectFrom(Player.EachOtherPlayer) {
                    chooseExactly(2, gather(Zone.HAND), prompt = "Choose 2 cards to discard")
                }
                discard(others)
                run(Effects.DrawCards(all.count))
                run(Effects.DrawCards(others.count))
            }
            jsonOf(concise) shouldBe jsonOf(explicit)
        }

        it("preserves the published names for simultaneous discards") {
            val effect = Patterns.Hand.eachPlayerDiscards(2).shouldBeInstanceOf<CompositeEffect>()
            val loop = effect.effects.first().shouldBeInstanceOf<ForEachEffect>()
            loop.collectCollections shouldBe mapOf("chosenToDiscard" to "discarded_by_each_player")
            val move = effect.effects.last().shouldBeInstanceOf<MoveCollectionEffect>()
            move.from shouldBe "discarded_by_each_player"
            move.moveType shouldBe MoveType.Discard
        }
    }

    describe("collecting pipeline results") {
        it("collects an optional branch using the slot allocated inside it") {
            val effect = Effects.Pipeline {
                collectFrom(Player.ActivePlayerFirst) {
                    runCollecting({ Effects.May(it) }) { storePlayer() }
                }
            }
            val expected = CompositeEffect(listOf(
                ForEachEffect(
                    space = IterationSpace.Players(Player.ActivePlayerFirst),
                    body = Effects.May(StorePlayerEffect(storeAs = "players1")),
                    collectCollections = mapOf("players1" to "collected2")
                )
            ))
            jsonOf(effect) shouldBe jsonOf(expected)
        }

        it("collects one choice from each player without changing the generated slots") {
            val concise = Effects.Pipeline {
                val choices = collectFrom(Player.ActivePlayerFirst) {
                    chooseExactly(1, gather(Zone.HAND))
                }
                discard(choices)
            }
            val explicit = Effects.Pipeline {
                val (choices) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                    listOf(chooseExactly(1, gather(CardSource.FromZone(Zone.HAND))))
                }
                discard(choices)
            }
            jsonOf(concise) shouldBe jsonOf(explicit)
        }

        it("collects a group result with the same iteration binding") {
            val group = GroupFilter(GameObjectFilter.Creature)
            val concise = Effects.Pipeline { destroy(collectFrom(group) { storeEntity() }) }
            val explicit = Effects.Pipeline {
                val (creatures) = forEachInGroupCollecting(group) { listOf(storeEntity()) }
                destroy(creatures)
            }
            jsonOf(concise) shouldBe jsonOf(explicit)
        }

        it("filters players before the next effect changes their hands") {
            val concise = Effects.Pipeline {
                val empty = filter(Player.EachOpponent, Conditions.EmptyHand)
                run(Effects.EachOpponentDiscards(1))
                run(Effects.GainLife(empty.count))
            }
            val explicit = Effects.Pipeline {
                val (empty) = forEachPlayerCollecting(Player.EachOpponent) {
                    listOf(storePlayer(onlyIf = Conditions.EmptyHand))
                }
                run(Effects.EachOpponentDiscards(1))
                run(Effects.GainLife(empty.count))
            }
            jsonOf(concise) shouldBe jsonOf(explicit)
        }

        it("preserves nested keys and publishes outputs in return order, including a reversed pair") {
            val effect = Effects.Pipeline {
                forEachPlayerCollecting(Player.Each) {
                    val current = storePlayer()
                    val others = collectFrom(Player.EachOpponent) { storePlayer() }
                    listOf(others, current)
                }
            }
            val expected = CompositeEffect(listOf(
                ForEachEffect(
                    space = IterationSpace.Players(Player.Each),
                    body = CompositeEffect(listOf(
                        StorePlayerEffect(storeAs = "players1"),
                        ForEachEffect(
                            space = IterationSpace.Players(Player.EachOpponent),
                            body = StorePlayerEffect(storeAs = "players3"),
                            collectCollections = mapOf("players3" to "collected4")
                        )
                    )),
                    collectCollections = mapOf("collected4" to "collected5", "players1" to "collected6")
                )
            ))
            jsonOf(effect) shouldBe jsonOf(expected)
        }

        it("rejects returning a slot twice instead of silently dropping one aggregate") {
            shouldThrow<IllegalArgumentException> {
                Effects.Pipeline {
                    forEachPlayerCollecting(Player.Each) {
                        val players = storePlayer()
                        listOf(players, players)
                    }
                }
            }.message shouldBe "forEachPlayerCollecting { } must return distinct collection slots"
        }
    }

    describe("byte-identical serialization against hand-built trees") {

        it("reproduces Lobotomy's hand-built pipeline exactly via name= overrides") {
            // The hand-built tree from mtg-sets inv/cards/Lobotomy.kt, verbatim.
            val handBuilt = CompositeEffect(
                listOf(
                    RevealHandEffect(EffectTarget.ContextTarget(0)),
                    GatherCardsEffect(
                        source = CardSource.FromZone(Zone.HAND, Player.ContextPlayer(0)),
                        storeAs = "hand"
                    ),
                    SelectFromCollectionEffect(
                        from = "hand",
                        selection = SelectionMode.ChooseExactly(DynamicAmount.Fixed(1)),
                        chooser = Chooser.Controller,
                        filter = GameObjectFilter(cardPredicates = listOf(CardPredicate.Not(CardPredicate.IsBasicLand))),
                        storeSelected = "chosen",
                        prompt = "Choose a card other than a basic land card",
                        alwaysPrompt = true,
                        showAllCards = true
                    ),
                    Effects.StoreCardName(from = "chosen", storeAs = "chosenName"),
                    GatherCardsEffect(
                        source = CardSource.FromMultipleZones(
                            zones = listOf(Zone.GRAVEYARD, Zone.HAND, Zone.LIBRARY),
                            player = Player.ContextPlayer(0),
                            filter = GameObjectFilter.Any.namedFromVariable("chosenName")
                        ),
                        storeAs = "toExile"
                    ),
                    MoveCollectionEffect(
                        from = "toExile",
                        destination = CardDestination.ToZone(Zone.EXILE, Player.ContextPlayer(0))
                    ),
                    ShuffleLibraryEffect(target = EffectTarget.ContextTarget(0))
                )
            )

            val built = Effects.Pipeline {
                run(RevealHandEffect(EffectTarget.ContextTarget(0)))
                val hand = gather(CardSource.FromZone(Zone.HAND, Player.ContextPlayer(0)), name = "hand")
                val chosen = chooseExactly(
                    1, from = hand,
                    filter = GameObjectFilter(cardPredicates = listOf(CardPredicate.Not(CardPredicate.IsBasicLand))),
                    prompt = "Choose a card other than a basic land card",
                    alwaysPrompt = true,
                    showAllCards = true,
                    name = "chosen"
                )
                val chosenName = storeCardName(chosen, name = "chosenName")
                val toExile = gather(
                    CardSource.FromMultipleZones(
                        zones = listOf(Zone.GRAVEYARD, Zone.HAND, Zone.LIBRARY),
                        player = Player.ContextPlayer(0),
                        filter = GameObjectFilter.Any.namedFromVariable(chosenName)
                    ),
                    name = "toExile"
                )
                exile(toExile, owner = Player.ContextPlayer(0))
                run(ShuffleLibraryEffect(target = EffectTarget.ContextTarget(0)))
            }

            built shouldBe handBuilt
            jsonOf(built) shouldBe jsonOf(handBuilt)
        }

        it("reproduces the Ancestral Memories shape (look at 7, keep 2, rest to graveyard)") {
            val handBuilt = CompositeEffect(
                listOf(
                    GatherCardsEffect(
                        source = CardSource.TopOfLibrary(DynamicAmount.Fixed(7)),
                        storeAs = "looked"
                    ),
                    SelectFromCollectionEffect(
                        from = "looked",
                        selection = SelectionMode.ChooseExactly(DynamicAmount.Fixed(2)),
                        storeSelected = "kept",
                        storeRemainder = "remainder"
                    ),
                    MoveCollectionEffect(from = "kept", destination = CardDestination.ToZone(Zone.HAND)),
                    MoveCollectionEffect(from = "remainder", destination = CardDestination.ToZone(Zone.GRAVEYARD))
                )
            )

            val built = Effects.Pipeline {
                val looked = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(7)), name = "looked")
                val (kept, rest) = chooseExactlySplit(2, from = looked, name = "kept", remainderName = "remainder")
                toHand(kept)
                toGraveyard(rest)
            }

            built shouldBe handBuilt
            jsonOf(built) shouldBe jsonOf(handBuilt)
        }

        it("reproduces the branch-on-gathered idiom (draw-reveal, creature to hand, else graveyard)") {
            val handBuilt = CompositeEffect(
                listOf(
                    GatherCardsEffect(source = CardSource.TopOfLibrary(DynamicAmount.Fixed(1)), storeAs = "drawn"),
                    RevealCollectionEffect(from = "drawn"),
                    ConditionalOnCollectionEffect(
                        collection = "drawn",
                        filter = GameObjectFilter.Creature,
                        ifNotEmpty = MoveCollectionEffect(from = "drawn", destination = CardDestination.ToZone(Zone.HAND)),
                        ifEmpty = MoveCollectionEffect(from = "drawn", destination = CardDestination.ToZone(Zone.GRAVEYARD))
                    )
                )
            )

            val built = Effects.Pipeline {
                val drawn = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(1)), name = "drawn")
                reveal(drawn)
                ifNotEmpty(drawn, filter = GameObjectFilter.Creature) {
                    toHand(drawn)
                } orElse {
                    toGraveyard(drawn)
                }
            }

            built shouldBe handBuilt
            jsonOf(built) shouldBe jsonOf(handBuilt)
        }
    }

    describe("deterministic auto-generated keys") {

        it("keys are verb-prefixed and positional per builder instance") {
            val built = Effects.Pipeline {
                val tied = gather(GameObjectFilter.Creature)
                val pick = chooseExactly(1, from = tied, useTargetingUI = true)
                destroy(pick, noRegenerate = true)
            } as CompositeEffect

            val gatherStep = built.effects[0].shouldBeInstanceOf<GatherCardsEffect>()
            gatherStep.storeAs shouldBe "gathered0"
            gatherStep.source shouldBe CardSource.BattlefieldMatching(filter = GameObjectFilter.Creature)

            val selectStep = built.effects[1].shouldBeInstanceOf<SelectFromCollectionEffect>()
            selectStep.from shouldBe "gathered0"
            selectStep.storeSelected shouldBe "selected1"
            selectStep.storeRemainder shouldBe null
            selectStep.useTargetingUI shouldBe true

            val moveStep = built.effects[2].shouldBeInstanceOf<MoveCollectionEffect>()
            moveStep.from shouldBe "selected1"
            moveStep.moveType shouldBe MoveType.Destroy
            moveStep.noRegenerate shouldBe true
            moveStep.destination shouldBe CardDestination.ToZone(Zone.GRAVEYARD)
        }

        it("renaming the Kotlin val does not change the serialized tree") {
            fun build(useTargetingUI: Boolean) = Effects.Pipeline {
                val someName = gather(GameObjectFilter.Creature)
                val otherName = chooseExactly(1, from = someName, useTargetingUI = useTargetingUI)
                destroy(otherName)
            }
            // Same steps, differently named vals → identical JSON.
            jsonOf(build(true)) shouldBe jsonOf(Effects.Pipeline {
                val a = gather(GameObjectFilter.Creature)
                val b = chooseExactly(1, from = a, useTargetingUI = true)
                destroy(b)
            })
        }

        it("nested branch scopes share the key counter, so keys never collide") {
            val built = Effects.Pipeline {
                val drawn = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(3)))   // step 0
                ifNotEmpty(drawn) {                                                   // step 1
                    val inner = chooseExactly(1, from = drawn)                        // step 2
                    toHand(inner)                                                     // step 3
                }
                val after = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(1)))   // step 4
                toGraveyard(after)
            } as CompositeEffect

            val conditional = built.effects[1].shouldBeInstanceOf<ConditionalOnCollectionEffect>()
            val innerSelect = (conditional.ifNotEmpty as CompositeEffect)
                .effects[0].shouldBeInstanceOf<SelectFromCollectionEffect>()
            innerSelect.storeSelected shouldBe "selected2"
            (built.effects[2] as GatherCardsEffect).storeAs shouldBe "gathered4"
        }
    }

    describe("authoring-error prevention") {

        it("rejects duplicate explicit slot names") {
            shouldThrow<IllegalArgumentException> {
                Effects.Pipeline {
                    gather(GameObjectFilter.Creature, name = "pile")
                    gather(GameObjectFilter.Land, name = "pile")
                }
            }
        }

        it("rejects an empty pipeline") {
            shouldThrow<IllegalArgumentException> { Effects.Pipeline { } }
        }

        it("rejects an empty branch block") {
            shouldThrow<IllegalArgumentException> {
                Effects.Pipeline {
                    val drawn = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(1)))
                    ifNotEmpty(drawn) { }
                }
            }
        }

        it("rejects chaining orElse twice") {
            shouldThrow<IllegalArgumentException> {
                Effects.Pipeline {
                    val drawn = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(1)))
                    val handle = ifNotEmpty(drawn) { toHand(drawn) }
                    handle orElse { toGraveyard(drawn) }
                    handle orElse { toGraveyard(drawn) }
                }
            }
        }
    }

    describe("secondary outputs are only serialized when requested") {

        it("a random split accepts a computed count and keeps both named outputs") {
            val built = Effects.Pipeline {
                val count = storeNumber(DynamicAmount.Fixed(2), name = "n")
                val pile = gather(CardSource.FromZone(Zone.HAND))
                val (picked, rest) = chooseRandomSplit(
                    count.amount, pile, GameObjectFilter.Creature, name = "picked", remainderName = "rest"
                )
                exile(picked)
                toGraveyard(rest)
            } as CompositeEffect
            val select = built.effects[2].shouldBeInstanceOf<SelectFromCollectionEffect>()
            select.selection shouldBe SelectionMode.Random(DynamicAmount.VariableReference("n"))
            select.filter shouldBe GameObjectFilter.Creature
            select.storeSelected shouldBe "picked"
            select.storeRemainder shouldBe "rest"
            built.effects[3].shouldBeInstanceOf<MoveCollectionEffect>().from shouldBe "picked"
            built.effects[4].shouldBeInstanceOf<MoveCollectionEffect>().from shouldBe "rest"
        }

        it("a split spell choice adds only the remainder to an otherwise identical selection") {
            fun build(split: Boolean) = Effects.Pipeline {
                val hand = gather(CardSource.FromZone(Zone.HAND))
                if (split) {
                    chooseSpellSplit(hand, required = true, showAllCards = true, alwaysPrompt = true)
                } else {
                    chooseSpell(hand, required = true, showAllCards = true, alwaysPrompt = true)
                }
            } as CompositeEffect
            val plain = build(false).effects.last().shouldBeInstanceOf<SelectFromCollectionEffect>()
            build(true).effects.last() shouldBe plain.copy(storeRemainder = "remainder1")
        }

        it("rejects a remainder that aliases its selection") {
            shouldThrow<IllegalArgumentException> {
                Effects.Pipeline {
                    val hand = gather(CardSource.FromZone(Zone.HAND))
                    chooseRandomSplit(1, hand, name = "same", remainderName = "same")
                }
            }
        }

        it("chooseExactly leaves storeRemainder null; chooseExactlySplit sets it") {
            val withoutRemainder = Effects.Pipeline {
                val pile = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(3)))
                toHand(chooseExactly(1, from = pile))
            } as CompositeEffect
            (withoutRemainder.effects[1] as SelectFromCollectionEffect).storeRemainder shouldBe null

            val withRemainder = Effects.Pipeline {
                val pile = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(3)))
                val (kept, rest) = chooseExactlySplit(1, from = pile)
                toHand(kept)
                toGraveyard(rest)
            } as CompositeEffect
            val select = withRemainder.effects[1] as SelectFromCollectionEffect
            select.storeSelected shouldBe "selected1"
            select.storeRemainder shouldBe "remainder1"
        }
    }

    describe("cross-namespace handles and conditions") {

        it("NumberSlot.amount reads back as a VariableReference") {
            val built = Effects.Pipeline {
                val count = storeNumber(DynamicAmount.Fixed(3), name = "tally")
                run(DealDamageEffect(count.amount, EffectTarget.ContextTarget(0)))
            } as CompositeEffect
            val damage = built.effects[1].shouldBeInstanceOf<DealDamageEffect>()
            damage.amount shouldBe DynamicAmount.VariableReference("tally")
        }

        it("whenMatches builds a CollectionContainsMatch over the slot's key") {
            var condition: CollectionContainsMatch? = null
            Effects.Pipeline {
                val drawn = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(1)))
                condition = whenMatches(drawn, GameObjectFilter.Creature) as CollectionContainsMatch
                toHand(drawn)
            }
            condition shouldBe CollectionContainsMatch("gathered0", GameObjectFilter.Creature)
        }

        it("forEachCaptured wires the three collections and exposes the per-controller tally") {
            val built = Effects.Pipeline {
                val targets = gather(CardSource.ChosenTargets, name = "targets")
                val controllers = captureControllers(targets, name = "owners")
                val dead = moveTracked(
                    targets, CardDestination.ToZone(Zone.GRAVEYARD),
                    moveType = MoveType.Destroy, name = "destroyed"
                )
                forEachCaptured(dead, original = targets, controllers = controllers, countName = "perPlayer") { count ->
                    run(DealDamageEffect(count.amount, EffectTarget.Controller))
                }
            } as CompositeEffect

            (built.effects[1] as CaptureControllersEffect).storeAs shouldBe "owners"
            val forEach = built.effects[3].shouldBeInstanceOf<ForEachCapturedControllerEffect>()
            forEach.collection shouldBe "destroyed"
            forEach.originalCollection shouldBe "targets"
            forEach.controllerSnapshot shouldBe "owners"
            forEach.countVariable shouldBe "perPlayer"
            val inner = forEach.effects.single().shouldBeInstanceOf<DealDamageEffect>()
            inner.amount shouldBe DynamicAmount.VariableReference("perPlayer")
        }
    }
})
