package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Skinshifter — {1}{G} Creature — Human Shaman 1/1 (M12 #195).
 *
 * The mode is chosen on activation ([ModalEffect.chooseOne]). Each mode is a self-animate whose
 * `creatureTypes` *sets* the creature subtypes (Layer 4), so Skinshifter stops being a Human
 * Shaman, and whose P/T is a Layer 7b base-P/T set — counters and pumps still apply on top.
 */
val Skinshifter = card("Skinshifter") {
    manaCost = "{1}{G}"
    typeLine = "Creature — Human Shaman"
    power = 1
    toughness = 1
    oracleText = "{G}: Choose one. Activate only once each turn.\n" +
        "• Until end of turn, this creature becomes a Rhino with base power and toughness 4/4 and gains trample.\n" +
        "• Until end of turn, this creature becomes a Bird with base power and toughness 2/2 and gains flying.\n" +
        "• Until end of turn, this creature becomes a Plant with base power and toughness 0/8."

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = ModalEffect.chooseOne(
            mode("Until end of turn, this creature becomes a Rhino with base power and toughness 4/4 and gains trample") {
                effect = Effects.BecomeCreature(
                    target = EffectTarget.Self,
                    power = 4,
                    toughness = 4,
                    creatureTypes = setOf("Rhino"),
                    keywords = setOf(Keyword.TRAMPLE),
                    duration = Duration.EndOfTurn,
                )
            },
            mode("Until end of turn, this creature becomes a Bird with base power and toughness 2/2 and gains flying") {
                effect = Effects.BecomeCreature(
                    target = EffectTarget.Self,
                    power = 2,
                    toughness = 2,
                    creatureTypes = setOf("Bird"),
                    keywords = setOf(Keyword.FLYING),
                    duration = Duration.EndOfTurn,
                )
            },
            mode("Until end of turn, this creature becomes a Plant with base power and toughness 0/8") {
                effect = Effects.BecomeCreature(
                    target = EffectTarget.Self,
                    power = 0,
                    toughness = 8,
                    creatureTypes = setOf("Plant"),
                    duration = Duration.EndOfTurn,
                )
            },
        )
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        description = "{G}: Choose one — this creature becomes a 4/4 Rhino with trample, a 2/2 Bird with " +
            "flying, or a 0/8 Plant until end of turn. Activate only once each turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "195"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d56c82ad-5eb1-4653-8f02-e9bb1f6f3154.jpg?1783941054"
        ruling("2011-09-22", "You choose the ability's mode when you activate it.")
        ruling(
            "2011-09-22",
            "No matter which mode you choose, Skinshifter will cease to have any creature types it previously had. " +
                "If you activate its ability choosing the first mode, it will become only a Rhino; it's no longer a Human or a Shaman."
        )
        ruling(
            "2011-09-22",
            "No matter which mode you choose, Skinshifter will retain any other card types it may have. For example, if an " +
                "effect causes Skinshifter to be an artifact in addition to its other types and you activate its ability " +
                "choosing the first mode, it will be both an artifact and a Rhino creature."
        )
        ruling("2011-09-22", "Skinshifter's ability doesn't cause it to lose any other abilities it may have.")
        ruling(
            "2011-09-22",
            "Skinshifter's ability doesn't affect its copiable values. Creatures that enter as a copy of Skinshifter " +
                "will enter as 1/1 Human Shaman creatures."
        )
        ruling("2011-09-22", "You can activate Skinshifter's ability during any player's turn, but only once on each turn.")
    }
}
