package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.registry.TokenArtRegistry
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

/** Objects changing zones, changing hands, phasing, turning over and becoming tokens. */
class ObjectEffectsTest : RulesTest({

    val creatures = Filter.Creature

    section("Stickers") {
        fun Game.revealSheets(vararg numbers: Int) {
            driver.replaceState(state.copy(stickerSheets = mapOf(you.id to numbers.toList())))
        }

        rule("123.5", "a name survives public moves and returns to its sheet on a hidden move") {
            revealSheets(1)
            val bear = you.controls(creature(2, 2, name = "Alpha Bear"))
            you.does(bear) { Effects.PutSticker(StickerKind.NAME, it) }
            chooseOption("Eldrazi")
            chooseOption("Alpha Eldrazi Bear")
            bear.name shouldBe "Alpha Eldrazi Bear"
            matching(creatures.withSticker(StickerKind.NAME)) shouldBe setOf(bear)
            count(DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.NameStickers(countLetter = "a")), bear) shouldBe 1
            you.does(bear) { Effects.Destroy(it) }
            you.does(bear) { Effects.Move(it, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) }
            bear.name shouldBe "Alpha Eldrazi Bear"
            you.does(bear) { Effects.ReturnToHand(it) }
            bear.name shouldBe "Alpha Bear"
            you.resolves(bear)
            matching(creatures.withSticker()) shouldBe emptySet()
            you.does(bear) { Effects.PutSticker(StickerKind.NAME, it) }
            chooseOption("Eldrazi")
            chooseOption("Eldrazi Alpha Bear")
            bear.name shouldBe "Eldrazi Alpha Bear"
        }

        rule("123.3c", "each sheet copy can supply one printed slot and every payment spends tickets") {
            revealSheets(1, 1)
            val bear = you.controls(creature(2, 2))
            you.does(Effects.AddCounters(CounterType.TICKET, 4, EffectTarget.Controller))
            repeat(2) {
                you.does(bear) { Effects.PutSticker(StickerKind.POWER_TOUGHNESS, it) }
                chooseOption("1/4")
            }
            you.counters(CounterType.TICKET) shouldBe 0
            bear.power shouldBe 1
            bear.toughness shouldBe 4
            count(DynamicAmounts.battlefield(Player.You).sumStickerToughness()) shouldBe 8
            count(DynamicAmounts.battlefield(Player.You).sumStickerPower()) shouldBe 2
            you.does(bear) { Effects.PutSticker(StickerKind.POWER_TOUGHNESS, it) }
            decision shouldBe null
        }

        rule("613.7k", "turning a permanent face down renews its stickers in order") {
            revealSheets(1)
            val bear = you.controls(creature(2, 2))
            for (stats in listOf("1/4", "5/3")) {
                you.does(bear) { Effects.PutSticker(StickerKind.POWER_TOUGHNESS, it, freeUpTo = DynamicAmounts.fixed(3)) }
                chooseOption(stats)
            }
            you.does(bear) { Effects.SetBasePowerAndToughness(3, 1, it) }
            bear.stats shouldBe (3 to 1)
            you.does(bear) { Effects.TurnFaceDown(it) }
            bear.stats shouldBe (5 to 3)
        }

        rule("123.3b", "a free ability sticker still requires ownership and its cost must fit the limit") {
            revealSheets(1)
            val theirs = opponent.controls(creature(2, 2))
            val ours = you.controls(creature(1, 1))
            val observer = you.controls(creature(1, 1) { staticAbility { ability = ShareStickerAbilities() } })
            for (obj in listOf(theirs, ours)) {
                you.does(obj) { Effects.PutSticker(StickerKind.ABILITY, it, freeUpTo = DynamicAmounts.fixed(2)) }
                if (obj == theirs) decision shouldBe null
            }
            chooseOption("Haste")
            (theirs has Keyword.HASTE) shouldBe false
            (ours has Keyword.HASTE) shouldBe true
            (observer has Keyword.HASTE) shouldBe true
            you.does(ours) { Effects.Destroy(it) }
            (observer has Keyword.HASTE) shouldBe true
            you.does(ours) { Effects.ReturnToHand(it) }
            (observer has Keyword.HASTE) shouldBe false
        }

        rule("123.7", "the current bearer of an Equipment borrows its ability stickers") {
            revealSheets(1)
            val bearer = you.controls(creature(1, 1))
            val next = you.controls(creature(1, 1))
            val blade = you.resolves(permanent("Artifact — Equipment", cost = "{X}") {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.PutSticker(StickerKind.ABILITY, EffectTarget.Self, freeUpTo = DynamicAmounts.xValue())
                }
                staticAbility { ability = ShareStickerAbilities(equippedCreature = true) }
                equipAbility("{0}")
            }, x = 2)
            chooseOption("Haste")
            resolve()
            you.activates(blade, bearer)
            resolve()
            (bearer has Keyword.HASTE) shouldBe true
            you.activates(blade, next)
            resolve()
            (bearer has Keyword.HASTE) shouldBe false
            (next has Keyword.HASTE) shouldBe true
            you.does(blade) { Effects.RemoveAllAbilities(it) }
            (next has Keyword.HASTE) shouldBe false
        }

        rule("123.7", "a borrowed activated ability can be used separately from the original") {
            revealSheets(39)
            val bear = you.controls(creature(1, 1))
            val borrower = you.controls(creature(1, 1) { staticAbility { ability = ShareStickerAbilities() } })
            you.does(bear) { Effects.PutSticker(StickerKind.ABILITY, it, freeUpTo = DynamicAmounts.fixed(2)) }
            chooseOption("gain 1 life")
            for (source in listOf(bear, borrower)) {
                you.activates(source)
                resolve()
                source.isTapped shouldBe true
            }
            you.life shouldBe 22
        }

        rule("303.4", "a permanent can gain enchant before returning a creature and attaching itself") {
            val bear = you.hasInGraveyard(creature(2, 2))
            val bond = you.resolves(enchantment {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.BecomeAura(Filter.Creature) then Effects.Pipeline {
                        val creatures = gather(Zone.GRAVEYARD, filter = Filter.Creature)
                        move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                        run(Effects.EnchantPutOntoBattlefield(creatures, keepRestriction = true))
                    }
                }
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.SacrificeTarget(EffectTarget.EnchantedCreature)
                }
            })
            bear.onBattlefield shouldBe true
            you.does(bond) { Effects.Exile(it) }
            bear.inGraveyard shouldBe true
        }

        rule("123.7", "a death ability from a sticker triggers off the departing object") {
            revealSheets(21)
            val bear = you.controls(creature(1, 1))
            you.does(bear) { Effects.PutSticker(StickerKind.ABILITY, it, freeUpTo = DynamicAmounts.fixed(3)) }
            chooseOption("seven")
            you.does(bear) { Effects.Destroy(it) }
            you.counters(CounterType.TICKET) shouldBe 7
        }

        rule("123.7", "borrowing follows the controller of the borrower") {
            revealSheets(1)
            val bear = you.controls(creature(1, 1))
            val observer = you.controls(creature(1, 1) { staticAbility { ability = ShareStickerAbilities() } })
            you.does(bear) { Effects.PutSticker(StickerKind.ABILITY, it, freeUpTo = DynamicAmounts.fixed(2)) }
            chooseOption("Haste")
            (observer has Keyword.HASTE) shouldBe true
            opponent.does(observer) { Effects.GainControl(it) }
            (observer has Keyword.HASTE) shouldBe false
        }

        rule("123.6e", "distinct vowels of the sticker bound targets after the controller chooses a position") {
            revealSheets(1)
            val bear = you.controls(creature(2, 2, name = "Blue Bear"))
            val others = List(3) { opponent.controls(creature(1, 1)) }
            you.does(bear) { recipient ->
                Effects.PutSticker(StickerKind.NAME, recipient, storeVowelsAs = "vowels",
                    whenPlaced = Effects.ReflexiveTrigger(Effects.Nothing, optional = false) {
                        val chosen = targets(TargetFilter.Creature, optional = true,
                            dynamicMaxCount = DynamicAmounts.storedNumber("vowels"))
                        effect = Effects.ForEachTargetOf(chosen,
                            Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity))
                    })
            }
            chooseOption("Tightrope")
            chooseOption("Blue Tightrope Bear")
            resolve()
            val requirement = pending<ChooseTargetsDecision>().targetRequirements.single()
            requirement.minTargets shouldBe 0
            requirement.maxTargets shouldBe 3
            chooseTargets(others[0], others[2])
            resolve()
            others.map { it.inGraveyard } shouldBe listOf(true, false, true)
        }

        rule("123.7", "a sticker placed in a graveyard grants a permission there and its extra payment is required") {
            revealSheets(1)
            val card = you.hasInGraveyard(creature(1, 1, cost = "{1}"))
            opponent.controls(static(LoseAllAbilities.cardsInGraveyards()))
            you.does(Effects.PutSticker(StickerKind.ABILITY, filter = Filter.Creature,
                zone = Zone.GRAVEYARD, freeUpTo = DynamicAmounts.fixed(5)))
            choose(card)
            chooseOption("paying 2 life")
            val newer = opponent.controls(static(LoseAllAbilities.cardsInGraveyards()))
            illegal { you.casts(card) }
            you.does(newer) { Effects.Destroy(it) }
            you.resolves(card)
            you.life shouldBe 18
            card.onBattlefield shouldBe true
        }

        rule("123.3", "an art sticker triggers the matching placement abilities, and declining does not") {
            revealSheets(1)
            val bear = you.controls(creature(2, 2) {
                triggeredAbility {
                    trigger = Triggers.you.placesSticker(StickerKind.ART, onSelf = true)
                    effect = Effects.GainLife(1)
                }
                triggeredAbility {
                    trigger = Triggers.you.placesSticker(onCreature = true)
                    effect = Effects.GainLife(2)
                }
            })
            you.does(bear) { Effects.PutSticker(StickerKind.ART, it) }
            chooseOption("Skip sticker")
            resolve()
            you.life shouldBe 20
            you.does(Effects.PutSticker(StickerKind.ART))
            choose(bear)
            chooseOption("Art 1")
            resolve()
            you.life shouldBe 23
        }

        rule("123.7", "a sticker that prints a keyword twice grants two instances") {
            revealSheets(4, 22)
            val bear = you.controls(creature(1, 1))
            for (keyword in listOf("Exalted", "Prowess")) {
                you.does(bear) { Effects.PutSticker(StickerKind.ABILITY, it, freeUpTo = DynamicAmounts.fixed(2)) }
                chooseOption(keyword)
            }
            you.resolves(artifact())
            bear.stats shouldBe (3 to 3)
            attack(bear)
            resolve()
            bear.stats shouldBe (5 to 5)
        }

        fact("a sticker that makes a permanent a 13/13 Eldrazi creature keeps its other types") {
            revealSheets(28)
            val bear = you.controls(creature(2, 2, type = "Creature — Elk"))
            you.does(bear) { Effects.PutSticker(StickerKind.ABILITY, it, freeUpTo = DynamicAmounts.fixed(5)) }
            chooseOption("13/13")
            you.resolves(creature(1, 1))
            bear.stats shouldBe (13 to 13)
            matching(creatures.withSubtype("Eldrazi")) shouldBe setOf(bear)
            matching(creatures.withSubtype("Elk")) shouldBe setOf(bear)
            advanceToNextTurn()
            bear.stats shouldBe (2 to 2)
            matching(creatures.withSubtype("Eldrazi")) shouldBe emptySet()
        }

        fact("a face-down spell has no mana cost to count generic mana in") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts()
                    effect = Effects.GainLife(DynamicAmounts.propertyOf(
                        EffectTarget.TriggeringEntity, EntityNumericProperty.GenericManaAmount
                    ))
                }
            })
            you.resolves(creature(1, 1, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) }, paying = "{3}") {
                copy(castFaceDown = true)
            }
            you.life shouldBe 20
        }

        fact("spells contribute their generic mana symbols, including X on the stack") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.casts()
                    effect = Effects.GainLife(DynamicAmounts.propertyOf(
                        EffectTarget.TriggeringEntity, EntityNumericProperty.GenericManaAmount
                    ))
                }
            })
            you.resolves(creature(1, 1, cost = "{X}{2}{G}"), x = 3)
            you.life shouldBe 25
        }

        fact("colorless mana reserved for noncreature spells cannot pay for a creature") {
            you.does(Effects.AddColorlessMana(2, ManaRestriction.NoncreatureSpellsOnly))
            illegal { you.casts(creature(1, 1, cost = "{2}"), paying = "") }
            you.resolves(artifact("{2}"), paying = "")
        }

        fact("nor for the cost of an activated ability") {
            val source = you.controls(artifact { activatedAbility { cost = Costs.Mana("{2}"); effect = Effects.GainLife(1) } })
            you.does(Effects.AddColorlessMana(2, ManaRestriction.NoncreatureSpellsOnly))
            illegal { you.activates(source) }
        }
    }

    section("Control") {
        val teams = Format.TwoHeadedGiant()
        fun Game.teammateTakes(attacker: Obj, take: (Seat) -> Unit) {
            attack(attacker, defender = seats[2])
            matching(creatures.attacking()) shouldBe setOf(attacker)
            take(seats[1])
            attacker.controller shouldBe seats[1]
            matching(creatures.attacking()) shouldBe emptySet()
        }
        rule("506.4", "an attacker given to a teammate leaves combat", players = 4, format = teams) {
            val attacker = you.controls(creature(1, 1))
            teammateTakes(attacker) { mate -> you.does(attacker, mate) { it, recipient -> Effects.GiveControl(it, recipient) } }
        }
        rule("506.4", "and so does one a teammate takes", players = 4, format = teams) {
            val attacker = you.controls(creature(1, 1))
            teammateTakes(attacker) { mate -> mate.does(attacker) { Effects.GainControl(it) } }
        }
        rule("506.4", "or swaps for something of theirs", players = 4, format = teams) {
            val attacker = you.controls(creature(1, 1))
            val theirs = seats[1].controls(creature(2, 2))
            teammateTakes(attacker) { you.does(attacker, theirs) { a, b -> Effects.ExchangeControl(a, b) } }
        }
        rule("506.4", "or takes with an Aura", players = 4, format = teams) {
            val attacker = you.controls(creature(1, 1))
            teammateTakes(attacker) { mate ->
                mate.resolves(aura { keywords(Keyword.FLASH); staticAbility { ability = ControlEnchantedPermanent } }, attacker)
            }
        }
        rule("506.4", "or gets back when what took it ends", players = 4, format = teams) {
            val attacker = seats[1].controls(creature(1, 1))
            val thief = you.controls(creature(2, 2) {
                activatedAbility {
                    cost = Costs.Free
                    val it = target(TargetFilter.Creature)
                    effect = Effects.GainControl(it, Duration.WhileYouControlSource("Thief")) then
                        Effects.GrantKeyword(Keyword.HASTE, it)
                }
            })
            you.activates(thief, attacker)
            resolve()
            attacker.controller shouldBe you
            teammateTakes(attacker) { you.does(thief) { Effects.Destroy(it) } }
        }
        rule("506.4", "and a blocker a teammate takes stops blocking", players = 4, format = teams) {
            val attacker = you.controls(creature(3, 3))
            val blocker = seats[2].controls(creature(2, 2))
            attack(attacker, defender = seats[2])
            block(blocker to attacker)
            seats[3].does(blocker) { Effects.GainControl(it) }
            matching(creatures.blocking()) shouldBe emptySet()
            matching(StatePredicate.IsBlocked) shouldBe setOf(attacker)
        }
        fact("given, exchanged, or taken by whoever's turn it is") {
            val mine = you.controls(creature(1, 1))
            val theirs = opponent.controls(creature(2, 2))
            you.does(mine, theirs) { a, b -> Effects.ExchangeControl(a, b) }
            listOf(mine.controller, theirs.controller) shouldBe listOf(opponent, you)
            you.does(theirs, opponent) { permanent, player -> Effects.GiveControl(permanent, player) }
            theirs.controller shouldBe opponent
            you.does(theirs) { Effects.GiveControl(it, EffectTarget.PlayerRef(Player.ActivePlayer)) }
            theirs.controller shouldBe you
        }
        fact("held by whoever has the most life") {
            val idol = you.controls(artifact {
                activatedAbility { cost = Costs.Free; effect = Effects.GainControlByMostLife() }
            })
            opponent.life = 25
            you.activates(idol)
            resolve()
            idol.controller shouldBe opponent
        }
        rule("108.3", "ownership rarely changes, but it can") {
            val card = opponent.hasInExile(creature(1, 1))
            you.does(card) { Effects.ChangeOwnership(it) }
            card.owner shouldBe you
        }
        fact("by whoever has the most creatures of a type") {
            val orb = you.controls(artifact())
            repeat(2) { opponent.controls(creature(1, 1, type = "Creature — Cleric")) }
            you.controls(creature(1, 1, type = "Creature — Cleric"))
            you.does(orb) { Effects.GainControlByMostOfSubtype(Subtype.CLERIC, it) }
            orb.controller shouldBe opponent
        }
        fact("whoever has the least life, or one of them you choose", players = 3) {
            val keeper = you.controls(creature(4, 4) { activatedAbility { cost = Costs.Free; effect = Effects.GainControlByLowestLife() } })
            opponent.life = 10
            thirdPlayer.life = 10
            you.activates(keeper)
            resolve()
            if (decision is ChooseOptionDecision) chooseOption("Player 3") else choose(thirdPlayer)
            resolve()
            keeper.controller shouldBe thirdPlayer
        }
        rule("611.2b", "for as long as you control something, which does nothing once that is over") {
            fun thief() = creature(2, 2) { triggeredAbility {
                trigger = Triggers.self.enters()
                val it = target(TargetFilter.CreatureOpponentControls)
                effect = Effects.GainControl(it, Duration.WhileYouControlSource("Thief"))
            } }
            val (bear, giant) = opponent.controls(creature(2, 2)) to opponent.controls(creature(5, 5))
            val late = you.casts(thief())
            resolveTop()
            chooseTargets(bear)
            opponent.does(late) { Effects.Destroy(it) }
            resolve()
            bear.controller shouldBe opponent
            val back = you.casts(thief())
            resolveTop()
            chooseTargets(bear)
            you.casts(targeting(TargetFilter.Creature) { Effects.Move(it, Zone.EXILE) then Effects.Move(it, Zone.BATTLEFIELD) }, back)
            resolveTop()
            chooseTargets(giant)
            resolve()
            (bear.controller to giant.controller) shouldBe (opponent to you)
            opponent.does(back) { Effects.Destroy(it) }
            giant.controller shouldBe opponent
        }
        rule("611.2a", "for good, even while already holding it until end of turn") {
            val bear = opponent.controls(creature(2, 2))
            you.does(bear) { Effects.GainControl(it, Duration.EndOfTurn) }
            you.does(bear) { Effects.GainControl(it) }
            advanceTo(Step.UPKEEP, opponent)
            bear.controller shouldBe you
        }
        rule("611.2b", "for as long as the Aura that brought it is attached") {
            you.controls(enchantment { triggeredAbility {
                trigger = Triggers.a(Filter.Enchantment.withSubtype("Aura")).becomesAttached(Filter.Creature.opponentControls(), controller = Player.You)
                effect = Effects.GainControl(EffectTarget.AttachedToTriggeringPermanent, duration = Duration.WhileSourceAttachedToAffected)
            } })
            val bear = opponent.controls(creature(2, 2))
            val charm = you.resolves(aura(), bear)
            bear.controller shouldBe you
            you.does(charm) { Effects.Destroy(it) }
            bear.controller shouldBe opponent
        }
    }

    section("Zones") {
        fact("exiled or removed until something leaves the battlefield") {
            val bear = opponent.controls(creature(1, 1))
            val jail = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Free
                    val t = target(TargetFilter.Creature)
                    effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
                }
            })
            you.activates(jail, bear)
            resolve()
            bear.zone shouldBe Zone.EXILE
            you.does(jail) { Effects.Destroy(it) }
            bear.onBattlefield shouldBe true
        }
        rule("610.3", "exiled until something leaves, when it leaves with its owner", players = 3) {
            val bear = opponent.controls(creature(2, 2))
            val jail = you.resolves(enchantment {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    val t = target(TargetFilter.CreatureOpponentControls)
                    effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
                }
            })
            chooseTargets(bear)
            resolve()
            (jail.zone to bear.zone) shouldBe (Zone.BATTLEFIELD to Zone.EXILE)
            you.takes { Concede(it) }
            bear.onBattlefield shouldBe true
            bear.controller shouldBe opponent
        }
        rule("800.4d", "exiled for a trigger to return, but not when that trigger's controller left the game", players = 3) {
            val bear = opponent.controls(creature(2, 2))
            you.resolves(enchantment {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    val t = target(TargetFilter.CreatureOpponentControls)
                    effect = Effects.ExileLinkedToSource(t)
                }
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.ReturnLinkedExileUnderOwnersControl()
                }
            })
            chooseTargets(bear)
            resolve()
            bear.zone shouldBe Zone.EXILE
            you.takes { Concede(it) }
            resolve()
            bear.zone shouldBe Zone.EXILE
        }
        rule("607.2a", "exiled for a trigger to return, for good when that trigger has already come and gone") {
            val bear = opponent.controls(creature(2, 2))
            val hunter = you.casts(creature(1, 3) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    val t = target(TargetFilter.CreatureOpponentControls)
                    effect = Effects.ExileLinkedToSource(t)
                }
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.ReturnLinkedExileUnderOwnersControl()
                }
            })
            resolveTop()
            chooseTargets(bear)
            opponent.does(hunter) { Effects.Destroy(it) }
            resolve()
            bear.zone shouldBe Zone.EXILE
        }
        fact("a library position of its owner's choice") {
            val bear = opponent.controls(creature(1, 1))
            you.does(bear) { Effects.PutOnTopOrBottomOfLibrary(it) }
            decision!!.playerId shouldBe opponent.id
            chooseOption("Bottom")
            opponent.library.last() shouldBe bear
        }
        fact("everyone returns a permanent") {
            val (mine, theirs) = you.controls(creature(1, 1)) to opponent.controls(creature(1, 1))
            you.does(Effects.EachPlayerReturnPermanentToHand())
            if (decision != null) choose(mine)
            if (decision != null) choose(theirs)
            listOf(mine.zone, theirs.zone) shouldBe listOf(Zone.HAND, Zone.HAND)
        }
        fact("everything opponents have in their graveyards") {
            val (mine, theirs) = you.hasInGraveyard(land()) to opponent.hasInGraveyard(land())
            you.does(Effects.ExileOpponentsGraveyards())
            listOf(mine.zone, theirs.zone) shouldBe listOf(Zone.GRAVEYARD, Zone.EXILE)
        }
        fact("creatures that died this turn come back to hand") {
            val old = you.hasInGraveyard(creature(1, 1))
            advanceToNextTurn()
            val bear = you.controls(creature(1, 1))
            you.does(bear) { Effects.Destroy(it) }
            you.does(Effects.ReturnCreaturesPutInGraveyardThisTurn())
            bear.zone shouldBe Zone.HAND
            old.inGraveyard shouldBe true
        }
        fact("every card with the same name comes back") {
            val rat = creature(1, 1)
            val rats = List(3) { you.hasInGraveyard(rat) }
            you.does(rats[0]) { Effects.ReturnSameNamedFromGraveyard(it) }
            rats.count { it.onBattlefield || it.zone == Zone.HAND } shouldBe 3
        }
        rule("701.65a", "a creature is exiled and its owner may play it") {
            val bear = opponent.controls(creature(1, 1, cost = "{1}"))
            you.does(bear) { Effects.ExileAndGrantOwnerPlayPermission(it, opponentCostIncrease = 2) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.casts(bear, paying = "{3}")
        }
        fact("sacrificed, but not itself, or so many for each player, or by its controller") {
            val taskmaster = you.controls(creature(4, 3) { activatedAbility { cost = Costs.Free; effect = Effects.SacrificeOwn(Filter.Creature, excludeSource = true) } })
            you.activates(taskmaster)
            resolve()
            taskmaster.onBattlefield shouldBe true
            val snack = you.controls(creature(1, 1))
            you.activates(taskmaster)
            resolve()
            listOf(taskmaster.onBattlefield, snack.onBattlefield) shouldBe listOf(true, false)
            val theirs = opponent.controls(creature(1, 1))
            you.does(theirs) { Effects.SacrificeTarget(it, sacrificedByItsController = true) }
            theirs.inGraveyard shouldBe true
            repeat(2) { opponent.controls(artifact()) }
            repeat(2) { you.controls(artifact()) }
            you.does(Effects.Sacrifice(Filter.Artifact, DynamicAmounts.battlefield(Player.You, Filter.Artifact.tapped()).count(), EffectTarget.PlayerRef(Player.ActivePlayerFirst), countPerPlayer = true))
            listOf(you, opponent).map { seat -> seat.battlefield.count { !it.isCreature } } shouldBe listOf(2, 2)
        }
        rule("609.3", "sacrificed: so many attacking creatures, or as many as there are") {
            val ends = instant {
                val player = target(Targets.Player)
                effect = Effects.Sacrifice(Filter.Creature.attacking(), 2, player)
            }
            val creatures = List(4) { you.controls(creature(1, 1)) }
            val (one, two, three, home) = creatures
            opponent.resolves(ends, you)
            you.creatures.toSet() shouldBe creatures.toSet()
            attack(one, two, three)
            opponent.resolves(ends, you)
            pending<SelectCardsDecision>().let { seat(it.playerId) to it.options.toSet() } shouldBe (you to setOf(one.id, two.id, three.id))
            choose(one, three)
            you.creatures.toSet() shouldBe setOf(two, home)
            opponent.resolves(ends, you)
            you.creatures shouldBe listOf(home)
        }
        rule("107.1a", "sacrificed: half of what each player controls, rounded up, of all but one type") {
            val nonDemon = Filter.Permanent.notSubtype(Subtype.DEMON)
            for (seat in seats) seat.controls(creature(7, 6, type = "Creature — Demon"))
            val lands = List(3) { you.controls(land()) }
            val relic = opponent.controls(artifact())
            you.does(Effects.Sacrifice(
                nonDemon, DynamicAmounts.battlefield(Player.You, nonDemon).count() divRoundedUp 2, EffectTarget.PlayerRef(Player.Each), countPerPlayer = true
            ))
            pending<SelectCardsDecision>().options.toSet() shouldBe lands.map { it.id }.toSet()
            choose(lands[0], lands[2])
            (lands + relic).map { it.onBattlefield } shouldBe listOf(false, true, false, false)
            seats.map { it.creatures.size } shouldBe listOf(1, 1)
        }
        rule("701.19a", "a regeneration shield outlasts the ability that made it") {
            val troll = you.controls(creature(2, 2) {
                staticAbility {
                    condition = Conditions.EmptyHand
                    ability = GrantActivatedAbility(grantedActivatedAbility { cost = Costs.Free; effect = Effects.Regenerate(EffectTarget.Self) }, Group.source())
                }
            })
            you.activates(troll)
            resolve()
            you.holds(land())
            illegal { you.activates(troll) }
            opponent.resolves(destroySpell, troll)
            (troll.onBattlefield to troll.isTapped) shouldBe (true to true)
            opponent.resolves(destroySpell, troll)
            troll.inGraveyard shouldBe true
        }
        rule("701.19c", "destroyed without regeneration") {
            fun troll() = you.controls(creature(2, 2)).also { troll -> you.does(troll) { Effects.Regenerate(it) } }
            val first = troll()
            you.does(Effects.DestroyAll(Filter.Creature))
            first.onBattlefield shouldBe true
            you.does(Effects.DestroyAll(Filter.Creature, noRegenerate = true))
            first.inGraveyard shouldBe true
            val second = troll()
            you.does(Effects.ForEachInGroup(Group(Filter.Creature), Effects.Move(EffectTarget.IterationEntity, Zone.GRAVEYARD, byDestruction = true), noRegenerate = true))
            second.inGraveyard shouldBe true
        }
        fact("each controller gets tokens for the creatures they controlled that were actually destroyed") {
            val stolen = opponent.controls(creature(2, 2))
            you.does(stolen) { Effects.GainControl(it) }
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            val troll = opponent.controls(creature(3, 3))
            opponent.does(troll) { Effects.Regenerate(it) }
            val survivor = opponent.controls(creature(4, 4, Keyword.INDESTRUCTIBLE))

            you.does(Effects.Pipeline {
                val all = gather(Filter.Creature)
                val controllers = captureControllers(all)
                val dead = moveTracked(
                    all, CardDestination.ToZone(Zone.GRAVEYARD),
                    moveType = MoveType.Destroy, noRegenerate = true
                )
                forEachCaptured(dead, all, controllers) { count ->
                    run(Effects.CreateToken(
                        count = count.amount, power = 1, toughness = 1,
                        creatureTypes = setOf("Spirit"), controller = EffectTarget.Controller
                    ))
                }
            })

            opponent.graveyard shouldContainAll listOf(stolen, troll)
            survivor.onBattlefield shouldBe true
            you.tokens.map { it.subtypes } shouldBe List(2) { setOf("Spirit") }
            opponent.tokens.single().subtypes shouldBe setOf("Spirit")
        }
        rule("702.12b", "all at once, so whoever makes the rest indestructible still does as it dies") {
            val captain = you.controls(creature(2, 2) { staticAbility { ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Group(Filter.Creature.youControl()).other()) } })
            val (before, after) = List(2) { you.controls(creature(1, 1)) }
            you.does(Effects.DestroyAll(Filter.Creature))
            listOf(captain, before, after).map { it.onBattlefield } shouldBe listOf(false, true, true)
        }
        fun destroyBoth() = instant { targets(TargetFilter.Creature, count = 2); effect = Effects.Pipeline { destroy(gather(CardSource.ChosenTargets)) } }
        rule("608.2f", "two targets at once, whichever of them makes the other indestructible") {
            for (captainFirst in listOf(true, false)) {
                val captain = opponent.controls(creature(2, 2) { staticAbility { ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Group(Filter.Creature.youControl()).other()) } })
                val bear = opponent.controls(creature(1, 1))
                val both = listOf(captain, bear).let { if (captainFirst) it else it.reversed() }
                you.resolves(destroyBoth(), *both.toTypedArray())
                (captain.zone to bear.zone) shouldBe (Zone.GRAVEYARD to Zone.BATTLEFIELD)
            }
        }
        rule("608.2b", "of two targets, only the one that is still legal") {
            val (warded, bear) = List(2) { opponent.controls(creature(2, 2)) }
            you.casts(destroyBoth(), warded, bear)
            opponent.does(warded) { Effects.GrantKeyword(Keyword.HEXPROOF, it) }
            resolve()
            (warded.zone to bear.zone) shouldBe (Zone.BATTLEFIELD to Zone.GRAVEYARD)
        }
        fact("destroyed, but not the target, or not the one that triggered it") {
            val bears = List(3) { opponent.controls(creature(2, 2)) }
            you.does(bears[0]) { Patterns.Group.destroyAll(Group(Filter.Creature).otherThanTarget()) }
            bears.map { it.onBattlefield } shouldBe listOf(true, false, false)
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Creature).enters(); effect = Effects.DestroyAll(Filter.Creature, excludeTriggering = true) } })
            val new = you.resolves(creature(1, 1))
            listOf(bears[0], new).map { it.onBattlefield } shouldBe listOf(false, true)
        }
        rule("610.3b", "exiled until something leaves, which has already left: not at all") {
            val bear = opponent.controls(creature(2, 2))
            val jailer = you.casts(creature(1, 1) { triggeredAbility { trigger = Triggers.self.enters(); val it = target(TargetFilter.CreatureOpponentControls); effect = Effects.MoveUntilSourceLeaves(it, Zone.EXILE) } })
            resolveTop()
            chooseTargets(bear)
            opponent.does(jailer) { Effects.Destroy(it) }
            resolve()
            bear.onBattlefield shouldBe true
        }
        rule("400.3", "destroyed, and the cards that went to your graveyard returned: those you own, whoever controlled them") {
            val (mine, lent) = List(2) { you.controls(enchantment()) }
            val (theirs, borrowed) = List(2) { opponent.controls(enchantment()) }
            opponent.does(lent) { Effects.GainControl(it) }
            you.does(borrowed) { Effects.GainControl(it) }
            (lent.controller to borrowed.controller) shouldBe (opponent to you)
            you.does(Effects.Pipeline {
                val destroyed = moveTracked(gather(Filter.Enchantment, player = Player.Each), CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
                move(filter(destroyed, Filter.Permanent.nontoken().ownedByYou().currentlyIn(Zone.GRAVEYARD)), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            })
            you.battlefield.toSet() shouldBe setOf(mine, lent)
            opponent.battlefield shouldBe emptyList()
            opponent.graveyard.toSet().containsAll(listOf(theirs, borrowed)) shouldBe true
        }
        rule("111.6", "a token put on top of a library does not count as its top card") {
            val card = you.hasOnTopOfLibrary(land())
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            you.does(Effects.Pipeline {
                val tokens = gather(CardSource.BattlefieldMatching(Filter.Token, Player.You))
                toLibraryTop(tokens, order = CardOrder.Preserve)
                toHand(gather(CardSource.TopOfLibrary(tokens.count)))
            })
            card.zone shouldBe Zone.HAND
        }
        rule("111.8", "destroyed together and returned, except the token") {
            val bear = opponent.controls(creature(2, 2))
            opponent.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            val token = opponent.tokens.single()
            you.casts(instant {
                targets(TargetFilter.Creature, count = 2)
                effect = Effects.Pipeline {
                    val dead = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
                    move(dead, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                }
            }, bear, token)
            resolve()
            you.battlefield shouldBe listOf(bear)
        }
    }

    section("Status") {
        rule("702.26b", "phased-out permanents are treated as though they don't exist") {
            val bear = you.controls(creature(1, 1))
            val exile = you.controls(enchantment {
                activatedAbility {
                    cost = Costs.Free
                    val t = target(TargetFilter.Creature)
                    effect = Effects.PhaseOutUntilLeaves(t)
                }
                triggeredAbility { trigger = Triggers.self.leaves(); effect = Effects.PhaseInLinkedToSource() }
            })
            you.activates(exile, bear)
            resolve()
            you.creatures shouldBe emptyList()
            you.does(exile) { Effects.Destroy(it) }
            you.creatures shouldBe listOf(bear)
        }
        rule("610.4c", "nothing phases out until something leaves that already left, even if it is back") {
            val (first, second) = List(2) { opponent.controls(creature(1, 1)) }
            val cell = you.casts(enchantment {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    val t = target(TargetFilter.Creature)
                    effect = Effects.PhaseOutUntilLeaves(t)
                }
            })
            resolveTop()
            chooseTargets(first)
            opponent.does(cell) { Effects.Exile(it) then Effects.Move(it, Zone.BATTLEFIELD) }
            chooseTargets(second)
            resolve()
            opponent.creatures shouldBe listOf(first)
        }
        rule("610.4", "what phases out until it leaves can phase out with the rest") {
            val clock = you.controls(creature(0, 4) {
                activatedAbility {
                    cost = Costs.Free
                    effect = Effects.Pipeline {
                        run(Effects.ForEachInCollection(gather(Filter.Creature), Effects.PhaseOutUntilLeaves(EffectTarget.IterationEntity)))
                    }
                }
            })
            opponent.controls(creature(1, 1))
            you.activates(clock)
            resolve()
            (you.creatures + opponent.creatures) shouldBe emptyList()
        }
        fact("the phasing event happens early") {
            val bear = you.controls(creature(1, 1, Keyword.PHASING))
            you.does(Effects.PerformPhasing(creatures))
            you.creatures shouldBe emptyList()
            you.does(Effects.PerformPhasing(creatures))
            you.creatures shouldBe listOf(bear)
        }
        rule("708.2", "a creature turned face down is a 2/2 with no name, and it can be turned back") {
            val giant = you.controls(creature(5, 5, Keyword.FLYING, cost = "{G}"))
            you.does(giant) { Effects.TurnFaceDown(it) }
            giant.stats shouldBe (2 to 2)
            giant.colors shouldBe emptySet()
            you.does(giant) { Effects.LookAtFaceDown(it, FaceDownLookScope.SINGLE_TARGET) }
            you.does(giant) { Effects.RevealFaceDownPermanent(it) }
            giant.stats shouldBe (2 to 2)
            you.does(giant) { Effects.TurnFaceUp(it) }
            giant.stats shouldBe (5 to 5)
        }
        fact("face-down text can cast a noted spell, and the card is exiled on departure") {
            val spell = you.hasInGraveyard(instant("{3}") { effect = Effects.GainLife(2) })
            val key = ChosenSlot("original")
            you.does(spell) {
                val recast = grantedTriggeredAbility {
                    trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
                    effect = Effects.Pipeline {
                        run(Effects.CastFromCollectionWithoutPayingCost(copyCardNamed(key)))
                    }
                }
                Effects.Move(
                    it, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD, faceDown = FaceDownMode.HIDDEN,
                    entersWith = EntersWithCharacteristics(
                        power = 3, toughness = 3, faceDownTriggers = listOf(recast),
                        faceDownExileOnLeave = true,
                    ).notingNameAs(key),
                )
            }
            spell.stats shouldBe (3 to 3)
            you.does(spell) { Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent), damageSource = it) }
            resolve()
            you.life shouldBe 22
            you.does(spell) { Effects.CreateTokenCopyOfTarget(it) }
            val copy = you.tokens.single()
            copy.stats shouldBe (3 to 3)
            you.does(copy) { Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent), damageSource = it) }
            resolve()
            // The copy has the trigger, but not the name the original noted.
            you.life shouldBe 22
            you.does(spell) { Effects.ReturnToHand(it) }
            spell.zone shouldBe Zone.EXILE
        }
        rule("701.27a", "transforming shows the other face") {
            val wolf = you.controls(CardDefinition.doubleFacedCreature(creature(1, 1, cost = "{1}"), creature(4, 4, cost = "")))
            you.does(wolf) { Effects.Transform(it) }
            wolf.stats shouldBe (4 to 4)
            you.does(wolf) { Effects.Transform(it) }
            wolf.stats shouldBe (1 to 1)
        }
    }

    section("Attaching") {
        fun moveAttachments(host: EffectTarget) = Effects.Pipeline {
            val attachments = gather(CardSource.AttachedTo(host, Filter.Permanent.withAnySubtype("Aura", "Equipment")))
            run(Effects.ReturnToHand(host))
            run(Effects.ForEachInCollection(attachments, Effects.GainControl(EffectTarget.IterationEntity)))
            run(Effects.AttachAllToChosenHost(attachments))
        }
        rule("701.3a", "choose one legal host for every attachment before state-based actions") {
            val original = you.controls(creature(1, 1))
            val other = opponent.controls(creature(1, 1, Keyword.HEXPROOF))
            val mantle = you.resolves(aura { staticAbility { ability = ModifyStats(0, 2) } }, original)
            val sword = opponent.controls(equipment { staticAbility { ability = ModifyStats(2, 0) } })
            you.does(sword, original) { e, c -> Effects.AttachTargetEquipmentToCreature(e, c) }
            you.does(original) { moveAttachments(it) }
            choose(other)
            resolve()
            original.zone shouldBe Zone.HAND
            sword.controller shouldBe you
            mantle.onBattlefield shouldBe true
            other.stats shouldBe (3 to 3)
        }
        rule("701.3b", "without a common legal host even the unrestricted attachment stays unattached") {
            val original = you.controls(creature(1, 1))
            val other = opponent.controls(creature(1, 1))
            val mantle = you.resolves(aura(enchants = TargetFilter.CreatureYouControl), original)
            val sword = opponent.controls(equipment { staticAbility { ability = ModifyStats(2, 0) } })
            you.does(sword, original) { e, c -> Effects.AttachTargetEquipmentToCreature(e, c) }
            you.does(original) { moveAttachments(it) }
            decision shouldBe null
            sword.controller shouldBe you
            mantle.inGraveyard shouldBe true
            other.power shouldBe 1
        }
        rule("701.3a", "an Equipment moves onto a creature") {
            val (one, other) = List(2) { you.controls(creature(1, 1)) }
            val sword = you.controls(equipment { staticAbility { ability = ModifyStats(2, 0) } })
            you.does(sword, one) { e, c -> Effects.AttachTargetEquipmentToCreature(e, c) }
            one.power shouldBe 3
            you.does(sword) { Effects.AttachToChosenHost(it, allowCurrentHost = true) }
            choose(one)
            listOf(one.power, other.power) shouldBe listOf(3, 1)
            you.does(sword) { Effects.AttachToChosenHost(it) }
            choose(other)
            listOf(one.power, other.power) shouldBe listOf(1, 3)
        }
        fact("put onto the battlefield attached") {
            val bear = you.controls(creature(1, 1))
            val sword = you.hasInGraveyard(equipment { staticAbility { ability = ModifyStats(2, 0) } })
            you.does(sword) { Effects.PutOntoBattlefieldAttachedToChosen(it) }
            if (decision != null) choose(bear)
            bear.power shouldBe 3
        }
        rule("701.3b", "an Aura moves to another permanent its host's controller has, if there is one it can enchant") {
            val host = opponent.controls(creature(1, 1))
            val curse = you.resolves(aura { staticAbility { ability = ModifyStats(2, 0) } }, host)
            val mine = you.controls(creature(1, 1))
            opponent.controls(artifact())
            fun move() = you.resolves(instant {
                val aura = target(TargetFilter.Enchantment)
                effect = Effects.Pipeline {
                    val current = gather(Filter.Permanent.hasAttached(Filter.Any.withStatePredicate(StatePredicate.IsEntity(aura))))
                    val controller = storePlayer(Player.ControllerOf("that permanent", current.asTarget))
                    run(Effects.AttachToChosenHost(aura, Filter.Permanent.targetPlayerControls(controller.asTarget)))
                }
            }, curse)
            move()
            (decision to host.power) shouldBe (null to 3)
            val other = opponent.controls(creature(1, 1))
            move()
            pending<ChooseTargetsDecision>().let { it.playerId to it.legalTargets.values.flatten() } shouldBe (you.id to listOf(other.id))
            chooseTargets(other)
            listOf(host, other, mine).map { it.power } shouldBe listOf(1, 3, 1)
            curse.controller shouldBe you
        }
        fact("moved at random onto another creature, without asking") {
            val bears = List(3) { you.controls(creature(1, 1)) }
            val sword = you.controls(equipment { staticAbility { ability = ModifyStats(2, 0) } })
            you.does(sword, bears[0]) { e, c -> Effects.AttachTargetEquipmentToCreature(e, c) }
            you.does(sword) { Effects.AttachToChosenHost(it, random = true) }
            decision shouldBe null
            (bears[0].power to bears.sumOf { it.power!! }) shouldBe (1 to 5)
        }
    }

    section("Tokens") {
        fact("a partial reprint sheet keeps its own matching art and falls back to the original token identity") {
            val art = TokenArtRegistry()
            val colorless = TokenPrinting("Thopter", "first", 1, 1, emptySet())
            art.register("OLD", listOf(colorless, colorless.copy(imageUri = "second")))
            art.register("NEW", listOf(colorless.copy(imageUri = "blue", colors = setOf(Color.BLUE))))
            art.register("OTHER", listOf(TokenPrinting("Knight", "knight")))

            fun images(set: String, colors: Set<Color> = emptySet()) =
                art.resolveAll("Maker#OLD-1", "Thopter", 1, 1, colors, set)

            images("OTHER") shouldBe listOf("first", "second")
            images("NEW") shouldBe listOf("first", "second")
            images("NEW", setOf(Color.BLUE)) shouldBe listOf("blue")
            images("NEW", setOf(Color.RED)) shouldBe listOf("blue")
        }

        rule("701.16a", "investigating makes a Clue") {
            you.does(Effects.Investigate(2))
            you.tokens.map { it.subtypes } shouldBe List(2) { setOf("Clue") }
        }
        rule("303.7", "a Role is an Aura token attached to a creature") {
            val bear = you.controls(creature(1, 1))
            you.does(bear) { Effects.CreateRoleToken("Monster Role", it) }
            bear.stats shouldBe (2 to 2)
        }
        fact("different ones created together") {
            you.does(Effects.CreateTokensTogether(
                Effects.CreateToken(1, 1, creatureTypes = setOf("Soldier")), Effects.CreateToken(2, 2, creatureTypes = setOf("Knight"))))
            you.tokens.map { it.stats }.toSet() shouldBe setOf(1 to 1, 2 to 2)
        }
        rule("101.4", "of different kinds that players choose: all choose first, then the tokens enter together") {
            you.resolves(instant {
                val greeting = grantedTriggeredAbility { trigger = Triggers.another(Filter.Creature).enters(); effect = gainLife() }
                fun token(type: String, count: Amount) =
                    Effects.CreateToken(count, 1, 1, creatureTypes = setOf(type), triggeredAbilities = listOf(greeting))
                effect = Effects.Pipeline {
                    val elves = collectFrom(Player.ActivePlayerFirst) {
                        runStoringCollection { Effects.ChooseAction(listOf(
                            EffectChoice("Elf", Effects.StorePlayerIn(it)), EffectChoice("Goblin", Effects.Nothing))) }
                    }
                    forEachPlayer(Player.ActivePlayerFirst) {
                        val elf = DynamicAmounts.tallyIn(elves)
                        run(Effects.CreateTokensTogether(token("Elf", elf), token("Goblin", 1 - elf)))
                    }
                }
            })
            chooseOption(1)
            seats.flatMap { it.tokens }.shouldBeEmpty()
            chooseOption(0)
            resolve()
            seats.map { it.tokens.single().name } shouldBe listOf("Goblin Token", "Elf Token")
            // Each token saw the other enter.
            seats.map { it.life } shouldBe listOf(21, 21)
        }
        fact("a creature with as many counters as something counts") {
            repeat(2) { you.controls(creature(1, 1)) }
            val ooze = Effects.CreateToken(0, 0, creatureTypes = setOf("Ooze")) as CreateTokenEffect
            you.does(ooze.copy(dynamicInitialCounters = mapOf(CounterType.PLUS_ONE_PLUS_ONE to DynamicAmounts.battlefield(Player.You, creatures).count())))
            you.tokens.single().stats shouldBe (2 to 2)
        }
        fact("a copy of a permanent you choose, or of the equipped creature") {
            val bear = you.controls(creature(3, 3))
            you.controls(creature(1, 1))
            you.does(Effects.CreateTokenCopyOfChosenPermanent(creatures))
            choose(bear)
            you.tokens.single().stats shouldBe (3 to 3)
            val sword = you.controls(equipment {
                activatedAbility { cost = Costs.Free; effect = Effects.CreateTokenCopyOfTarget(EffectTarget.EquippedCreature) }
            })
            you.does(sword, bear) { e, c -> Effects.AttachTargetEquipmentToCreature(e, c) }
            you.activates(sword, index = 1)
            resolve()
            you.tokens.size shouldBe 2
        }
        rule("701.44a", "exploring reveals a card, and grows for a nonland") {
            val scout = you.controls(creature(1, 1))
            val card = you.hasOnTopOfLibrary(creature(1, 1))
            you.does(scout) { Effects.Explore(it) }
            no()
            scout.counters() shouldBe 1
            card.inGraveyard shouldBe true
            you.hasOnTopOfLibrary(land()).let { land ->
                you.does(scout) { Effects.Explore(it) }
                land.zone shouldBe Zone.HAND
            }
        }
        rule("111.3", "with abilities of their own: for mana, static, and prowess") {
            you.resolves(instant { effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"),
                activatedAbilities = listOf(grantedActivatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }),
                staticAbilities = listOf(ModifyStats(1, 0, Group(Filter.Creature.youControl(), excludeSelf = true)))) })
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Monk"), keywords = setOf(Keyword.PROWESS)))
            val (elf, monk) = you.tokens
            (monk.stats to elf.stats) shouldBe ((2 to 1) to (1 to 1))
            advanceToNextTurn(); advanceToNextTurn()
            you.activates(elf)
            you.pool.green shouldBe 1
            you.resolves(spell(Effects.Nothing), paying = "")
            monk.stats shouldBe (3 to 2)
        }
        rule("614.1a", "a different token instead, for its controller only, when each player creates one") {
            you.resolves(instant { effect = Effects.ForEachPlayer(Player.Each, Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"))) })
            seats.map { it.tokens.size } shouldBe listOf(1, 1)
        }
        rule("613.1f", "without the static ability they were made with, once they lose all abilities") {
            you.resolves(instant { effect = Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"),
                staticAbilities = listOf(ModifyStats(1, 0, Group(Filter.Creature.youControl(), excludeSelf = true)))) })
            val (elf, other) = you.tokens.single() to you.controls(creature(1, 1))
            other.power shouldBe 2
            you.does(elf) { Effects.RemoveAllAbilities(it) }
            other.power shouldBe 1
        }
        rule("303.4g", "an Aura token isn't made for something it can't enchant") {
            val (guarded, free) = List(2) { you.controls(land()) }
            you.resolves(aura(enchants = TargetFilter.Land) { staticAbility { ability = PreventEnchantment(exceptSource = true, filter = Group.attachedCreature()) } }, guarded)
            for ((plot, tokens) in listOf(guarded to 0, free to 1)) {
                you.does(plot) { Effects.CreateAuraToken("Settlement", it) }
                you.tokens.size shouldBe tokens
            }
        }
    }
})
