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
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Copies with exceptions, copies of spells, and tokens that arrive with something extra. */
class CopyDetailsTest : RulesTest({
    val creatures = Filter.Creature
    val bear = creature(2, 2)
    val dragon = creature(6, 6, Keyword.FLYING, cost = "{R}", type = "Legendary Creature — Dragon")
    fun free(effect: Effect) = creature(1, 1) { activatedAbility { cost = Costs.Free; this.effect = effect } }

    section("A copy of a back face") {
        fun Game.transformed(): Obj {
            val delver = you.controls(CardDefinition.doubleFacedPermanent(
                frontFace = creature(1, 1, cost = "{2}{U}"), backFace = creature(3, 2, cost = ""),
            ))
            you.does(delver) { Effects.Transform(it) }
            delver.stats shouldBe (3 to 2)
            return delver
        }
        val threeOrMore = Filter.Creature.manaValueAtLeast(3)
        rule("202.3b", "has mana value 0, though the original keeps its front face's") {
            val delver = transformed()
            val clone = you.casts(creature(0, 1) { replacementEffect(EntersAsCopy()) })
            resolve()
            choose(delver)
            val changer = you.controls(creature(1, 1, cost = "{5}"))
            you.does(delver) { t -> Effects.EachPermanentBecomesCopyOfTarget(t, affected = EffectTarget.SpecificEntity(changer.id)) }
            listOf(delver, clone, changer).map { it.stats } shouldBe List(3) { 3 to 2 }
            matching(threeOrMore) shouldBe setOf(delver)
        }
        rule("707.8a", "has the front face's mana value when it's a token, which has both faces") {
            val delver = transformed()
            you.does(delver) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.single().stats shouldBe (3 to 2)
            matching(threeOrMore) shouldBe setOf(delver, you.tokens.single())
        }
    }

    section("Becoming a copy") {
        rule("707.9d", "except for its color, or its power and toughness") {
            val giant = opponent.controls(dragon)
            val (blue, small) = List(2) { you.controls(creature(1, 1, cost = "{U}")) }
            for ((it, exceptions) in listOf(blue to CopyExceptions(retainColors = true), small to CopyExceptions(retainPowerToughness = true))) {
                you.does(giant) { t -> Effects.EachPermanentBecomesCopyOfTarget(t, affected = EffectTarget.SpecificEntity(it.id), exceptions = exceptions) }
            }
            listOf(blue, small).map { it.stats to it.colors.toSet() } shouldBe listOf((6 to 6) to setOf("BLUE"), (1 to 1) to setOf("RED"))
        }
        rule("707.9a", "except it has the ability that did it, triggered or activated") {
            val shape = you.controls(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.you.gainsLife()
                    val t = target(TargetFilter.Creature)
                    effect = Effects.EachPermanentBecomesCopyOfTarget(t, affected = EffectTarget.Self, exceptions = CopyExceptions(retainResolvingTriggeredAbility = true))
                }
            })
            val stage = you.controls(land {
                activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Land); effect = Effects.EachPermanentBecomesCopyOfTarget(t, affected = EffectTarget.Self, retainActivatingAbility = true) }
            })
            val (first, second) = opponent.controls(creature(3, 3)) to opponent.controls(creature(4, 4))
            for (model in listOf(first, second)) {
                you.casts(spell(gainLife()))
                resolveTop()
                chooseTargets(model)
                resolve()
                shape.stats shouldBe model.stats
            }
            repeat(2) { you.activates(stage, opponent.controls(land())); resolve() }
        }
        fact("a retained activation is copied, hidden by a temporary copy and restored at cleanup") {
            val original = you.controls(artifact {
                activatedAbility {
                    cost = Costs.Free
                    val model = target(TargetFilter.Artifact)
                    effect = Effects.EachPermanentBecomesCopyOfTarget(
                        model, affected = EffectTarget.Self, retainActivatingAbility = true
                    )
                }
            })
            val (plain, other, clone) = List(3) { you.controls(artifact()) }
            fun hasActivation(card: Obj, expected: Boolean) {
                for (predicate in listOf(CardPredicate.HasActivatedAbility, CardPredicate.HasNonManaActivatedAbility)) {
                    (card in matching(predicate, source = original)) shouldBe expected
                }
            }
            you.activates(original, plain)
            resolve()
            hasActivation(original, true)
            you.does(original) { Effects.EachPermanentBecomesCopyOfTarget(it, affected = EffectTarget.SpecificEntity(clone.id)) }
            hasActivation(clone, true)
            you.activates(clone, other)
            resolve()
            clone.name shouldBe other.name

            you.does(other) {
                Effects.EachPermanentBecomesCopyOfTarget(
                    it, affected = EffectTarget.SpecificEntity(original.id), duration = Duration.EndOfTurn
                )
            }
            original.name shouldBe other.name
            hasActivation(original, false)
            illegal { you.activates(original, plain) }
            advanceToNextTurn()
            advanceTo(Step.PRECOMBAT_MAIN, you)
            original.name shouldBe plain.name
            hasActivation(original, true)
            you.activates(original, other)
            resolve()
            original.name shouldBe other.name
        }
        fact("retaining a previously qualified activation keeps every instance addressable") {
            val model = artifact {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.EachPermanentBecomesCopyOfTarget(
                        target(TargetFilter.Artifact), affected = EffectTarget.Self, retainActivatingAbility = true
                    )
                }
            }
            val (source, fresh) = List(2) { you.controls(model) }
            repeat(2) { you.activates(source, source); resolve() }
            you.activates(source, fresh, index = 2)
            resolve()
            you.activates(source, source)
            resolve()
            you.legalActions.filterIsInstance<ActivateAbility>().filter { it.sourceId == source.id }
                .map { it.abilityId }.distinct().size shouldBe 3
        }
        rule("707.2", "of a card in a graveyard, or as last known") {
            val card = opponent.hasInGraveyard(dragon)
            for ((read, effect) in listOf(CopySourceRead.CARD to null, CopySourceRead.ANY_ZONE to { t: EffectTarget -> Effects.Exile(t) })) {
                val it = you.controls(bear)
                you.resolves(targeting(TargetFilter.CardInGraveyard) { t ->
                    val copy = Effects.EachPermanentBecomesCopyOfTarget(t, affected = EffectTarget.SpecificEntity(it.id), sourceRead = read)
                    effect?.let { e -> e(t) then copy } ?: copy
                }, card)
                it.stats shouldBe (6 to 6)
            }
        }
        rule("707.2", "every other creature") {
            val (model, other) = opponent.controls(creature(3, 3)) to you.controls(bear)
            you.does(model) { Effects.EachPermanentBecomesCopyOfTarget(it, filter = Group(creatures), excludeTarget = true) }
            other.stats shouldBe (3 to 3)
        }
        rule("707.9a", "with trample, but only if it is a creature") {
            val exceptions = CopyExceptions(conditional = listOf(CopyExceptions.IfCardType(CardType.CREATURE, CopyExceptions(addedKeywords = setOf(Keyword.TRAMPLE)))))
            for ((original, tramples) in listOf(creature(3, 3) to true, artifact() to false)) {
                val shifter = you.controls(bear)
                you.casts(targeting(TargetFilter.Permanent) { Effects.EachPermanentBecomesCopyOfTarget(it, affected = EffectTarget.SpecificEntity(shifter.id), exceptions = exceptions) }, opponent.controls(original))
                resolve()
                (shifter has Keyword.TRAMPLE) shouldBe tramples
            }
        }
    }

    section("Token copies") {
        val thoseGainHaste = Effects.ForEachInCollection(CollectionSlot.CreatedTokens, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent))
        rule("707.9b", "that aren't legendary, from the equipped creature or itself, with haste") {
            val hero = you.controls(dragon)
            val helm = you.controls(equipment { activatedAbility {
                cost = Costs.Free
                effect = Effects.CreateTokenCopyOfTarget(EffectTarget.EquippedCreature, removedSupertypes = setOf(Supertype.LEGENDARY)) then thoseGainHaste
            } })
            you.activates(helm, hero)
            resolve()
            you.activates(helm, index = 1)
            resolve()
            (you.tokens.single() has Keyword.HASTE) shouldBe true
            you.activates(you.controls(creature(1, 1, type = "Legendary Creature — Elf") { activatedAbility { cost = Costs.Free; effect = Effects.CreateTokenCopyOfSelf(removeLegendary = true) } }))
            resolve()
            decision shouldBe null
            you.tokens.size shouldBe 2
        }
        rule("608.2c", "are still the ones the next instruction means, whatever they choose as they enter") {
            val chooser = opponent.controls(creature(3, 3) { replacementEffect(EntersWithChoice(ChoiceType.COLOR)) })
            you.does(chooser) { Effects.CreateTokenCopyOfTarget(it, count = 2) then thoseGainHaste }
            repeat(2) { chooseColor(Color.RED) }
            you.tokens.map { it has Keyword.HASTE } shouldBe listOf(true, true)
            you.controls(bear)
            you.does(Effects.CreateTokenCopyOfChosenPermanent(Filter.Creature.nontoken()) then thoseGainHaste)
            you.tokens.map { it has Keyword.HASTE } shouldBe listOf(true, true, true)
        }
        rule("303.4f", "of an Aura by the Aura itself go on what you choose") {
            val (host, other) = List(2) { you.controls(bear) }
            you.resolves(aura {
                staticAbility { ability = ModifyStats(1, 1) }
                triggeredAbility { trigger = Triggers.you.beginningOf(Step.END); effect = Effects.CreateTokenCopyOfSelf() }
            }, host)
            advanceTo(Step.END, whose = you)
            resolve()
            choose(other)
            resolve()
            you.tokens.size shouldBe 1
            listOf(host, other).map { it.power } shouldBe listOf(3, 3)
        }
        rule("508.4", "tapped and attacking") {
            val model = you.controls(bear)
            attack(you.controls(bear))
            you.does(model) { Effects.CreateTokenCopyOfTarget(it, tapped = true, attacking = true) }
            you.tokens.single().let { it.isTapped && it in matching(Filter.Creature.attacking()) } shouldBe true
        }
        fact("for good, for a turn, or until the next end step") {
            val model = opponent.controls(creature(5, 5))
            val copies = listOf(Duration.Permanent, Duration.EndOfTurn, Duration.UntilNextEndStep).map { duration ->
                you.controls(creature(1, 1)).also { copy -> you.does(copy, model) { a, b -> Effects.EachPermanentBecomesCopyOfTarget(b, affected = a, duration = duration) } }
            }
            copies.map { it.power } shouldBe listOf(5, 5, 5)
            advanceToNextTurn()
            copies.map { it.power } shouldBe listOf(5, 1, 1)
        }
        rule("115.1", "of a creature chosen as the spell resolves, which isn't a target") {
            val shifter = you.controls(creature(1, 1))
            you.casts(instant {
                val affected = target(TargetFilter.Creature)
                effect = Effects.Pipeline {
                    val chosen = chooseExactly(1, from = gather(Filter.Creature.nonlegendary()), useTargetingUI = true)
                    ifNotEmpty(chosen) {
                        run(Effects.EachPermanentBecomesCopyOfTarget(chosen.asTarget, affected = affected, duration = Duration.EndOfTurn))
                    }
                }
            }, shifter)
            opponent.controls(dragon) // legendary
            val late = opponent.controls(creature(5, 5, Keyword.SHROUD))
            resolve()
            pending<SelectCardsDecision>().options.toSet() shouldBe setOf(shifter.id, late.id)
            choose(late)
            resolve()
            (shifter.stats to (shifter has Keyword.SHROUD)) shouldBe ((5 to 5) to true)
        }
        rule("400.7", "a permanent that became a copy is itself again once it leaves") {
            val (clone, model) = you.controls(creature(1, 1)) to opponent.controls(creature(5, 5))
            val name = clone.name
            you.does(clone, model) { a, b -> Effects.EachPermanentBecomesCopyOfTarget(b, affected = a) }
            clone.name shouldBe model.name
            you.does(clone) { Effects.ReturnToHand(it) }
            clone.name shouldBe name
        }
        rule("603.7b", "sacrificed at the next end step of your own") {
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            you.does(you.controls(bear)) { Effects.CreateTokenCopyOfTarget(it, sacrificeAtStep = Step.END, sacrificeOnlyOnControllersTurn = true) }
            advanceTo(Step.END); resolve()
            you.tokens.size shouldBe 1
            advanceTo(Step.END, whose = you); resolve()
            you.tokens.size shouldBe 0
        }
        rule("701.54b", "exiled, unless its maker is your Ring-bearer") {
            val sauron = you.controls(creature(4, 4) {
                activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.CreateTokenCopyOfTarget(t, exileAtStep = Step.END, exileUnlessSourceIsRingBearer = true) }
            })
            val model = opponent.controls(bear)
            fun tokensLeft(): Int { you.activates(sauron, model); resolve(); advanceTo(Step.END); resolve(); return you.tokens.size }
            tokensLeft() shouldBe 0
            advanceToNextTurn(); advanceToNextTurn(); advanceTo(Step.PRECOMBAT_MAIN)
            you.does(Effects.TheRingTemptsYou())
            if (decision != null) choose(sauron)
            tokensLeft() shouldBe 1
        }
        fact("one that replaces the last one it made") {
            val artisans = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    val t = target(TargetFilter.Creature)
                    effect = Effects.Pipeline {
                        val older = gather(anything.createdBySource())
                        run(Effects.CreateTokenCopyOfTarget(t, stampCreator = true))
                        exile(older)
                    }
                }
            })
            for (size in 3..4) { you.activates(artisans, opponent.controls(creature(size, size))); resolve() }
            you.tokens.single().stats shouldBe (4 to 4)
        }
    }

    section("Protection and hexproof from a quality") {
        /** Protection from black, hexproof from red, toxic 2: abilities that carry a quality or a number. */
        fun CardBuilder.qualities() {
            keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))
            keywordAbility(KeywordAbility.hexproofFrom(Color.RED))
            keywordAbility(KeywordAbility.toxic(2))
        }
        val knight = creature(2, 2) { qualities() }
        val clone = creature(0, 1) { replacementEffect(EntersAsCopy()) }
        fun Game.shouldBeCopied(vararg copies: Obj) = copies.forEach {
            illegal { opponent.casts(damageSpell(1, "{B}"), it) }
            illegal { opponent.casts(damageSpell(1, "{R}"), it) }
            state.projectedState.hasKeyword(it.id, "TOXIC_2") shouldBe true
        }
        rule("707.2", "a token copy has them, whatever the token copies") {
            you.does(opponent.controls(knight)) { Effects.CreateTokenCopyOfTarget(it, controller = EffectTarget.Controller) }
            you.activates(you.controls(creature(1, 1) { qualities(); activatedAbility { cost = Costs.Free; effect = Effects.CreateTokenCopyOfSelf() } }))
            resolve()
            val helm = you.controls(equipment { activatedAbility { cost = Costs.Free; effect = Effects.CreateTokenCopyOfTarget(EffectTarget.EquippedCreature) } })
            you.activates(helm, you.controls(knight))
            resolve()
            you.activates(helm, index = 1)
            resolve()
            you.tokens.size shouldBe 3
            shouldBeCopied(*you.tokens.toTypedArray())
        }
        rule("707.2", "a permanent that enters as a copy has them, cast or put onto the battlefield") {
            val model = opponent.controls(knight)
            val cast = you.resolves(clone)
            choose(model)
            resolve()
            val put = you.hasInGraveyard(clone)
            you.does(put) { Effects.PutOntoBattlefield(it) }
            choose(model)
            resolve()
            shouldBeCopied(cast, put)
        }
        rule("707.2", "and has none of its own, until it leaves") {
            val copier = creature(0, 1) { qualities(); replacementEffect(EntersAsCopy()) }
            val model = opponent.controls(bear)
            val cast = you.resolves(copier)
            choose(model)
            resolve()
            val put = you.hasInGraveyard(copier)
            you.does(put) { Effects.PutOntoBattlefield(it) }
            choose(model)
            resolve()
            for (it in listOf(cast, put)) {
                opponent.resolves(damageSpell(1, "{B}"), it)
                opponent.resolves(damageSpell(1, "{R}"), it)
                it.inGraveyard shouldBe true
                you.does(it) { Effects.PutOntoBattlefield(it) }
                choose()
                resolve()
                it.stats shouldBe (0 to 1)
                shouldBeCopied(it)
            }
        }
        rule("708.2", "a spell put back on the stack as a copy of a face-down one has none of the hidden card's, until it leaves") {
            val hidden = you.casts(creature(5, 5, cost = "{6}") { qualities(); keywordAbility(KeywordAbility.morph("{1}")) }, paying = "{3}") { copy(castFaceDown = true) }
            you.does(hidden) { Effects.ExileTargetSpell(delayCounters = Amount.Fixed(1)) }
            advanceTo(Step.UPKEEP, whose = opponent)
            advanceTo(Step.UPKEEP, whose = you)
            resolve()
            (hidden.zone to hidden.stats) shouldBe (Zone.BATTLEFIELD to (2 to 2))
            state.projectedState.hasKeyword(hidden.id, "TOXIC_2") shouldBe false
            opponent.resolves(damageSpell(1, "{B}"), hidden)
            hidden.damage shouldBe 1
            opponent.resolves(damageSpell(1, "{R}"), hidden)
            hidden.inGraveyard shouldBe true
            you.does(hidden) { Effects.PutOntoBattlefield(it) }
            hidden.stats shouldBe (5 to 5)
            shouldBeCopied(hidden)
        }
        rule("707.2", "and a copy keeps out of the graveyard as the card it copies does") {
            val phoenix = opponent.controls(creature(2, 2) {
                replacementEffect(RedirectZoneChange(Zone.EXILE, EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD), selfOnly = true))
            })
            you.controls(artifact { triggeredAbility { trigger = Triggers.a(creatures).dies(); effect = gainLife() } })
            you.does(phoenix) { Effects.CreateTokenCopyOfTarget(it) }
            val cast = you.resolves(clone)
            choose(phoenix)
            resolve()
            listOf(you.tokens.single(), cast).forEach { copy -> you.does(copy) { Effects.Destroy(it) } }
            (you.life to cast.zone) shouldBe (20 to Zone.EXILE)
        }
        rule("707.10f", "a copy of a creature spell, or of a creature card, has them as a token") {
            val spell = you.casts(knight)
            you.does(spell) { Effects.CopyTargetSpell(it) }
            you.does(you.hasInGraveyard(knight)) { Effects.Pipeline { run(Effects.CastFromCollectionWithoutPayingCost(copyCard(it))) } }
            if (decision != null) choose(*pending<SelectCardsDecision>().options.map(::obj).toTypedArray())
            resolve()
            you.tokens.size shouldBe 2
            shouldBeCopied(*you.tokens.toTypedArray())
        }
    }

    section("Copies of spells") {
        rule("707.10f", "that aren't legendary, sacrificed at the end of your turn") {
            val spell = you.casts(dragon)
            you.resolves(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it, removeLegendary = true, sacrificeTokenAtStep = Step.END, sacrificeTokenOnlyOnControllersTurn = true) }, spell)
            decision shouldBe null
            you.battlefield.count { it.stats == (6 to 6) } shouldBe 2
            advanceTo(Step.END); resolve()
            you.battlefield.count { it.stats == (6 to 6) } shouldBe 1
        }
        rule("707.10", "with the same targets, unless you may choose new ones") {
            val victim = opponent.controls(creature(0, 9))
            val bolt = you.casts(damageSpell(2), victim)
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it, mayChooseNewTargets = false) }, bolt)
            resolveTop()
            decision shouldBe null
            resolve()
            victim.damage shouldBe 4
        }
        rule("707.10c", "for one other creature it could target, or for each player") {
            val (first, second) = List(2) { you.controls(creature(0, 9)) }
            fun copier(effect: Effect) = you.controls(enchantment { triggeredAbility { trigger = Triggers.you.casts(Filter.Instant); this.effect = effect } })
            val mage = copier(Effects.CopyForChosenOtherPossibleTarget(creatures.youControl()))
            you.casts(damageSpell(2), first)
            resolveTop()
            if (decision != null) choose(second)
            resolve()
            (first.damage to second.damage) shouldBe (2 to 2)
            opponent.does(mage) { Effects.Destroy(it) }
            resolve()
            copier(Effects.CopyForEachOtherPossibleTarget(creatures, includePlayers = true))
            you.resolves(damageSpell(2), first)
            choose(second, you, opponent)
            resolve()
            (you.life to opponent.life) shouldBe (18 to 18)
        }
        rule("707.10d", "copies for other cards keep their original target zone") {
            val original = you.hasInGraveyard(creature(2, 3))
            val other = you.hasInGraveyard(creature(3, 2))
            val theirs = opponent.hasInGraveyard(creature(2, 2))
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(Filter.Instant)
                    effect = Effects.CopyForEachOtherPossibleTarget(Filter.Any, includePlayers = true)
                }
            })
            you.resolves(targeting(TargetFilter.CreatureInYourGraveyard) { Effects.ReturnToHandFromGraveyard(it) }, original)
            original.zone shouldBe Zone.HAND
            other.zone shouldBe Zone.HAND
            theirs.zone shouldBe Zone.GRAVEYARD
        }
        fun radiate(includePlayers: Boolean = false) = targeting(TargetFilter.SpellOnStack) {
            Effects.CopyForEachOtherPossibleTarget(creatures, target = it, includePlayers = includePlayers)
        }
        rule("707.10d", "in the order their controller chooses, players and creatures alike") {
            val (aimed, a, b) = List(3) { opponent.controls(creature(0, 9)) }
            val original = you.casts(damageSpell(2), aimed)
            you.casts(radiate(includePlayers = true), original)
            resolveTop()
            val asked = pending<OrderObjectsDecision>()
            asked.playerId shouldBe you.id
            asked.objects shouldContainExactlyInAnyOrder listOf(a.id, b.id, you.id, opponent.id)
            choose(b, opponent, a, you)
            fun hits() = listOf(b.damage, 20 - opponent.life, a.damage, 20 - you.life, aimed.damage)
            state.stack.size shouldBe 5
            for (resolved in 1..5) {
                resolveTop()
                hits() shouldBe List(5) { if (it < resolved) 2 else 0 }
            }
        }
        rule("707.10d", "so that player decides who dies first") {
            val aimed = opponent.controls(creature(0, 30))
            you.casts(radiate(includePlayers = true), you.casts(damageSpell(20), aimed))
            resolveTop()
            choose(opponent, you)
            resolveTop()
            (you.life to opponent.life) shouldBe (20 to 0)
            state.gameOver shouldBe true
        }
        rule("707.10d", "in an order that is only asked for when there are several copies") {
            val aimed = opponent.controls(creature(0, 9))
            for (others in 0..1) {
                repeat(others) { opponent.controls(creature(0, 9)) }
                you.casts(radiate(), you.casts(damageSpell(1), aimed))
                resolveTop()
                decision shouldBe null
                state.stack.size shouldBe 1 + others
                resolve()
            }
        }
        rule("707.10d", "in the order of the player who controls the copies, whoever's effect made them") {
            opponent.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.anyPlayer.casts(Filter.Instant)
                    effect = Effects.CopyForEachOtherPossibleTarget(creatures.youControl(), copier = Player.TriggeringPlayer)
                }
            })
            val (aimed, a, b) = List(3) { you.controls(creature(0, 9)) }
            you.casts(damageSpell(2), aimed)
            resolveTop()
            pending<OrderObjectsDecision>().playerId shouldBe you.id
            choose(a, b)
            resolveTop()
            listOf(a, b, aimed).map { it.damage } shouldBe listOf(2, 0, 0)
        }
        rule("707.10d", "in the chosen order for the copies of an ability") {
            val pinger = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    val t = target(TargetFilter.Creature)
                    effect = Effects.DealDamage(1, t)
                }
            })
            val row = List(3) { opponent.controls(creature(0, 9)) }
            you.activates(pinger, pinger)
            you.casts(instant {
                val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
                effect = Effects.CopyForEachOtherPossibleTarget(creatures.opponentControls(), target = t)
            }, obj(state.stack.last()))
            resolveTop()
            choose(row[1], row[2], row[0])
            for (hit in listOf(listOf(0, 1, 0), listOf(0, 1, 1), listOf(1, 1, 1))) {
                resolveTop()
                row.map { it.damage } shouldBe hit
            }
        }
        rule("707.10d", "in the chosen order, before a copy added by a replacement effect picks its target") {
            you.controls(replacing(ModifyKeywordActionAmount(appliesTo = EventPattern.SpellCopiedEvent(), modifier = 1)))
            val (aimed, a, b) = List(3) { opponent.controls(creature(0, 9)) }
            you.casts(radiate(), you.casts(targeting(TargetFilter.Creature) { Effects.DealDamage(2, it) }, aimed))
            resolveTop()
            choose(b, a)
            chooseTargets(a)
            for (hit in listOf(listOf(2, 0), listOf(2, 2), listOf(4, 2))) {
                resolveTop()
                listOf(a.damage, b.damage) shouldBe hit
            }
            resolve()
            aimed.damage shouldBe 2
        }
        rule("708.2a", "ordered without naming a face-down creature") {
            val (aimed, hidden, seen) = List(3) { opponent.controls(bear) }
            you.does(hidden) { Effects.TurnFaceDown(it) }
            you.casts(radiate(), you.casts(damageSpell(1), aimed))
            resolveTop()
            val shown = pending<OrderObjectsDecision>().cardInfo!!
            shown.getValue(hidden.id).name shouldBe "Face-down creature"
            shown.getValue(hidden.id).imageUri shouldBe null
            shown.getValue(seen.id).name shouldBe bear.name
            choose(hidden, seen)
        }
        rule("707.10d", "only for what is a legal target with the X chosen for the spell") {
            fun sized(filter: Filter) = targeting(TargetFilter(filter), cost = "{X}") { Effects.DealDamage(1, it) }
            val (upToX, exactlyX) = sized(creatures.manaValueAtMostX()) to sized(creatures.manaValueEqualsX())
            for ((spell, x, copies) in listOf(Triple(upToX, 2, 1), Triple(upToX, 1, 0), Triple(exactlyX, 1, 0))) {
                val row = (1..3).map { opponent.controls(creature(0, 9, cost = "{$it}")) }
                val original = you.casts(spell, row[0], x = x)
                you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyForEachOtherPossibleTarget(creatures, target = it) }, original)
                resolveTop()
                state.stack.size shouldBe 1 + copies
                resolve()
                row.map { it.damage } shouldBe listOf(1, copies, 0)
                row.forEach { creature -> you.does(creature) { Effects.Exile(it) } }
            }
        }
        rule("707.10d", "only for what is a legal target with the X paid in life for the spell") {
            val row = (1..3).map { opponent.controls(creature(0, 9, cost = "{$it}")) }
            val original = you.casts(instant(text = { additionalCost(Costs.additional.PayXLife()) }) {
                effect = Effects.DealDamage(1, target(TargetFilter(creatures.manaValueAtMostX())))
            }, row[0]) { copy(additionalCostPayment = AdditionalCostPayment(payXLifeAmount = 2)) }
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyForEachOtherPossibleTarget(creatures, target = it) }, original)
            resolveTop()
            state.stack.size shouldBe 2
            resolve()
            row.map { it.damage } shouldBe listOf(1, 1, 0)
        }
        rule("707.10d", "for nothing bigger than an X of 0") {
            val (small, _) = opponent.controls(creature(0, 9, cost = "{0}")) to opponent.controls(creature(0, 9, cost = "{1}"))
            val original = you.casts(targeting(TargetFilter(creatures.manaValueAtMostX()), cost = "{X}") { Effects.DealDamage(1, it) }, small, x = 0)
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyForEachOtherPossibleTarget(creatures, target = it) }, original)
            resolveTop()
            state.stack shouldBe listOf(original.id)
        }
        rule("707.10d", "only for what is a legal target with the X chosen for the ability") {
            val pinger = you.controls(creature(1, 1, cost = "{9}") {
                activatedAbility {
                    cost = Costs.Mana("{X}")
                    val t = target(TargetFilter(creatures.manaValueAtMostX()))
                    effect = Effects.DealDamage(1, t)
                }
            })
            val row = (1..3).map { opponent.controls(creature(0, 9, cost = "{$it}")) }
            you.activates(pinger, row[0], x = 2, paying = "{X}")
            you.casts(instant {
                val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
                effect = Effects.CopyForEachOtherPossibleTarget(creatures, target = t)
            }, obj(state.stack.last()))
            resolveTop()
            state.stack.size shouldBe 2
            resolve()
            row.map { it.damage } shouldBe listOf(1, 1, 0)
        }
        rule("707.10d", "for a target chosen, not one its caster left out") {
            val strike = instant {
                val first = target(TargetFilter.Creature)
                val second = target(TargetFilter.CreatureOpponentControls, optional = true)
                effect = Effects.DealDamage(1, first) then Effects.DealDamage(4, second)
            }
            val (aimed, theirs) = List(2) { opponent.controls(creature(0, 9)) }
            val yours = you.controls(creature(0, 9))
            // With "up to one target" left out, any creature can be the one target. With both aimed at
            // the same creature, the copies have two targets as well, so each has to suit both.
            for ((targets, hits) in listOf(listOf(aimed) to listOf(1, 1, 1), listOf(aimed, aimed) to listOf(6, 6, 1))) {
                val original = you.casts(strike, *targets.toTypedArray())
                you.casts(radiate(), original)
                resolveTop()
                if (decision != null) choose(theirs, yours)
                state.stack.size shouldBe hits.count { it > 1 || targets.size == 1 }
                resolve()
                listOf(aimed.damage, theirs.damage, yours.damage) shouldBe hits
            }
        }
        rule("707.10d", "for the second target when the first was left out") {
            val strike = instant {
                val first = target(TargetFilter.CreatureOpponentControls, optional = true)
                val second = target(TargetFilter.Creature)
                effect = Effects.DealDamage(4, first) then Effects.DealDamage(1, second)
            }
            val (aimed, yours) = opponent.controls(creature(0, 9)) to you.controls(creature(0, 9))
            you.casts(radiate(), you.casts(strike, aimed) { copy(targetGroupCounts = listOf(0, 1)) })
            resolve()
            (aimed.damage to yours.damage) shouldBe (1 to 1)
        }
        rule("707.10d", "with as many targets as were chosen for the spell") {
            val row = List(2) { opponent.controls(creature(0, 9)) }
            val many = instant {
                targets(TargetFilter.Creature, unlimited = true)
                effect = Effects.ForEachTarget(Effects.DealDamage(1, EffectTarget.ContextTarget(0)))
            }
            val upToTwo = instant {
                targets(TargetFilter.Creature, count = 2, optional = true)
                effect = Effects.ForEachTarget(Effects.DealDamage(1, EffectTarget.ContextTarget(0)))
            }
            for ((spell, hits) in listOf(many to 1, upToTwo to 2)) {
                you.casts(radiate(), you.casts(spell, row[0]))
                resolve()
                row.map { it.damage } shouldBe listOf(hits, hits)
            }
            you.casts(radiate(), you.casts(many))
            resolve()
            row.map { it.damage } shouldBe listOf(2, 2)
        }
        rule("707.10", "with all of a division that had one target, for a spell or an ability") {
            val row = List(2) { opponent.controls(creature(0, 9)) }
            you.casts(radiate(), you.casts(instant {
                target = AnyTarget(count = 3, minCount = 1)
                effect = Effects.DividedDamage(4, maxTargets = 3)
            }, row[0]) { copy(damageDistribution = mapOf(row[0].id to 4)) })
            resolve()
            row.map { it.damage } shouldBe listOf(4, 4)
            val cannon = you.controls(artifact { activatedAbility {
                cost = Costs.Free
                target = AnyTarget(count = 3, minCount = 1)
                effect = Effects.DividedDamage(3, maxTargets = 3)
            } })
            you.activates(cannon, row[0]) { copy(damageDistribution = mapOf(row[0].id to 3)) }
            you.casts(instant {
                val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
                effect = Effects.CopyForEachOtherPossibleTarget(creatures, target = t)
            }, obj(state.stack.last()))
            resolve()
            row.map { it.damage } shouldBe listOf(7, 7)
        }
        rule("707.10c", "with a division's amounts on the new targets, for a triggered or an activated ability") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.gainsLife()
                target = AnyTarget(count = 3, minCount = 1)
                effect = Effects.DividedDamage(3, maxTargets = 3)
            } })
            val cannon = you.controls(artifact { activatedAbility {
                cost = Costs.Free
                target = AnyTarget(count = 3, minCount = 1)
                effect = Effects.DividedDamage(3, maxTargets = 3)
            } })
            for (triggered in listOf(true, false)) {
                val (a, b, c, d) = List(4) { opponent.controls(creature(0, 9)) }
                if (triggered) {
                    you.does(gainLife())
                    chooseTargets(a, b)
                    distribute(a to 1, b to 2)
                } else you.activates(cannon, a, b) { copy(damageDistribution = mapOf(a.id to 1, b.id to 2)) }
                you.casts(instant {
                    val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
                    effect = if (triggered) Effects.CopyTargetTriggeredAbility(t) else Effects.CopyTargetSpellOrAbility(t)
                }, obj(state.stack.last()))
                resolveTop()
                pending<ChooseTargetsDecision>().targetRequirements.single().let { it.minTargets to it.maxTargets } shouldBe (2 to 2)
                chooseTargets(c, d)
                resolve()
                listOf(a, b, c, d).map { it.damage } shouldBe listOf(1, 2, 1, 2)
            }
        }
        rule("707.10c", "with all of a division on its one new target, however the total has changed") {
            val total = DynamicAmounts.landsYouControl()
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.gainsLife()
                targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = total)
                effect = Effects.DividedDamage(dynamicTotal = total)
            } })
            val cannon = you.controls(artifact { activatedAbility {
                cost = Costs.Free
                targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = total)
                effect = Effects.DividedDamage(dynamicTotal = total)
            } })
            val copyTrigger: (EffectTarget) -> Effect = { Effects.CopyTargetTriggeredAbility(it) }
            val copyAnything: (EffectTarget) -> Effect = { Effects.CopyTargetSpellOrAbility(it) }
            for ((triggered, copy) in listOf(true to copyTrigger, true to copyAnything, false to copyAnything)) {
                val mine = List(3) { you.controls(land()) }
                val (first, second) = List(2) { opponent.controls(creature(0, 9)) }
                if (triggered) {
                    you.does(gainLife())
                    chooseTargets(first)
                } else you.activates(cannon, first)
                val more = List(2) { you.controls(land()) }
                you.casts(targeting(TargetFilter.ActivatedOrTriggeredAbilityOnStack, effect = copy), obj(state.stack.last()))
                resolveTop()
                chooseTargets(second)
                resolve()
                (first.damage to second.damage) shouldBe (3 to 3)
                (mine + more).forEach { it.putInto(Zone.GRAVEYARD) }
            }
        }
        rule("707.10c", "with an ability's own targets when there aren't enough others to choose") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.gainsLife()
                targets(TargetFilter.Creature, count = 2)
                effect = Effects.ForEachTarget(Effects.DealDamage(1, EffectTarget.ContextTarget(0)))
            } })
            val (a, b) = List(2) { opponent.controls(creature(0, 9)) }
            you.does(gainLife())
            chooseTargets(a, b)
            val trigger = obj(state.stack.last())
            you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, b)
            resolveTop()
            you.casts(instant { effect = Effects.CopyTargetTriggeredAbility(target(TargetFilter.TriggeredAbilityOnStack)) }, trigger)
            resolveTop()
            decision shouldBe null
            state.stack.size shouldBe 2
            resolve()
            a.damage shouldBe 2
        }
        rule("707.10c", "with two different targets for \"another target\", or its own when only one is left") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.gainsLife()
                val first = target(TargetFilter.Creature)
                val second = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
                effect = Effects.DealDamage(1, first) then Effects.DealDamage(1, second)
            } })
            val (a, b) = List(2) { opponent.controls(creature(0, 9)) }
            fun copyTrigger() {
                you.casts(instant { effect = Effects.CopyTargetTriggeredAbility(target(TargetFilter.TriggeredAbilityOnStack)) }, obj(state.stack.first()))
                resolveTop()
            }
            you.does(gainLife())
            chooseTargetsEach(listOf(a), listOf(b))
            copyTrigger()
            illegal { chooseTargetsEach(listOf(a), listOf(a)) }
            chooseTargetsEach(listOf(b), listOf(a))
            resolve()
            listOf(a, b).map { it.damage } shouldBe listOf(2, 2)

            you.does(gainLife())
            chooseTargetsEach(listOf(a), listOf(b))
            you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, b)
            resolveTop()
            copyTrigger()
            decision shouldBe null
            state.stack.size shouldBe 2
            resolve()
            a.damage shouldBe 4
        }
        rule("707.10c", "with new targets controlled by different players, or its own when there are none", players = 3) {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.gainsLife()
                target = TargetObject(count = 2, filter = TargetFilter.Creature, differentControllers = true)
                effect = Effects.ForEachTarget(Effects.DealDamage(1, EffectTarget.ContextTarget(0)))
            } })
            val (a, b) = List(2) { opponent.controls(creature(0, 9)) }
            val c = seats[2].controls(creature(0, 9))
            fun copyTrigger() {
                you.casts(instant { effect = Effects.CopyTargetTriggeredAbility(target(TargetFilter.TriggeredAbilityOnStack)) }, obj(state.stack.first()))
                resolveTop()
            }
            you.does(gainLife())
            chooseTargets(a, c)
            copyTrigger()
            illegal { chooseTargets(a, b) }
            chooseTargets(b, c)
            resolve()
            listOf(a, b, c).map { it.damage } shouldBe listOf(1, 1, 2)

            you.does(gainLife())
            chooseTargets(a, c)
            you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, c)
            resolveTop()
            copyTrigger()
            decision shouldBe null
            resolve()
            listOf(a, b).map { it.damage } shouldBe listOf(3, 1)
        }
        rule("707.10", "with as many targets as were chosen \"for each opponent\", or its own when there are too few", players = 3) {
            fun copyAbility() {
                you.casts(instant { effect = Effects.CopyTargetSpellOrAbility(target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)) }, obj(state.stack.first()))
                resolveTop()
            }
            for (distribution in OwnerDistribution.entries) {
                val zapper = you.controls(artifact { activatedAbility {
                    cost = Costs.Free
                    target = TargetObject(filter = TargetFilter(creatures.opponentControls()), ownerDistribution = distribution, distributeByController = true)
                    effect = Effects.GainLife(1) then Effects.ForEachTarget(Effects.DealDamage(1, EffectTarget.ContextTarget(0)))
                } })
                fun asked() = pending<ChooseTargetsDecision>().targetRequirements.single().let { it.minTargets to it.maxTargets }
                val life = you.life
                val a = opponent.controls(creature(0, 9))

                // Another opponent has become eligible since: still one target.
                you.activates(zapper, a)
                val b = seats[2].controls(creature(0, 9))
                copyAbility()
                asked() shouldBe (1 to 1)
                illegal { chooseTargets() }
                illegal { chooseTargets(a, b) }
                chooseTargets(b)
                resolve()
                listOf(a, b).map { it.damage } shouldBe listOf(1, 1)
                you.life shouldBe life + 2

                // One of the two opponents has nothing left: both targets are kept, one of them illegal.
                you.activates(zapper, a, b)
                you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, b)
                resolveTop()
                copyAbility()
                decision shouldBe null
                resolve()
                a.damage shouldBe 3
                you.life shouldBe life + 4

                // The only target is gone: the copy keeps it, and doesn't resolve (CR 608.2b).
                you.activates(zapper, a)
                you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, a)
                resolveTop()
                copyAbility()
                decision shouldBe null
                state.stack.size shouldBe 2
                resolve()
                you.life shouldBe life + 4
            }
        }
        rule("707.10c", "with new targets within the total its X allows, or its own when there are none") {
            val source = you.controls(artifact { activatedAbility {
                cost = Costs.Mana("{X}")
                target = TargetObject(count = 2, filter = TargetFilter.Creature, totalAtMost = TotalCap.manaValue(DynamicAmounts.xValue()))
                effect = Effects.ForEachTarget(Effects.DealDamage(1, EffectTarget.ContextTarget(0)))
            } })
            val (a, b) = List(2) { opponent.controls(creature(0, 9, cost = "{2}")) }
            val big = opponent.controls(creature(0, 9, cost = "{4}"))
            fun copyAbility() {
                you.casts(instant { effect = Effects.CopyTargetSpellOrAbility(target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)) }, obj(state.stack.first()))
                resolveTop()
            }
            you.activates(source, a, b, x = 4, paying = "{X}")
            copyAbility()
            pending<ChooseTargetsDecision>().targetRequirements.single().totalCap shouldBe 4
            illegal { chooseTargets(a, big) }
            chooseTargets(b, a)
            resolve()
            listOf(a, b, big).map { it.damage } shouldBe listOf(2, 2, 0)

            you.activates(source, a, b, x = 4, paying = "{X}")
            you.casts(targeting(TargetFilter.Creature) { Effects.Exile(it) }, b)
            resolveTop()
            copyAbility()
            decision shouldBe null
            resolve()
            listOf(a, big).map { it.damage } shouldBe listOf(4, 0)
        }
        rule("707.10c", "with new targets within the total a triggered ability allows") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.you.gainsLife()
                target = TargetObject(count = 2, minCount = 1, filter = TargetFilter.Creature, totalAtMost = TotalCap.manaValue(DynamicAmounts.fixed(4)))
                effect = Effects.ForEachTarget(Effects.DealDamage(1, EffectTarget.ContextTarget(0)))
            } })
            val (a, b) = List(2) { opponent.controls(creature(0, 9, cost = "{2}")) }
            val big = opponent.controls(creature(0, 9, cost = "{4}"))
            you.does(gainLife())
            chooseTargets(a, b)
            you.casts(instant { effect = Effects.CopyTargetTriggeredAbility(target(TargetFilter.TriggeredAbilityOnStack)) }, obj(state.stack.last()))
            resolveTop()
            illegal { chooseTargets(a, big) }
            chooseTargets(a, b)
            resolve()
            listOf(a, b, big).map { it.damage } shouldBe listOf(2, 2, 0)
        }
        rule("700.2g", "with the targets chosen for each mode") {
            val charm = instant { modal(chooseCount = 2) {
                mode("Burn") { val t = target(TargetFilter.CreatureOpponentControls, optional = true); effect = Effects.DealDamage(4, t) }
                mode("Ping") { val t = target(TargetFilter.Creature); effect = Effects.DealDamage(1, t) }
            } }
            val (aimed, yours) = opponent.controls(creature(0, 9)) to you.controls(creature(0, 9))
            val original = you.casts(charm) {
                copy(chosenModes = listOf(0, 1), modeTargetsOrdered = listOf(emptyList(), listOf(chosenTarget(aimed))), targets = listOf(chosenTarget(aimed)))
            }
            you.casts(radiate(), original)
            resolve()
            (aimed.damage to yours.damage) shouldBe (1 to 1)
        }
        rule("707.10d", "only for what is a legal target given what triggered the ability") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.anyPlayer.gainsLife()
                val t = target(TargetFilter(creatures.controlledByTriggeringPlayer()))
                effect = Effects.DealDamage(1, t)
            } })
            val (aimed, theirs) = List(2) { opponent.controls(creature(0, 9)) }
            val yours = you.controls(creature(0, 9))
            opponent.does(gainLife())
            chooseTargets(aimed)
            you.casts(instant {
                val t = target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
                effect = Effects.CopyForEachOtherPossibleTarget(creatures, target = t)
            }, obj(state.stack.last()))
            resolve()
            listOf(aimed.damage, theirs.damage, yours.damage) shouldBe listOf(1, 1, 0)
        }
        rule("603.4", "if it could target another creature, judged with its X") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CouldTargetOther(creatures)))
                    effect = gainLife()
                }
            })
            val (small, _) = opponent.controls(creature(0, 9, cost = "{1}")) to opponent.controls(creature(0, 9, cost = "{3}"))
            val shrink = targeting(TargetFilter(creatures.manaValueAtMostX()), cost = "{X}") { Effects.DealDamage(1, it) }
            for ((x, life) in listOf(2 to 20, 3 to 21)) {
                you.resolves(shrink, small, x = x)
                you.life shouldBe life
            }
        }
        rule("707.10", "offered to the player the chain hit, for a price") {
            fun chain(offerTo: CopyRecipient, cost: PayCost?) = instant {
                val t = target(Targets.Any)
                effect = Effects.ChainCopy(Effects.DealDamage(3, t), t, offerTo, Targets.Any, cost)
            }
            you.casts(chain(CopyRecipient.AFFECTED_PLAYER, Costs.pay.Mana("{R}")), opponent)
            opponent.addMana("{R}")
            resolveTop()
            yes()
            choose(you)
            resolve()
            (you.life to opponent.life) shouldBe (17 to 17)
        }
        rule("707.10", "offered to the target player") {
            val chain = instant { val t = target(Targets.Player); effect = Effects.ChainCopy(Effects.LoseLife(3, t), t, CopyRecipient.TARGET_PLAYER, Targets.Player) }
            you.casts(chain, opponent)
            resolveTop()
            yes()
            choose(you)
            resolveTop()
            no()
            (you.life to opponent.life) shouldBe (17 to 17)
        }
    }

    section("Tokens") {
        rule("111.4", "legendary, artifact and enchantment creatures") {
            for ((legendary, artifact, enchantment) in listOf(Triple(true, true, false), Triple(false, false, true))) {
                you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Golem"), legendary = legendary, artifactToken = artifact, enchantmentToken = enchantment))
            }
            listOf(Filter.Creature.legendary(), Filter.Artifact, Filter.Enchantment).map { matching(it).size } shouldBe listOf(1, 1, 1)
        }
        rule("111.10a", "tapped Treasures") {
            you.does(Effects.CreateTreasure(2, tapped = true))
            you.tokens.map { it.isTapped } shouldBe listOf(true, true)
        }
        rule("614.1a", "one more for each of a kind") {
            you.controls(replacing(CreateAdditionalToken("Food", scale = AdditionalTokenScale.PER_MATCHING_TOKEN, appliesTo = EventPattern.TokenCreationEvent(tokenFilter = Filter.Artifact.withSubtype("Treasure")))))
            you.does(Effects.CreateTreasure(2))
            you.tokens.size shouldBe 4
        }
        rule("111.4", "a land creature, which taps for mana if its land type says so") {
            you.does(Effects.CreateToken(1, 1, colors = setOf(Color.GREEN), creatureTypes = setOf("Forest", "Dryad"), landToken = true))
            val dryad = you.tokens.single()
            matching(Filter.Creature and Filter.Land) shouldBe setOf(dryad)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            you.activates(dryad)
            you.pool.green shouldBe 1
        }
    }

    section("Copies, plus an additional token") {
        fun food(each: Boolean = false, tokenFilter: Filter? = null, inheritTapped: Boolean = false) = CreateAdditionalToken(
            "Food", scale = if (each) AdditionalTokenScale.PER_MATCHING_TOKEN else AdditionalTokenScale.PER_EVENT,
            appliesTo = EventPattern.TokenCreationEvent(tokenFilter = tokenFilter), inheritTapped = inheritTapped,
        )
        fun Seat.made(name: String) = tokens.count { it.name == name }
        val ofEach = Effects.ForEachInGroup(Group(creatures)) {
            Effects.CreateTokenCopyOfTarget(it, controller = EffectTarget.PlayerRef(Player.ControllerOfIterationEntity))
        }
        /** Enters with a choice, so each copy asks before the next one is made. */
        val chooser = creature(3, 3) { replacementEffect(EntersWithChoice(ChoiceType.COLOR)) }

        rule("614.1a", "a copy of a permanent, of itself, of the equipped creature, of one you choose") {
            you.controls(replacing(food()))
            val it = you.controls(free(Effects.CreateTokenCopyOfSelf()))
            you.does(it) { t -> Effects.CreateTokenCopyOfTarget(t) }
            you.made("Food") shouldBe 1
            you.activates(it)
            resolve()
            you.made("Food") shouldBe 2
            val sword = you.controls(equipment { activatedAbility { cost = Costs.Free; effect = Effects.CreateTokenCopyOfTarget(EffectTarget.EquippedCreature) } })
            you.does(sword, it) { e, c -> Effects.AttachTargetEquipmentToCreature(e, c) }
            you.activates(sword, index = 1)
            resolve()
            you.made("Food") shouldBe 3
            you.does(Effects.CreateTokenCopyOfChosenPermanent(Filter.Enchantment))
            you.made("Food") shouldBe 4
            you.tokens.size shouldBe 8
        }
        rule("614.1a", "even if the copy ends up in exile instead") {
            you.controls(replacing(food()))
            you.controls(replacing(RedirectZoneChange(newDestination = Zone.EXILE, appliesTo = EventPattern.ZoneChangeEvent(filter = creatures.notCast(), to = Zone.BATTLEFIELD))))
            you.does(opponent.controls(bear)) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.map { it.name } shouldBe listOf("Food")
        }
        rule("614.5", "once for all the copies of one instruction, or as many as there are") {
            for ((each, foods) in listOf(false to 1, true to 3)) {
                val rider = you.controls(replacing(food(each)))
                val before = you.made("Food")
                you.does(opponent.controls(bear)) { Effects.CreateTokenCopyOfTarget(it, count = 3) }
                you.made("Food") shouldBe before + foods
                you.does(rider) { Effects.Exile(it) }
            }
        }
        rule("701.7b", "only if a copy is what it asks for") {
            you.controls(replacing(food(tokenFilter = Filter.Artifact)))
            you.does(opponent.controls(bear)) { Effects.CreateTokenCopyOfTarget(it) }
            you.made("Food") shouldBe 0
            you.does(opponent.controls(artifact())) { Effects.CreateTokenCopyOfTarget(it) }
            you.made("Food") shouldBe 1
        }
        rule("614.5", "once for each player who made some, when each of several creatures is copied") {
            repeat(2) { you.controls(bear) }
            repeat(3) { opponent.controls(bear) }
            you.controls(replacing(food()))
            opponent.controls(replacing(food(each = true)))
            you.does(ofEach)
            seats.map { it.made("Food") } shouldBe listOf(1, 3)
            seats.map { it.tokens.size } shouldBe listOf(3, 6)
        }
        rule("614.5", "once when a Treasure is made for each of several creatures") {
            repeat(3) { you.controls(bear) }
            you.controls(replacing(food()))
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateTreasure(1) })
            you.tokens.size shouldBe 4
        }
        rule("614.4", "not from one that is itself among the copies") {
            you.controls(bear)
            val rider = opponent.controls(creature(1, 1) { replacementEffect(food()) })
            you.does(rider) { Effects.CreateTokenCopyOfTarget(it) }
            you.made("Food") shouldBe 0
            you.does(Effects.ForEachInGroup(Group(creatures.opponentControls())) { Effects.CreateTokenCopyOfTarget(it, count = 2) })
            // The first copy was there by then, the two made now were not.
            you.made("Food") shouldBe 1
        }
        rule("614.12a", "once, after a choice each copy asks for") {
            you.controls(replacing(food(each = true)))
            you.does(opponent.controls(chooser)) { Effects.CreateTokenCopyOfTarget(it, count = 2) }
            repeat(2) {
                you.made("Food") shouldBe 0
                chooseColor(Color.RED)
            }
            you.tokens.size shouldBe 4
        }
        rule("614.12a", "once for a loop interrupted by a choice, and not from a copy it made before it") {
            you.controls(replacing(food()))
            opponent.controls(creature(3, 3) {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                replacementEffect(food())
            })
            opponent.controls(bear)
            you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.CreateTokenCopyOfTarget(it) })
            chooseColor(Color.RED)
            resolve()
            you.made("Food") shouldBe 1
            you.tokens.size shouldBe 3
        }
        rule("614.4", "still from one the copy devours") {
            you.controls(creature(1, 1) { replacementEffect(food()) })
            you.does(opponent.controls(creature(1, 1) { replacementEffect(EntersWithDevour(1)) })) { Effects.CreateTokenCopyOfTarget(it) }
            choose(you.battlefield.single { it.isCreature })
            you.made("Food") shouldBe 1
            you.tokens.size shouldBe 2
        }
        rule("614.5", "once beside copies another effect makes instead, taken or declined") {
            you.controls(replacing(food()))
            you.resolves(aura { replacementEffect(ReplaceTokenCreationWithCopy(optional = true)) }, you.controls(creature(7, 7)))
            for (accept in listOf(true, false)) {
                val before = you.tokens.size
                you.does(opponent.controls(bear)) { Effects.CreateTokenCopyOfTarget(it, count = 2) }
                if (accept) yes() else no()
                you.tokens.size shouldBe before + 3
                advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
                advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            }
            you.tokens.map { it.power }.count { it == 7 } shouldBe 2
        }
        rule("614.5", "once beside the tokens made instead of copies") {
            you.controls(replacing(food()))
            you.controls(replacing(ReplaceTokenCreationWithToken(listOf(Effects.CreateToken(5, 5, creatureTypes = setOf("Dragon"))), appliesTo = EventPattern.TokenCreationEvent(tokenFilter = creatures))))
            you.does(opponent.controls(bear)) { Effects.CreateTokenCopyOfTarget(it, count = 2) }
            you.made("Food") shouldBe 1
            you.tokens.size shouldBe 3
        }
        rule("614.5", "for the player the tokens go to, not the one they would have gone to") {
            seats.forEach { it.controls(replacing(food())) }
            you.controls(replacing(RedirectEntryController()))
            opponent.does(you.controls(bear)) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.map { it.name == "Food" } shouldBe listOf(false, true)
            opponent.tokens shouldBe emptyList()
        }
        rule("614.1a", "which isn't one of those tokens: no counter for it, and it isn't sacrificed") {
            you.controls(replacing(food()))
            you.does(opponent.controls(bear)) {
                Effects.CreateTokenCopyOfTarget(it, sacrificeAtStep = Step.END) then
                    Effects.AddCountersToCollection(CREATED_TOKENS, CounterType.PLUS_ONE_PLUS_ONE, 1)
            }
            you.tokens.map { it.counters() } shouldBe listOf(1, 0)
            advanceTo(Step.END, whose = you)
            resolve()
            you.tokens.map { it.name } shouldBe listOf("Food")
        }
        rule("614.1a", "nor when making those tokens took an answer") {
            you.controls(replacing(food()))
            you.controls(replacing(ReplaceTokenCreationWithToken(listOf(Effects.CreateToken(5, 5, creatureTypes = setOf("Dragon"))), optional = true)))
            you.does(Effects.CreateTreasure(2) then Effects.AddCountersToCollection(CREATED_TOKENS, CounterType.PLUS_ONE_PLUS_ONE, 1))
            chooseOption(0)
            you.tokens.map { it.counters() } shouldBe listOf(1, 1, 0)
        }
        rule("614.1a", "tapped if the copies are created tapped, not if something taps them as they enter") {
            you.controls(replacing(food(inheritTapped = true)))
            for (tapped in listOf(true, false)) you.does(opponent.controls(bear)) { Effects.CreateTokenCopyOfTarget(it, tapped = tapped) }
            you.controls(replacing(PermanentsEnterTapped(EventPattern.ZoneChangeEvent(filter = creatures, to = Zone.BATTLEFIELD))))
            you.does(opponent.controls(bear)) { Effects.CreateTokenCopyOfTarget(it) }
            you.tokens.map { it.isTapped } shouldBe listOf(true, true, false, false, true, false)
        }
        rule("603.6a", "which the copies see enter with them") {
            you.controls(replacing(food()))
            you.does(opponent.controls(creature(1, 1) {
                triggeredAbility { trigger = Triggers.a(Filter.Artifact).enters(); effect = gainLife() }
            })) { Effects.CreateTokenCopyOfTarget(it) }
            resolve()
            seats.map { it.life } shouldBe listOf(21, 21)
        }
    }
})
