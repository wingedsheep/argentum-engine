package com.wingedsheep.sdk.tooling

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CardBuilder
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.inCollection
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.BecomeArtifactEffect
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.conditions.CastChoiceMade
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GiftKind
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ScryEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.GrantTriggeredAbilityEffect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Unit tests for [CardLinter] — the structural dataflow lint (sdk-analysis §1.1).
 * The corpus-wide gate lives in mtg-sets (`CardLintTest`); these tests pin the
 * individual checks on minimal synthetic cards.
 */
class CardLinterTest : DescribeSpec({

    fun instant(name: String, script: CardScript) = CardDefinition(
        name = name,
        manaCost = ManaCost.parse("{1}{U}"),
        typeLine = TypeLine.instant(),
        script = script,
    )

    fun gather(storeAs: String) =
        GatherCardsEffect(CardSource.TopOfLibrary(DynamicAmount.Fixed(3)), storeAs = storeAs)

    fun move(from: String) =
        MoveCollectionEffect(from = from, destination = CardDestination.ToZone(Zone.HAND))

    describe("pipeline dataflow") {

        it("a zone query can consume a tracked collection through its filter") {
            val query = Effects.Pipeline {
                val cards = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(3)))
                val moved = moveTracked(cards, CardDestination.ToZone(Zone.GRAVEYARD))
                val filter = GameObjectFilter.Creature.inCollection(moved)
                run(Effects.GainLife(DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, filter).maxPower()))
            }
            CardLinter.lint(instant("Tracked query", CardScript(spellEffect = query))).shouldBeEmpty()
        }

        it("reads a chosen card name when copying the named card") {
            val copy = Effects.Pipeline {
                val name = chooseUnusedCardName(listOf("Disenchant", "Regrowth"))
                run(Effects.CastFromCollection(copyCardNamed(name)))
            }
            CardLinter.lint(instant("Named copy", CardScript(spellEffect = copy))).shouldBeEmpty()
        }

        it("accepts a well-formed gather → select → move pipeline") {
            val card = instant(
                "Clean Pipeline",
                CardScript(
                    spellEffect = CompositeEffect(
                        listOf(
                            gather("looked"),
                            SelectFromCollectionEffect(
                                from = "looked",
                                selection = SelectionMode.ChooseUpTo(DynamicAmount.Fixed(1)),
                                storeSelected = "kept",
                                storeRemainder = "rest",
                            ),
                            move("kept"),
                            MoveCollectionEffect(
                                from = "rest",
                                destination = CardDestination.ToZone(Zone.GRAVEYARD),
                            ),
                        ),
                    ),
                ),
            )
            CardLinter.lint(card).shouldBeEmpty()
        }

        it("flags a typo'd collection read as an error with a suggestion") {
            val card = instant(
                "Typo Pipeline",
                CardScript(
                    spellEffect = CompositeEffect(
                        listOf(gather("revealed"), move("revaeled")),
                    ),
                ),
            )
            val findings = CardLinter.lint(card)
            // The unread write and the unresolved read are two views of the same typo.
            val errors = findings.filter { it.severity == LintSeverity.ERROR }
            errors.shouldHaveSize(1)
            errors[0].shouldBeInstanceOf<CardValidationError.UnresolvedPipelineRead>()
                .message shouldContain "'revealed'"
        }

        it("flags a read whose writer lives in a different ability as a warning") {
            val card = CardDefinition(
                name = "Split Flow",
                manaCost = ManaCost.parse("{2}"),
                typeLine = TypeLine.creature(),
                creatureStats = CreatureStats(2, 2),
                script = CardScript(
                    triggeredAbilities = listOf(
                        TriggeredAbility.create(
                            id = AbilityId("CardLinterTest_1"),
                            trigger = EventPattern.ZoneChangeEvent(to = Zone.BATTLEFIELD),
                            effect = gather("stash"),
                        ),
                        TriggeredAbility.create(
                            id = AbilityId("CardLinterTest_2"),
                            trigger = EventPattern.ZoneChangeEvent(
                                from = Zone.BATTLEFIELD,
                                to = Zone.GRAVEYARD,
                            ),
                            effect = move("stash"),
                        ),
                    ),
                ),
            )
            val findings = CardLinter.lint(card)
            findings.filter { it.severity == LintSeverity.ERROR }.shouldBeEmpty()
            findings.filterIsInstance<CardValidationError.CrossScopePipelineRead>().shouldHaveSize(1)
        }

        it("flags a store nothing reads as a warning") {
            val card = instant(
                "Hoarder",
                CardScript(
                    spellEffect = CompositeEffect(
                        listOf(
                            gather("looked"),
                            SelectFromCollectionEffect(
                                from = "looked",
                                selection = SelectionMode.ChooseUpTo(DynamicAmount.Fixed(1)),
                                storeSelected = "kept",
                                storeRemainder = "forgotten",
                            ),
                            move("kept"),
                        ),
                    ),
                ),
            )
            val findings = CardLinter.lint(card)
            findings.filter { it.severity == LintSeverity.ERROR }.shouldBeEmpty()
            findings.filterIsInstance<CardValidationError.OrphanPipelineWrite>()
                .shouldHaveSize(1).first().message shouldContain "'forgotten'"
        }

        it("connects cast-time additional-cost stores to the spell effect") {
            val card = instant(
                "Behold Payoff",
                CardScript(
                    spellEffect = move("beheld"),
                    additionalCosts = listOf(AdditionalCost.Behold()),
                ),
            )
            CardLinter.lint(card).filter { it.severity == LintSeverity.ERROR }.shouldBeEmpty()
        }

        it("bridges a collection write to its _count numeric read") {
            val card = instant(
                "Counter",
                CardScript(
                    spellEffect = CompositeEffect(
                        listOf(
                            gather("exiled"),
                            move("exiled"),
                            DealDamageEffect(
                                DynamicAmount.VariableReference("exiled_count"),
                                EffectTarget.PlayerRef(
                                    com.wingedsheep.sdk.scripting.references.Player.EachOpponent
                                ),
                            ),
                        ),
                    ),
                ),
            )
            CardLinter.lint(card).filter { it.severity == LintSeverity.ERROR }.shouldBeEmpty()
        }
    }

    describe("target bindings per owning scope") {

        it("scopes a granted ability's ContextTarget to the granted ability") {
            // The granted ability declares no targets; ContextTarget(0) inside it must NOT
            // resolve against the outer spell's requirement.
            val card = instant(
                "Bad Grant",
                CardScript(
                    spellEffect = GrantTriggeredAbilityEffect(
                        ability = TriggeredAbility.create(
                            id = AbilityId("CardLinterTest_3"),
                            trigger = EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD),
                            effect = DealDamageEffect(
                                DynamicAmount.Fixed(1),
                                EffectTarget.ContextTarget(0),
                            ),
                        ),
                        target = EffectTarget.ContextTarget(0),
                    ),
                    targetRequirements = listOf(AnyTarget()),
                ),
            )
            val findings = CardLinter.lint(card)
            findings.shouldHaveSize(1)
            findings[0].shouldBeInstanceOf<CardValidationError.InvalidTargetIndex>()
                .message shouldContain "granted"
        }

        it("flags a BoundVariable that matches no requirement id") {
            val card = instant(
                "Named Wrong",
                CardScript(
                    spellEffect = DealDamageEffect(
                        DynamicAmount.Fixed(2),
                        EffectTarget.BoundVariable("victim"),
                    ),
                    targetRequirements = listOf(AnyTarget(id = "target")),
                ),
            )
            val findings = CardLinter.lint(card)
            findings.shouldHaveSize(1)
            findings[0].shouldBeInstanceOf<CardValidationError.UnknownTargetBinding>()
                .message shouldContain "'victim'"
        }

        it("accepts indexed BoundVariable names against the base id") {
            val card = instant(
                "Named Right",
                CardScript(
                    spellEffect = CompositeEffect(
                        listOf(
                            DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.BoundVariable("creature[0]")),
                            DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.BoundVariable("creature[1]")),
                        ),
                    ),
                    targetRequirements = listOf(AnyTarget(id = "creature")),
                ),
            )
            CardLinter.lint(card).shouldBeEmpty()
        }

        it("reads AnyPlayerMayPay's storePayerAs as a written collection") {
            val card = instant(
                "Payer Stored",
                CardScript(
                    spellEffect = com.wingedsheep.sdk.scripting.effects.AnyPlayerMayPayEffect(
                        cost = null,
                        prompt = "Take 1 damage?",
                        consequence = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.PipelineTarget("taker")),
                        storePayerAs = "taker",
                    ),
                ),
            )
            CardLinter.lint(card).shouldBeEmpty()
        }

        it("flags a bare BoundVariable on a multi-slot requirement") {
            // "Return one or two target creature cards ... to your hand" handed straight to a
            // single-target effect: the two chosen targets are keyed `cards[0]` / `cards[1]`, so
            // the bare binding resolves to nothing and the spell silently does nothing.
            val card = instant(
                "Two At Once",
                CardScript(
                    spellEffect = DealDamageEffect(
                        DynamicAmount.Fixed(2),
                        EffectTarget.BoundVariable("cards"),
                    ),
                    targetRequirements = listOf(AnyTarget(id = "cards", count = 2, minCount = 1)),
                ),
            )
            val findings = CardLinter.lint(card)
            findings.shouldHaveSize(1)
            findings[0].shouldBeInstanceOf<CardValidationError.MultiSlotTargetBinding>()
                .message shouldContain "ForEachTargetEffect"
        }

        it("accepts a per-slot BoundVariable on a multi-slot requirement") {
            val card = instant(
                "Two At Once, Indexed",
                CardScript(
                    spellEffect = CompositeEffect(
                        listOf(
                            DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.BoundVariable("cards[0]")),
                            DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.BoundVariable("cards[1]")),
                        ),
                    ),
                    targetRequirements = listOf(AnyTarget(id = "cards", count = 2, minCount = 1)),
                ),
            )
            CardLinter.lint(card).shouldBeEmpty()
        }
    }

    describe("choice slots") {
        it("binds the opponent that announces the mode but rejects unbound uses in an ordinary modal") {
            val modes = listOf(
                Mode.noTarget(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ChosenOpponent))),
                Mode.noTarget(Effects.GainLife(1)),
            )
            val assigned = Effects.Modal(modes = modes, modeChooser = Player.ChosenOpponent)
            CardLinter.lint(instant("Opponent chooses", CardScript(spellEffect = assigned))).shouldBeEmpty()
            val ordinary = Effects.Modal(modes = modes)
            val errors = CardLinter.lint(instant("Caster chooses", CardScript(spellEffect = ordinary)))
            errors.single().shouldBeInstanceOf<CardValidationError.UndeclaredChoiceSlotRead>()
                .message shouldContain "OPPONENT"
        }

        it("binds the promised opponent only inside the gift branch") {
            val ordinary = Mode.noTarget(Effects.GainLife(1))
            val gift = Patterns.Mechanic.giftSpell(GiftKind.CARD, ordinary, ordinary)
            CardLinter.lint(instant("Gift", CardScript(spellEffect = gift))).shouldBeEmpty()

            val unbound = Mode.noTarget(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ChosenOpponent)))
            val broken = Patterns.Mechanic.giftSpell(GiftKind.CARD, unbound, ordinary)
            val errors = CardLinter.lint(instant("Unpromised", CardScript(spellEffect = broken)))
            errors.single().shouldBeInstanceOf<CardValidationError.UndeclaredChoiceSlotRead>()
                .message shouldContain "OPPONENT"
        }

        it("recognizes a named additional-cost branch as a slot declaration") {
            val card = instant("Branch Reader", CardScript(
                additionalCosts = listOf(AdditionalCost.Choice(
                    listOf(AdditionalCost.Atom(CostAtom.Sacrifice(GameObjectFilter.Creature))),
                    choiceSlot = ChoiceSlot.ADDITIONAL_COST_BRANCH,
                )),
                spellEffect = Effects.If(
                    com.wingedsheep.sdk.dsl.Conditions.CastChoiceIs(ChoiceSlot.ADDITIONAL_COST_BRANCH, "0"),
                    Effects.DrawCards(1),
                ),
            ))
            CardLinter.lint(card).shouldBeEmpty()
        }


        it("allows a spell with no kicker to check another spell's kicker") {
            val counter = card("Kicker check") {
                manaCost = "{U}"
                typeLine = "Instant"
                spell {
                    val spell = target(TargetFilter.SpellOnStack)
                    effect = Effects.If(CastChoiceMade(ChoiceSlot.KICKED, spell), Effects.CounterSpell())
                }
            }
            CardLinter.lint(counter).shouldBeEmpty()
        }

        it("validates per-player mode reads against choices recorded on a plane") {
            fun plane(modeId: String) = card("Branching Plane") {
                typeLine = "Plane — Earth"
                triggeredAbility {
                    trigger = VariantTriggers.planeswalkTo()
                    effect = VariantEffects.recordMode("Left")
                }
                triggeredAbility {
                    trigger = VariantTriggers.chaos()
                    effect = Effects.If(SourceChosenModeIs(modeId, Player.You), Effects.DrawCards(1))
                }
            }
            CardLinter.lint(plane("Left")).shouldBeEmpty()
            CardLinter.lint(plane("Right")).single().shouldBeInstanceOf<CardValidationError.UnknownModeId>()
                .message shouldContain "Right"
        }

        it("flags a slot read with no declaration") {
            val card = instant(
                "Unkicked",
                CardScript(
                    spellEffect = Effects.If(
                        condition = CastChoiceMade(ChoiceSlot.KICKED),
                        then = DealDamageEffect(DynamicAmount.Fixed(3), EffectTarget.ContextTarget(0)),
                    ),
                    targetRequirements = listOf(AnyTarget()),
                ),
            )
            val findings = CardLinter.lint(card)
            findings.shouldHaveSize(1)
            findings[0].shouldBeInstanceOf<CardValidationError.UndeclaredChoiceSlotRead>()
                .message shouldContain "KICKED"
        }

        it("a creature type chosen by a pipeline must be recorded on the source to feed a static") {
            fun equipment(record: Boolean) = card("Recorded type") {
                manaCost = "{2}"
                typeLine = "Artifact — Equipment"
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.Pipeline {
                        chooseOption(com.wingedsheep.sdk.scripting.effects.OptionType.CREATURE_TYPE, recordOnSource = record)
                    }
                }
                staticAbility {
                    ability = com.wingedsheep.sdk.scripting.GrantChosenSubtype(GroupFilter.attachedCreature())
                }
            }
            fun missing(record: Boolean) = CardLinter.lint(equipment(record))
                .filterIsInstance<CardValidationError.UndeclaredChoiceSlotRead>()
            missing(true).shouldBeEmpty()
            missing(false).size shouldBe 1
        }

        it("accepts a land type chosen as the permanent enters, while catching a missing choice") {
            fun enchantment(chooseLandType: Boolean) = card("Land phasing") {
                manaCost = "{2}{U}{U}"
                typeLine = "Enchantment"
                if (chooseLandType) {
                    replacementEffect(com.wingedsheep.sdk.scripting.EntersWithChoice(
                        com.wingedsheep.sdk.scripting.ChoiceType.LAND_TYPE
                    ))
                }
                staticAbility {
                    ability = com.wingedsheep.sdk.scripting.GrantKeyword(
                        Keyword.PHASING, GroupFilter(GameObjectFilter.Land, chosenSubtypeKey = "chosenLandType")
                    )
                }
            }
            CardLinter.lint(enchantment(true)).shouldBeEmpty()
            CardLinter.lint(enchantment(false)).single().message shouldContain "chosenLandType"
        }

        it("reads a chosen-card-type predicate from its explicit slot") {
            val card = card("Mode-Typed Reducer") {
                manaCost = "{W}{U}"
                typeLine = "Creature — Human Wizard"
                power = 2
                toughness = 2
                replacementEffect(
                    com.wingedsheep.sdk.scripting.EntersWithChoice(
                        choiceType = com.wingedsheep.sdk.scripting.ChoiceType.MODE,
                        modeOptions = listOf(com.wingedsheep.sdk.scripting.ModeOption(id = "Sorcery", label = "Sorcery")),
                    )
                )
                staticAbility {
                    ability = com.wingedsheep.sdk.scripting.ModifySpellCost(
                        target = com.wingedsheep.sdk.scripting.SpellCostTarget.YouCast(
                            GameObjectFilter.Any.ofChosenCardTypeComponent(ChoiceSlot.MODE)
                        ),
                        modification = com.wingedsheep.sdk.scripting.CostModification.ReduceGeneric(1),
                    )
                }
            }
            CardLinter.lint(card).shouldBeEmpty()
        }

        it("accepts a KICKED read when a kicker effect is declared") {
            val card = instant(
                "Kicked",
                CardScript(
                    spellEffect = Effects.If(
                        condition = CastChoiceMade(ChoiceSlot.KICKED),
                        then = DealDamageEffect(DynamicAmount.Fixed(3), EffectTarget.ContextTarget(0)),
                    ),
                    kickerSpellEffect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                    targetRequirements = listOf(AnyTarget()),
                ),
            )
            CardLinter.lint(card).shouldBeEmpty()
        }
    }

    describe("dynamic target counts") {
        fun tapEach(requirement: TargetObject) = instant(
            "Dynamic Count Probe",
            CardScript(
                spellEffect = Effects.TapEachTarget(),
                targetRequirements = listOf(requirement),
            ),
        )

        it("accepts \"X target\" (exact) and \"up to X target\" (optional cap)") {
            val x = DynamicAmount.XValue
            CardLinter.lint(tapEach(TargetObject(filter = TargetFilter.Creature, dynamicMaxCount = x, dynamicMinCount = x)))
                .filterIsInstance<CardValidationError.AmbiguousDynamicTargetCount>().shouldBeEmpty()
            CardLinter.lint(tapEach(TargetObject(filter = TargetFilter.Creature, optional = true, dynamicMaxCount = x)))
                .filterIsInstance<CardValidationError.AmbiguousDynamicTargetCount>().shouldBeEmpty()
        }

        it("flags a dynamic cap that is neither exact nor optional — \"one to X targets\" is printed nowhere") {
            val findings = CardLinter.lint(tapEach(TargetObject(filter = TargetFilter.Creature, dynamicMaxCount = DynamicAmount.XValue)))
                .filterIsInstance<CardValidationError.AmbiguousDynamicTargetCount>()
            findings.shouldHaveSize(1)
            findings[0].message shouldContain "exactly = X"
        }

        it("holds AnyTarget to the same rule: \"up to X targets\" must be optional") {
            fun lint(requirement: AnyTarget) = CardLinter.lint(instant("Dynamic Any Probe",
                CardScript(spellEffect = Effects.ForEachTarget(DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0))),
                    targetRequirements = listOf(requirement))))
                .filterIsInstance<CardValidationError.AmbiguousDynamicTargetCount>()
            lint(AnyTarget(optional = true, dynamicMaxCount = DynamicAmount.XValue)).shouldBeEmpty()
            lint(AnyTarget(dynamicMaxCount = DynamicAmount.XValue)).shouldHaveSize(1)
        }

        it("flags a dynamic floor that optional waives") {
            val x = DynamicAmount.XValue
            CardLinter.lint(tapEach(TargetObject(filter = TargetFilter.Creature, optional = true, dynamicMaxCount = x, dynamicMinCount = x)))
                .filterIsInstance<CardValidationError.AmbiguousDynamicTargetCount>().shouldHaveSize(1)
        }
    }


    describe("owner-distribution counts") {
        it("rejects conflicting raw serialized shapes and accepts both whole-count modes") {
            val base = TargetObject(filter = TargetFilter.Creature,
                ownerDistribution = com.wingedsheep.sdk.scripting.targets.OwnerDistribution.EXACTLY_ONE)
            fun lint(requirement: TargetObject) = CardLinter.lint(instant("Owner Count Probe",
                CardScript(spellEffect = Effects.TapEachTarget(), targetRequirements = listOf(requirement))))
                .filterIsInstance<CardValidationError.AmbiguousDynamicTargetCount>()
            lint(base).shouldBeEmpty()
            lint(base.copy(ownerDistribution = com.wingedsheep.sdk.scripting.targets.OwnerDistribution.UP_TO_ONE)).shouldBeEmpty()
            listOf(base.copy(count = 2, minCount = 2), base.copy(minCount = 0), base.copy(optional = true),
                base.copy(unlimited = true), base.copy(dynamicMaxCount = DynamicAmount.XValue),
                base.copy(dynamicMinCount = DynamicAmount.XValue, dynamicMaxCount = DynamicAmount.XValue)).forEach {
                lint(it).shouldHaveSize(1)
            }
        }
    }

    describe("opponent-chosen targets") {

        it("accepts an opponent-chosen target among a spell's own targets (Evangelize)") {
            val card = instant(
                "Spell Opponent-Chosen",
                CardScript(
                    spellEffect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                    targetRequirements = listOf(
                        AnyTarget(chooser = TargetChooser.Opponent),
                        TargetObject(
                            filter = TargetFilter.CreatureOpponentControls,
                            chooser = TargetChooser.ControllingOpponent,
                        ),
                    ),
                ),
            )
            CardLinter.lint(card).filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
                .shouldBeEmpty()
        }

        it("flags an opponent-chosen target on a mode or a kicked variant — the controller would pick it") {
            val damage = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0))
            val wordings = mapOf(
                AnyTarget(chooser = TargetChooser.Opponent) to "of an opponent's choice\"",
                TargetObject(filter = TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent) to
                    "of an opponent's choice they control\"",
            )
            for ((theirs, wording) in wordings) {
                val modal = instant(
                    "Modal Opponent-Chosen",
                    CardScript(spellEffect = ModalEffect(listOf(Mode(damage, listOf(theirs), "Deal 1 damage")))),
                )
                val kicked = instant(
                    "Kicked Opponent-Chosen",
                    CardScript(spellEffect = damage, targetRequirements = listOf(AnyTarget()), kickerTargetRequirements = listOf(theirs)),
                )
                for (card in listOf(modal, kicked)) {
                    val findings = CardLinter.lint(card).filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
                    findings.shouldHaveSize(1)
                    findings[0].message shouldContain wording
                }
            }
        }

        it("flags the spell shapes no cast could announce: beside modes, a variable count, two controlling opponents") {
            val damage = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0))
            val theirs = AnyTarget(chooser = TargetChooser.Opponent)
            val controlling = TargetObject(filter = TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
            val scripts = mapOf(
                "modal" to CardScript(
                    spellEffect = ModalEffect(listOf(Mode(damage, listOf(AnyTarget()), "Deal 1 damage"))), targetRequirements = listOf(theirs)
                ),
                "variable number" to CardScript(
                    spellEffect = damage, targetRequirements = listOf(TargetObject(filter = TargetFilter.Creature, optional = true), theirs)
                ),
                "at most one" to CardScript(spellEffect = damage, targetRequirements = listOf(controlling, controlling)),
            )
            for ((reason, script) in scripts) {
                val findings = CardLinter.lint(instant("Unannounceable Probe", script))
                    .filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
                findings.shouldHaveSize(1)
                findings[0].message shouldContain reason
            }
        }

        // Mausoleum Turnkey ("return target creature card of an opponent's choice from your
        // graveyard to your hand") is the printed triggered use, and the trigger announcement path
        // now pins the deciding opponent exactly as the activated one does.
        it("accepts a TargetChooser.Opponent target on a triggered ability (Mausoleum Turnkey)") {
            val card = instant(
                "Triggered Opponent-Chosen",
                CardScript(
                    triggeredAbilities = listOf(
                        TriggeredAbility(
                            id = AbilityId("CardLinterTest_5"),
                            trigger = EventPattern.CastThisSpellEvent,
                            effect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                            targetRequirement = AnyTarget(chooser = TargetChooser.Opponent),
                        )
                    ),
                ),
            )
            CardLinter.lint(card).filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
                .shouldBeEmpty()
        }

        it("accepts a TargetChooser.Opponent target on an activated ability (Cuombajj Witches)") {
            val card = instant(
                "Rightly Opponent-Chosen",
                CardScript(
                    activatedAbilities = listOf(
                        ActivatedAbility(
                            id = AbilityId("CardLinterTest_4"),
                            cost = AbilityCost.Tap,
                            effect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                            targetRequirements = listOf(
                                AnyTarget(),
                                AnyTarget(chooser = TargetChooser.Opponent),
                            ),
                        )
                    ),
                ),
            )
            CardLinter.lint(card).filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
                .shouldBeEmpty()
        }

        // The trigger-side choosers are the mirror image: honored on a *triggered* ability and
        // nowhere else. A `TargetObject` carries a chooser too, so the guard can't be anchored on
        // `AnyTarget` alone.
        it("accepts the trigger-side choosers on a triggered ability (Quicksilver Fountain)") {
            val card = instant(
                "Rightly Trigger-Chosen",
                CardScript(
                    triggeredAbilities = listOf(
                        TriggeredAbility(
                            id = AbilityId("CardLinterTest_6"),
                            trigger = EventPattern.CastThisSpellEvent,
                            effect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                            targetRequirement = TargetObject(
                                filter = TargetFilter.Creature,
                                chooser = TargetChooser.TriggeringPlayer,
                            ),
                        )
                    ),
                ),
            )
            CardLinter.lint(card).filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
                .shouldBeEmpty()
        }

        it("flags a trigger-side chooser on a spell — nothing would route it") {
            val card = instant(
                "Wrongly Trigger-Chosen",
                CardScript(
                    spellEffect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                    targetRequirements = listOf(
                        TargetObject(
                            filter = TargetFilter.Creature,
                            chooser = TargetChooser.ControllerOfTriggeringEntity,
                        )
                    ),
                ),
            )
            val findings = CardLinter.lint(card)
                .filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
            findings.shouldHaveSize(1)
            findings[0].message shouldContain "a triggered ability"
        }

        // Goblin Test Pilot: the activation path draws a random target too, so an activated
        // ability may carry one; a spell has no path that draws it.
        it("accepts a TargetChooser.Random target on an activated ability") {
            val card = instant(
                "Randomly Aimed",
                CardScript(
                    activatedAbilities = listOf(
                        ActivatedAbility(
                            id = AbilityId("CardLinterTest_7"),
                            cost = AbilityCost.Tap,
                            effect = DealDamageEffect(DynamicAmount.Fixed(2), EffectTarget.ContextTarget(0)),
                            targetRequirements = listOf(AnyTarget(chooser = TargetChooser.Random)),
                        )
                    ),
                ),
            )
            CardLinter.lint(card).filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
                .shouldBeEmpty()
        }

        it("flags a TargetChooser.Random target on a spell") {
            val card = instant(
                "Wrongly Random-Chosen",
                CardScript(
                    spellEffect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                    targetRequirements = listOf(AnyTarget(chooser = TargetChooser.Random)),
                ),
            )
            val findings = CardLinter.lint(card)
                .filterIsInstance<CardValidationError.UnsupportedOpponentChooser>()
            findings.shouldHaveSize(1)
            findings[0].message shouldContain "chosen at random"
            findings[0].message shouldContain "an activated or triggered ability"
        }

        it("rejects a random target that isn't one mandatory target") {
            shouldThrow<IllegalArgumentException> {
                TargetObject(filter = TargetFilter.Creature, optional = true, chooser = TargetChooser.Random)
            }
            shouldThrow<IllegalArgumentException> {
                TriggeredAbility(
                    id = AbilityId("CardLinterTest_8"),
                    trigger = EventPattern.CastThisSpellEvent,
                    effect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                    targetRequirement = AnyTarget(chooser = TargetChooser.Random),
                    additionalTargetRequirements = listOf(AnyTarget()),
                )
            }
            shouldThrow<IllegalArgumentException> {
                ActivatedAbility(
                    id = AbilityId("CardLinterTest_RandomPair"),
                    cost = AbilityCost.Tap,
                    effect = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                    targetRequirements = listOf(AnyTarget(chooser = TargetChooser.Random), AnyTarget()),
                )
            }
        }
    }

    describe("EntityMatches entity roles") {

        it("flags an entity role the ConditionEvaluator doesn't dispatch — a silent constant false") {
            val card = instant(
                "Unsupported Role",
                CardScript(
                    spellEffect = Effects.If(
                        condition = EntityMatches(EffectTarget.Controller, GameObjectFilter.Creature),
                        then = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                    ),
                    targetRequirements = listOf(AnyTarget()),
                ),
            )
            val findings = CardLinter.lint(card)
                .filterIsInstance<CardValidationError.UnsupportedEntityMatchesRole>()
            findings.shouldHaveSize(1)
            findings[0].message shouldContain "Controller"
        }

        it("accepts the dispatched roles, including EquippedCreature (no facade names it)") {
            val card = instant(
                "Supported Roles",
                CardScript(
                    spellEffect = CompositeEffect(
                        listOf(
                            Effects.If(
                                condition = EntityMatches(EffectTarget.Self, GameObjectFilter.Creature),
                                then = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                            ),
                            Effects.If(
                                condition = EntityMatches(
                                    EffectTarget.EquippedCreature,
                                    GameObjectFilter.Creature,
                                ),
                                then = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                            ),
                            Effects.If(
                                condition = EntityMatches(
                                    EffectTarget.ContextTarget(0),
                                    GameObjectFilter.Creature,
                                ),
                                then = DealDamageEffect(DynamicAmount.Fixed(1), EffectTarget.ContextTarget(0)),
                            ),
                        ),
                    ),
                    targetRequirements = listOf(AnyTarget()),
                ),
            )
            CardLinter.lint(card)
                .filterIsInstance<CardValidationError.UnsupportedEntityMatchesRole>()
                .shouldBeEmpty()
        }
    }

    describe("EntityMatches over a sacrificed permanent") {

        fun unanswered(filter: GameObjectFilter) = CardLinter.lint(
            instant(
                "Altar Bolt",
                CardScript(spellEffect = Effects.If(Conditions.SacrificedPermanentMatches(filter), Effects.DrawCards(1))),
            )
        ).filterIsInstance<CardValidationError.UnansweredByLastKnownInformation>()

        it("accepts what its last-known information records, through any and/or/not") {
            unanswered(GameObjectFilter.Any).shouldBeEmpty()
            unanswered(GameObjectFilter.Creature.withAnyColor(Color.RED, Color.BLACK).youControl().tapped()).shouldBeEmpty()
            unanswered(GameObjectFilter.Creature.withSubtype("Elf") or GameObjectFilter.Artifact.suspected()).shouldBeEmpty()
            unanswered(GameObjectFilter(statePredicates = listOf(StatePredicate.EnteredThisTurn()))).shouldBeEmpty()
        }

        it("flags what it doesn't, however deep — the condition would silently be false") {
            val adventure = CardPredicate.HasAdventure
            for (filter in listOf(
                GameObjectFilter(cardPredicates = listOf(adventure)),
                GameObjectFilter(cardPredicates = listOf(CardPredicate.Not(CardPredicate.Or(listOf(CardPredicate.IsLand, adventure))))),
                GameObjectFilter.Creature or GameObjectFilter(cardPredicates = listOf(adventure)),
            )) {
                unanswered(filter).shouldHaveSize(1).single().message shouldContain "HasAdventure"
            }
            unanswered(GameObjectFilter(statePredicates = listOf(StatePredicate.EnteredThisTurn(underYourControl = true)))).shouldHaveSize(1)
        }
    }

    describe("mana-ability classification (CR 605.1a)") {

        // Chromatic Sphere's shape: "{1}, {T}, Sacrifice this artifact: Add one mana of any color.
        // Draw a card." Mana plus a library move — a mana ability until August 7, 2026, and an
        // ordinary activated ability from then on.
        fun rock(ability: ActivatedAbility) = CardDefinition(
            name = "Classification Rock",
            manaCost = ManaCost.parse("{1}"),
            typeLine = TypeLine.artifact(),
            script = CardScript(activatedAbilities = listOf(ability)),
        )

        fun ability(
            effect: com.wingedsheep.sdk.scripting.effects.Effect,
            cost: AbilityCost = AbilityCost.Tap,
            isManaAbility: Boolean,
        ) = ActivatedAbility(
            id = AbilityId("CardLinterTest_7"),
            cost = cost,
            effect = effect,
            isManaAbility = isManaAbility,
        )

        val addGreen = AddManaEffect(Color.GREEN)

        fun misflagged(card: CardDefinition) = CardLinter.lint(card)
            .filterIsInstance<CardValidationError.MisflaggedManaAbility>()

        fun unflagged(card: CardDefinition) = CardLinter.lint(card)
            .filterIsInstance<CardValidationError.UnflaggedManaAbility>()

        it("accepts a plain tap-for-mana ability flagged as one") {
            val card = rock(ability(addGreen, isManaAbility = true))
            misflagged(card).shouldBeEmpty()
            unflagged(card).shouldBeEmpty()
        }

        it("flags a mana ability whose effect draws a card") {
            val found = misflagged(
                rock(
                    ability(
                        CompositeEffect(listOf(addGreen, DrawCardsEffect(1))),
                        isManaAbility = true,
                    ),
                ),
            )
            found.shouldHaveSize(1)
            found[0].message shouldContain "moves a card to or from a library"
        }

        // Deranged Assistant: "{T}, Mill a card: Add {C}." The disqualifier is in the *cost*, which
        // is the half of 605.1a's "its cost and effect" a check on the effect alone would miss.
        it("flags a mana ability whose cost mills") {
            val found = misflagged(
                rock(
                    ability(
                        addGreen,
                        cost = AbilityCost.Composite(
                            listOf(AbilityCost.Tap, AbilityCost.Atom(CostAtom.Mill())),
                        ),
                        isManaAbility = true,
                    ),
                ),
            )
            found.shouldHaveSize(1)
            found[0].message shouldContain "moves a card to or from a library"
        }

        it("flags a mana ability whose cost exiles from a library") {
            val found = misflagged(
                rock(
                    ability(
                        addGreen,
                        cost = AbilityCost.Atom(CostAtom.ExileFrom(Zone.LIBRARY)),
                        isManaAbility = true,
                    ),
                ),
            )
            found.shouldHaveSize(1)
        }

        // The same atom against a graveyard moves nothing to or from a library, so Molt Tender's
        // "exile a card from your graveyard" additional cost leaves it a mana ability.
        it("accepts a mana ability whose cost exiles from a graveyard") {
            misflagged(
                rock(
                    ability(
                        addGreen,
                        cost = AbilityCost.Atom(CostAtom.ExileFrom(Zone.GRAVEYARD)),
                        isManaAbility = true,
                    ),
                ),
            ).shouldBeEmpty()
        }

        // Mill has no serial name of its own — it is a GatherCards(TopOfLibrary) → MoveCollection
        // pipeline — so a check that only knew effect names would miss it entirely.
        it("flags a mana ability that mills as part of its effect") {
            val found = misflagged(
                rock(
                    ability(
                        CompositeEffect(listOf(addGreen, Patterns.Library.mill(1))),
                        isManaAbility = true,
                    ),
                ),
            )
            found.shouldHaveSize(1)
            found[0].message shouldContain "moves a card to or from a library"
        }

        it("flags a mana ability that searches its library") {
            misflagged(
                rock(
                    ability(
                        CompositeEffect(listOf(addGreen, Patterns.Library.searchLibrary(count = 1))),
                        isManaAbility = true,
                    ),
                ),
            ).shouldHaveSize(1)
        }

        // Scry reorders cards inside the library and moves none to or from it, so Path of Ancestry
        // keeps its classification. This is the assertion that stops the check overreaching.
        it("accepts a mana ability with a scry rider") {
            misflagged(
                rock(
                    ability(
                        CompositeEffect(listOf(addGreen, ScryEffect(1))),
                        isManaAbility = true,
                    ),
                ),
            ).shouldBeEmpty()
        }

        // The same reorder written as the pipeline the `Scry` node expands to. Nothing crosses the
        // library boundary — the cards are gathered from the library and put straight back — so the
        // classification must not depend on which spelling the card used.
        it("accepts a mana ability that looks at the top of the library and puts it back") {
            misflagged(
                rock(
                    ability(
                        CompositeEffect(listOf(addGreen, Patterns.Library.lookAtTopAndReorder(2))),
                        isManaAbility = true,
                    ),
                ),
            ).shouldBeEmpty()
        }

        // The near neighbour that *does* move a card out: same gather, but one card is kept.
        it("flags a mana ability that looks at the top of the library and keeps a card") {
            misflagged(
                rock(
                    ability(
                        CompositeEffect(
                            listOf(
                                addGreen,
                                Patterns.Library.lookAtTopAndKeep(
                                    count = 2,
                                    keepCount = 1,
                                    keepDestination = CardDestination.ToZone(Zone.HAND),
                                ),
                            ),
                        ),
                        isManaAbility = true,
                    ),
                ),
            ).shouldHaveSize(1)
        }

        // The other direction across the boundary: a card that did not come from a library ends up
        // in one.
        it("flags a mana ability that puts a card from hand on top of the library") {
            misflagged(
                rock(
                    ability(
                        CompositeEffect(
                            listOf(
                                addGreen,
                                GatherCardsEffect(
                                    source = CardSource.FromZone(Zone.HAND),
                                    storeAs = "tucked",
                                ),
                                MoveCollectionEffect(
                                    from = "tucked",
                                    destination = CardDestination.ToZone(Zone.LIBRARY),
                                ),
                            ),
                        ),
                        isManaAbility = true,
                    ),
                ),
            ).shouldHaveSize(1)
        }

        // A library gather whose cards leave by being *cast* rather than by a move — no destination
        // node says "library", so only the cast marks the crossing.
        it("flags a mana ability that gathers from a library and casts what it found") {
            misflagged(
                rock(
                    ability(
                        CompositeEffect(
                            listOf(
                                addGreen,
                                GatherCardsEffect(
                                    source = CardSource.FromZone(Zone.LIBRARY),
                                    storeAs = "found",
                                ),
                                CastFromCollectionWithoutPayingCostEffect(from = "found"),
                            ),
                        ),
                        isManaAbility = true,
                    ),
                ),
            ).shouldHaveSize(1)
        }

        it("flags a mana ability that is also a loyalty ability") {
            val found = misflagged(
                rock(
                    ActivatedAbility(
                        id = AbilityId("CardLinterTest_8"),
                        cost = AbilityCost.Tap,
                        effect = addGreen,
                        isManaAbility = true,
                        isPlaneswalkerAbility = true,
                    ),
                ),
            )
            found.shouldHaveSize(1)
            found[0].message shouldContain "it is a loyalty ability"
        }

        it("flags a mana ability that requires a target") {
            val found = misflagged(
                rock(
                    ActivatedAbility(
                        id = AbilityId("CardLinterTest_9"),
                        cost = AbilityCost.Tap,
                        effect = addGreen,
                        targetRequirements = listOf(AnyTarget()),
                        isManaAbility = true,
                    ),
                ),
            )
            found.shouldHaveSize(1)
            found[0].message shouldContain "requires a target"
        }

        // The unflagged direction has to honour the same disqualifiers, or reclassifying a card
        // trades one finding for the opposite one and the build can never go green.
        it("does not ask an ability disqualified by its cost to be flagged") {
            unflagged(
                rock(
                    ability(
                        addGreen,
                        cost = AbilityCost.Composite(
                            listOf(AbilityCost.Tap, AbilityCost.Atom(CostAtom.Mill())),
                        ),
                        isManaAbility = false,
                    ),
                ),
            ).shouldBeEmpty()
        }

        it("still asks a plain unflagged tap-for-mana ability to be flagged") {
            unflagged(rock(ability(addGreen, isManaAbility = false))).shouldHaveSize(1)
        }
    }

    describe("a trigger about the attached creature that re-reads the attachment") {

        fun findings(trigger: TriggerSpec, effect: Effect) = CardLinter.lint(
            card("Host Reader") {
                manaCost = "{1}"
                typeLine = "Artifact — Equipment"
                equipAbility("{1}")
                triggeredAbility {
                    this.trigger = trigger
                    this.effect = effect
                }
            }
        ).filterIsInstance<CardValidationError.AttachedTriggerRereadsHost>()

        fun pump(target: EffectTarget) = Effects.ModifyStats(1, 1, target)

        it("flags the host reference and accepts the creature the trigger saw") {
            findings(Triggers.attached.attacks(), pump(EffectTarget.EquippedCreature)).shouldHaveSize(1)
            findings(Triggers.attached.attacks(), pump(EffectTarget.TriggeringEntity)).shouldBeEmpty()
        }

        it("looks inside composed effects and either half of an or-trigger") {
            findings(
                Triggers.or(Triggers.attached.attacks(), Triggers.attached.blocks()),
                Effects.DrawCards(1) then pump(EffectTarget.EnchantedCreature),
            ).shouldHaveSize(1)
        }

        it("flags a filter on the host, in the effect and in the targets") {
            fun sacrifice(filter: GameObjectFilter) = Effects.SacrificeOwn(filter, count = 1)
            findings(Triggers.attached.attacks(), sacrifice(GameObjectFilter.Permanent.notAttachedToBySource()))
                .shouldHaveSize(1)
            findings(Triggers.attached.attacks(), sacrifice(GameObjectFilter.Permanent.notTriggeringEntity()))
                .shouldBeEmpty()

            fun targeting(filter: GameObjectFilter) = CardLinter.lint(
                card("Host Filter") {
                    manaCost = "{1}"
                    typeLine = "Artifact — Equipment"
                    equipAbility("{1}")
                    triggeredAbility {
                        trigger = Triggers.attached.attacks()
                        val other = target(TargetFilter(filter))
                        effect = pump(other)
                    }
                }
            ).filterIsInstance<CardValidationError.AttachedTriggerRereadsHost>()
            targeting(GameObjectFilter.Creature.notAttachedToBySource()).shouldHaveSize(1)
            targeting(GameObjectFilter.Creature.notTriggeringEntity()).shouldBeEmpty()
        }

        it("accepts the host where the trigger is about something else") {
            findings(Triggers.you.casts(), pump(EffectTarget.EquippedCreature)).shouldBeEmpty()
            findings(Triggers.attached.beginningOf(Step.UPKEEP), pump(EffectTarget.EquippedCreature)).shouldBeEmpty()
            findings(Triggers.attached.becomesBlocked(by = GameObjectFilter.Creature), pump(EffectTarget.EquippedCreature))
                .shouldBeEmpty()
        }
    }

    describe("attach-scope filters on cards that can't be attached") {

        // GrantWard's filter defaults to GroupFilter.attachedCreature(), so the buggy shape is
        // literally "forgot the second argument" — as Harmonious Grovestrider did.
        fun wardGrant(filter: GroupFilter? = null) =
            if (filter == null) GrantWard(WardCost.Mana("{2}"))
            else GrantWard(WardCost.Mana("{2}"), filter)

        fun beast(script: CardScript, equipCost: ManaCost? = null, back: CardDefinition? = null) =
            CardDefinition(
                name = "Attach Scope Beast",
                manaCost = ManaCost.parse("{3}{G}{G}"),
                typeLine = TypeLine.creature(setOf(Subtype("Beast"))),
                creatureStats = CreatureStats(3, 3),
                script = script,
                equipCost = equipCost,
                backFace = back,
            )

        fun findings(card: CardDefinition) = CardLinter.lint(card)
            .filterIsInstance<CardValidationError.AttachedScopeGrantOnNonAttachment>()

        it("flags a creature whose ward grant kept the default attached-creature filter") {
            val found = findings(beast(CardScript(staticAbilities = listOf(wardGrant()))))
            found.shouldHaveSize(1)
            found[0].message shouldContain "Scope.AttachedTo"
            found[0].message shouldContain "silent no-op"
        }

        it("accepts attached stats on a bestow creature but rejects the same ordinary creature") {
            val creature = beast(CardScript(staticAbilities = listOf(ModifyStats(1, 1))))
            findings(creature).shouldHaveSize(1)
            val bestowed = creature.copy(
                keywordAbilities = listOf(KeywordAbility.bestow("{3}{G}")),
            )
            findings(bestowed).shouldBeEmpty()
        }

        it("accepts the same grant on an Aura, where attach scope is the point") {
            val aura = CardDefinition(
                name = "Warding Aura",
                manaCost = ManaCost.parse("{1}{W}"),
                typeLine = TypeLine.aura(),
                script = CardScript(
                    auraTarget = AnyTarget(),
                    staticAbilities = listOf(wardGrant()),
                ),
            )
            findings(aura).shouldBeEmpty()
        }

        // The Fate Reforged Forms: a plain Enchantment whose enters trigger makes it an Aura and
        // attaches it, so its printed "enchanted creature has flying" is live once attached.
        it("accepts attached stats on an enchantment whose own trigger makes it an Aura") {
            fun form(effect: com.wingedsheep.sdk.scripting.effects.Effect) = CardDefinition(
                name = "Becomes Aura",
                manaCost = ManaCost.parse("{1}{U}{U}"),
                typeLine = TypeLine.enchantment(),
                script = CardScript(
                    triggeredAbilities = listOf(
                        TriggeredAbility.create(
                            id = AbilityId("CardLinterTest_form"),
                            trigger = EventPattern.ZoneChangeEvent(to = Zone.BATTLEFIELD),
                            effect = effect,
                        ),
                    ),
                    staticAbilities = listOf(ModifyStats(1, 1)),
                ),
            )
            findings(form(Effects.BecomeAura(GameObjectFilter.Creature, EffectTarget.PipelineTarget("manifested"))))
                .shouldBeEmpty()
            findings(form(Effects.GainLife(1))).shouldHaveSize(1)
        }

        it("accepts the same grant on an Equipment") {
            val boots = CardDefinition(
                name = "Warding Boots",
                manaCost = ManaCost.parse("{1}"),
                typeLine = TypeLine.equipment(),
                script = CardScript(staticAbilities = listOf(wardGrant())),
                equipCost = ManaCost.parse("{1}"),
            )
            findings(boots).shouldBeEmpty()
        }

        it("accepts a creature's own printed ward, which is the correct fix") {
            val card = beast(CardScript()).copy(
                keywordAbilities = listOf(KeywordAbility.Ward(WardCost.Mana("{2}"))),
            )
            findings(card).shouldBeEmpty()
        }

        it("accepts a lord-style grant with an explicit battlefield-scoped filter") {
            val lord = beast(
                CardScript(
                    staticAbilities = listOf(wardGrant(GroupFilter.OtherCreaturesYouControl)),
                ),
            )
            findings(lord).shouldBeEmpty()
        }

        // The Irencrag: a Legendary Artifact whose trigger turns it into an Equipment and grants
        // "equipped creature gets +3/+3". Attach scope inside an effect is correct — by the time
        // the grant applies, the card is an Equipment.
        it("does not flag attach scope nested inside an effect that first makes it an Equipment") {
            val irencrag = CardDefinition(
                name = "Becomes Equipment",
                manaCost = ManaCost.parse("{2}"),
                typeLine = TypeLine.artifact(),
                script = CardScript(
                    triggeredAbilities = listOf(
                        TriggeredAbility(
                            id = AbilityId("CardLinterTest_10"),
                            trigger = EventPattern.CastThisSpellEvent,
                            effect = BecomeArtifactEffect(
                                target = EffectTarget.Self,
                                cardTypes = setOf("ARTIFACT"),
                                subtypes = setOf("Equipment"),
                                loseAllAbilities = true,
                                grantedStaticAbilities = listOf(ModifyStats(3, 3)),
                            ),
                        ),
                    ),
                ),
            )
            findings(irencrag).shouldBeEmpty()
        }

        it("does not flag a creature that transforms into an Aura on its back face") {
            val back = CardDefinition(
                name = "Beast Aura Back",
                manaCost = ManaCost.parse("{3}{G}{G}"),
                typeLine = TypeLine.aura(),
                script = CardScript(
                    auraTarget = AnyTarget(),
                    staticAbilities = listOf(wardGrant()),
                ),
            )
            findings(beast(CardScript(), back = back)).shouldBeEmpty()
        }
    }

    describe("prowess keyword without its trigger") {

        fun findings(card: CardDefinition) = CardLinter.lint(card)
            .filterIsInstance<CardValidationError.ProwessWithoutTrigger>()

        it("flags a card that lists Keyword.PROWESS through keywords(...)") {
            val card = card("Display Prowess") {
                manaCost = "{1}{R}"
                typeLine = "Creature — Human Monk"
                power = 1
                toughness = 1
                keywords(Keyword.PROWESS)
            }
            findings(card).shouldHaveSize(1)
        }

        it("accepts the prowess() builder, which adds the trigger") {
            val card = card("Real Prowess") {
                manaCost = "{1}{R}"
                typeLine = "Creature — Human Monk"
                power = 1
                toughness = 1
                prowess()
            }
            findings(card).shouldBeEmpty()
        }
    }

    describe("cascade keyword without its trigger") {

        fun findings(text: CardBuilder.() -> Unit) = CardLinter.lint(
            card("Cascader") {
                manaCost = "{3}"
                typeLine = "Artifact"
                keywords(Keyword.CASCADE)
                text()
            }
        ).filterIsInstance<CardValidationError.CascadeWithoutTrigger>()

        it("flags the bare keyword") {
            findings {}.shouldHaveSize(1)
        }

        it("accepts the keyword with its cast trigger") {
            findings {
                triggeredAbility {
                    trigger = Triggers.self.isCast()
                    effect = Effects.Cascade
                }
            }.shouldBeEmpty()
        }
    }

    describe("abilities granted from inside a composite static") {

        fun findings(static: StaticAbility) = CardLinter.lint(
            card("Composite") {
                manaCost = "{3}"
                typeLine = "Artifact Creature — Golem"
                power = 1
                toughness = 1
                staticAbility { ability = static }
            }
        ).filterIsInstance<CardValidationError.UnreadAbilityGrantInComposite>()

        val self = GroupFilter.source()
        val pump = ModifyStats(1, 1, self)
        val activated = GrantActivatedAbility(
            ActivatedAbility(id = AbilityId("a"), cost = Costs.Free, effect = Effects.GainLife(1)), self
        )
        val triggered = GrantTriggeredAbility(
            TriggeredAbility(id = AbilityId("t"), trigger = Triggers.self.attacks().event, effect = Effects.GainLife(1)), self
        )

        it("flags a bare activated or triggered grant, under any wrapping") {
            for (grant in listOf(activated, triggered)) {
                val composite = CompositeStaticAbility(listOf(pump, grant))
                findings(composite).shouldHaveSize(1)
                findings(ConditionalStaticAbility(composite, Conditions.IsYourTurn)).shouldHaveSize(1)
                findings(CompositeStaticAbility(listOf(pump, ConditionalStaticAbility(grant, Conditions.IsYourTurn))))
                    .shouldHaveSize(1)
            }
        }

        it("accepts the grant wrapped in GrantStaticAbility, or on its own") {
            findings(CompositeStaticAbility(listOf(pump, GrantStaticAbility(activated, self)))).shouldBeEmpty()
            findings(activated).shouldBeEmpty()
            findings(triggered).shouldBeEmpty()
        }
    }
})
