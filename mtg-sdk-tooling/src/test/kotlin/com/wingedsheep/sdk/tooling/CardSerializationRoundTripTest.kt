package com.wingedsheep.sdk.tooling

import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.vividCostReduction
import com.wingedsheep.sdk.dsl.vividEtb
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.ForEachInGroupEffect
import com.wingedsheep.sdk.scripting.effects.ForEachPlayerCollectingEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.GainControlEffect
import com.wingedsheep.sdk.scripting.effects.GrantHarmonizeEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.effects.GainLifeEffect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.MoveTrackedBattlefieldObjectEffect
import com.wingedsheep.sdk.scripting.effects.SetBaseStatsEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import com.wingedsheep.sdk.serialization.CardSerialization
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Tests that card definitions can be serialized to JSON and deserialized back
 * using the @SerialName annotations for polymorphic type discrimination.
 */
class CardSerializationRoundTripTest : DescribeSpec({

    val json = CardSerialization.json

    describe("Effect round-trip serialization") {

        it("should round-trip player-iteration collection reducers") {
            val card = card("Collect Player Outputs") {
                manaCost = "{B}"
                typeLine = "Sorcery"
                spell {
                    effect = ForEachPlayerCollectingEffect(
                        players = Player.EachOpponent,
                        effects = listOf(DrawCardsEffect(DynamicAmount.Fixed(1))),
                        collectCollections = mapOf("local" to "all")
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            val effect = CardLoader.fromJson(serialized).script.spellEffect as ForEachEffect

            effect.collectCollections shouldBe mapOf("local" to "all")
        }

        it("should round-trip a simple damage spell") {
            val card = card("Lightning Bolt") {
                manaCost = "{R}"
                typeLine = "Instant"
                spell {
                    target = Targets.CreatureOrPlayer
                    effect = DealDamageEffect(
                        amount = DynamicAmount.Fixed(3),
                        target = EffectTarget.ContextTarget(0)
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "\"type\""
            serialized shouldContain "DealDamage"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.name shouldBe "Lightning Bolt"
            deserialized.script.spellEffect.shouldBeInstanceOf<DealDamageEffect>()
        }

        it("should round-trip the unified SetBaseStats effect, preserving a null stat") {
            // Toughness-only: power must survive serialization as null so projection leaves it unchanged.
            val card = card("Set Stats Test") {
                manaCost = "{U}"
                typeLine = "Instant"
                spell {
                    target = TargetObject(filter = TargetFilter.Creature)
                    effect = Effects.SetBaseToughness(
                        EffectTarget.ContextTarget(0),
                        DynamicAmount.Fixed(7),
                        Duration.EndOfTurn
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "SetBaseStats"

            val deserialized = CardLoader.fromJson(serialized)
            val effect = deserialized.script.spellEffect
            effect.shouldBeInstanceOf<SetBaseStatsEffect>()
            effect.power shouldBe null
            effect.toughness shouldBe DynamicAmount.Fixed(7)
            effect.duration shouldBe Duration.EndOfTurn
        }

        it("should round-trip a tracked battlefield-object move") {
            val card = card("Tracked Move Test") {
                manaCost = "{U}"
                typeLine = "Instant"
                spell {
                    target = TargetObject(filter = TargetFilter.Permanent)
                    effect = MoveTrackedBattlefieldObjectEffect(
                        target = EffectTarget.ContextTarget(0),
                        destination = Zone.HAND,
                        enteredBattlefieldTimestamp = 42L
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "MoveTrackedBattlefieldObject"

            val deserialized = CardLoader.fromJson(serialized)
            val effect = deserialized.script.spellEffect
            effect.shouldBeInstanceOf<MoveTrackedBattlefieldObjectEffect>()
            effect.destination shouldBe Zone.HAND
            effect.enteredBattlefieldTimestamp shouldBe 42L
        }

        it("should round-trip a creature with triggered ability") {
            val card = card("Siege-Gang Commander") {
                manaCost = "{3}{R}{R}"
                typeLine = "Creature — Goblin"
                power = 2
                toughness = 2

                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = CreateTokenEffect(
                        name = "Goblin",
                        power = 1,
                        toughness = 1,
                        colors = setOf(Color.RED),
                        creatureTypes = setOf("Goblin"),
                        count = 3
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "ZoneChangeEvent"
            serialized shouldContain "CreateToken"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.name shouldBe "Siege-Gang Commander"
            deserialized.script.triggeredAbilities.size shouldBe 1
            deserialized.script.triggeredAbilities[0].effect.shouldBeInstanceOf<CreateTokenEffect>()
        }

        it("should round-trip a GrantHarmonize effect (Songcrafter Mage)") {
            val card = card("Songcrafter Mage") {
                manaCost = "{G}{U}{R}"
                typeLine = "Creature — Human Bard"
                power = 3
                toughness = 2

                triggeredAbility {
                    trigger = Triggers.self.enters()
                    target = TargetObject(filter = TargetFilter.InstantOrSorceryInGraveyard.ownedByYou())
                    effect = Effects.GrantHarmonize(EffectTarget.ContextTarget(0))
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "GrantHarmonize"

            val deserialized = CardLoader.fromJson(serialized)
            val effect = deserialized.script.triggeredAbilities[0].effect
                .shouldBeInstanceOf<GrantHarmonizeEffect>()
            // Default: cost is null (equal to the card's own mana cost) and grant lasts EOT.
            effect.cost shouldBe null
            effect.duration shouldBe Duration.EndOfTurn
        }

        it("should round-trip a composite effect") {
            val card = card("Drain Life") {
                manaCost = "{1}{B}"
                typeLine = "Sorcery"
                spell {
                    val any = target(Targets.Any)
                    effect = DealDamageEffect(DynamicAmount.Fixed(3), any) then
                            GainLifeEffect(DynamicAmount.Fixed(3))
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "Composite"
            serialized shouldContain "DealDamage"
            serialized shouldContain "GainLife"

            val deserialized = CardLoader.fromJson(serialized)
            val composite = deserialized.script.spellEffect.shouldBeInstanceOf<CompositeEffect>()
            composite.effects.size shouldBe 2
        }

        it("should round-trip a creature with upkeep trigger") {
            val card = card("Wretched Anurid") {
                manaCost = "{1}{B}"
                typeLine = "Creature — Zombie Frog Beast"
                power = 3
                toughness = 3

                triggeredAbility {
                    trigger = Triggers.another(GameObjectFilter.Creature).enters()
                    effect = LoseLifeEffect(
                        amount = DynamicAmount.Fixed(1),
                        target = EffectTarget.Controller
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            val deserialized = CardLoader.fromJson(serialized)
            deserialized.name shouldBe "Wretched Anurid"
            deserialized.script.triggeredAbilities[0].trigger.shouldBeInstanceOf<EventPattern.ZoneChangeEvent>()
        }
    }

    describe("Predicate round-trip serialization") {

        it("should round-trip card predicates") {
            val filter = GameObjectFilter.Creature
                .withColor(Color.BLACK)
                .tapped()
                .youControl()

            val card = card("Test Card") {
                manaCost = "{B}"
                typeLine = "Sorcery"
                spell {
                    effect = ForEachInGroupEffect(
                        filter = GroupFilter(filter),
                        effect = MoveToZoneEffect(EffectTarget.IterationEntity, Zone.GRAVEYARD, byDestruction = true)
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "HasColor"
            serialized shouldContain "IsTapped"
            serialized shouldContain "ControlledByYou"

            val deserialized = CardLoader.fromJson(serialized)
            val effect = deserialized.script.spellEffect as ForEachEffect
            val space = effect.space as IterationSpace.Group
            space.filter.baseFilter.cardPredicates.any { it is CardPredicate.HasColor } shouldBe true
            space.filter.baseFilter.statePredicates.any { it is StatePredicate.IsTapped } shouldBe true
            space.filter.baseFilter.controllerPredicate shouldBe ControllerPredicate.ControlledByYou
        }
    }

    describe("KeywordAbility round-trip serialization") {

        it("should round-trip keyword abilities") {
            val card = card("Morphling") {
                manaCost = "{3}{U}{U}"
                typeLine = "Creature — Shapeshifter"
                power = 3
                toughness = 3
                keywordAbility(KeywordAbility.Simple(Keyword.FLYING))
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "Simple"
            serialized shouldContain "FLYING"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.keywordAbilities.size shouldBe 1
            deserialized.keywordAbilities[0].shouldBeInstanceOf<KeywordAbility.Simple>()
        }

        it("should round-trip morph keyword") {
            val card = card("Blistering Firecat") {
                manaCost = "{1}{R}{R}{R}"
                typeLine = "Creature — Elemental Cat"
                power = 7
                toughness = 1
                keywordAbility(KeywordAbility.Simple(Keyword.TRAMPLE))
                keywordAbility(KeywordAbility.Simple(Keyword.HASTE))
                keywordAbility(KeywordAbility.Morph(ManaCost.parse("{R}{R}")))
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "Morph"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.keywordAbilities.any { it is KeywordAbility.Morph } shouldBe true
        }
    }

    describe("Duration round-trip serialization") {

        it("should round-trip duration types") {
            val card = card("Threaten") {
                manaCost = "{2}{R}"
                typeLine = "Sorcery"
                spell {
                    target = TargetObject(filter = TargetFilter.Creature)
                    effect = GainControlEffect(
                        target = EffectTarget.ContextTarget(0),
                        duration = Duration.EndOfTurn
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "EndOfTurn"

            val deserialized = CardLoader.fromJson(serialized)
            val effect = deserialized.script.spellEffect as GainControlEffect
            effect.duration shouldBe Duration.EndOfTurn
        }
    }

    describe("Static ability round-trip serialization") {

        it("should round-trip static abilities") {
            val card = card("Glorious Anthem") {
                manaCost = "{1}{W}{W}"
                typeLine = "Enchantment"
                staticAbility {
                    ability = ModifyStats(
                        powerBonus = 1,
                        toughnessBonus = 1,
                        filter = GroupFilter.AllCreaturesYouControl
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "ModifyStats"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.script.staticAbilities.size shouldBe 1
            deserialized.script.staticAbilities[0].shouldBeInstanceOf<ModifyStats>()
        }
    }

    describe("Replacement effect round-trip serialization") {

        it("should round-trip replacement effects") {
            val card = card("Doubling Season") {
                manaCost = "{4}{G}"
                typeLine = "Enchantment"
                replacementEffect(MultiplyTokenCreation())
                replacementEffect(ScaleCounterPlacement())
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "MultiplyTokenCreation"
            serialized shouldContain "ScaleCounterPlacement"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.script.replacementEffects.size shouldBe 2
        }

        it("should round-trip a granted token-filtered RedirectEntryController (Crafty Cutpurse)") {
            val redirect = RedirectEntryController(
                EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Token, to = Zone.BATTLEFIELD)
            )
            val card = card("Crafty Cutpurse") {
                manaCost = "{3}{U}"
                typeLine = "Creature — Human Pirate"
                power = 2
                toughness = 2
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    effect = Effects.GrantReplacementEffect(redirect, EffectTarget.Self, Duration.EndOfTurn)
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "RedirectEntryController"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.script.triggeredAbilities.single().effect shouldBe
                card.script.triggeredAbilities.single().effect
            redirect.description shouldBe
                "Each token that would be created under an opponent's control is created under your control instead"
        }

        it("should round-trip a granted creature-filtered RedirectEntryController (Gather Specimens)") {
            val redirect = RedirectEntryController(
                EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature, to = Zone.BATTLEFIELD)
            )
            val card = card("Gather Specimens") {
                manaCost = "{3}{U}{U}{U}"
                typeLine = "Instant"
                spell {
                    effect = Effects.GrantReplacementEffect(redirect, EffectTarget.Self, Duration.EndOfTurn)
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "RedirectEntryController"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.script.spellEffect shouldBe card.script.spellEffect
            redirect.description shouldBe
                "If a creature would enter the battlefield under an opponent's control, it enters under your control instead"
        }
    }

    describe("Condition round-trip serialization") {

        it("should round-trip ModalEffect with minChooseCount and allowRepeat") {
            val card = card("Flexible Command") {
                manaCost = "{1}{U}{U}"
                typeLine = "Instant"
                spell {
                    modal(chooseCount = 3, minChooseCount = 1, allowRepeat = true) {
                        mode("Draw a card", DrawCardsEffect(DynamicAmount.Fixed(1), EffectTarget.Controller))
                        mode("Gain 2 life", GainLifeEffect(DynamicAmount.Fixed(2), EffectTarget.Controller))
                        mode("Opponent loses 1 life", LoseLifeEffect(DynamicAmount.Fixed(1), EffectTarget.Controller))
                    }
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "Modal"
            serialized shouldContain "minChooseCount"
            serialized shouldContain "allowRepeat"

            val deserialized = CardLoader.fromJson(serialized)
            val modal = deserialized.script.spellEffect.shouldBeInstanceOf<ModalEffect>()
            modal.chooseCount shouldBe 3
            modal.minChooseCount shouldBe 1
            modal.allowRepeat shouldBe true
            modal.modes.size shouldBe 3
            modal.description shouldContain "Choose one or more"
            modal.description shouldContain "You may choose the same mode more than once."
        }

        it("should default minChooseCount = chooseCount and allowRepeat = false for older payloads") {
            val directModal = ModalEffect(
                modes = listOf(
                    Mode.noTarget(DrawCardsEffect(DynamicAmount.Fixed(1), EffectTarget.Controller), "Draw a card"),
                    Mode.noTarget(GainLifeEffect(DynamicAmount.Fixed(2), EffectTarget.Controller), "Gain 2 life")
                ),
                chooseCount = 2,
                additionalManaCostPerExtraMode = "{3}"
            )
            directModal.minChooseCount shouldBe 2
            directModal.allowRepeat shouldBe false
            directModal.additionalManaCostPerExtraMode shouldBe "{3}"

            // Produce a payload written by an older schema by round-tripping through
            // the current serializer and stripping the new fields.
            val fullJson = json.encodeToString(
                com.wingedsheep.sdk.scripting.effects.Effect.serializer(),
                directModal
            )
            val legacyJson = fullJson
                .replace(Regex(",\\s*\"minChooseCount\"\\s*:\\s*\\d+"), "")
                .replace(Regex(",\\s*\"allowRepeat\"\\s*:\\s*(true|false)"), "")
                .replace(Regex(",\\s*\"additionalManaCostPerExtraMode\"\\s*:\\s*\"[^\"]+\""), "")
            legacyJson shouldContain "\"chooseCount\""
            (legacyJson.contains("minChooseCount") || legacyJson.contains("allowRepeat")) shouldBe false

            val parsed = json.decodeFromString(
                com.wingedsheep.sdk.scripting.effects.Effect.serializer(),
                legacyJson
            ).shouldBeInstanceOf<ModalEffect>()
            parsed.chooseCount shouldBe 2
            parsed.minChooseCount shouldBe 2
            parsed.allowRepeat shouldBe false
            parsed.additionalManaCostPerExtraMode shouldBe null
        }

        it("should round-trip a card built with the vividEtb DSL helper") {
            val card = card("Test Vivid ETB Card") {
                manaCost = "{4}{G}"
                typeLine = "Creature — Elemental"
                power = 3
                toughness = 3

                vividEtb { colors ->
                    DrawCardsEffect(count = colors, target = EffectTarget.Controller)
                }
            }

            val serialized = CardLoader.toJson(card)
            // Vivid ability-word tag is in the keyword set.
            serialized shouldContain "\"VIVID\""
            // The ETB wraps a normal triggered ability + DynamicAmount around colorsAmongPermanents.
            serialized shouldContain "\"DrawCards\""
            serialized shouldContain "\"AggregateBattlefield\""
            serialized shouldContain "\"DISTINCT_COLORS\""

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.keywords.contains(Keyword.VIVID) shouldBe true
            deserialized.script.triggeredAbilities.size shouldBe 1
        }

        it("should round-trip a card built with the vividCostReduction DSL helper") {
            val card = card("Test Vivid Cost Reduction Card") {
                manaCost = "{5}{R}"
                typeLine = "Creature — Dragon"
                power = 4
                toughness = 4

                vividCostReduction()
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "\"VIVID\""
            serialized shouldContain "ModifySpellCost"
            serialized shouldContain "ColorsAmongPermanentsYouControl"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.keywords.contains(Keyword.VIVID) shouldBe true
            deserialized.script.staticAbilities.size shouldBe 1
        }

        it("should round-trip a source-relative cost reduction") {
            // The Scarlet Witch shape: the reduction amount is a DynamicAmount read off the
            // permanent the static lives on, so the whole amount has to survive inside the source.
            val card = card("Test Source Property Discounter") {
                manaCost = "{2}{R}"
                typeLine = "Creature — Wizard"
                power = 2
                toughness = 3

                staticAbility {
                    ability = ModifySpellCost(
                        target = SpellCostTarget.YouCast(
                            GameObjectFilter.InstantOrSorcery.manaValueAtLeast(4)
                        ),
                        modification = CostModification.ReduceGenericBy(
                            CostReductionSource.Dynamic(
                                DynamicAmount.EntityProperty(
                                    EffectTarget.Self,
                                    EntityNumericProperty.Power
                                )
                            )
                        ),
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "\"Dynamic\""
            serialized shouldContain "\"Self\""
            serialized shouldContain "\"Power\""

            val deserialized = CardLoader.fromJson(serialized)
            val ability = deserialized.script.staticAbilities.single() as ModifySpellCost
            val modification = ability.modification as CostModification.ReduceGenericBy
            modification.source shouldBe CostReductionSource.Dynamic(
                DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.Power)
            )
        }

        it("should round-trip activated ability costs") {
            val card = card("Ancestor's Prophet") {
                manaCost = "{4}{W}"
                typeLine = "Creature — Human Cleric"
                power = 1
                toughness = 5

                activatedAbility {
                    cost = Costs.TapPermanents(
                        count = 5,
                        filter = GameObjectFilter.Creature.withSubtype("Cleric")
                    )
                    effect = GainLifeEffect(
                        amount = DynamicAmount.Fixed(10),
                        target = EffectTarget.Controller
                    )
                }
            }

            val serialized = CardLoader.toJson(card)
            serialized shouldContain "AtomTapPermanents"
            serialized shouldContain "GainLife"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.script.activatedAbilities.size shouldBe 1
        }
    }

    describe("Split-card round-trip") {

        it("should round-trip a SPLIT card with two faces") {
            val annex = card("Unholy Annex // Ritual Chamber") {
                layout = CardLayout.SPLIT
                face("Unholy Annex") {
                    manaCost = "{2}{B}"
                    typeLine = "Enchantment — Room"
                    oracleText = "At the beginning of your end step, draw a card."
                    triggeredAbility {
                        trigger = Triggers.you.beginningOf(Step.END)
                        effect = Effects.DrawCards(1)
                    }
                }
                face("Ritual Chamber") {
                    manaCost = "{3}{B}{B}"
                    typeLine = "Enchantment — Room"
                    oracleText = "When this enters, draw a card."
                    triggeredAbility {
                        trigger = Triggers.self.enters()
                        effect = Effects.DrawCards(1)
                    }
                }
            }

            val serialized = CardLoader.toJson(annex)
            serialized shouldContain "\"layout\""
            serialized shouldContain "SPLIT"
            serialized shouldContain "Unholy Annex"
            serialized shouldContain "Ritual Chamber"

            val deserialized = CardLoader.fromJson(serialized)
            deserialized.layout shouldBe CardLayout.SPLIT
            deserialized.cardFaces.size shouldBe 2
            deserialized.cardFaces[0].name shouldBe "Unholy Annex"
            deserialized.cardFaces[0].manaCost.toString() shouldBe "{2}{B}"
            deserialized.cardFaces[0].script.triggeredAbilities.size shouldBe 1
            deserialized.cardFaces[1].name shouldBe "Ritual Chamber"
            deserialized.cardFaces[1].manaCost.toString() shouldBe "{3}{B}{B}"
            deserialized.cardFaces[1].script.triggeredAbilities.size shouldBe 1
        }
    }
})
