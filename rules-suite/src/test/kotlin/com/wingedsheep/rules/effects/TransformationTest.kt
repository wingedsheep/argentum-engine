package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.view.Visibility
import com.wingedsheep.engine.state.components.identity.RoomFaceId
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

/** Permanents that turn into something else, come back as something else, or stay on with something else. */
class TransformationTest : RulesTest({

    /** A permanent whose free ability does [effect]. */
    fun engine(effect: Effect) = artifact { activatedAbility { cost = Costs.Free; this.effect = effect } }

    /** "When this creature dies, [effect]." */
    fun creatureThatOnDeath(effect: Effect) = creature(1, 1) {
        triggeredAbility { trigger = Triggers.self.dies(); this.effect = effect }
    }

    section("Two-part cards") {
        rule("710.4", "a flip card turns into its other half") {
            val student = you.controls(CardDefinition.flipCard(
                creature(1, 1, text = { activatedAbility { cost = Costs.Free; effect = Effects.Flip() } }),
                creature(5, 5),
            ))
            you.activates(student)
            resolve()
            student.stats shouldBe (5 to 5)
        }
        rule("710.2", "returning flipped uses the enchantment half on entry and the upright half on leaving") {
            val ally = you.controls(creature(1, 1))
            val monk = you.controls(CardDefinition.flipCard(
                creatureThatOnDeath(Effects.ReturnSelfFromGraveyardFlipped),
                static(GrantKeyword(Keyword.FLYING, Group(Filter.Creature.youControl())))
            ))
            you.does(monk) { Effects.Destroy(it) }
            monk.onBattlefield shouldBe true
            monk.isCreature shouldBe false
            (ally has Keyword.FLYING) shouldBe true
            you.does(monk) { Effects.Destroy(it) }
            monk.inGraveyard shouldBe true
            monk.printed.isCreature shouldBe true
            (ally has Keyword.FLYING) shouldBe false
        }
        rule("110.2a", "a card returned flipped enters under the control of the player whose trigger returned it") {
            val monk = opponent.controls(CardDefinition.flipCard(
                creatureThatOnDeath(Effects.ReturnSelfFromGraveyardFlipped),
                static(GrantKeyword(Keyword.FLYING, Group(Filter.Creature.youControl())))
            ))
            val (ally, theirs) = you.controls(creature(1, 1)) to opponent.controls(creature(1, 1))
            you.does(monk) { Effects.GainControl(it) }
            you.does(monk) { Effects.Destroy(it) }
            monk.onBattlefield shouldBe true
            (ally has Keyword.FLYING) shouldBe true
            (theirs has Keyword.FLYING) shouldBe false
        }
        fact("a card kept out of the battlefield is judged as it lies in the graveyard, and isn't flipped there") {
            you.controls(static(CantEnterTheBattlefield(Filter.Creature, setOf(Zone.GRAVEYARD))))
            val monk = you.controls(CardDefinition.flipCard(creatureThatOnDeath(Effects.ReturnSelfFromGraveyardFlipped), enchantment()))
            you.does(monk) { Effects.Destroy(it) }
            monk.inGraveyard shouldBe true
            monk.printed.isCreature shouldBe true
        }
        rule("701.20a", "reveal the hand at activation and count lands on resolution") {
            val monk = you.controls(CardDefinition.flipCard(
                creature(2, 3) {
                    activatedAbility {
                        cost = Costs.RevealHand
                        effect = Effects.If(
                            Conditions.CompareAmounts(
                                DynamicAmounts.zone(Player.You, Zone.HAND, Filter.Land).count(),
                                ComparisonOperator.GTE, 7
                            ),
                            Effects.Flip()
                        )
                    }
                }, enchantment()
            ))
            you.activates(monk)
            resolve()
            monk.isCreature shouldBe true
            // A spectator sees the public reveal, but has no private memory of known hand cards.
            val visibility = Visibility(driver.cardRegistry, conditionEvaluator = driver.services.conditionEvaluator)
            fun publiclyVisible(card: Obj) = visibility.isCardIdentityVisibleTo(state, Zone.HAND, card.id, opponent.id, isSpectator = true)
            val lands = List(6) { you.holds(land()) }
            you.activates(monk)
            lands.all(::publiclyVisible) shouldBe true
            val last = you.holds(land())
            opponent.sees(last) shouldBe false
            resolve()
            monk.isCreature shouldBe false
            lands.none(::publiclyVisible) shouldBe true
        }
        fact("a tap adds one mana of a produced type per other land of the same name you control") {
            val pair = land {
                activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddMana(Color.RED) then Effects.AddMana(Color.GREEN)
                }
            }
            val source = you.controls(pair)
            repeat(2) { you.controls(pair, tapped = true) }
            you.controls(land())
            opponent.controls(pair)
            you.controls(static(AdditionalManaOnSourceTap(
                sourceFilter = Filter.Land.youControl(),
                amount = DynamicAmounts.battlefield(
                    Player.You, Filter.Land.sharingNameWith(EffectTarget.TriggeringEntity)
                        .otherThan(EffectTarget.TriggeringEntity)
                ).count()
            )))
            you.canCast(you.holds(spell(Effects.GainLife(1), "{R}{R}{G}{G}"))) shouldBe true
            you.activates(source)
            chooseColor(Color.RED)
            chooseColor(Color.GREEN)
            decision shouldBe null
            (you.pool.red to you.pool.green) shouldBe (2 to 2)
        }
        rule("123.5c", "either part of a meld can keep the stickers from both cards") {
            driver.replaceState(state.copy(stickerSheets = mapOf(you.id to listOf(1))))
            register(creature(9, 9, name = "Whole") { meldOf("Left Half", "Right Half") })
            val right = you.controls(creature(1, 1, name = "Right Half"))
            val left = you.controls(creature(1, 1, name = "Left Half") {
                activatedAbility { cost = Costs.Free; effect = Effects.Meld(Filter.Creature.named("Right Half"), into = "Whole") }
            })
            you.does(right) { Effects.PutSticker(StickerKind.ABILITY, it, freeUpTo = DynamicAmounts.fixed(2)) }
            chooseOption("Haste")
            you.does(left) { Effects.PutSticker(StickerKind.POWER_TOUGHNESS, it, freeUpTo = DynamicAmounts.fixed(3)) }
            chooseOption("5/3")
            you.activates(left)
            resolve()
            (left has Keyword.HASTE) shouldBe true
            left.stats shouldBe (5 to 3)
            you.does(left) { Effects.Destroy(it) }
            choose(right)
            resolve()
            for (piece in listOf(right, left)) {
                you.does(piece) { Effects.Move(it, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) }
            }
            (right has Keyword.HASTE) shouldBe true
            right.stats shouldBe (5 to 3)
            (left has Keyword.HASTE) shouldBe false
            left.stats shouldBe (1 to 1)
        }
        rule("701.42a", "a pair of cards you own and control melds into one permanent") {
            register(creature(9, 9, name = "Whole") { meldOf("Left Half", "Right Half") })
            val right = you.controls(creature(1, 1, name = "Right Half"))
            val left = you.controls(creature(1, 1, name = "Left Half") {
                activatedAbility { cost = Costs.Free; effect = Effects.Meld(Filter.Creature.named("Right Half"), into = "Whole") }
            })
            you.activates(left)
            resolve()
            you.creatures.map { it.name to it.stats } shouldBe listOf("Whole" to (9 to 9))
            you.does(you.creatures.single()) { Effects.Destroy(it) }
            you.graveyard.filter { it == left || it == right }.toSet() shouldBe setOf(left, right)
        }
        rule("712.6d", "with protection and hexproof from what the face that is up says") {
            fun face(protection: Color, hexproof: Color) = creature(1, 1) {
                keywordAbility(KeywordAbility.protectionFrom(protection))
                keywordAbility(KeywordAbility.hexproofFrom(hexproof))
            }
            val shifter = you.controls(CardDefinition.doubleFacedCreature(face(Color.BLACK, Color.RED), face(Color.GREEN, Color.BLUE)))
            for ((barred, allowed) in listOf(listOf("{B}", "{R}") to listOf("{G}", "{U}"), listOf("{G}", "{U}") to listOf("{B}", "{R}"))) {
                barred.forEach { illegal { opponent.casts(damageSpell(0, it), shifter) } }
                allowed.forEach { opponent.resolves(damageSpell(0, it), shifter) }
                you.does(shifter) { Effects.Transform(it) }
            }
        }
        rule("701.28a", "exiled and returned with the other face up") {
            fun werewolf(front: CardBuilder.() -> Unit) =
                CardDefinition.doubleFacedCreature(creature(1, 1, text = front), creature(3, 3, cost = ""))
            val turning = you.controls(werewolf { activatedAbility { cost = Costs.Free; effect = Effects.ExileAndReturnTransformed() } })
            you.activates(turning)
            resolve()
            turning.stats shouldBe (3 to 3)
            val dying = you.controls(werewolf {
                triggeredAbility { trigger = Triggers.self.dies(); effect = Effects.ReturnSelfFromGraveyardTransformed() }
            })
            you.does(dying) { Effects.Destroy(it) }
            dying.stats shouldBe (3 to 3)
        }
        rule("709.5f", "a door locks, and unlocks") {
            val room = you.resolves(card("Study // Cellar") {
                layout = CardLayout.SPLIT
                face("Study") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face("Cellar") { manaCost = "{2}"; typeLine = "Enchantment — Room" }
            }, paying = "{1}") { copy(faceIndex = 0) }
            val unlocked = Amount.UnlockedDoors(Player.You)
            you.does(room) { Effects.UnlockDoor(it) then Effects.GainLife(unlocked) }
            you.life shouldBe 22
            you.does(room) { Effects.LockDoor(it) }
            if (decision != null) chooseOption(0)
            you.does(Effects.GainLife(unlocked))
            you.life shouldBe 23
        }
        rule("709.5e", "a door is unlocked by its controller, at sorcery speed, and only while locked") {
            val room = card("Hall // Vault") {
                layout = CardLayout.SPLIT
                face("Hall") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
                face("Vault") { manaCost = "{2}"; typeLine = "Enchantment — Room" }
            }
            val (mine, theirs) = listOf(you, opponent).map { seat ->
                if (seat == opponent) advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
                seat.resolves(room, paying = "{1}") { copy(faceIndex = 0) }
            }
            fun Seat.unlocks(room: Obj, face: String, paying: String = "{2}") = takes(paying) { UnlockRoomDoor(it, room.id, RoomFaceId(face), PaymentStrategy.FromPool) }
            illegal { you.unlocks(mine, "Vault") }
            illegal { opponent.unlocks(mine, "Vault") }
            illegal { opponent.unlocks(theirs, "Hall", "{1}") }
            opponent.unlocks(theirs, "Vault")
            illegal { opponent.unlocks(theirs, "Vault") }
        }
        rule("723.3b", "a creature becomes unprepared") {
            val scholar = you.resolves(creature(1, 1) {
                prepare("Quick Study") { manaCost = "{1}"; typeLine = "Instant"; spell { effect = gainLife() } }
            })
            you.does(scholar) { Effects.BecomePrepared(it) }
            you.exile.size shouldBe 1
            you.does(scholar) { Effects.Unprepare(it) }
            you.exile shouldBe emptyList()
        }
        fact("exiled and returned with its front face up") {
            val (front, back) = creature(1, 1) to creature(5, 5, cost = "") {
                activatedAbility { cost = Costs.Free; effect = Effects.ExileAndReturnTransformed(returnAs = ReturnFace.FRONT) }
            }
            val eikon = you.controls(CardDefinition.doubleFacedPermanent(front, back))
            you.does(eikon) { Effects.Transform(it) }
            eikon.stats shouldBe (5 to 5)
            you.activates(eikon)
            resolve()
            eikon.stats shouldBe (1 to 1)
        }
        rule("701.42a", "a melded pair can enter tapped and attacking") {
            register(creature(9, 9, name = "Whole Engine") { meldOf("Mishra", "Dragon Engine") })
            val engine = you.controls(creature(1, 1, name = "Dragon Engine"))
            val mishra = you.controls(creature(1, 1, name = "Mishra") {
                triggeredAbility { trigger = Triggers.you.attacks(); effect = Effects.Meld(Filter.Creature.named("Dragon Engine"), into = "Whole Engine", tappedAndAttacking = true) }
            })
            attack(mishra, engine)
            combatDamage()
            opponent.life shouldBe 11
        }
    }

    section("Back as an Aura, or no longer one") {
        fact("returned attached to a creature") {
            val boon = you.hasInGraveyard(aura {
                staticAbility { ability = ModifyStats(2, 2) }
                activatedAbility {
                    cost = Costs.Free
                    activateFromZone = Zone.GRAVEYARD
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.ReturnSelfToBattlefieldAttached(creature)
                }
            })
            val bear = you.controls(creature(1, 1))
            you.activates(boon, bear)
            resolve()
            bear.stats shouldBe (3 to 3)
        }
        rule("303.4f", "a creature returns as an Aura") {
            val bear = you.controls(creature(1, 1))
            val lion = you.controls(creatureThatOnDeath(Effects.PutOntoBattlefieldAsAura(
                Filter.Creature.youControl(), grantedStaticAbilities = listOf(ModifyStats(2, 2)),
            )))
            you.does(lion) { Effects.Destroy(it) }
            if (decision != null) choose(bear)
            lion.isCreature shouldBe false
            bear.stats shouldBe (3 to 3)
        }
        fact("an Aura returns as something that isn't one") {
            val bear = you.controls(creature(1, 1))
            val maggot = you.resolves(aura {
                triggeredAbility { trigger = Triggers.attached.dies(); effect = Effects.PutOntoBattlefieldAsNonAura() }
            }, bear)
            you.does(bear) { Effects.Destroy(it) }
            maggot.onBattlefield shouldBe true
            maggot.subtypes shouldBe emptySet()
        }
        fact("a permanent becomes an Aura on what it brought back") {
            val bear = you.hasInGraveyard(creature(1, 1))
            val necromancy = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Free
                    val card = target(TargetFilter.CreatureInGraveyard)
                    effect = Effects.Pipeline {
                        run(Effects.AddSubtype("Aura", EffectTarget.Self, Duration.Permanent))
                        val back = gather(CardSource.Entity(card))
                        move(back, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                        run(Effects.EnchantPutOntoBattlefield(back))
                    }
                }
            })
            you.activates(necromancy, bear)
            resolve()
            bear.onBattlefield shouldBe true
            necromancy.onBattlefield shouldBe true
            you.does(bear) { Effects.Destroy(it) }
            necromancy.inGraveyard shouldBe true
        }
        fact("a dead creature returns on its other face, tapped, or attached to a player as a curse") {
            val back = land()
            val god = you.controls(CardDefinition.doubleFacedPermanent(
                creature(6, 6) { triggeredAbility { trigger = Triggers.self.dies(); effect = Effects.ReturnSelfFromGraveyardTransformed(tapped = true) } }, back,
            ))
            opponent.resolves(destroySpell, god)
            listOf(god.onBattlefield, god.isTapped, god.isCreature) shouldBe listOf(true, true, false)
            val host = you.controls(creature(2, 2))
            val curse = permanent("Enchantment — Aura Curse", cost = "") {
                auraTarget = Targets.Player
                triggeredAbility {
                    trigger = Triggers.player(Player.EnchantedPlayer).beginningOf(Step.UPKEEP)
                    effect = Effects.DealDamage(DynamicAmounts.cursesAttachedToEnchantedPlayer(), EffectTarget.PlayerRef(Player.EnchantedPlayer))
                }
            }
            val grace = you.resolves(CardDefinition.doubleFacedPermanent(aura {
                triggeredAbility {
                    trigger = Triggers.attached.dies()
                    val cursed = target(Targets.Opponent)
                    effect = Effects.ReturnSelfToBattlefieldAttached(target = cursed, transformed = true)
                }
            }, curse), host)
            opponent.resolves(destroySpell, host)
            if (decision != null) chooseTargets(opponent)
            resolve()
            grace.subtypes shouldBe setOf("Aura", "Curse")
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.life shouldBe 19
        }
        fact("a dead creature returns as an Aura that keeps its other abilities") {
            val host = you.controls(creature(1, 1))
            val troll = you.controls(creature(4, 4, Keyword.TRAMPLE) {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.PutOntoBattlefieldAsAura(Filter.Creature, grantedStaticAbilities = listOf(ModifyStats(3, 3)), losesOtherAbilities = false)
                }
            })
            opponent.resolves(destroySpell, troll)
            if (decision != null) choose(host)
            listOf(host.stats, troll.isCreature, troll has Keyword.TRAMPLE) shouldBe listOf(4 to 4, false, true)
        }
        rule("704.5m", "an Aura that enchants nothing goes to the graveyard, and so does one that came in with nobody to enchant") {
            val host = you.controls(creature(2, 2))
            val leash = you.resolves(aura { }, host)
            you.does(host) { Effects.Move(it, Zone.HAND) }
            leash.inGraveyard shouldBe true
        }
        rule("704.5n", "an Equipment that is no longer one comes off") {
            val dagger = you.controls(CardDefinition.doubleFacedPermanent(equipment { staticAbility { ability = ModifyStats(2, 1) } }, land()))
            val bear = you.controls(creature(1, 1))
            you.does(dagger, bear) { equipment, on -> Effects.AttachTargetEquipmentToCreature(equipment, on) }
            bear.stats shouldBe (3 to 2)
            you.does(dagger) { Effects.Transform(it) }
            (dagger.onBattlefield to bear.stats) shouldBe (true to (1 to 1))
        }
        rule("303.4b", "enchanting a creature card in a graveyard, and then the creature it brings back") {
            val dance = aura(enchants = TargetFilter.CreatureInGraveyard) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.Pipeline {
                        val returned = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.Each, Filter.Creature.attachedToBySource()))
                        move(returned, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                        run(Effects.EnchantPutOntoBattlefield(returned))
                    }
                }
                staticAbility { ability = ModifyStats(1, 1) }
            }
            val corpse = opponent.hasInGraveyard(creature(2, 2))
            val spell = you.resolves(dance, corpse)
            (corpse.controller to corpse.stats) shouldBe (you to (3 to 3))
            you.does(corpse) { Effects.Destroy(it) }
            spell.inGraveyard shouldBe true
        }
        rule("701.27a", "off the creature it equipped, as a land") {
            val dagger = you.controls(CardDefinition.doubleFacedPermanent(equipment { staticAbility { ability = ModifyStats(2, 1) } }, land()))
            val bear = you.controls(creature(2, 2))
            you.activates(dagger, bear)
            resolve()
            bear.stats shouldBe (4 to 3)
            you.does(dagger) { Effects.Transform(it) }
            (bear.stats to dagger.isCreature) shouldBe ((2 to 2) to false)
            matching(Filter.Land) shouldBe setOf(dagger)
        }
        rule("303.4g", "not at all, with nothing to enchant") {
            val charm = you.hasInGraveyard(aura())
            you.does(Effects.Pipeline { move(gather(Zone.GRAVEYARD), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You)) })
            charm.inGraveyard shouldBe true
        }
        rule("303.4f", "with a creature that enters together with it, which it therefore can't enchant") {
            val (charm, corpse) = you.hasInGraveyard(aura()) to you.hasInGraveyard(creature(2, 2))
            val bears = List(2) { you.controls(creature(2, 2)) }
            you.does(Effects.Pipeline { move(gather(Zone.GRAVEYARD), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You)) })
            illegal { choose(corpse) }
            choose(bears[0])
            resolve()
            (charm.onBattlefield to corpse.onBattlefield) shouldBe (true to true)
        }
    }

    section("Kept with it") {
        fact("a creature exiled with its Auras and counters, and returned with them") {
            val bear = opponent.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            val aura = you.resolves(aura { staticAbility { ability = ModifyStats(1, 1) } }, bear)
            val coffin = you.controls(artifact {
                activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.ExileWithAurasNotingCounters(t) }
                triggeredAbility { trigger = Triggers.self.leaves(); effect = Effects.ReturnNotedExileTappedWithAuras() }
            })
            you.activates(coffin, bear)
            resolve()
            listOf(bear.zone, aura.zone) shouldBe listOf(Zone.EXILE, Zone.EXILE)
            you.does(coffin) { Effects.Destroy(it) }
            bear.stats shouldBe (4 to 4)
            bear.isTapped shouldBe true
        }
        rule("400.7", "a creature exiled for good, when what would return it left first, even if it is back") {
            for (after in listOf<(EffectTarget) -> Effect>({ Effects.Destroy(it) }, { Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD) })) {
                val bear = opponent.controls(creature(1, 1))
                val coffin = you.controls(artifact {
                    activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.ExileWithAurasNotingCounters(t) }
                    triggeredAbility { trigger = Triggers.self.leaves(); effect = Effects.ReturnNotedExileTappedWithAuras() }
                })
                you.activates(coffin, bear)
                opponent.does(coffin, after)
                resolve()
                if (coffin.onBattlefield) you.does(coffin) { Effects.Destroy(it) }
                bear.zone shouldBe Zone.EXILE
            }
        }
        fact("an Aura that can't enchant the returned creature stays exiled") {
            val wall = opponent.controls(creature(0, 4))
            val aura = you.resolves(aura {
                auraTarget = TargetObject(filter = TargetFilter(Filter.Creature.powerAtLeast(1)))
                staticAbility { ability = ModifyStats(1, 1) }
            }, wall.withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1))
            val coffin = you.controls(artifact {
                activatedAbility { cost = Costs.Free; val t = target(TargetFilter.Creature); effect = Effects.ExileWithAurasNotingCounters(t) }
                triggeredAbility { trigger = Triggers.self.leaves(); effect = Effects.ReturnNotedExileTappedWithAuras() }
            })
            you.does(wall) { Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
            you.activates(coffin, wall)
            resolve()
            you.does(coffin) { Effects.Destroy(it) }
            (wall.onBattlefield to aura.zone) shouldBe (true to Zone.EXILE)
        }
        fact("all permanents exiled, then back one at a time") {
            val bears = List(2) { you.controls(creature(1, 1)) }
            you.resolves(instant {
                effect = Effects.ExileGroupAndLink(Group(Filter.Creature)) then Effects.CreateGlobalTriggeredAbility(
                    TriggeredAbility.create(trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP), effect = Effects.ReturnOneFromLinkedExile()),
                )
            })
            you.exile.size shouldBe 2
            advanceToDecision()
            choose(bears[0])
            bears.map { it.onBattlefield } shouldBe listOf(true, false)
        }
        fact("a card exiled with another permanent") {
            val card = you.hasInGraveyard(land())
            val shrine = you.controls(engine(Effects.Pipeline { toHand(gather(CardSource.FromLinkedExile())) }))
            you.does(shrine) {
                Effects.Pipeline {
                    val found = gather(Zone.GRAVEYARD, filter = Filter.Land)
                    exile(found)
                    run(Effects.LinkCollectionToPermanent(found, it))
                }
            }
            you.activates(shrine)
            resolve()
            card.zone shouldBe Zone.HAND
        }
        fact("a copy of the card exiled with an Equipment") {
            you.hasInGraveyard(creature(7, 7))
            val bear = you.controls(creature(1, 1))
            val aegis = you.controls(equipment {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline { exile(gather(Zone.GRAVEYARD, filter = Filter.Creature), linkToSource = true) }
                }
                triggeredAbility { trigger = Triggers.self.becomesAttached(); effect = Effects.BecomeCopyOfLinkedExile() }
            })
            you.activates(aegis, index = if (aegis.printed.activatedAbilities.first().isEquipAbility) 1 else 0)
            resolve()
            you.takes { ActivateAbility(it, aegis.id, aegis.printed.activatedAbilities.single { a -> a.isEquipAbility }.id, listOf(chosenTarget(bear))) }
            resolve()
            bear.stats shouldBe (7 to 7)
        }
        fact("a card in hand, revealed for as long as it stays there") {
            val card = you.holds(land())
            opponent.sees(card) shouldBe false
            you.does(card) { Effects.RevealCardInHand(it) }
            opponent.sees(card) shouldBe true
        }
    }

    section("Decided as it enters") {
        fact("as big as what was sacrificed for it") {
            val forests = List(2) { you.controls(land("Basic Land — Forest", name = "Forest")) }
            val elemental = you.resolves(creature(0, 0) {
                replacementEffect(OnEnterRun(
                    Effects.SacrificeAnyNumber(Filter.Land) then Effects.RecordValueAsEntered(DynamicAmounts.permanentsSacrificedThisWay())
                ))
                dynamicStats(DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.ValueChosenAsEntered))
            })
            choose(*forests.toTypedArray())
            elemental.stats shouldBe (2 to 2)
        }
        fact("flipped onto the table, destroying what it lands on") {
            val bear = opponent.controls(creature(1, 1))
            you.does(Effects.Pipeline { destroy(flipOntoBattlefield()) })
            val throwing = pending<FlipOntoBattlefieldDecision>()
            val spot = throwing.table.cards.single { it.entityId == bear.id }
            answer(FlipThrowResponse.toward(throwing.id, throwing.table, spot.x, spot.y))
            val landing = driver.events.filterIsInstance<CardFlippedOntoBattlefieldEvent>().single()
            bear.onBattlefield shouldBe (bear.id !in landing.affected)
        }
    }
})
