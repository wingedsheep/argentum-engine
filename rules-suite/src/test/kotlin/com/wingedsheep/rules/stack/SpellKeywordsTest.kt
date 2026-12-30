package com.wingedsheep.rules.stack

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** Keywords that work while the card is a spell. */
class SpellKeywordsTest : RulesTest({

    keyword(Keyword.EPIC) {
        rule("702.50a", "copies once each upkeep without adding another epic trigger") {
            you.resolves(sorcery("{0}", text = { keywords(Keyword.EPIC) }) { effect = gainLife() })
            you.life shouldBe 21
            for (expected in 22..23) {
                advanceTo(Step.UPKEEP, opponent)
                stackSize shouldBe 0
                advanceTo(Step.UPKEEP, you)
                stackSize shouldBe 1
                resolveTop()
                stackSize shouldBe 1
                resolve()
                you.life shouldBe expected
            }
        }
        rule("702.50a", "the copy may get a new target after the original target has gone") {
            val first = opponent.controls(creature(1, 1))
            val second = opponent.controls(creature(1, 1))
            you.resolves(sorcery("{0}", text = { keywords(Keyword.EPIC) }) {
                val creature = target(TargetFilter.Creature)
                effect = Effects.Destroy(creature)
            }, first)
            first.inGraveyard shouldBe true
            advanceTo(Step.UPKEEP, you)
            resolve()
            chooseTargets(second)
            resolve()
            second.inGraveyard shouldBe true
        }
        rule("702.50a", "an ordinary copy creates epic for its own controller only", players = 3) {
            val original = you.casts(sorcery("{0}", text = { keywords(Keyword.EPIC) }) { effect = gainLife() })
            opponent.does(original) { Effects.CopyTargetSpell(it) }
            listOf(you.life, opponent.life) shouldBe listOf(21, 21)
            advanceTo(Step.UPKEEP, opponent)
            resolve()
            listOf(you.life, opponent.life) shouldBe listOf(21, 22)
            advanceTo(Step.UPKEEP, thirdPlayer)
            stackSize shouldBe 0
            thirdPlayer.resolves(spell(gainLife()))
            advanceTo(Step.UPKEEP, you)
            resolve()
            listOf(you.life, opponent.life, thirdPlayer.life) shouldBe listOf(22, 22, 21)
        }
        rule("702.50b", "only resolution prevents future spellcasting by that player") {
            val epic = sorcery("{0}", text = { keywords(Keyword.EPIC) }) { effect = gainLife() }
            val countered = you.casts(epic)
            opponent.resolves(counterSpell, countered)
            you.resolves(epic)
            val other = you.holds(spell(gainLife()))
            you.canCast(other) shouldBe false
            illegal { you.casts(other) }
            opponent.resolves(spell(gainLife()))
            advanceTo(Step.UPKEEP, you)
            resolve()
            you.life shouldBe 22
            you.canCast(other) shouldBe false
        }
    }

    keyword(Keyword.STORM) {
        fact("an instance granted by a stolen permanent counts for its new controller") {
            val granter = opponent.controls(static(GrantKeywordToOwnSpells(Keyword.STORM, GameObjectFilter.InstantOrSorcery)))
            you.does(granter) { Effects.GainControl(it) }
            you.does(gainLife())
            you.life shouldBe 22
            opponent.does(gainLife())
            opponent.life shouldBe 21
        }
        rule("702.40a", "is copied for each spell cast before it this turn, by any player") {
            you.resolves(spell(Effects.Composite(emptyList())))
            opponent.resolves(spell(Effects.Composite(emptyList())))
            you.resolves(instant(text = { keywords(Keyword.STORM) }) { effect = gainLife() })
            you.life shouldBe 23
        }
        rule("707.10f", "copies a creature spell too, and those copies are tokens") {
            you.resolves(spell(Effects.Composite(emptyList())))
            you.resolves(creature(2, 2) { keywords(Keyword.STORM) })
            you.creatures.map { it.isToken }.sorted() shouldBe listOf(false, true)
        }
        rule("702.40a", "lets each copy choose a new target") {
            val first = opponent.controls(creature(1, 1))
            val second = opponent.controls(creature(1, 1))
            you.resolves(spell(Effects.Composite(emptyList())))
            you.casts(instant(text = { keywords(Keyword.STORM) }) {
                val creature = target(TargetFilter.Creature)
                effect = Effects.Destroy(creature)
            }, first)
            resolve()
            chooseTargets(second)
            resolve()
            opponent.creatures.shouldBeEmpty()
        }
    }

    keyword(Keyword.DEMONSTRATE) {
        fun shock() = instant(text = { demonstrate() }) {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Destroy(creature)
        }
        rule("702.144a", "its caster may copy it, and then an opponent they choose copies it, each with new targets") {
            val (a, b, c) = List(3) { opponent.controls(creature(1, 1)) }
            val spell = you.casts(shock(), a)
            resolveTop()
            yes()
            decision!!.playerId shouldBe you.id
            chooseTargets(b)
            decision!!.playerId shouldBe opponent.id
            chooseTargets(c)
            stackSize shouldBe 3
            // The opponent's copy was made last, so it resolves first.
            resolveTop()
            opponent.creatures shouldBe listOf(a, b)
            resolveTop()
            opponent.creatures shouldBe listOf(a)
            spell.zone shouldBe Zone.STACK
            resolve()
            opponent.creatures.shouldBeEmpty()
        }
        rule("702.144a", "nobody copies it when its caster doesn't") {
            you.casts(instant(text = { demonstrate() }) { effect = gainLife() })
            resolveTop()
            no()
            resolve()
            (you.life to opponent.life) shouldBe (21 to 20)
        }
        rule("702.144a", "a permanent that gives it to every player's spells leaves the trigger to the spell's caster") {
            you.controls(static(GrantKeywordToOwnSpells(Keyword.DEMONSTRATE, GameObjectFilter.InstantOrSorcery, player = Player.Each)))
            val spell = opponent.casts(instant { effect = gainLife() })
            val trigger = state.getEntity(state.stack.last())!!.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>()!!
            (trigger.controllerId to trigger.sourceId) shouldBe (opponent.id to spell.id)
            resolveTop()
            yes()
            resolve()
            (you.life to opponent.life) shouldBe (21 to 22)
        }
        rule("702.144a", "given to only the first spell each turn you cast from anywhere other than your hand") {
            you.controls(static(GrantKeywordToOwnSpells(
                Keyword.DEMONSTRATE, GameObjectFilter.Any, firstEachTurn = true, fromZoneOtherThan = Zone.HAND)))
            val again = instant("{5}", text = { keywordAbility(KeywordAbility.flashback("{1}")) }) { effect = gainLife() }
            fun flashback() = you.casts(you.hasInGraveyard(again), paying = "{1}", with = via(AlternativeCostType.FLASHBACK))
            // A spell from hand doesn't get it, and doesn't use it up.
            you.casts(instant { effect = gainLife() })
            stackSize shouldBe 1
            val spell = flashback()
            stackSize shouldBe 3
            state.getEntity(state.stack.last())!!.get<com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent>()!!.sourceId shouldBe spell.id
            flashback()
            stackSize shouldBe 4
        }
        rule("702.144a", "a commander cast from the command zone is cast from elsewhere than your hand", format = Format.Commander(),
            commander = creature(2, 2, type = "Legendary Creature — Bear")) {
            you.controls(static(GrantKeywordToOwnSpells(Keyword.DEMONSTRATE, fromZoneOtherThan = Zone.HAND)))
            you.casts(obj(state.getZone(you.id, Zone.COMMAND).single()))
            stackSize shouldBe 2
        }
        fact("each permanent that gives it adds another trigger") {
            repeat(2) { you.controls(static(GrantKeywordToOwnSpells(Keyword.DEMONSTRATE, GameObjectFilter.InstantOrSorcery))) }
            you.casts(instant { effect = gainLife() })
            stackSize shouldBe 3
        }
        rule("707.10f", "copies a creature spell, and both copies are tokens") {
            you.controls(static(GrantKeywordToOwnSpells(Keyword.DEMONSTRATE)))
            you.casts(creature(2, 2))
            resolveTop()
            yes()
            resolve()
            you.creatures.map { it.isToken }.sorted() shouldBe listOf(false, true)
            opponent.creatures.map { it.isToken } shouldBe listOf(true)
        }
    }

    keyword(Keyword.SPLIT_SECOND) {
        rule("702.61a", "stops spells and non-mana abilities while it is on the stack") {
            val pinger = opponent.controls(artifact { activatedAbility { cost = Costs.Tap; effect = gainLife() } })
            val rock = opponent.controls(artifact {
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.RED) }
            })
            val shock = you.casts(instant(text = { keywords(Keyword.SPLIT_SECOND) }) { effect = gainLife() })
            illegal { opponent.casts(counterSpell, shock) }
            illegal { opponent.activates(pinger) }
            opponent.activates(rock)
            opponent.pool.red shouldBe 1
            resolve()
            opponent.activates(pinger)
        }
        rule("702.61a", "a mana-source grant counts the mana spent, even from an artifact sacrificed to make it") {
            you.controls(static(GrantKeywordToOwnSpells(
                Keyword.SPLIT_SECOND, GameObjectFilter.Any, paidWithManaFrom = CardType.ARTIFACT
            )))
            val spell = instant("{G}") { effect = gainLife() }
            val treasure = you.controls(artifact {
                activatedAbility { cost = Costs.SacrificeSelf; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }
            })
            val ordinary = you.casts(spell, paying = "{G}")
            opponent.casts(counterSpell, ordinary)
            resolve()

            you.activates(treasure)
            val locked = you.casts(spell, paying = "")
            illegal { opponent.casts(counterSpell, locked) }
        }
        for (strategy in listOf(PaymentStrategy.FromPool, PaymentStrategy.AutoPay)) {
            rule("702.61a", "only the spell spending the artifact's floating mana gains split second ($strategy)") {
                you.controls(static(GrantKeywordToOwnSpells(
                    Keyword.SPLIT_SECOND, GameObjectFilter.Any, paidWithManaFrom = CardType.ARTIFACT
                )))
                val rock = you.controls(artifact {
                    activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.RED) }
                })
                val land = you.controls(land {
                    activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }
                })
                you.activates(rock)
                you.activates(land)
                val ordinary = you.casts(instant("{G}") { effect = gainLife() }, paying = "") {
                    copy(paymentStrategy = strategy)
                }
                opponent.resolves(counterSpell, ordinary)
                you.pool.red shouldBe 1
                val locked = you.casts(instant("{R}") { effect = gainLife() }, paying = "") {
                    copy(paymentStrategy = strategy)
                }
                illegal { opponent.casts(counterSpell, locked) }
            }
        }
        rule("702.61a", "only while its own condition gives it") {
            val disaster = instant("{1}", text = {
                keywordAbility(KeywordAbility.kicker("{1}"))
                staticAbility { condition = Conditions.WasKicked; ability = GrantKeyword(Keyword.SPLIT_SECOND, com.wingedsheep.sdk.scripting.filters.unified.GroupFilter.source()) }
            }) { effect = gainLife() }
            val spell = you.casts(disaster, paying = "{1}")
            opponent.casts(counterSpell, spell)
            resolve()
            val kicked = you.casts(disaster, paying = "{2}", with = paying(ChoiceSlot.KICKED))
            illegal { opponent.casts(counterSpell, kicked) }
        }
        rule("708.2", "a face-down creature spell can receive split second from an external grant") {
            opponent.controls(enchantment {
                staticAbility { ability = GrantKeywordToOwnSpells(Keyword.SPLIT_SECOND, player = Player.Each) }
            })
            val spell = you.casts(creature(1, 1, cost = "{5}") { morph = "{1}" }, paying = "{3}") {
                copy(castFaceDown = true)
            }
            illegal { opponent.casts(counterSpell, spell) }
        }
        rule("708.2", "not while it is face down, nor anything else its text says") {
            you.does(gainLife())
            val spell = you.casts(creature(1, 1, Keyword.SPLIT_SECOND, Keyword.STORM, cost = "{5}") {
                morph = "{1}"
                cantBeCountered = true
                triggeredAbility { trigger = Triggers.self.isCast(); effect = gainLife(5) }
            }, paying = "{3}") { copy(castFaceDown = true) }
            stackSize shouldBe 1
            opponent.casts(counterSpell, spell)
            resolve()
            (spell.zone to you.life) shouldBe (Zone.GRAVEYARD to 21)
        }
    }

    keyword(Keyword.FLASH) {
        rule("702.8a", "can be cast any time you could cast an instant") {
            illegal { opponent.casts(creature(1, 1)) }
            opponent.resolves(creature(1, 1, Keyword.FLASH)).onBattlefield shouldBe true
        }
    }

    fun split(first: Keyword? = null, second: Keyword? = null) = card("Heads // Tails ${first ?: second}") {
        layout = CardLayout.SPLIT
        first?.let { keywords(it) }
        face("Heads") {
            manaCost = "{1}{R}"
            typeLine = "Instant"
            spell { effect = gainLife(1) }
        }
        face("Tails") {
            manaCost = "{W}"
            typeLine = "Instant"
            second?.let { keywords(it) }
            spell { effect = gainLife(10) }
        }
    }

    keyword(Keyword.FUSE) {
        rule("702.102a", "casts both halves for both costs, from hand only") {
            val inHand = you.holds(split(first = Keyword.FUSE))
            you.casts(inHand, paying = "{1}{R}{W}") { copy(castFused = true) }
            inHand.colors shouldBe setOf("RED", "WHITE")
            resolve()
            you.life shouldBe 31
        }
        for ((from, best) in listOf(Zone.HAND to 31, Zone.GRAVEYARD to 30)) rule("702.102a", "cast free from the ${from.name.lowercase()}, as ${if (from == Zone.HAND) "both halves too" else "one half only"}") {
            val card = split(first = Keyword.FUSE).let { if (from == Zone.HAND) you.holds(it) else you.hasInGraveyard(it) }
            you.does(Effects.Pipeline { run(Effects.CastFromCollectionWithoutPayingCost(chooseSpell(gather(from)))) })
            if (decision is SelectCardsDecision) choose(card)
            val ways = pending<ChooseOptionDecision>().options
            ways shouldBe listOf("${card.name} (fused)", "Heads", "Tails").takeLast(if (from == Zone.HAND) 3 else 2)
            chooseOption(if (from == Zone.HAND) ways.first() else ways.last())
            resolve()
            you.life shouldBe best
        }
    }

    keyword(Keyword.AFTERMATH) {
        rule("702.127a", "casts that half from the graveyard only, and exiles it afterwards") {
            val card = you.holds(split(second = Keyword.AFTERMATH))
            illegal { you.casts(card, paying = "{W}") { copy(faceIndex = 1) } }
            you.casts(card, paying = "{1}{R}") { copy(faceIndex = 0) }
            resolve()
            you.casts(card, paying = "{W}") { copy(faceIndex = 1) }
            resolve()
            you.life shouldBe 31
            card.zone shouldBe Zone.EXILE
        }
    }

    keyword(Keyword.MUTATE) {
        fun heron() = creature(3, 4, Keyword.FLYING, cost = "{5}", type = "Creature — Bird") {
            keywordAbility(KeywordAbility.mutate("{2}"))
            triggeredAbility { trigger = Triggers.self.mutates(); effect = gainLife() }
        }
        rule("702.140c", "merges on top, keeping the abilities of the card below") {
            val host = you.controls(creature(1, 1, Keyword.VIGILANCE))
            you.casts(heron(), host, paying = "{2}", with = via(AlternativeCostType.MUTATE))
            resolve()
            if (decision is ChooseOptionDecision) chooseOption(0) else yes()
            resolve()
            val merged = you.creatures.single()
            merged.stats shouldBe (3 to 4)
            (merged has Keyword.FLYING) shouldBe true
            (merged has Keyword.VIGILANCE) shouldBe true
            you.life shouldBe 21
        }
        rule("702.140b", "is an ordinary creature if its target has gone") {
            val host = you.controls(creature(1, 1))
            val bird = you.casts(heron(), host, paying = "{2}", with = via(AlternativeCostType.MUTATE))
            opponent.casts(destroySpell, host)
            resolveTop()
            resolve()
            bird.onBattlefield shouldBe true
            you.life shouldBe 20
        }
        rule("702.140a", "can't target a Human") {
            val human = you.controls(creature(1, 1, type = "Creature — Human"))
            illegal { you.casts(heron(), human, paying = "{2}", with = via(AlternativeCostType.MUTATE)) }
        }
    }

    section("Given to the spells you cast") {
        fun cascade(spells: GameObjectFilter) = GrantKeywordToOwnSpells(Keyword.CASCADE, spells)
        /** You cast [spell]: whether cascade triggered. */
        fun Game.cascades(spell: CardDefinition, x: Int? = null, paying: String = ""): Boolean {
            you.casts(spell, x = x, paying = paying)
            return (stackSize == 2).also { resolve() }
        }
        rule("604.2", "only while the condition of the ability that gives it holds") {
            you.controls(enchantment {
                staticAbility { ability = cascade(GameObjectFilter.Any); condition = Conditions.LifeAtLeast(21) }
            })
            cascades(instant { effect = gainLife() }) shouldBe false
            cascades(instant { effect = gainLife() }) shouldBe true
        }
        rule("709.5", "by an unlocked door of a Room") {
            fun room(name: String) = card("$name // Attic") {
                layout = CardLayout.SPLIT
                face(name) { manaCost = "{0}"; typeLine = "Enchantment — Room" }
                face("Attic") { manaCost = "{0}"; typeLine = "Enchantment — Room"; staticAbility { ability = cascade(GameObjectFilter.Any) } }
            }
            val room = you.resolves(room("Porch"), paying = "") { copy(faceIndex = 0) }
            cascades(instant { effect = gainLife() }) shouldBe false
            you.takes { UnlockRoomDoor(it, room.id, RoomFaceId("Attic"), PaymentStrategy.FromPool) }
            cascades(instant { effect = gainLife() }) shouldBe true
        }
        rule("903.3", "only if they are commanders", format = Format.Commander()) {
            you.controls(static(cascade(GameObjectFilter.Any.commander())))
            cascades(instant { effect = gainLife() }) shouldBe false
            you.casts(obj(state.getZone(you.id, Zone.COMMAND).single()))
            stackSize shouldBe 2
        }
        rule("702.73a", "for a creature type, when they have changeling") {
            you.controls(static(cascade(GameObjectFilter.Any.withSubtype("Sliver"))))
            cascades(creature(1, 1)) shouldBe false
            cascades(creature(1, 1) { keywords(Keyword.CHANGELING) }) shouldBe true
        }
        rule("202.3e", "by mana value, counting the X that was chosen") {
            you.controls(static(cascade(GameObjectFilter.Any.manaValueAtLeast(3))))
            val spell = instant("{X}") { effect = gainLife() }
            cascades(spell, x = 2, paying = "{2}") shouldBe false
            cascades(spell, x = 3, paying = "{3}") shouldBe true
        }
        fact("by a mana value that changes during the game") {
            you.controls(static(cascade(GameObjectFilter.Any.manaValueAtMostDynamic(DynamicAmounts.lifeLostThisTurn(Player.EachOpponent)))))
            cascades(instant("{1}") { effect = gainLife() }, paying = "{1}") shouldBe false
            opponent.does(Effects.LoseLife(1, EffectTarget.Controller))
            cascades(instant("{1}") { effect = gainLife() }, paying = "{1}") shouldBe true
        }
    }
})
