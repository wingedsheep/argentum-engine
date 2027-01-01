package com.wingedsheep.rules.statics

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

/** The small print on static permissions and prohibitions: only on your turn, only once, only these abilities, in any zone. */
class PermissionLimitsTest : RulesTest({
    val creatures = Filter.Creature
    val bear = creature(2, 2, cost = "{2}")
    val free: CastSpell.() -> CastSpell = { copy(useWithoutPayingManaCost = true) }
    val flash = creature(1, 1, Keyword.FLASH, cost = "{1}")

    fun Game.onTheirTurn() { advanceTo(Step.PRECOMBAT_MAIN, whose = opponent); givePriorityTo(you) }

    section("Casting from a graveyard") {
        fact("only on your own turn") {
            you.controls(static(MayCastFromGraveyard(creatures, duringYourTurnOnly = true)))
            val (one, two) = List(2) { you.hasInGraveyard(flash) }
            you.resolves(one, paying = "{1}")
            onTheirTurn()
            illegal { you.casts(two, paying = "{1}") }
        }
        fact("any graveyard, and lands too") {
            you.controls(static(MayCastFromGraveyard(anything, fromAnyGraveyard = true)))
            you.casts(opponent.hasInGraveyard(bear), paying = "{2}")
            resolve()
            val soil = you.hasInGraveyard(land())
            illegal { you.plays(soil) }
            you.controls(static(MayCastFromGraveyard(anything, playsLands = true)))
            you.plays(soil)
        }
        fact("lands from any graveyard") {
            val theirs = opponent.hasInGraveyard(land())
            you.controls(static(MayCastFromGraveyard(anything, playsLands = true, fromAnyGraveyard = true)))
            you.plays(theirs)
            (theirs.onBattlefield to theirs.controller) shouldBe (true to you)
        }
        fact("exiled afterwards, or whenever it leaves the stack") {
            for ((exile, zones) in listOf(CastThisWayExile.INSTEAD_OF_GRAVEYARD to listOf(Zone.EXILE, Zone.HAND), CastThisWayExile.ON_ANY_STACK_EXIT to listOf(Zone.EXILE, Zone.EXILE))) {
                val spells = List(2) {
                    you.hasInGraveyard(instant(text = { staticAbility { ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD), exileCastThisWay = exile) } }) { effect = gainLife() })
                }
                you.resolves(spells[0])
                you.casts(spells[1])
                you.resolves(targeting(TargetFilter.SpellOnStack) { Effects.ReturnToHand(it) }, spells[1])
                spells.map { it.zone } shouldBe zones
            }
        }
        rule("702.34a", "flashback, on your turn only") {
            you.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, Filter.Instant, duringYourTurnOnly = true)))
            val (one, two) = List(2) { you.hasInGraveyard(instant("{1}") { effect = gainLife() }) }
            you.resolves(one, paying = "{1}", with = via(AlternativeCostType.FLASHBACK))
            onTheirTurn()
            illegal { you.casts(two, paying = "{1}", with = via(AlternativeCostType.FLASHBACK)) }
        }
        fact("for mana of any color, entering tapped, and exiled if it leaves the battlefield") {
            you.controls(static(MayCastFromGraveyard(creatures, withAnyManaColor = true, entersTapped = true, exileOnLeave = true)))
            val elf = creature(1, 1, cost = "{G}")
            val (risen, ordinary) = you.resolves(you.hasInGraveyard(elf), paying = "{R}") to you.resolves(elf, paying = "{G}")
            listOf(risen, ordinary).map { it.isTapped } shouldBe listOf(true, false)
            for (it in listOf(risen, ordinary)) you.does(it) { t -> Effects.Destroy(t) }
            listOf(risen, ordinary).map { it.zone } shouldBe listOf(Zone.EXILE, Zone.GRAVEYARD)
        }
        fact("a land or a spell each turn, or one of each") {
            you.controls(static(GrantAdditionalLandDrop()))
            for (each in listOf(false, true)) {
                val granter = you.controls(static(MayCastFromGraveyard(anything, oncePerTurn = true, playsLands = true, separateLandAllowance = each)))
                you.plays(you.hasInGraveyard(land()))
                val (one, two) = List(2) { you.hasInGraveyard(bear) }
                if (each) you.resolves(one, paying = "{2}")
                illegal { you.casts(two, paying = "{2}") }
                you.does(granter) { Effects.Destroy(it) }
            }
        }
        rule("601.3", "Insects cast and lands played, but not cast, and no other spells") {
            you.controls(enchantment {
                staticAbility { ability = MayPlayLandsFromGraveyard }
                staticAbility { ability = MayCastFromGraveyard(filter = Filter.Nonland.withSubtype("Insect")) }
            })
            val (beetle, beast, forest) = listOf(creature(1, 1, type = "Creature — Insect"), creature(1, 1, type = "Creature — Beast"), land()).map { you.hasInGraveyard(it) }
            illegal { you.casts(beast) }
            illegal { you.casts(forest) }
            you.plays(forest)
            you.resolves(beetle)
            listOf(beetle, beast, forest).map { it.onBattlefield } shouldBe listOf(true, false, true)
        }
    }

    section("Casting for nothing") {
        fun Section.nothing(words: String, ability: StaticAbility, vararg castable: Boolean, between: Game.() -> Unit = {}) = fact(words) {
            you.controls(static(ability))
            castable.mapIndexed { i, _ ->
                if (i > 0) between()
                val spell = you.holds(flash)
                you.legalActions.any { (it as? CastSpell)?.cardId == spell.id && it.useWithoutPayingManaCost }.also { can -> if (can) you.resolves(spell, paying = "", with = free) }
            } shouldBe castable.toList()
        }
        nothing("every spell", MayCastWithoutPayingManaCost(controllerOnly = true), true, true)
        nothing("the first spell each turn", MayCastWithoutPayingManaCost(firstSpellOfTurnOnly = true), true, false)
        nothing("on your turn", MayCastWithoutPayingManaCost(controllerOnly = true, duringYourTurnOnly = true), true, false) { onTheirTurn() }
        fact("the first spell each turn, and one more once each turn") {
            you.controls(static(MayCastWithoutPayingManaCost(firstSpellOfTurnOnly = true)))
            you.controls(static(MayCastWithoutPayingManaCost(oncePerTurn = true)))
            repeat(2) { you.resolves(flash, paying = "", with = free) }
            illegal { you.casts(flash, paying = "", with = free) }
        }
        fact("for every player") {
            opponent.controls(static(MayCastWithoutPayingManaCost()))
            you.casts(bear, paying = "", with = free)
        }
        fact("a granted cost, for every player") {
            opponent.controls(static(GrantAlternativeCastingCost("{0}", spellFilter = Filter.Creature.manaValueAtMost(2), controllerOnly = false)))
            illegal { you.casts(creature(1, 1, cost = "{3}"), paying = "", with = via(AlternativeCostType.GRANTED)) }
            you.casts(bear, paying = "", with = via(AlternativeCostType.GRANTED))
        }
        fact("a granted cost, at any time") {
            you.controls(static(GrantAlternativeCastingCost("{0}", spellFilter = creatures, asThoughFlash = true)))
            onTheirTurn()
            val card = you.holds(bear)
            illegal { you.casts(card, paying = "{2}") }
            you.casts(card, paying = "", with = via(AlternativeCostType.GRANTED))
        }
        fact("a granted cost, once each turn") {
            you.controls(static(GrantAlternativeCastingCost("{0}", spellFilter = creatures, oncePerTurn = true)))
            you.resolves(flash, paying = "", with = via(AlternativeCostType.GRANTED))
            illegal { you.casts(flash, paying = "", with = via(AlternativeCostType.GRANTED)) }
            onTheirTurn()
            you.casts(flash, paying = "", with = via(AlternativeCostType.GRANTED))
        }
        fact("a granted cost, on your turn") {
            you.controls(static(GrantAlternativeCastingCost("{0}", spellFilter = creatures, duringYourTurnOnly = true)))
            repeat(2) { you.resolves(flash, paying = "", with = via(AlternativeCostType.GRANTED)) }
            onTheirTurn()
            illegal { you.casts(flash, paying = "", with = via(AlternativeCostType.GRANTED)) }
        }
        rule("702.74a", "a granted cost that is an evoke cost, from your hand only") {
            you.controls(static(GrantAlternativeCastingCost("{0}", spellFilter = creatures, asEvokeFromHand = true)))
            you.controls(static(MayCastFromGraveyard(creatures)))
            val buried = you.hasInGraveyard(bear)
            illegal { you.casts(buried, paying = "", with = via(AlternativeCostType.GRANTED)) }
            val evoked = you.casts(bear, paying = "", with = via(AlternativeCostType.GRANTED))
            resolveTop()
            evoked.onBattlefield shouldBe true
            resolve()
            evoked.zone shouldBe Zone.GRAVEYARD
        }
    }

    section("Casting from exile") {
        /** You control a permanent with [ability] that exiled [cards] with itself. */
        fun Game.vault(ability: StaticAbility, vararg cards: Obj): Obj {
            val vault = you.controls(artifact {
                staticAbility { this.ability = ability }
                activatedAbility { cost = Costs.Free; val card = target(TargetFilter.CardInGraveyard); effect = Effects.ExileLinkedToSource(card) }
            })
            cards.forEach { you.activates(vault, it); resolve() }
            return vault
        }
        fact("with it, for nothing, on your turn") {
            val (one, two) = List(2) { you.hasInGraveyard(flash) }
            vault(GrantMayCastFromLinkedExile(withoutPayingManaCost = true, duringYourTurnOnly = true), one, two)
            you.resolves(one, paying = "")
            onTheirTurn()
            illegal { you.casts(two, paying = "") }
        }
        fact("with it, once a turn") {
            val (one, two) = List(2) { you.hasInGraveyard(flash) }
            vault(GrantMayCastFromLinkedExile(oncePerTurn = true), one, two)
            you.resolves(one, paying = "{1}")
            illegal { you.casts(two, paying = "{1}") }
        }
        fact("with it, this turn") {
            val card = you.hasInGraveyard(flash)
            vault(GrantMayCastFromLinkedExile(exiledThisTurnOnly = true), card)
            you.legalActions.any { (it as? CastSpell)?.cardId == card.id } shouldBe false
            you.addMana("{1}")
            you.legalActions.any { (it as? CastSpell)?.cardId == card.id } shouldBe true
            onTheirTurn()
            illegal { you.casts(card, paying = "{1}") }
        }
        fact("with it, if you own it") {
            val (mine, theirs) = you.hasInGraveyard(bear) to opponent.hasInGraveyard(bear)
            vault(GrantMayCastFromLinkedExile(ownedByYou = true), mine, theirs)
            illegal { you.casts(theirs, paying = "{2}") }
            you.casts(mine, paying = "{2}")
        }
        fact("with it, for mana of any type") {
            val card = you.hasInGraveyard(creature(1, 1, cost = "{G}"))
            vault(GrantMayCastFromLinkedExile(withAnyManaType = true), card)
            you.casts(card, paying = "{C}")
        }
        fact("or elsewhere, once a turn, for mana of any color or type") {
            you.controls(static(MayPlayCardsFromExile(creatures, oncePerTurn = true, withAnyManaColor = true)))
            val (green, blue) = you.hasInExile(creature(1, 1, cost = "{G}")) to you.hasInExile(creature(1, 1, cost = "{U}"))
            you.resolves(green, paying = "{R}")
            illegal { you.casts(blue, paying = "{U}") }
            you.controls(static(MayPlayCardsFromExile(creatures, withAnyManaType = true)))
            you.casts(blue, paying = "{C}")
        }
        fact("or an opponent's library, for mana of any color") {
            val top = opponent.hasOnTopOfLibrary(creature(1, 1, cost = "{G}"))
            you.does(opponent) { Effects.GrantStaticAbility(PlayFromTopWithAlternativeCost(libraryOwner = it, withoutPayingManaCost = false, withAnyManaColor = true), EffectTarget.Controller) }
            illegal { you.casts(top, paying = "") }
            you.casts(top, paying = "{R}")
        }
        fact("with it, by each player on their own turn, for mana of any color") {
            val (mine, theirs) = List(2) { you.hasInGraveyard(creature(1, 1, Keyword.FLASH, cost = "{G}")) }
            vault(GrantMayCastFromLinkedExile(eachActivePlayer = true, withAnyManaColor = true), mine, theirs)
            you.resolves(mine, paying = "{R}")
            givePriorityTo(opponent)
            illegal { opponent.casts(theirs, paying = "{R}") }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            opponent.casts(theirs, paying = "{R}")
        }
    }

    section("Abilities that can't be activated") {
        /** Which kinds of ability you can still activate with [lock] out. */
        fun Section.locks(words: String, lock: StaticAbility, vararg open: String) = rule("602.5", words) {
            val abilities = mapOf(
                "mana" to you.controls(artifact { activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddColorlessMana(1) } }),
                "loyalty" to you.controls(planeswalker(3) { loyaltyAbility(0) { effect = gainLife() } }),
                "tap" to you.controls(artifact { activatedAbility { cost = Costs.Tap; effect = gainLife() } }),
                "free" to you.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }),
                "graveyard" to you.hasInGraveyard(artifact { activatedAbility { cost = Costs.Free; activateFromZone = Zone.GRAVEYARD; effect = gainLife() } }),
            )
            opponent.controls(static(lock))
            abilities.filterValues { source -> you.legalActions.any { it is ActivateAbility && it.sourceId == source.id } }.keys shouldBe open.toSet()
        }
        locks("unless they're mana abilities", PreventActivatedAbilities(anything, ActivatedAbilityScope.NON_MANA), "mana", "graveyard")
        locks("in any zone", PreventActivatedAbilities(anything, ActivatedAbilityScope.NON_MANA, anyZone = true), "mana")
        locks("with a tap symbol in the cost", PreventActivatedAbilities(anything, tapSymbolOnly = true), "mana", "loyalty", "free", "graveyard")
        locks("if they're loyalty abilities", PlayersCantActivateAbilities(abilities = ActivatedAbilityScope.LOYALTY), "mana", "tap", "free", "graveyard")
        locks("unless they're mana or loyalty abilities, in any zone", PlayersCantActivateAbilities(abilities = ActivatedAbilityScope.NON_MANA_NON_LOYALTY, anyZone = true), "mana", "loyalty")
        rule("101.2", "or spells cast, except on the player's own turn") {
            val rock = { artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } } }
            val (mine, theirs) = you.controls(rock()) to opponent.controls(rock())
            you.controls(static(PlayersCantActivateAbilities(Player.Each, condition = Conditions.IsNotYourTurn, conditionFromActivator = true)))
            you.controls(static(PlayersCantCastSpells(Player.Each, condition = Conditions.IsNotYourTurn, conditionFromCaster = true)))
            you.casts(spell(gainLife()))
            you.activates(mine)
            illegal { opponent.activates(theirs) }
            illegal { opponent.casts(spell(gainLife())) }
        }
        fact("a sacrifice ignores one source's land and spell restrictions until cleanup") {
            val ahead = Conditions.PlayerHasMost(
                Player.You, DynamicAmounts.battlefield(Player.You, Filter.Permanent).count(), includeTies = false
            )
            val lock = opponent.controls(artifact {
                staticAbility { ability = PlayersCantPlayLands(
                    condition = ahead, conditionFromCaster = true, maySacrificeToIgnore = true
                ) }
                staticAbility { ability = PlayersCantCastSpells(
                    Player.Each, Filter.Creature, condition = ahead, conditionFromCaster = true
                ) }
            })
            val payment = you.controls(artifact())
            val forest = you.holds(land())
            val cub = you.holds(creature(2, 2))
            legal { you.plays(forest) }
            illegal { you.takes { IgnoreStaticEffect(it, lock.id, sacrificeId = payment.id) } }
            repeat(2) { you.controls(artifact()) }
            illegal { you.plays(forest) }
            illegal { you.casts(cub) }
            you.legalActions.count { it is IgnoreStaticEffect } shouldBe 1
            you.takes { IgnoreStaticEffect(it, lock.id, sacrificeId = payment.id) }
            (payment.zone to stackSize) shouldBe (Zone.GRAVEYARD to 0)
            you.legalActions.count { it is IgnoreStaticEffect } shouldBe 0
            legal { you.plays(forest) }
            legal { you.casts(cub) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            illegal { you.plays(forest) }
            illegal { you.casts(cub) }
        }
        rule("305.2", "or lands played, by a player with more of them") {
            opponent.controls(static(PlayersCantPlayLands(Player.EachOpponent, condition = Conditions.YouControlAtLeast(1, Filter.Land), conditionFromCaster = true)))
            opponent.controls(land())
            you.plays(you.holds(land()))
            you.controls(static(GrantAdditionalLandDrop()))
            illegal { you.plays(you.holds(land())) }
        }
        rule("101.2", "by paying life, unless they're mana abilities") {
            opponent.controls(static(PlayersCantPayLifeForCosts(excludeManaAbilities = true)))
            val (filter, drain) = listOf(true, false).map { mana ->
                you.controls(artifact { activatedAbility { cost = Costs.PayLife(1); manaAbility = mana; effect = if (mana) Effects.AddColorlessMana(1) else gainLife() } })
            }
            you.activates(filter)
            illegal { you.activates(drain) }
        }
        rule("101.2", "by sacrificing creatures, though effects still can") {
            opponent.controls(static(CantBeSacrificed(Group(creatures), CantBeSacrificed.Scope.CASTING_AND_ACTIVATION_COSTS)))
            val pawn = you.controls(bear)
            val altar = you.controls(artifact { activatedAbility { cost = Costs.Sacrifice(creatures); effect = gainLife() } })
            illegal { you.activates(altar) { copy(costPayment = costs(sacrificing = listOf(pawn))) } }
            you.does(Effects.SacrificeOwn(creatures))
            pawn.zone shouldBe Zone.GRAVEYARD
        }
        rule("116.2d", "an Aura's hold on a creature, unless its controller sacrifices a permanent") {
            val cursed = opponent.controls(creature(2, 2) { activatedAbility { cost = Costs.Free; effect = gainLife() } })
            val rock = opponent.controls(artifact())
            val curse = you.resolves(aura {
                staticAbility { ability = CantAttack(Group.attachedCreature()) }
                staticAbility { ability = PreventActivatedAbilities(Filter.Permanent.attachedToBySource(), maySacrificeToIgnore = true) }
            }, cursed)
            illegal { opponent.activates(cursed) }
            val mine = you.controls(artifact())
            illegal { you.takes { IgnoreStaticEffect(it, curse.id, sacrificeId = mine.id) } }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            illegal { attack(cursed) }
            illegal { opponent.takes { IgnoreStaticEffect(it, curse.id, sacrificeId = mine.id) } }
            opponent.legalActions.count { it is IgnoreStaticEffect } shouldBe 1
            opponent.takes { IgnoreStaticEffect(it, curse.id, sacrificeId = rock.id) }
            (rock.zone to stackSize) shouldBe (Zone.GRAVEYARD to 0)
            opponent.activates(cursed)
            resolve()
            attack(cursed)
            advanceTo(Step.UPKEEP, whose = you)
            illegal { opponent.activates(cursed) }
        }
        fun bindingAura(count: Int) = aura {
            staticAbility { ability = CantAttack(Group.attachedCreature()) }
            staticAbility { ability = CantBlock(Group.attachedCreature()) }
            staticAbility {
                ability = PreventActivatedAbilities(Filter.Permanent.attachedToBySource(), exileFromGraveyardToIgnore = count)
            }
        }

        fact("only the host's controller can exile the exact number of distinct cards from their own graveyard") {
            val bound = opponent.controls(creature(2, 2) {
                activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }
            })
            val aura = you.resolves(bindingAura(3), bound)
            val mine = List(3) { you.hasInGraveyard(land()) }
            illegal { you.takes { IgnoreStaticEffect(it, aura.id, exiledCards = mine.map(Obj::id)) } }
            illegal { opponent.activates(bound) }
            val two = List(2) { opponent.hasInGraveyard(land()) }
            you.casts(spell(gainLife()))
            givePriorityTo(opponent)
            fun offers() = opponent.legalActions.filterIsInstance<IgnoreStaticEffect>()
            fun pay(cards: List<Obj>) = opponent.takes { IgnoreStaticEffect(it, aura.id, exiledCards = cards.map(Obj::id)) }
            offers() shouldBe emptyList()
            val cards = two + List(4) { opponent.hasInGraveyard(land()) }
            val offer = offers().single()
            offer.exiledCards.size shouldBe 3
            illegal { pay(emptyList()) }
            illegal { pay(two) }
            illegal { pay(cards.take(4)) }
            illegal { pay(two + two.first()) }
            illegal { pay(two + mine.first()) }
            illegal { pay(two + opponent.holds(land())) }
            illegal { opponent.takes { offer.copy(sacrificeId = bound.id) } }
            val chosen = cards.takeLast(3)
            pay(chosen)
            opponent.exile.toSet() shouldBe chosen.toSet()
            (stackSize to state.priorityPlayerId) shouldBe (1 to opponent.id)
            offers() shouldBe emptyList()
            illegal { pay(cards.take(3)) }
            opponent.activates(bound)
            opponent.pool.green shouldBe 1
            resolve()
            advanceTo(Step.UPKEEP, whose = opponent)
            illegal { opponent.activates(bound) }
        }
        fact("paying to ignore an Aura frees an ability for the payer alone even if any player may activate it") {
            val bound = opponent.controls(creature(2, 2) {
                activatedAbility {
                    cost = Costs.Free
                    restrictions = listOf(ActivationRestriction.AnyPlayerMay)
                    effect = gainLife()
                }
            })
            legal { you.activates(bound) }
            val aura = you.resolves(bindingAura(1), bound)
            val card = opponent.hasInGraveyard(land())
            opponent.takes { IgnoreStaticEffect(it, aura.id, exiledCards = listOf(card.id)) }
            opponent.activates(bound)
            givePriorityTo(you)
            you.legalActions.none { it is ActivateAbility && it.sourceId == bound.id } shouldBe true
            illegal { you.activates(bound) }
            resolve()
            opponent.life shouldBe 21
        }
        fact("ignoring one Aura can free a blocker, but does not lift a second Aura or last into the next turn") {
            val attacker = you.controls(creature(1, 1))
            val blocker = opponent.controls(creature(2, 3))
            val first = you.resolves(bindingAura(1), blocker)
            val second = you.resolves(bindingAura(1), blocker)
            val cards = List(2) { opponent.hasInGraveyard(land()) }
            attack(attacker)
            opponent.takes { IgnoreStaticEffect(it, first.id, exiledCards = listOf(cards.first().id)) }
            illegal { block(blocker to attacker) }
            opponent.takes { IgnoreStaticEffect(it, second.id, exiledCards = listOf(cards.last().id)) }
            block(blocker to attacker)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            illegal { attack(blocker) }
            repeat(2) { opponent.hasInGraveyard(land()) }
            repeat(2) { opponent.takes { opponent.legalActions.filterIsInstance<IgnoreStaticEffect>().first() } }
            attack(blocker)
        }
        rule("101.2", "libraries searched by their owner's own effects") {
            you.controls(static(PlayersCantSearchLibraries(Player.EachOpponent, LibrarySearchProhibition.OWN_LIBRARY_BY_OWN_EFFECTS)))
            val search = Patterns.Library.searchLibrary(creatures)
            opponent.hasOnTopOfLibrary(bear)
            opponent.does(search)
            decision shouldBe null
            opponent.hand.size shouldBe 0
        }
        rule("605.1a", "abilities with {T}, for mana too, on the enchanted creature alone") {
            val elf = creature(1, 1) { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) } }
            val (bound, free) = you.controls(elf) to you.controls(elf)
            you.resolves(aura { staticAbility { ability = PreventActivatedAbilities(filter = Filter.Permanent.attachedToBySource(), tapSymbolOnly = true) } }, bound)
            illegal { you.activates(bound) }
            you.activates(free)
        }
    }

    section("Activation costs") {
        fun manaRock() = artifact { activatedAbility { cost = Costs.Mana("{1}"); manaAbility = true; effect = Effects.AddColorlessMana(2) } }
        fun rock(cost: String) = artifact { activatedAbility { this.cost = Costs.Mana(cost); effect = gainLife() } }
        rule("601.2f", "more or less, but not of mana abilities") {
            val (mana, other) = you.controls(manaRock()) to you.controls(rock("{3}"))
            opponent.controls(static(IncreaseActivatedAbilityCost(Group(anything), Amount.Fixed(3), excludeManaAbilities = true)))
            you.controls(static(ReduceActivatedAbilityCost(Group(anything), Amount.Fixed(1), excludeManaAbilities = true)))
            you.addMana("{1}")
            you.activates(mana)
            you.floatingMana shouldBe 2
            you.activates(other, paying = "{3}")
            you.floatingMana shouldBe 0
        }
        fact("a player can hold a temporary reduction on matching activated abilities") {
            you.resolves(spell(Effects.GrantStaticAbility(
                ReduceActivatedAbilityCost(Group(Filter.Artifact.youControl()), Amount.Fixed(2)), EffectTarget.Controller,
            )))
            you.activates(you.controls(rock("{3}")), paying = "{1}")
            you.floatingMana shouldBe 0
        }
        rule("601.2f", "less for the first ability each turn") {
            you.controls(static(ReduceActivatedAbilityCost(Group(Filter.Artifact), Amount.Fixed(2), firstEachTurn = true)))
            val rock = you.controls(rock("{3}"))
            you.activates(rock, paying = "{1}")
            illegal { you.activates(rock, paying = "{1}") }
            you.activates(rock, paying = "{3}")
        }
        rule("606.4", "more, for loyalty abilities only") {
            opponent.controls(static(IncreaseActivatedAbilityCost(Group(anything), Amount.Fixed(1), loyaltyAbilitiesOnly = true)))
            val jace = you.controls(planeswalker(3) { loyaltyAbility(0) { effect = gainLife() } })
            you.activates(you.controls(rock("{1}")), paying = "{1}")
            resolve()
            illegal { you.activates(jace) }
            you.activates(jace, paying = "{1}")
        }
        rule("702.6a", "less to equip this, or everything else") {
            val creature = you.controls(bear)
            fun gear(ability: StaticAbility?) = you.controls(equipment("{2}") { ability?.let { a -> staticAbility { this.ability = a } } })
            val own = gear(ReduceEquipCost(1, onlyOwnEquip = true))
            val plain = gear(null)
            you.activates(own, creature, paying = "{1}")
            resolve()
            illegal { you.activates(plain, creature, paying = "{1}") }
            val other = gear(ReduceEquipCost(1, onlyOtherEquip = true))
            illegal { you.activates(other, creature, paying = "{1}") }
            you.activates(plain, creature, paying = "{1}")
        }
        rule("116.2k", "less to plot") {
            you.controls(static(ModifySpecialActionCost(SpecialActionKind.PLOT, CostModification.ReduceGeneric(2))))
            val outlaw = you.holds(creature(2, 2, cost = "{4}") { keywordAbility(KeywordAbility.plot("{3}")) })
            you.takes("{1}") { PlotCard(it, outlaw.id, PaymentStrategy.FromPool) }
            outlaw.zone shouldBe Zone.EXILE
        }
        rule("116.2h", "less to foretell the first card each turn") {
            you.controls(static(ModifySpecialActionCost(SpecialActionKind.FORETELL, CostModification.ReduceGeneric(2), firstEachTurn = true)))
            val (first, second) = List(2) { you.holds(creature(2, 2, cost = "{4}") { keywordAbility(KeywordAbility.foretell("{3}")) }) }
            you.takes { ForetellCard(it, first.id, PaymentStrategy.FromPool) }
            illegal { you.takes { ForetellCard(it, second.id, PaymentStrategy.FromPool) } }
            you.takes("{2}") { ForetellCard(it, second.id, PaymentStrategy.FromPool) }
        }
    }

    section("Spells and abilities") {
        rule("101.2", "that can't be countered") {
            you.controls(static(GrantCantBeCountered(anything, includesAbilities = true)))
            val rock = you.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } })
            you.activates(rock)
            opponent.resolves(targeting(TargetFilter.ActivatedOrTriggeredAbilityOnStack) { Effects.CounterAbility() }, obj(state.stack.last()))
            you.life shouldBe 21
        }
    }

    section("Triggering again") {
        val gains = { trigger: TriggerSpec -> enchantment { triggeredAbility { this.trigger = trigger; effect = gainLife() } } }
        rule("603.2d", "for permanents leaving, whoever controls them") {
            you.controls(gains(Triggers.a(Filter.Artifact).leaves()))
            you.controls(static(AdditionalETBOrLTBTriggers(Filter.Artifact, mustBeYouControl = false, directions = setOf(BattlefieldDirection.LEAVING))))
            you.does(opponent.controls(artifact())) { Effects.ReturnToHand(it) }
            resolve()
            you.life shouldBe 22
        }
        rule("603.2d", "for its own abilities as well, or its attachments'") {
            for ((exclude, also, total) in listOf(Triple(false, false, 22), Triple(true, true, 26))) {
                val it = you.controls(creature(1, 1) {
                    triggeredAbility { trigger = Triggers.you.casts(Filter.Instant); effect = gainLife() }
                    staticAbility { ability = AdditionalSourceTriggers(if (also) Filter.Artifact else creatures, excludeSelf = exclude, alsoSource = also) }
                })
                you.casts(spell(Effects.DrawCards(1)))
                resolve()
                you.life shouldBe total
                you.does(it) { t -> Effects.Destroy(t) } // an instant too, worth 2 more
            }
        }
        rule("603.2d", "for creatures dying: the equipped creature's abilities, and emblems") {
            val hero = you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.another(creatures).dies(); effect = gainLife() } })
            val sword = you.controls(equipment { staticAbility { ability = AdditionalDeathTriggers(attachedCreature = true, includeEmblems = true) } })
            you.activates(sword, hero)
            resolve()
            you.resolves(instant { effect = Effects.CreateGlobalTriggeredAbility(grantedTriggeredAbility { trigger = Triggers.a(creatures).dies(); effect = gainLife(10) }, emblem = true) })
            you.controls(gains(Triggers.a(creatures).dies()))
            you.does(opponent.controls(bear)) { Effects.Destroy(it) }
            resolve()
            you.life shouldBe 20 + 2 + 20 + 1
        }
        rule("101.2", "or not at all for creatures dying") {
            you.controls(gains(Triggers.a(creatures).dies()))
            opponent.controls(static(SuppressZoneChangeTriggers(causes = setOf(ZoneChangeTriggerCause.ENTERING, ZoneChangeTriggerCause.DYING))))
            you.does(opponent.controls(bear)) { Effects.Destroy(it) }
            you.life shouldBe 20
        }
        fact("and a saga's final chapter counts") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.finalSagaChapterTriggers(); effect = gainLife() } })
            you.resolves(permanent("Enchantment — Saga") { for (n in 1..2) sagaChapter(n) { effect = Effects.DrawCards(1) } })
            you.life shouldBe 20
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            resolve()
            you.life shouldBe 21
        }
    }
})
