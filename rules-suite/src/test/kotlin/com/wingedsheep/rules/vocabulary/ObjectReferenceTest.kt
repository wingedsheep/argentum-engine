package com.wingedsheep.rules.vocabulary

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
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** Which object "it", "the sacrificed creature", "enchanted permanent" and so on are. */
class ObjectReferenceTest : RulesTest({

    /** "Exile [it]", the plainest way to see which object [it] is. */
    fun exile(it: EffectTarget) = Effects.Exile(it)

    /** You gain life equal to [it]'s mana value. */
    fun worth(it: EffectTarget.SingleEntity) = Effects.GainLife(DynamicAmounts.manaValueOf(it))

    section("What a cost was paid with") {
        /** An ability of yours with [cost], gaining life equal to the mana value of [it], a card that costs {3}. */
        fun Section.paid(words: String, cost: AbilityCost, it: EffectTarget.SingleEntity, from: Zone, payment: (Obj) -> AdditionalCostPayment) =
            rule("608.2h", words) {
                val three = creature(1, 1, cost = "{3}")
                val card = when (from) {
                    Zone.HAND -> you.holds(three)
                    Zone.GRAVEYARD -> you.hasInGraveyard(three)
                    Zone.EXILE -> you.hasInExile(three)
                    else -> you.controls(three)
                }
                you.activates(you.controls(artifact { activatedAbility { this.cost = cost; effect = worth(it) } })) {
                    copy(costPayment = payment(card))
                }
                resolve()
                you.life shouldBe 23
            }
        rule("608.2h", "the type of the permanent sacrificed to cast the spell") {
            val reward = instant(text = { additionalCost(Costs.additional.SacrificePermanent(Filter.Permanent)) }) {
                effect = Effects.If(
                    Conditions.EntityMatches(EffectTarget.SacrificedAsCost(), Filter.Artifact),
                    Effects.GainLife(4)
                )
            }
            for (payment in listOf(you.controls(artifact()), you.controls(creature(2, 2)))) {
                you.resolves(reward) { copy(additionalCostPayment = costs(sacrificing = listOf(payment))) }
                you.life shouldBe 24
            }
        }
        paid("the sacrificed creature", Costs.Sacrifice(Filter.Creature), EffectTarget.SacrificedAsCost(), Zone.BATTLEFIELD) { costs(sacrificing = listOf(it)) }
        rule("608.2h", "a creature sacrificed by the effect itself: how many colors it last was") {
            fun Game.gains(): Int {
                val before = you.life
                you.does(Effects.SacrificeOwn(Filter.Creature) then Effects.GainLife(DynamicAmounts.colorCountOf(EffectTarget.SacrificedAsCost())))
                you.creatures shouldBe emptyList()
                return you.life - before
            }
            for ((cost, colors) in listOf("{R}{G}" to 2, "{3}" to 0)) {
                you.controls(creature(1, 1, cost = cost))
                gains() shouldBe colors
            }
            val painted = you.controls(creature(1, 1, cost = "{G}"))
            you.does(painted) { Effects.ChangeColor(it, setOf(Color.WHITE, Color.BLUE, Color.RED)) }
            gains() shouldBe 3
            you.does(Effects.CreateToken(1, 1, colors = setOf(Color.RED, Color.GREEN), creatureTypes = setOf("Goblin")))
            gains() shouldBe 2
        }
        for ((casualty, victim) in listOf("Elf" to "Goblin", "Goblin" to "Elf")) {
            rule("707.10", "whether a Goblin is sacrificed this way, for the spell's copy too: $victim sacrificed, $casualty for casualty") {
                val paid = you.controls(creature(1, 1, type = "Creature — $casualty"))
                val victims = List(2) { you.controls(creature(1, 1, type = "Creature — $victim")) }
                you.casts(sorcery(text = { keywordAbility(KeywordAbility.casualty(1)) }) {
                    effect = Effects.Pipeline {
                        val sacrificed = sacrificing(Effects.SacrificeOwn(Filter.Creature))
                        run(Effects.If(sacrificed.matches(Filter.Any.withSubtype("Goblin")), gainLife()))
                    }
                }) { copy(casualtyCreature = paid.id) }
                resolve()
                choose(victims[0])
                resolve()
                you.creatures shouldBe emptyList()
                you.life shouldBe if (victim == "Goblin") 22 else 20
            }
        }
        rule("707.10", "a creature sacrificed by the effect comes after the casualty, for the spell's copy too") {
            val casualty = you.controls(creature(1, 1, cost = "{G}"))
            val victims = List(2) { you.controls(creature(1, 1, cost = "{W}{U}{B}")) }
            you.casts(sorcery(text = { keywordAbility(KeywordAbility.casualty(1)) }) {
                effect = Effects.SacrificeOwn(Filter.Creature) then Effects.GainLife(DynamicAmounts.colorCountOf(EffectTarget.SacrificedAsCost(1)))
            }) { copy(casualtyCreature = casualty.id) }
            resolve()
            choose(victims[0])
            you.life shouldBe 23
            resolve()
            you.life shouldBe 26
            victims.map { it.inGraveyard } shouldBe listOf(true, true)
        }
        rule("608.2h", "a permanent another player chose to sacrifice: its mana value, a copy's too, and 0 for a token or for nothing") {
            val hit = instant {
                val player = target(Targets.Player)
                effect = Effects.Pipeline {
                    val permanent = sacrificing(Effects.Sacrifice(Filter.CreatureOrArtifact, 1, player))
                    run(Effects.DealDamage(permanent.amount { DynamicAmounts.manaValueOf(it) }, player))
                }
            }
            fun hits(chosen: Obj? = null): Int {
                val before = opponent.life
                you.resolves(hit, opponent)
                if (chosen != null) {
                    seat(decision!!.playerId) shouldBe opponent
                    choose(chosen)
                }
                (decision to chosen?.onBattlefield) shouldBe (null to chosen?.let { false })
                return before - opponent.life
            }
            hits() shouldBe 0
            driver.events.filterIsInstance<DamageDealtEvent>() shouldBe emptyList()
            val (three, five) = opponent.controls(creature(1, 1, cost = "{3}")) to opponent.controls(artifact("{5}"))
            hits(five) shouldBe 5
            opponent.does(three) { Effects.CreateTokenCopyOfTarget(it) }
            hits(opponent.tokens.single()) shouldBe 3
            hits() shouldBe 3
            opponent.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Goblin")))
            hits() shouldBe 0
            opponent.battlefield shouldBe emptyList()
        }
        rule("608.2h", "nothing sacrificed by the effect isn't the casualty, for the spell or its copy") {
            val casualty = you.controls(creature(1, 1, cost = "{4}"))
            you.casts(instant(text = { keywordAbility(KeywordAbility.casualty(1)) }) {
                val player = target(Targets.Player)
                effect = Effects.Pipeline {
                    val permanent = sacrificing(Effects.Sacrifice(Filter.CreatureOrArtifact, 1, player))
                    run(Effects.DealDamage(permanent.amount { DynamicAmounts.manaValueOf(it) }, player))
                }
            }, opponent) { copy(casualtyCreature = casualty.id) }
            resolve()
            if (decision != null) chooseTargets(opponent)
            resolve()
            (casualty.inGraveyard to opponent.life) shouldBe (true to 20)
        }
        rule("608.2h", "a permanent sacrificed by the effect, after two sacrificed as a tax on the spell") {
            you.controls(static(SacrificePerManaSymbol(Color.BLACK, Filter.Creature)))
            val tax = List(2) { you.controls(creature(1, 1, cost = "{4}", type = "Creature — Goblin")) }
            val victim = you.controls(creature(1, 1, cost = "{3}", type = "Creature — Elf"))
            val spell = sorcery("{B}{B}") {
                effect = Effects.Pipeline {
                    val sacrificed = sacrificing(Effects.SacrificeOwn(Filter.Creature))
                    run(Effects.GainLife(sacrificed.amount { DynamicAmounts.manaValueOf(it) }))
                    run(Effects.If(sacrificed.matches(Filter.Any.withSubtype("Goblin")), gainLife()))
                }
            }
            you.casts(spell, paying = "{B}{B}", with = { copy(additionalCostPayment = costs(sacrificing = tax)) })
            resolve()
            (victim.inGraveyard to you.life) shouldBe (true to 23)
        }
        rule("608.2h", "a card another player chose to discard: its mana value, or 0 if there was none") {
            val rats = instant {
                val player = target(Targets.Player)
                effect = Effects.Discard(1, player) then Effects.DealDamage(DynamicAmounts.manaValueOf(Patterns.Hand.discarded), player)
            }
            you.resolves(rats, opponent)
            driver.events.filterIsInstance<DamageDealtEvent>() shouldBe emptyList()
            val (two, five) = opponent.holds(artifact("{2}")) to opponent.holds(artifact("{5}"))
            you.resolves(rats, opponent)
            seat(decision!!.playerId) shouldBe opponent
            choose(five)
            listOf(two.zone, five.zone, opponent.life) shouldBe listOf(Zone.HAND, Zone.GRAVEYARD, 15)
        }
        paid("the discarded card", Costs.Discard(), EffectTarget.DiscardedAsCost(), Zone.HAND) { costs(discarding = listOf(it)) }
        paid("the exiled card", Costs.ExileFromGraveyard(1), EffectTarget.ExiledAsCost(), Zone.GRAVEYARD) { costs(exiling = listOf(it)) }
        paid("the card put from exile into a graveyard", Costs.PutFromExileIntoGraveyard(filter = Filter.Any.ownedByYou()), EffectTarget.PutIntoGraveyardAsCost(), Zone.EXILE) { costs(exiling = listOf(it)) }
        fact("the card put from exile into a graveyard to cast a spell") {
            val card = opponent.hasInExile(creature(1, 1, cost = "{3}"))
            you.resolves(sorcery(text = { additionalCost(Costs.additional.PutFromExileIntoGraveyard()) }) { effect = worth(EffectTarget.PutIntoGraveyardAsCost()) }) {
                copy(additionalCostPayment = costs(exiling = listOf(card)))
            }
            you.life shouldBe 23
        }
        paid("the tapped creature", Costs.TapPermanents(1), EffectTarget.TappedAsCost(), Zone.BATTLEFIELD) { costs(tapping = listOf(it)) }
        fact("the revealed card") {
            val card = you.holds(creature(1, 1, cost = "{3}"))
            you.resolves(instant(text = { additionalCost(Costs.additional.RevealFromHand(Filter.Creature)) }) { effect = worth(EffectTarget.RevealedAsCost()) }) {
                copy(additionalCostPayment = costs(revealing = listOf(card)))
            }
            you.life shouldBe 23
        }
    }

    section("The name of the card a cost put into a graveyard") {
        /** "Put a card an opponent owns from exile into its owner's graveyard: Counter target spell if it has the same name as that card." */
        fun Game.compares(card: Obj, spell: Obj, inResponse: () -> Unit = {}) {
            you.activates(you.controls(artifact { activatedAbility {
                cost = Costs.PutFromExileIntoGraveyard()
                target(TargetFilter.SpellOnStack)
                effect = Effects.If(Conditions.TargetMatchesFilter(Filter.Any.sharingNameWith(EffectTarget.PutIntoGraveyardAsCost())), Effects.CounterSpell())
            } }), spell) { copy(costPayment = costs(exiling = listOf(card))) }
            inResponse()
            resolve()
        }
        val bear = creature(2, 2)

        rule("201.2a", "is the same as that of a card with that name, and no other") {
            for ((other, resolves) in listOf(bear to false, creature(2, 2) to true)) {
                val spell = you.casts(other)
                compares(opponent.hasInExile(bear), spell)
                spell.onBattlefield shouldBe resolves
            }
        }
        rule("608.2h", "is remembered when the card has left the graveyard") {
            val card = opponent.hasInExile(bear)
            val spell = you.casts(bear)
            compares(card, spell) {
                you.casts(targeting(TargetFilter.CardInGraveyard) { Effects.ReturnToHand(it) }, card)
                resolveTop()
                card.zone shouldBe Zone.HAND
            }
            spell.inGraveyard shouldBe true
        }
        rule("608.2h", "is the one it had there, though it is a copy of something else by now") {
            val clone = creature(0, 1) { replacementEffect(EntersAsCopy()) }
            val model = you.controls(bear)
            val card = opponent.hasInExile(clone)
            val spell = you.casts(clone)
            compares(card, spell) {
                you.casts(targeting(TargetFilter.CardInGraveyard) { Effects.PutOntoBattlefieldUnderYourControl(it) }, card)
                resolveTop()
                choose(model)
                card.name shouldBe model.name
            }
            spell.inGraveyard shouldBe true
        }
        rule("614.6", "is known when the card was exiled instead") {
            you.controls(replacing(RedirectZoneChange(Zone.EXILE, EventPattern.ZoneChangeEvent(Filter.Any.ownedByOpponent(), to = Zone.GRAVEYARD), selfOnly = false)))
            val card = opponent.hasInExile(bear)
            val spell = you.casts(bear)
            compares(card, spell)
            (card.zone to spell.zone) shouldBe (Zone.EXILE to Zone.GRAVEYARD)
        }
        rule("709.4a", "is either of a split card's two") {
            val split = card("Hit // Run") {
                layout = CardLayout.SPLIT
                for (half in listOf("Hit", "Run")) face(half) { manaCost = "{0}"; typeLine = "Instant"; spell { effect = gainLife() } }
            }
            for (half in 0..1) {
                val spell = you.casts(split, paying = "{0}") { copy(faceIndex = half) }
                compares(opponent.hasInExile(split), spell)
                (spell.zone to you.life) shouldBe (Zone.GRAVEYARD to 20)
            }
        }
        rule("708.4", "isn't that of a face-down spell, which has none") {
            val morph = creature(5, 5) { morph = "{0}" }
            val spell = you.casts(morph, paying = "{3}") { copy(castFaceDown = true) }
            compares(opponent.hasInExile(morph), spell)
            spell.onBattlefield shouldBe true
        }
    }

    section("What it is attached to") {
        fact("the enchanted creature or permanent") {
            for (host in listOf(EffectTarget.EnchantedCreature, EffectTarget.EnchantedPermanent)) {
                val bear = you.controls(creature(1, 1))
                val aura = you.resolves(aura { activatedAbility { cost = Costs.Free; effect = exile(host) } }, bear)
                you.activates(aura)
                resolve()
                bear.zone shouldBe Zone.EXILE
            }
        }
        rule("400.7", "the enchanted creature, gathered into a collection, isn't its card come back as a new object") {
            val bear = you.controls(creature(1, 1))
            val aura = you.resolves(aura {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline { toHand(gather(CardSource.Entity(EffectTarget.EnchantedCreature))) } then gainLife()
                }
            }, bear)
            you.activates(aura)
            you.does(bear) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            resolve()
            listOf(bear.zone, aura.zone, you.life) shouldBe listOf(Zone.BATTLEFIELD, Zone.GRAVEYARD, 21)
        }
        fact("the permanent an Equipment was just attached to") {
            val bear = you.controls(creature(1, 1))
            val blade = you.controls(equipment {
                triggeredAbility { trigger = Triggers.self.becomesAttached(); effect = Effects.Tap(EffectTarget.AttachedToTriggeringPermanent) }
            })
            you.activates(blade, bear)
            resolve()
            bear.isTapped shouldBe true
        }
        fact("an unattach trigger cannot sacrifice a new object after the old host returns") {
            val first = you.controls(creature(1, 1))
            val second = you.controls(creature(2, 2))
            val blade = you.controls(equipment {
                triggeredAbility {
                    trigger = Triggers.self.becomesUnattached()
                    effect = Effects.SacrificeTarget(EffectTarget.AttachedToTriggeringPermanent)
                }
            })
            you.activates(blade, first)
            resolve()
            you.activates(blade, second)
            resolveTop()
            you.does(first) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            resolve()
            first.onBattlefield shouldBe true
            you.activates(blade, first)
            resolve()
            second.inGraveyard shouldBe true
        }
        fact("an unattach trigger cannot sacrifice a host that left and returned within one resolution") {
            val host = you.controls(creature(1, 1))
            val blade = you.controls(equipment {
                triggeredAbility {
                    trigger = Triggers.self.becomesUnattached()
                    effect = Effects.SacrificeTarget(EffectTarget.AttachedToTriggeringPermanent)
                }
            })
            you.activates(blade, host)
            resolve()
            you.does(host) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            resolve()
            host.onBattlefield shouldBe true
        }
        fact("the permanent that granted the ability") {
            val bear = you.controls(creature(1, 1))
            val sword = you.controls(equipment {
                staticAbility {
                    ability = GrantActivatedAbility(
                        ActivatedAbility(AbilityId("granted"), Costs.Free, exile(EffectTarget.GrantingSource)), Group.attachedCreature(),
                    )
                }
            })
            you.activates(sword, bear)
            resolve()
            you.activates(bear)
            resolve()
            sword.zone shouldBe Zone.EXILE
        }
        fact("the permanent that granted a triggered ability with targets") {
            val bears = List(2) { you.controls(creature(1, 1)) }
            val sword = you.controls(equipment {
                staticAbility {
                    ability = GrantTriggeredAbility(grantedTriggeredAbility {
                        trigger = Triggers.self.attacks()
                        val t = target(TargetFilter.Creature)
                        effect = Effects.Tap(t) then Effects.Move(EffectTarget.GrantingSource, Zone.EXILE)
                    }, Group.attachedCreature())
                }
            })
            you.activates(sword, bears.first())
            resolve()
            attack(bears.first())
            chooseTargets(bears.last())
            resolve()
            (bears.last().isTapped to sword.zone) shouldBe (true to Zone.EXILE)
        }
        /** "Equipped creature gets +1/+0 for each blood counter on this Equipment and has '{0}: Put a blood counter on [this Equipment].'" */
        val bloodKnife = equipment {
            staticAbility {
                ability = GrantDynamicStats(Group.attachedCreature(), DynamicAmounts.countersOnSelf(CounterType.BLOOD), Amount.Fixed(0))
            }
            staticAbility {
                ability = GrantActivatedAbility(
                    ActivatedAbility(AbilityId("granted"), Costs.Free, Effects.AddCounters(CounterType.BLOOD, 1, EffectTarget.GrantingSource)),
                    Group.attachedCreature(),
                )
            }
        }
        rule("113.7a", "the Equipment that granted the ability, though another creature holds it by now") {
            val knife = you.controls(bloodKnife)
            val (first, second) = List(2) { you.controls(creature(1, 1)).withCounters(CounterType.BLOOD, 3) }
            you.activates(knife, first)
            resolve()
            you.activates(first)
            you.does(knife, second) { it, holder -> Effects.AttachTargetEquipmentToCreature(it, holder) }
            listOf(knife, first, second).map { it.counters(CounterType.BLOOD) } shouldBe listOf(1, 3, 3)
            (first.stats to second.stats) shouldBe ((1 to 1) to (2 to 1))
        }
        rule("113.2c", "each of two Equipment by the ability it granted itself") {
            val (older, newer) = List(2) { you.controls(bloodKnife) }
            val bear = you.controls(creature(1, 1))
            for (knife in listOf(older, newer)) { you.activates(knife, bear); resolve() }
            you.activates(bear, index = 0)
            you.activates(bear, index = 1)
            you.activates(bear, index = 1)
            resolve()
            (older.counters(CounterType.BLOOD) to newer.counters(CounterType.BLOOD)) shouldBe (2 to 1)
            driver.legalActions(you.id).filter { (it.action as? ActivateAbility)?.sourceId == bear.id }
                .map { it.description.substringAfterLast(" (") } shouldBe
                listOf("${newer.name} #2, 1 blood counter)", "${older.name} #1, 2 blood counters)")
        }
        fact("one of two Equipment, while the other can't pay") {
            val pole = equipment {
                staticAbility {
                    ability = GrantActivatedAbility(
                        ActivatedAbility(AbilityId("granted"), Costs.TapGrantingPermanent, gainLife()), Group.attachedCreature(),
                    )
                }
            }
            val (first, second) = List(2) { you.controls(pole) }
            val bear = you.controls(creature(1, 1))
            for (each in listOf(first, second)) { you.activates(each, bear); resolve() }
            you.does(second) { Effects.Tap(it) }
            you.activates(bear)
            resolve()
            (first.isTapped to you.life) shouldBe (true to 21)
        }
        rule("400.7", "but not that Equipment come back as a new object") {
            val knife = you.controls(bloodKnife)
            val bear = you.controls(creature(1, 1))
            you.activates(knife, bear)
            resolve()
            you.activates(bear)
            you.does(knife) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            (stackSize to knife.zone) shouldBe (0 to Zone.BATTLEFIELD)
            (knife.counters(CounterType.BLOOD) to bear.counters(CounterType.BLOOD)) shouldBe (0 to 0)
        }
    }

    section("Damage") {
        /** What happens to your 1/1 and an opponent's 1/9 when the first deals damage to the second. */
        fun Section.damaged(words: String, trigger: TriggerSpec, effect: Effect, check: Game.(Obj, Obj) -> Unit) = fact(words) {
            you.controls(enchantment { triggeredAbility { this.trigger = trigger; this.effect = effect } })
            val (dealer, dealt) = you.controls(creature(1, 1)) to opponent.controls(creature(1, 9))
            you.does(dealer, dealt) { from, to -> Effects.DealDamage(1, to, damageSource = from) }
            check(dealer, dealt)
        }
        damaged("the creature dealt damage", Triggers.a(Filter.Creature).dealsDamage(Recipient.AnyCreature), exile(EffectTarget.DamageRecipient)) { _, dealt ->
            dealt.zone shouldBe Zone.EXILE
        }
        damaged("its source", Triggers.a(Filter.Creature).dealsDamage(Recipient.AnyCreature), exile(EffectTarget.DamageSource)) { dealer, _ ->
            dealer.zone shouldBe Zone.EXILE
        }
        fact("the controller of its source") {
            val ogre = you.controls(creature(1, 9) {
                triggeredAbility {
                    trigger = Triggers.self.isDealtDamage(by = Filter.Any)
                    effect = Effects.LoseLife(3, EffectTarget.ControllerOfDamageSource)
                }
            })
            opponent.resolves(damageSpell(1), ogre)
            opponent.life shouldBe 17
        }
        fact("the controller of the last source that damaged you") {
            opponent.resolves(damageSpell(1), you)
            you.does(Effects.DealDamage(4, EffectTarget.LastDamageSourceController(Filter.Instant)))
            opponent.life shouldBe 16
        }
        fact("every opponent and planeswalker it has damaged this game", players = 3) {
            val fallen = you.controls(creature(1, 1) {
                activatedAbility { cost = Costs.Free; effect = Effects.DealDamage(2, EffectTarget.EachDamagedBySourceThisGame) }
            })
            you.does(fallen, thirdPlayer) { from, to -> Effects.DealDamage(1, to, damageSource = from) }
            you.activates(fallen)
            resolve()
            listOf(opponent.life, thirdPlayer.life) shouldBe listOf(20, 17)
        }
        rule("508.1b", "the player or planeswalker it is attacking") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Creature).attacks(); effect = Effects.DealDamage(1, EffectTarget.AttackedBy()) } })
            val hero = opponent.controls(planeswalker(5))
            attack(you.controls(creature(1, 1)), defender = hero)
            resolve()
            (hero.counters(CounterType.LOYALTY) to opponent.life) shouldBe (4 to 20)
        }
    }

    section("On the stack") {
        fact("the permanent an ability came from") {
            val relic = opponent.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } })
            opponent.activates(relic)
            you.resolves(instant {
                target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
                effect = Effects.Exile(EffectTarget.SourceOfAbility()) then Effects.CounterAbility()
            }, obj(state.stack.last()))
            (relic.zone to opponent.life) shouldBe (Zone.EXILE to 20)
        }
        rule("400.7", "not the permanent that card became after its ability was activated in a graveyard") {
            val relic = opponent.hasInGraveyard(artifact { activatedAbility { cost = Costs.Free; activateFromZone = Zone.GRAVEYARD; effect = gainLife() } })
            opponent.activates(relic)
            val ability = obj(state.stack.last())
            you.casts(instant {
                target(TargetFilter.ActivatedOrTriggeredAbilityOnStack)
                effect = Effects.Exile(EffectTarget.SourceOfAbility()) then Effects.CounterAbility()
            }, ability)
            opponent.casts(targeting(TargetFilter.CardInGraveyard) { Effects.PutOntoBattlefield(it) }, relic)
            resolve()
            (relic.onBattlefield to opponent.life) shouldBe (true to 20)
        }
        fact("the controller of the target, or of what triggered the ability") {
            opponent.casts(instant { effect = gainLife() }).let { spell ->
                you.does(spell) { Effects.DealDamage(2, EffectTarget.TargetController) then Effects.CounterSpell() }
            }
            opponent.life shouldBe 18
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.a(Filter.Creature).dies(); effect = Effects.LoseLife(1, EffectTarget.ControllerOfTriggeringEntity) }
            })
            you.does(opponent.controls(creature(1, 1))) { Effects.Destroy(it) }
            opponent.life shouldBe 17
        }
        rule("608.2h", "exiling a creature uses its last power and controller for life gain") {
            val stolen = you.controls(creature(2, 2))
            opponent.does(stolen) { Effects.GainControl(it) }
            you.does(stolen) { Effects.ModifyStats(3, 0, it) }
            you.resolves(instant {
                val creature = target(TargetFilter.Creature)
                effect = Effects.Exile(creature) then Effects.GainLife(
                    DynamicAmounts.powerOf(creature),
                    EffectTarget.PlayerRef(Player.ControllerOf("that creature", creature))
                )
            }, stolen)
            listOf(you.life, opponent.life) shouldBe listOf(20, 25)
        }
        rule("608.2h", "whoever controls the target by the time this resolves, after damage that didn't kill it", players = 3) {
            val bear = opponent.controls(creature(2, 2))
            you.casts(targeting(TargetFilter.Creature) { Effects.DealDamage(1, it) then Effects.LoseLife(1, EffectTarget.TargetController) }, bear)
            thirdPlayer.casts(targeting(TargetFilter.Creature) { Effects.GainControl(it) }, bear)
            resolve()
            (bear.damage to seats.map { it.life }) shouldBe (1 to listOf(20, 20, 19))
        }
        rule("608.2h", "the last controller of a target that is gone, not its owner") {
            val stolen = you.controls(creature(2, 2))
            opponent.does(stolen) { Effects.GainControl(it) }
            you.does(stolen) { Effects.Destroy(it) then Effects.DealDamage(4, EffectTarget.TargetController) }
            listOf(you.life, opponent.life) shouldBe listOf(20, 16)
        }
    }

    section("Something remembered") {
        rule("607.2a", "a card exiled with it") {
            val vault = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.Pipeline { exile(gather(Zone.GRAVEYARD), linkToSource = true) } }
                activatedAbility { cost = Costs.Free; effect = worth(EffectTarget.LinkedExiledCard()) }
            })
            you.hasInGraveyard(artifact("{4}"))
            repeat(2) { index -> you.activates(vault, index = index); resolve() }
            you.life shouldBe 24
        }
        rule("607.2d", "the creature chosen as it entered") {
            val bear = you.controls(creature(1, 1))
            val guard = you.casts(creature(1, 1) {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_ON_BATTLEFIELD))
                activatedAbility { cost = Costs.Free; effect = exile(EffectTarget.ChosenCreature) }
            })
            resolveTop()
            if (decision != null) choose(bear)
            you.activates(guard)
            resolve()
            bear.zone shouldBe Zone.EXILE
        }
        fact("the controller of a permanent chosen while resolving") {
            opponent.controls(creature(1, 1))
            you.does(Effects.Pipeline { run(Effects.LoseLife(1, gather(Filter.Creature).controllerOf())) })
            opponent.life shouldBe 19
        }
        rule("701.47a", "the amassed Army") {
            you.does(Effects.Amass(3, "Orc") then Effects.GainLife(DynamicAmounts.powerOf(EffectTarget.AmassedArmy)))
            you.life shouldBe 23
        }
        rule("701.54a", "your Ring-bearer") {
            val bearer = you.controls(creature(4, 4))
            you.does(Effects.TheRingTemptsYou())
            if (decision != null) choose(bearer)
            you.does(exile(EffectTarget.RingBearer(Player.You)))
            bearer.zone shouldBe Zone.EXILE
        }
        fact("the permanent that created a token") {
            val grime = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.CreateToken(
                        1, 1, creatureTypes = setOf("Ooze"), stampCreator = true,
                        activatedAbilities = listOf(grantedActivatedAbility { cost = Costs.Free; effect = exile(EffectTarget.TokenCreator) }),
                    )
                }
            })
            you.activates(grime)
            resolve()
            you.activates(you.tokens.single())
            resolve()
            grime.zone shouldBe Zone.EXILE
        }
        rule("400.7", "a creator that left and came back before the token was made is a new object") {
            val burst = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.CreateToken(
                        1, 1, creatureTypes = setOf("Saproling"), stampCreator = true,
                        activatedAbilities = listOf(grantedActivatedAbility { cost = Costs.Free; effect = exile(EffectTarget.TokenCreator) }),
                    )
                }
            })
            val blink = targeting(TargetFilter.Enchantment) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }
            you.activates(burst)
            you.casts(blink, burst)
            resolve()
            you.activates(you.tokens.single())
            resolve()
            burst.zone shouldBe Zone.BATTLEFIELD
        }
    }

    section("The discarded card, when madness exiled it") {
        val it = EffectTarget.TriggeringEntity
        val returned = Effects.ReturnToHandFromGraveyard(it)
        val card = instant("{5}", text = { madness("{R}") }) { effect = gainLife(3) }
        fun watcher(effect: Effect, trigger: TriggerSpec = Triggers.you.discards()) =
            enchantment { triggeredAbility { this.trigger = trigger; this.effect = effect } }

        /** You discard [card], and the madness ability resolves before the discard ability, or after it. */
        fun Game.discard(madnessFirst: Boolean = true) {
            driver.replaceState(state.withManualTriggerOrdering(you.id, true))
            you.casts(spell(Effects.Discard(1)))
            resolveTop()
            val asked = pending<OrderTriggersDecision>()
            val (madness, discards) = asked.triggers.indices.partition { i -> "madness cost" in asked.triggers[i].text }
            answer(TriggerOrderResponse(asked.id, if (madnessFirst) madness + discards else discards + madness))
        }

        rule("702.35c", "is found where it went when it wasn't cast, however often it moves after that") {
            for (effect in listOf(returned, Effects.Exile(it, fromZone = Zone.GRAVEYARD) then Effects.ReturnToHand(it))) {
                val watcher = you.controls(watcher(effect))
                val mad = you.holds(card)
                discard()
                resolveTop()
                no()
                mad.zone shouldBe Zone.GRAVEYARD
                resolve()
                mad.zone shouldBe Zone.HAND
                you.does(watcher) { Effects.Destroy(it) }
                mad.putInto(Zone.LIBRARY)
            }
        }
        rule("702.35c", "is found by a game saved at any point") {
            you.controls(watcher(returned))
            val mad = you.holds(card)
            discard()
            saveAndLoad()
            resolveTop()
            saveAndLoad()
            no()
            saveAndLoad()
            resolve()
            mad.zone shouldBe Zone.HAND
        }
        rule("702.35c", "isn't in the graveyard yet if the other ability resolves first") {
            you.controls(watcher(returned))
            val mad = you.holds(card)
            discard(madnessFirst = false)
            resolveTop()
            mad.zone shouldBe Zone.EXILE
            resolve()
            no()
            mad.zone shouldBe Zone.GRAVEYARD
        }
        rule("702.35c", "isn't found once it was cast") {
            you.controls(watcher(returned))
            val mad = you.holds(card)
            discard()
            you.addMana("{R}")
            resolveTop()
            yes()
            resolve()
            (you.life to mad.zone) shouldBe (23 to Zone.GRAVEYARD)
        }
        rule("400.7k", "is found by the ability, its own included, or the spell it was discarded to pay for") {
            val discarded = Effects.ReturnToHand(EffectTarget.DiscardedAsCost())
            val engine = you.controls(artifact { activatedAbility { cost = Costs.Discard(); effect = discarded } })
            val ownCost = instant("{5}", text = {
                madness("{R}")
                activatedAbility { cost = Costs.DiscardSelf; activateFromZone = Zone.HAND; effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self) }
            }) { effect = gainLife(3) }
            for (paysFor in listOf<(Obj) -> Unit>(
                { card -> you.activates(engine) { copy(costPayment = costs(discarding = listOf(card))) } },
                { card -> you.activates(card, index = 0) },
                { card -> you.casts(instant(text = { additionalCost(Costs.additional.DiscardCards(1)) }) { effect = discarded }) {
                    copy(additionalCostPayment = costs(discarding = listOf(card)))
                } },
            )) {
                val mad = you.holds(ownCost)
                paysFor(mad)
                resolveTop()
                no()
                mad.zone shouldBe Zone.GRAVEYARD
                resolve()
                mad.zone shouldBe Zone.HAND
                mad.putInto(Zone.LIBRARY)
            }
        }
        rule("400.7k", "isn't found, or a card you discarded, if something other than madness moved it") {
            you.controls(watcher(returned))
            val mad = you.holds(card)
            discard()
            you.casts(targeting(TargetFilter(Filter.Any, zone = Zone.EXILE)) { Effects.Move(it, Zone.GRAVEYARD) }, mad)
            resolveTop()
            mad.zone shouldBe Zone.GRAVEYARD
            matching(StatePredicate.DiscardedThisTurn) shouldBe emptySet()
            resolve()
            mad.zone shouldBe Zone.GRAVEYARD
        }
        rule("400.7", "isn't the same card after it left the graveyard, even discarded again") {
            val watcher = you.controls(watcher(returned))
            val mad = you.holds(card)
            discard()
            resolveTop()
            no()
            matching(StatePredicate.DiscardedThisTurn) shouldBe setOf(mad)
            you.casts(destroySpell, watcher); resolveTop()
            you.casts(targeting(TargetFilter.CardInGraveyard) { Effects.ReturnToHand(it) }, mad); resolveTop()
            you.casts(spell(Effects.Discard(1))); resolveTop()
            mad.zone shouldBe Zone.EXILE
            resolveTop()
            no()
            stackSize shouldBe 1
            resolve()
            mad.zone shouldBe Zone.GRAVEYARD
        }
        for (madnessFirst in listOf(true, false)) {
            rule("702.35c", "is found at the end step by its own ability, which resolved ${if (madnessFirst) "after" else "before"} madness") {
                val mad = you.holds(instant("{5}", text = {
                    madness("{R}")
                    triggeredAbility {
                        trigger = Triggers.self.isDiscarded()
                        effect = Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self))
                    }
                }) { effect = gainLife() })
                discard(madnessFirst)
                resolve()
                no()
                resolve()
                mad.zone shouldBe Zone.GRAVEYARD
                advanceTo(Step.END)
                resolve()
                mad.zone shouldBe Zone.HAND
            }
        }
        rule("702.35c", "is found at the end step by the spell that discarded it") {
            val mad = you.holds(card)
            you.casts(spell(Effects.Pipeline {
                val discarded = moveTracked(chooseExactly(1, from = gather(Zone.HAND)), CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Discard)
                run(Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Pipeline { move(discarded, CardDestination.ToZone(Zone.HAND)) }, carry = listOf(discarded)))
            }))
            resolve()
            no()
            mad.zone shouldBe Zone.GRAVEYARD
            advanceTo(Step.END)
            resolve()
            mad.zone shouldBe Zone.HAND
        }
        rule("702.35c", "is found in another public zone it went to instead") {
            opponent.controls(replacing(RedirectZoneChange(Zone.EXILE, EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD))))
            you.controls(watcher(Effects.ReturnToHand(it)))
            val mad = you.holds(card)
            discard()
            resolveTop()
            no()
            mad.zone shouldBe Zone.EXILE
            resolve()
            mad.zone shouldBe Zone.HAND
        }
        rule("400.7", "isn't the card an ability saw being exiled") {
            you.controls(watcher(returned, Triggers.a(Filter.Any).changesZone(to = Zone.EXILE)))
            val mad = you.holds(card)
            discard()
            resolveTop()
            no()
            resolve()
            mad.zone shouldBe Zone.GRAVEYARD
        }
    }

    section("The discarded card") {
        val returned = Effects.ReturnToHandFromGraveyard(EffectTarget.TriggeringEntity)
        for ((payment, effect) in listOf("at once" to returned, "once its source was sacrificed for it" to Effects.MayPay(SacrificeSelfEffect, returned))) {
            for (asCost in listOf(false, true)) rule("400.7e", "is found $payment, discarded ${if (asCost) "to pay a cost" else "by an effect"}") {
                val watcher = you.controls(creature(1, 1) { triggeredAbility { trigger = Triggers.you.discards(); this.effect = effect } })
                val outlet = you.controls(creature(1, 1) { activatedAbility { cost = Costs.DiscardCard; this.effect = gainLife() } })
                val card = you.holds(creature(1, 1))
                if (asCost) you.activates(outlet) { copy(costPayment = costs(discarding = listOf(card))) }
                else { you.casts(spell(Effects.Discard(1))); resolveTop() }
                resolveTop()
                if (effect != returned) { yes(); watcher.zone shouldBe Zone.GRAVEYARD }
                card.zone shouldBe Zone.HAND
            }
        }
        val outlet = creature(1, 1) { activatedAbility { cost = Costs.DiscardCard; effect = gainLife() } }
        rule("400.7e", "is found by its own ability, discarded to pay a cost") {
            val card = you.holds(creature(1, 1) {
                triggeredAbility { trigger = Triggers.self.isDiscarded(); effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self) }
            })
            you.activates(you.controls(outlet)) { copy(costPayment = costs(discarding = listOf(card))) }
            resolveTop()
            card.zone shouldBe Zone.HAND
        }
        rule("400.7", "isn't found once it left the graveyard, discarded to pay a cost") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.discards(); effect = returned } })
            val card = you.holds(creature(1, 1))
            you.activates(you.controls(outlet)) { copy(costPayment = costs(discarding = listOf(card))) }
            card.putInto(Zone.EXILE)
            card.putInto(Zone.GRAVEYARD)
            resolve()
            card.zone shouldBe Zone.GRAVEYARD
        }
        rule("702.35c", "is found after madness, discarded to pay a cost") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.discards(); effect = returned } })
            val card = you.holds(instant("{5}", text = { madness("{R}") }) { effect = gainLife(3) })
            you.activates(you.controls(outlet)) { copy(costPayment = costs(discarding = listOf(card))) }
            resolveTop()
            no()
            card.zone shouldBe Zone.GRAVEYARD
            resolve()
            card.zone shouldBe Zone.HAND
        }
    }

    section("Read continuously") {
        rule("611.3a", "each permanent a static ability affects") {
            val worth = DynamicAmounts.manaValueOf(EffectTarget.AffectedEntity)
            you.controls(static(GrantDynamicStats(Group(Filter.Creature), worth, worth)))
            listOf("{1}", "{3}").map { you.controls(creature(1, 1, cost = it)).power } shouldBe listOf(2, 4)
        }
        fact("the top card of a library") {
            you.controls(enchantment {
                staticAbility {
                    condition = Conditions.EntityMatches(EffectTarget.LibraryTop(), Filter.Creature)
                    ability = ModifyStats(1, 1, Group(Filter.Creature))
                }
            })
            val bear = you.controls(creature(1, 1))
            bear.power shouldBe 1
            you.hasOnTopOfLibrary(creature(1, 1))
            bear.power shouldBe 2
        }
        fact("a whole group at once") {
            val pair = List(2) { you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1) }
            val thief = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.MoveChosenCountersToTarget(EffectTarget.GroupRef(Group(Filter.Creature.youControl()).other()), EffectTarget.Self)
                }
            })
            you.activates(thief)
            resolve()
            repeat(2) { chooseNumber(1) }
            pair.map { it.power } shouldBe listOf(1, 1)
            thief.power shouldBe 3
        }
    }
})
