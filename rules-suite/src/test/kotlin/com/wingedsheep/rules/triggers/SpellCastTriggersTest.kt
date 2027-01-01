package com.wingedsheep.rules.triggers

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

/** "Whenever you cast a spell ...", by how it was cast, what it targets and what paid for it. */
class SpellCastTriggersTest : RulesTest({

    /**
     * A creature of yours, which also has [text], triggers on spells that meet [predicate]: the one
     * [yes] casts does, the one [no] casts doesn't.
     */
    fun Section.casting(
        words: String, predicate: SpellCastPredicate, cr: String = "601.2i", text: CardBuilder.() -> Unit = {},
        yes: Game.(Obj) -> Unit, no: Game.(Obj) -> Unit,
    ) = rule(cr, words) {
        val watcher = you.controls(creature(1, 9) { countsEach(Triggers.you.casts(requires = setOf(predicate))); text() })
        yes(watcher)
        resolve()
        you.counters(CounterType.ENERGY) shouldBe 1
        no(watcher)
        resolve()
        you.counters(CounterType.ENERGY) shouldBe 1
    }

    val plain = instant { effect = gainLife() }
    val bolt = damageSpell(1)
    val ordinary: Game.(Obj) -> Unit = { you.casts(plain) }

    section("How it was cast") {
        rule("112.2", "from a card someone else owns: its controller is the player who cast it") {
            val borrowed = opponent.hasInExile(plain)
            you.does(borrowed) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } }
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.casts()
                effect = Effects.LoseLife(5, EffectTarget.ControllerOfTriggeringEntity)
            } })
            you.resolves(borrowed)
            (you.life to opponent.life) shouldBe (16 to 20)
        }
        rule("202.3e", "a cast trigger matches cards in hand using the announced X in the spell's mana value") {
            you.controls(creature(3, 3) {
                triggeredAbility {
                    trigger = Triggers.you.casts(Filter.Any.withAnySubtype("Spirit", "Arcane"))
                    val player = target(Targets.Player)
                    effect = Effects.RevealHand(player) then Effects.Pipeline {
                        val matches = gather(
                            Zone.HAND, player.asPlayer, Filter.Any.manaValueEqualsDynamic(DynamicAmounts.triggeringSpellManaValue())
                        )
                        discard(matches, player.asPlayer)
                    }
                }
            })
            val other = opponent.holds(creature(1, 1, cost = "{1}"))
            val matches = List(2) { opponent.holds(creature(2, 2, cost = "{3}")) }
            you.casts(instant("{X}{1}", "Instant — Arcane") { effect = gainLife() }, x = 2, paying = "{3}")
            chooseTargets(opponent)
            resolve()
            opponent.hand shouldBe listOf(other)
            opponent.graveyard.toSet() shouldBe matches.toSet()
        }
        val fromGraveyard: Game.(Obj) -> Unit = {
            val card = you.hasInGraveyard(instant("{5}", text = { keywordAbility(KeywordAbility.flashback("{0}")) }) { effect = gainLife() })
            you.casts(card, paying = "", with = via(AlternativeCostType.FLASHBACK))
        }
        casting("from the graveyard", SpellCastPredicate.CastFromZone(Zone.GRAVEYARD), yes = fromGraveyard, no = ordinary)
        casting("from anywhere but your hand", SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND), yes = fromGraveyard, no = ordinary)

        val kicked = instant(text = { keywordAbility(KeywordAbility.kicker("{1}")) }) { effect = gainLife() }
        casting("kicked", SpellCastPredicate.WasKicked, "702.33d",
            yes = { you.casts(kicked, paying = "{1}", with = paying(ChoiceSlot.KICKED)) }, no = { you.casts(kicked) })
        casting("with {X} in its mana cost", SpellCastPredicate.HasXInCost, "107.3a",
            yes = { you.casts(instant("{X}") { effect = gainLife() }, x = 0, paying = "") }, no = ordinary)
        casting("modal", SpellCastPredicate.IsModal, "700.2",
            yes = {
                you.casts(instant { modal(chooseCount = 1) { mode("One") { effect = gainLife(1) }; mode("Two") { effect = gainLife(2) } } }) {
                    copy(chosenModes = listOf(0))
                }
            }, no = ordinary)
        casting("of a kind", SpellCastPredicate.SpellMatches(Filter.Artifact), yes = { you.casts(artifact()) }, no = ordinary)
        casting("that is one thing or another", SpellCastPredicate.AnyOf(listOf(SpellCastPredicate.HasXInCost, SpellCastPredicate.SpellMatches(Filter.Artifact))),
            yes = { you.casts(artifact()) }, no = ordinary)

        casting("a card, not a copy of one", SpellCastPredicate.IsCard, "707.12", yes = ordinary, no = {
            val card = you.hasInGraveyard(plain)
            val library = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    val found = target(TargetFilter(Filter.Any, zone = Zone.GRAVEYARD))
                    effect = Effects.Pipeline { run(Effects.CastFromCollectionWithoutPayingCost(copyCard(found))) }
                }
            })
            you.activates(library, card)
        })
        casting("one you don't own", SpellCastPredicate.NotOwnedByController, "108.3", yes = {
            val stolen = opponent.hasInExile(artifact())
            val thief = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    target(TargetFilter(Filter.Any, zone = Zone.EXILE))
                    effect = Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) }
                }
            })
            you.activates(thief, stolen)
            resolve()
            you.casts(stolen)
        }, no = ordinary)

        val adventurer = creature(1, 1, cost = "{0}") { adventure("Quest") { manaCost = "{0}"; typeLine = "Sorcery — Adventure"; spell { effect = gainLife() } } }
        casting("as an Adventure", SpellCastPredicate.CastAsAdventure, "716.3",
            yes = { you.casts(adventurer) { copy(faceIndex = 0) } }, no = { you.casts(adventurer) })
        val student = creature(1, 1, Keyword.PREPARED) { prepare("Cantrip") { manaCost = "{0}"; typeLine = "Sorcery"; spell { effect = gainLife() } } }
        casting("a prepared spell", SpellCastPredicate.CastAsPrepareSpell, "723.3c",
            yes = {
                you.controls(student).let { mage -> you.activates(you.controls(artifact {
                    activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.BecomePrepared(t) }
                }), mage) }
                resolve()
                you.casts(you.exile.single()) { copy(faceIndex = 0) }
            }, no = ordinary)
        val teamUp = instant(text = { teamwork(1) }) { effect = gainLife() }
        casting("using teamwork", SpellCastPredicate.UsedTeamwork, "702.194a",
            yes = { you.casts(teamUp, with = paying(ChoiceSlot.TEAMWORK, costs = costs(choosing = listOf(it)))) }, no = { you.casts(teamUp) })
        rule("702.51a", "a spell with convoke, printed or given, however it is paid for") {
            you.controls(enchantment { countsEach(Triggers.you.casts(Filter.Any.withKeyword(Keyword.CONVOKE))) })
            you.resolves(spell(Effects.Nothing))
            you.does(Effects.GrantNextSpellKeyword(Keyword.CONVOKE))
            you.resolves(creature(1, 1, cost = "{1}"))
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }

    section("What it targets") {
        casting("this creature", SpellCastPredicate.TargetsSource, yes = { you.casts(bolt, it) }, no = { you.casts(bolt, opponent) })
        val twoTargets = instant { targets(TargetFilter.Creature, count = 2); effect = gainLife() }
        rule("601.2i", "an emblem remembers every matching permanent the spell targeted when cast") {
            val first = opponent.controls(creature(1, 2))
            val second = opponent.controls(creature(1, 2))
            you.resolves(instant { effect = Effects.CreateGlobalTriggeredAbility(
                emblem = true,
                ability = TriggeredAbility.create(
                    trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.TargetsMatching(Filter.Permanent.onBattlefield()))),
                    effect = Effects.ForEachInCollection(
                        CollectionSlot.TriggerCaptured, Effects.GainControl(EffectTarget.IterationEntity)
                    )
                )
            ) })
            you.casts(twoTargets, first, second)
            resolveTop()
            (first.controller to second.controller) shouldBe (you to you)
            resolve()
        }
        casting("only this creature", SpellCastPredicate.TargetsOnlySource,
            yes = { you.casts(bolt, it) }, no = { you.casts(twoTargets, it, you.controls(creature(1, 1))) })
        casting("an opponent", SpellCastPredicate.TargetsOpponent, yes = { you.casts(bolt, opponent) }, no = { you.casts(bolt, you) })
        casting("a creature you don't control", SpellCastPredicate.TargetsMatching(Filter.Creature.opponentControls()),
            yes = { you.casts(bolt, opponent.controls(creature(1, 1))) }, no = { you.casts(bolt, it) })
        casting("something, when it could have targeted another creature", SpellCastPredicate.CouldTargetOther(Filter.Creature.youControl()),
            yes = { you.controls(creature(1, 9)); you.casts(bolt, it) },
            no = { you.casts(targeting(TargetFilter.Creature.powerAtLeast(7)) { Effects.Tap(it) }, opponent.controls(creature(7, 7))) })
        fires("you cast a spell that targets only creatures you control",
            Triggers.you.casts(requires = setOf(SpellCastPredicate.TargetsMatching(Filter.Creature.youControl(), only = true)))) {
            val (mine, theirs) = you.controls(creature(1, 1)) to opponent.controls(creature(1, 1))
            val either = instant { targets(TargetFilter.Creature, count = 2, optional = true); effect = gainLife() }
            you.resolves(either, mine)
            you.resolves(either, mine, theirs)
        }
        fires("you target a creature when you could have targeted another player's",
            Triggers.you.casts(requires = setOf(SpellCastPredicate.CouldTargetOther(Filter.Creature.opponentControls(), differentController = true))), players = 3) {
            val (one, _) = List(2) { opponent.controls(creature(1, 9)) }
            you.resolves(bolt, one)
            thirdPlayer.controls(creature(1, 9))
            you.resolves(bolt, one)
        }
    }

    section("What paid for it") {
        val green = artifact("{G}")
        /** Casts a {G} artifact with the mana [source] makes. */
        fun Game.with(source: Obj) {
            you.activates(source)
            if (decision is ChooseColorDecision) chooseColor(Color.GREEN)
            you.casts(green, paying = "")
        }
        fun Game.forest(type: String = "Basic Land — Forest") = you.controls(land(type, name = if ("Snow" in type) "Snow-Covered Forest" else "Forest"))
        fun CardBuilder.tapsForGreen() = activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }

        casting("mana from a Treasure", SpellCastPredicate.PaidWithManaFromSubtype(Subtype.TREASURE), "106.3",
            yes = {
                you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; effect = Effects.CreateTreasure() } }))
                resolve()
                with(you.tokens.single())
            }, no = { with(forest()) })
        casting("mana from a creature", SpellCastPredicate.PaidWithManaFromCardType(CardType.CREATURE, atLeast = 1), "106.3",
            yes = { with(you.controls(creature(1, 1) { tapsForGreen() })) }, no = { with(forest()) })
        casting("mana from this creature", SpellCastPredicate.PaidWithManaFromSource, "106.3", text = { tapsForGreen() },
            yes = { with(it) }, no = { with(forest()) })
        casting("snow mana of one of its colors", SpellCastPredicate.PaidWithSnowManaOfItsColors, "107.4h",
            yes = { with(forest("Basic Snow Land — Forest")) }, no = { with(forest()) })
        rule("106.3", "the first spell this turn paid for with Treasure") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.PaidWithManaFromSubtype(Subtype.TREASURE)))
                    triggerRestriction = Conditions.IsFirstSpellPaidWithTreasureManaCastThisTurn
                    effect = gainLife()
                }
            })
            you.does(Effects.CreateTreasure(2))
            repeat(2) { with(you.tokens.first()); resolve() }
            you.life shouldBe 21
        }
    }

    section("If what it targets is still there") {
        rule("603.4", "a trigger that asks what the spell targets asks again as it resolves, and overlooks what is gone") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(Filter.InstantOrSorcery)
                    interveningIf = Conditions.EntityMatches(
                        EffectTarget.TriggeringEntity, Filter.InstantOrSorcery.targetsMatching(Filter.Creature.youControl())
                    )
                    effect = Effects.GetEnergy(1)
                }
            })
            val bear = you.controls(creature(2, 2))
            val tap = targeting(TargetFilter.Creature) { Effects.Tap(it) }
            you.resolves(tap, bear)
            you.counters(CounterType.ENERGY) shouldBe 1
            you.casts(tap, bear)
            stackSize shouldBe 2
            opponent.casts(destroySpell, bear)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }
})
