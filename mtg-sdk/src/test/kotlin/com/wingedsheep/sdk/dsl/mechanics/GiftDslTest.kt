package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GiftKind
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.CastChoiceMade
import com.wingedsheep.sdk.scripting.effects.ChooseOpponentForSourceEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GiftGivenEffect
import com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Unit coverage for the gift DSL surface (CR 702.174).
 *
 */
class GiftDslTest : DescribeSpec({

    /** The derived gift ability's rules text. */
    fun CardDefinition.giftAbilityText(): String =
        script.triggeredAbilities.single().descriptionOverride ?: ""


    /** The recipient every gift effect must address: the opponent locked in as the cost was paid. */
    val recipient = EffectTarget.PlayerRef(Player.ChosenOpponent)

    describe("giftSpell") {
        val ordinary = Mode.noTarget(Effects.DrawCards(1))
        val body = Effects.DrawCards(2) then Effects.GainLife(1)

        it("delivers each gift before the spell instructions and signals it once at the end") {
            for (kind in GiftKind.entries) {
                val promised = Mode.noTarget(body, "Promise a gift")
                val spell = Patterns.Mechanic.giftSpell(kind, ordinary, promised)
                spell.countsAsModalSpell shouldBe false
                spell.modes.first() shouldBe ordinary
                val chain = spell.modes.last().effect.shouldBeInstanceOf<CompositeEffect>()
                chain.effects.first().shouldBeInstanceOf<ChooseOpponentForSourceEffect>()
                val resolution = chain.effects.last().shouldBeInstanceOf<CompositeEffect>()
                resolution.effects shouldBe listOf(giftEffect(kind)) + body.effects + GiftGivenEffect
                spell.modes.last().description shouldBe promised.description
            }
        }

        it("keeps a guarded sequence intact so its early stop stays local") {
            val guarded = body.copy(stopOnError = true)
            val spell = Patterns.Mechanic.giftSpell(GiftKind.CARD, ordinary, Mode.noTarget(guarded))
            val chain = spell.modes.last().effect.shouldBeInstanceOf<CompositeEffect>()
            val resolution = chain.effects.last().shouldBeInstanceOf<CompositeEffect>()
            resolution.effects shouldBe listOf(giftEffect(GiftKind.CARD), guarded, GiftGivenEffect)
        }
    }

    describe("giftEffect maps each GiftKind to its CR-defined effect") {

        it("CARD — the chosen player draws a card (CR 702.174e)") {
            val draw = giftEffect(GiftKind.CARD).shouldBeInstanceOf<DrawCardsEffect>()
            draw.target shouldBe recipient
        }

        it("FOOD — the chosen player creates a Food token (CR 702.174d)") {
            val food = giftEffect(GiftKind.FOOD).shouldBeInstanceOf<CreatePredefinedTokenEffect>()
            food.tokenType shouldBe "Food"
            food.controller shouldBe recipient
        }

        it("TREASURE — the chosen player creates a Treasure token (CR 702.174h)") {
            val treasure = giftEffect(GiftKind.TREASURE).shouldBeInstanceOf<CreatePredefinedTokenEffect>()
            treasure.tokenType shouldBe "Treasure"
            treasure.controller shouldBe recipient
        }

        it("TAPPED_FISH — a tapped 1/1 blue Fish for the chosen player (CR 702.174f)") {
            val fish = giftEffect(GiftKind.TAPPED_FISH).shouldBeInstanceOf<CreateTokenEffect>()
            fish.power shouldBe 1
            fish.toughness shouldBe 1
            fish.colors shouldBe setOf(Color.BLUE)
            fish.creatureTypes shouldBe setOf("Fish")
            fish.tapped shouldBe true
            fish.controller shouldBe recipient
        }

        it("OCTOPUS — an 8/8 blue Octopus for the chosen player (CR 702.174i)") {
            val octopus = giftEffect(GiftKind.OCTOPUS).shouldBeInstanceOf<CreateTokenEffect>()
            octopus.power shouldBe 8
            octopus.toughness shouldBe 8
            octopus.colors shouldBe setOf(Color.BLUE)
            octopus.creatureTypes shouldBe setOf("Octopus")
            octopus.tapped shouldBe false
            octopus.controller shouldBe recipient
        }

        it("EXTRA_TURN — the chosen player takes an extra turn (CR 702.174g)") {
            val extraTurn = giftEffect(GiftKind.EXTRA_TURN).shouldBeInstanceOf<TakeExtraTurnEffect>()
            extraTurn.target shouldBe recipient
        }

        it("covers every kind the rules list, so a new one can't ship unmapped") {
            GiftKind.entries.forEach { kind -> giftEffect(kind).shouldBeInstanceOf<Effect>() }
        }
    }

    describe("gift(kind) on a permanent") {

        val equipment = card("Test Gift Equipment") {
            typeLine = "Artifact — Equipment"
            gift(GiftKind.TAPPED_FISH)
        }

        it("adds the keyword and exactly one derived enters ability (CR 702.174a–b)") {
            equipment.keywordAbilities shouldHaveSize 1
            equipment.keywordAbilities.single() shouldBe KeywordAbility.Gift(GiftKind.TAPPED_FISH)
            equipment.script.triggeredAbilities shouldHaveSize 1
        }

        it("gates the enters ability on the promise as an intervening if (CR 603.4)") {
            val condition = equipment.script.triggeredAbilities.single().interveningIf
                .shouldBeInstanceOf<CastChoiceMade>()
            condition.slot shouldBe ChoiceSlot.GIFT_PROMISED
        }

        it("closes with the GiftGiven marker so \"whenever you give a gift\" fires (CR 702.174c)") {
            val composite = equipment.script.triggeredAbilities.single().effect
                .shouldBeInstanceOf<CompositeEffect>()
            composite.effects.last().shouldBeInstanceOf<GiftGivenEffect>()
        }

        it("names the permanent the way the printed card does") {
            equipment.giftAbilityText() shouldContain "When this Equipment enters"

            val aura = card("Test Gift Aura") {
                typeLine = "Enchantment — Aura"
                gift(GiftKind.CARD)
            }
            aura.giftAbilityText() shouldContain "When this Aura enters"
        }

        it("falls back to the rule's own wording when the type line isn't set yet") {
            val unordered = card("Test Gift Unordered") {
                gift(GiftKind.CARD)
                typeLine = "Creature — Raccoon"
                power = 1
                toughness = 1
            }
            unordered.giftAbilityText() shouldContain "When this permanent enters"
        }
    }
})
