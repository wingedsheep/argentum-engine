package com.wingedsheep.rules.permanents

import com.wingedsheep.engine.core.*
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

/** Keywords about how a creature enters the battlefield, dies, or grows in between. */
class CreatureKeywordsTest : RulesTest({

    keyword(Keyword.AMPLIFY) {
        rule("702.38a", "enters with counters for each creature card revealed that shares a type") {
            val held = you.holds(creature(1, 1, type = "Creature — Beast"))
            you.holds(creature(1, 1, type = "Creature — Elf"))
            val rogon = you.casts(creature(4, 4, Keyword.AMPLIFY, type = "Creature — Beast") {
                replacementEffect(EntersWithRevealCounters(countersPerReveal = 2))
            })
            resolve()
            choose(held)
            rogon.stats shouldBe (6 to 6)
        }
    }

    keyword(Keyword.RIOT) {
        rule("702.136a", "enters with a +1/+1 counter or haste") {
            val ogre = creature(2, 2) { riot() }
            val grown = you.casts(ogre)
            resolve()
            chooseOption("counter")
            grown.stats shouldBe (3 to 3)
            val fast = you.casts(ogre)
            resolve()
            chooseOption("haste")
            fast.stats shouldBe (2 to 2)
            (fast has Keyword.HASTE) shouldBe true
        }
        rule("702.136a", "gives haste if the counter was chosen but none could be put on it") {
            you.controls(replacing(ModifyCounterPlacement(modifier = -1)))
            val ogre = you.casts(creature(2, 2) { riot() })
            resolve()
            chooseOption("counter")
            (ogre.stats to (ogre has Keyword.HASTE)) shouldBe ((2 to 2) to true)
        }
    }

    keyword(Keyword.UNLEASH) {
        rule("702.98a", "may enter with a +1/+1 counter, and then can't block") {
            val devil = opponent.controls(creature(1, 1) { unleash() }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            val tame = opponent.controls(creature(1, 1) { unleash() })
            val attacker = you.controls(creature(2, 2))
            attack(attacker)
            illegal { block(devil to attacker) }
            block(tame to attacker)
        }
        rule("702.98a", "offers the counter as it enters") {
            val devil = you.casts(creature(1, 1) { unleash() })
            resolve()
            chooseOption(0)
            devil.stats shouldBe (2 to 2)
        }
        rule("614.17", "enters without one if it can't have counters, and may block") {
            val devil = you.casts(creature(1, 1) { unleash(); flags(AbilityFlag.CANT_RECEIVE_COUNTERS) })
            resolve()
            if (decision != null) chooseOption(0)
            (devil.stats to devil.has(Keyword.HASTE)) shouldBe ((1 to 1) to false)
        }
    }

    keyword(Keyword.DEVOUR) {
        fact("devour granted to a creature spell applies as it enters") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.anyPlayer.casts(GameObjectFilter.Creature)
                    effect = Effects.GrantReplacementEffect(EntersWithDevour(3), EffectTarget.TriggeringEntity)
                }
            })
            val meal = you.controls(creature(1, 1))
            val eater = you.casts(creature(2, 2))
            resolve()
            choose(meal)
            eater.stats shouldBe (5 to 5)
            meal.inGraveyard shouldBe true
        }

        rule("702.82a", "each instance of devour counts only the creatures sacrificed to it") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.anyPlayer.casts(GameObjectFilter.Creature)
                    effect = Effects.GrantReplacementEffect(EntersWithDevour(5), EffectTarget.TriggeringEntity)
                }
            })
            val (first, second, third) = List(3) { you.controls(creature(1, 1)) }
            val wurm = you.casts(creature(1, 1) { replacementEffect(EntersWithDevour(multiplier = 2)) })
            resolve()
            choose(first)
            first.onBattlefield shouldBe true
            pending<SelectCardsDecision>().options shouldBe listOf(second.id, third.id)
            choose(second)
            wurm.stats shouldBe (8 to 8)
            listOf(first, second, third).map { it.onBattlefield } shouldBe listOf(false, false, true)
        }

        rule("702.82a", "enters with counters for each creature sacrificed to it") {
            val snacks = List(2) { you.controls(creature(1, 1)) }
            val wurm = you.casts(creature(5, 5) {
                keywords(Keyword.DEVOUR)
                keywordAbility(KeywordAbility.devour(2))
                replacementEffect(EntersWithDevour(multiplier = 2))
            })
            resolve()
            choose(*snacks.toTypedArray())
            wurm.stats shouldBe (9 to 9)
            snacks.all { it.inGraveyard } shouldBe true
        }
    }

    keyword(Keyword.TRIBUTE) {
        fun snake() = creature(4, 4) {
            tribute(3)
            triggeredAbility {
                trigger = Triggers.self.enters()
                interveningIf = Conditions.TributeNotPaid
                effect = gainLife(4)
            }
        }
        rule("702.104a", "an opponent may pay with +1/+1 counters") {
            val snake = you.casts(snake())
            resolve()
            chooseOption("Pay tribute")
            resolve()
            snake.stats shouldBe (7 to 7)
            you.life shouldBe 20
        }
        rule("702.104b", "otherwise its ability triggers") {
            val snake = you.casts(snake())
            resolve()
            chooseOption(1)
            resolve()
            snake.stats shouldBe (4 to 4)
            you.life shouldBe 24
        }
    }

    keyword(Keyword.RAVENOUS) {
        rule("702.156a", "enters with X counters, and draws a card if X is 5 or more") {
            val small = you.resolves(creature(1, 1, cost = "{X}") { ravenous() }, x = 4)
            small.stats shouldBe (5 to 5)
            you.hand.size shouldBe 0
            val big = you.resolves(creature(1, 1, cost = "{X}") { ravenous() }, x = 5)
            big.stats shouldBe (6 to 6)
            you.hand.size shouldBe 1
        }
    }

    keyword(Keyword.FABRICATE) {
        fun artisan() = creature(2, 2) { keywordAbility(KeywordAbility.fabricate(2)) }
        rule("702.123a", "puts counters on it, or makes that many 1/1 Servos") {
            val grown = you.casts(artisan())
            resolve()
            yes()
            resolve()
            grown.stats shouldBe (4 to 4)
            val plain = you.casts(artisan())
            resolve()
            no()
            resolve()
            plain.stats shouldBe (2 to 2)
            you.tokens.map { it.stats } shouldBe listOf(1 to 1, 1 to 1)
        }
    }

    keyword(Keyword.MODULAR) {
        val body = creature(0, 0, type = "Artifact Creature — Construct") { modular(2) }
        val heir = creature(1, 1, type = "Artifact Creature — Golem")

        rule("702.43a", "a modular trigger bonus excludes the entry replacement and unrelated counters") {
            you.controls(replacing(ModifyCounterPlacement(fromKeyword = Keyword.MODULAR)))
            val host = you.controls(heir)
            val source = you.resolves(body)
            source.stats shouldBe (2 to 2)
            you.does(host) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
            host.counters() shouldBe 1
            you.resolves(destroySpell, source)
            if (decision is ChooseTargetsDecision) chooseTargets(host)
            resolve()
            yes()
            resolve()
            host.counters() shouldBe 4
        }
        rule("702.43a", "enters with N counters and offers the counters it actually had at death") {
            val host = you.controls(heir)
            val source = you.resolves(body)
            source.stats shouldBe (2 to 2)
            (source has Keyword.MODULAR) shouldBe true
            you.does(source) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
            you.resolves(destroySpell, source)
            if (decision is ChooseTargetsDecision) chooseTargets(host)
            resolve()
            yes()
            resolve()
            host.stats shouldBe (4 to 4)
        }
        rule("702.43a", "can target an opponent's artifact creature and decline on resolution") {
            val host = opponent.controls(heir)
            you.controls(heir)
            val source = you.resolves(body)
            you.resolves(destroySpell, source)
            chooseTargets(host)
            resolve()
            no()
            resolve()
            host.counters() shouldBe 0
        }
        rule("702.43b", "each instance offers the full number of counters independently") {
            val host = you.controls(heir)
            val source = you.resolves(creature(0, 0, type = "Artifact Creature — Construct") {
                modular(1)
                modular(2)
            })
            source.counters() shouldBe 3
            you.resolves(destroySpell, source)
            if (decision is OrderTriggersDecision) answer(TriggerOrderResponse(pending<OrderTriggersDecision>().id, listOf(0, 1)))
            repeat(2) { if (decision is ChooseTargetsDecision) chooseTargets(host) }
            repeat(2) {
                resolve()
                yes()
            }
            resolve()
            host.counters() shouldBe 6
        }
        rule("704.8", "reads the positive counters before lethal negative counters cancel them") {
            val host = you.controls(heir)
            val source = you.resolves(body)
            you.does(source) { Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 2, it) }
            source.inGraveyard shouldBe true
            if (decision is ChooseTargetsDecision) chooseTargets(host)
            resolve()
            yes()
            resolve()
            host.stats shouldBe (3 to 3)
        }
        rule("603.3d", "an artifact and a nonartifact creature offer no legal target") {
            you.controls(artifact())
            you.controls(creature(2, 2))
            val source = you.resolves(body)
            you.resolves(destroySpell, source)
            decision shouldBe null
            stackSize shouldBe 0
        }
    }

    keyword(Keyword.GRAFT) {
        fun Game.initiate(n: Int = 2) = you.resolves(creature(0, 0) { graft(n) })

        rule("702.58a", "enters with N counters, and may move one onto each other creature that enters") {
            val initiate = initiate()
            (initiate.stats to decision) shouldBe ((2 to 2) to null)
            val helped = you.resolves(creature(1, 1))
            yes()
            (initiate.stats to helped.stats) shouldBe ((1 to 1) to (2 to 2))
            val declined = you.resolves(creature(1, 1))
            no()
            (initiate.stats to declined.stats) shouldBe ((1 to 1) to (1 to 1))
        }
        rule("702.58a", "sees a creature entering under any player's control, and no other permanent") {
            val initiate = initiate()
            you.resolves(artifact())
            decision shouldBe null
            val theirs = opponent.advanceAndCast(creature(1, 1))
            pending<YesNoDecision>().playerId shouldBe you.id
            yes()
            (initiate.stats to theirs.stats) shouldBe ((1 to 1) to (2 to 2))
        }
        rule("702.58a", "works on a noncreature, and moves any +1/+1 counter until none is left") {
            val reborn = you.holds(land { graft(1) })
            you.plays(reborn)
            reborn.counters() shouldBe 1
            reborn.withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            repeat(2) {
                you.resolves(creature(1, 1))
                yes()
            }
            reborn.counters() shouldBe 0
            you.resolves(creature(1, 1)).stats shouldBe (1 to 1)
            decision shouldBe null
        }
        rule("603.4", "does nothing if the last counter is gone as it resolves") {
            val reborn = you.controls(land { graft(1) }).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            val bear = you.casts(creature(1, 1))
            resolveTop()
            stackSize shouldBe 1
            you.casts(targeting(TargetFilter.Permanent) { Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }, reborn)
            resolve()
            (decision to bear.counters()) shouldBe (null to 0)
        }
        rule("122.5", "keeps its counter if the creature that entered is gone") {
            val initiate = initiate()
            val bear = you.casts(creature(1, 1))
            resolveTop()
            you.casts(destroySpell, bear)
            resolve()
            if (decision is YesNoDecision) yes()
            (bear.inGraveyard to initiate.counters()) shouldBe (true to 2)
        }
        rule("702.58b", "each instance works separately") {
            val twice = you.resolves(creature(0, 0) { graft(1); graft(2) })
            twice.stats shouldBe (3 to 3)
            val bear = you.resolves(creature(1, 1))
            yes()
            resolve()
            yes()
            resolve()
            (twice.stats to bear.stats) shouldBe ((1 to 1) to (3 to 3))
        }
    }

    keyword(Keyword.PERSIST) {
        rule("702.79a", "returns with a -1/-1 counter, unless it had one") {
            val troll = you.controls(creature(3, 3, Keyword.PERSIST))
            opponent.resolves(destroySpell, troll)
            troll.stats shouldBe (2 to 2)
            opponent.resolves(destroySpell, troll)
            troll.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.UNDYING) {
        rule("702.93a", "returns with a +1/+1 counter, unless it had one") {
            val ghoul = you.controls(creature(1, 1, Keyword.UNDYING))
            opponent.resolves(destroySpell, ghoul)
            ghoul.stats shouldBe (2 to 2)
            opponent.resolves(destroySpell, ghoul)
            ghoul.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.ENDURING) {
        rule("603.6c", "returns as an enchantment that is no creature, once") {
            val glimmer = you.controls(creature(2, 2, type = "Enchantment Creature — Glimmer") { enduring() })
            opponent.resolves(destroySpell, glimmer)
            glimmer.onBattlefield shouldBe true
            glimmer.isCreature shouldBe false
            opponent.resolves(destroySpell, glimmer)
            glimmer.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.EVOLVE) {
        rule("702.100a", "grows when a creature with greater power or toughness enters under your control") {
            val raptor = you.controls(creature(1, 1) { evolve() })
            you.resolves(creature(1, 1))
            raptor.counters() shouldBe 0
            you.resolves(creature(1, 2))
            raptor.counters() shouldBe 1
            opponent.advanceAndCast(creature(9, 9))
            raptor.counters() shouldBe 1
        }
    }

    keyword(Keyword.EXPLOIT) {
        fun scavenger() = creature(2, 2) {
            exploit()
            triggeredAbility {
                trigger = Triggers.another(GameObjectFilter.Creature.youControl()).dies()
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
                    Effects.If(Conditions.TriggeringEntityWasExploitedBySource, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.Self))
            }
        }

        rule("400.7", "a returned creature sees the death but did not exploit for its previous object") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.exploits()
                    effect = gainLife()
                }
            })
            val fodder = you.controls(creature(1, 1))
            val source = you.casts(scavenger())
            resolveTop()
            val blink = targeting(TargetFilter.Creature) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            you.casts(blink, source)
            resolve()
            no() // The new creature declines its exploit.
            resolve()
            yes() // Pay for the original creature's trigger.
            if (decision is SelectCardsDecision) choose(fodder)
            if (decision is OrderTriggersDecision) answer(TriggerOrderResponse(pending<OrderTriggersDecision>().id, listOf(0, 1)))
            resolve()
            fodder.inGraveyard shouldBe true
            source.counters() shouldBe 1
            source.has(Keyword.HASTE) shouldBe false
            you.life shouldBe 21
        }

        rule("702.110b", "only the exploiter gets the extra benefit on its death trigger") {
            val watcher = scavenger()
            val other = you.controls(watcher)
            val fodder = you.controls(creature(1, 1))
            val source = you.casts(watcher)
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(fodder)
            if (decision is OrderTriggersDecision) answer(TriggerOrderResponse(pending<OrderTriggersDecision>().id, listOf(0, 1)))
            resolve()
            listOf(source, other).map { it.counters() } shouldBe listOf(1, 1)
            listOf(source, other).map { it.has(Keyword.HASTE) } shouldBe listOf(true, false)
        }

        rule("702.110a", "asks for its payoff's target without repeating the sacrifice") {
            val fodder = you.controls(creature(1, 1))
            val victim = opponent.controls(creature(2, 2))
            you.casts(creature(2, 2) { exploit { effect = Effects.Destroy(target(TargetFilter.Creature)) } })
            resolve()
            yes()
            if (decision is SelectCardsDecision) choose(fodder)
            pending<ChooseTargetsDecision>().context.effectHint!!.contains("sacrifice", ignoreCase = true) shouldBe false
            chooseTargets(victim)
            resolve()
            victim.inGraveyard shouldBe true
        }

        rule("702.110a", "may sacrifice a creature when it enters, for its payoff") {
            val fodder = you.controls(creature(1, 1))
            you.casts(creature(2, 2) { exploit(onExploit = gainLife(3)) })
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(fodder)
            resolve()
            fodder.inGraveyard shouldBe true
            you.life shouldBe 23
        }
    }

    keyword(Keyword.CHAMPION) {
        rule("702.72a", "exiles another creature of the type until it leaves, or is sacrificed") {
            val elf = you.controls(creature(1, 1, type = "Creature — Elf"))
            val hero = creature(5, 5, type = "Creature — Elf") { champion(Subtype.ELF) }
            val champion = you.casts(hero)
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(elf)
            resolve()
            elf.zone shouldBe Zone.EXILE
            you.resolves(destroySpell, champion)
            elf.onBattlefield shouldBe true
        }
        rule("702.72a", "is sacrificed with nothing to champion") {
            val champion = you.resolves(creature(5, 5, type = "Creature — Elf") { champion(Subtype.ELF) })
            champion.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.SOULBOND) {
        rule("702.95a", "pairs with an unpaired creature, and both share the bonus while paired") {
            val friend = you.controls(creature(1, 1))
            val forcemage = you.casts(creature(2, 2) {
                soulbond()
                staticAbility { ability = ModifyStats(1, 1, GroupFilter.soulbondPair()) }
            })
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(friend)
            resolve()
            forcemage.stats shouldBe (3 to 3)
            friend.stats shouldBe (2 to 2)
            opponent.resolves(destroySpell, forcemage)
            friend.stats shouldBe (1 to 1)
        }
        rule("702.95c", "pairs nothing if the creature left first, even if it is back") {
            val friend = you.controls(creature(1, 1))
            val forcemage = you.casts(creature(2, 2) {
                soulbond()
                staticAbility { ability = ModifyStats(1, 1, GroupFilter.soulbondPair()) }
            })
            resolveTop()
            opponent.does(forcemage) { Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD) }
            choose()
            resolve()
            if (decision is SelectCardsDecision) choose(friend)
            resolve()
            friend.stats shouldBe (1 to 1)
        }
    }

    keyword(Keyword.SOULSHIFT) {
        fact("soulshift X counts the dying Spirit independently of its power") {
            val spirit = you.hasInGraveyard(creature(1, 1, cost = "{2}", type = "Creature — Spirit"))
            you.controls(creature(1, 1, type = "Creature — Spirit"))
            you.controls(creature(1, 1, cost = "{5}", type = "Creature — Spirit") {
                soulshift(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Spirit")).count())
            })
            you.resolves(spell(Effects.DestroyAll(GameObjectFilter.Creature)))
            chooseTargets(spirit)
            resolve()
            if (decision is YesNoDecision) yes()
            resolve()
            spirit.zone shouldBe Zone.HAND
        }
        rule("702.46a", "returns a Spirit card of mana value N or less to hand when it dies") {
            val cheap = you.hasInGraveyard(creature(1, 1, cost = "{3}", type = "Creature — Spirit"))
            you.hasInGraveyard(creature(1, 1, cost = "{4}", type = "Creature — Spirit"))
            val kami = you.controls(creature(2, 2, cost = "{4}", type = "Creature — Spirit") { soulshift(3) })
            you.resolves(destroySpell, kami)
            chooseTargets(cheap)
            resolve()
            if (decision is YesNoDecision) yes()
            resolve()
            cheap.zone shouldBe Zone.HAND
        }
    }

    keyword(Keyword.PROWESS) {
        rule("702.108a", "gets +1/+1 until end of turn for each noncreature spell you cast") {
            val monk = you.controls(creature(2, 2) { prowess() })
            you.resolves(spell(gainLife()))
            you.resolves(creature(1, 1))
            opponent.resolves(spell(gainLife()))
            monk.stats shouldBe (3 to 3)
            advanceToNextTurn()
            monk.stats shouldBe (2 to 2)
        }
    }

    keyword(Keyword.FLURRY) {
        rule("207.2c", "triggers on the second spell you cast each turn only") {
            you.controls(creature(2, 1) { flurry { effect = gainLife() } })
            repeat(3) { you.resolves(spell(Effects.Composite(emptyList()))) }
            you.life shouldBe 21
        }
    }

    keyword(Keyword.INCREMENT) {
        rule("702.191a", "grows when you spend more mana on a spell than its power or toughness") {
            val colony = you.controls(creature(1, 1) { increment() })
            you.resolves(spell(gainLife(), "{1}"))
            colony.counters() shouldBe 0
            you.resolves(spell(gainLife(), "{2}"))
            colony.counters() shouldBe 1
            you.resolves(spell(gainLife(), "{2}"))
            colony.counters() shouldBe 1
        }
    }

    keyword(Keyword.EERIE) {
        rule("207.2c", "triggers when an enchantment enters under your control") {
            you.controls(creature(1, 1, Keyword.EERIE) {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Enchantment.youControl()).enters()
                    effect = gainLife()
                }
            })
            you.resolves(enchantment())
            you.resolves(artifact())
            you.life shouldBe 21
        }
    }
})

private fun Seat.advanceAndCast(card: CardDefinition): Obj {
    game.advanceTo(Step.PRECOMBAT_MAIN, this)
    return resolves(card)
}
