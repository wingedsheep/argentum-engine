package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cloven Casting
 * {5}{U}{R}
 * Enchantment
 * Whenever you cast a multicolored instant or sorcery spell, you may pay {1}. If you do, copy
 * that spell. You may choose new targets for the copy.
 *
 * Rings of Brighthearth's shape over a cast trigger: [Effects.MayPay] is the resolution-time
 * "you may pay {1}. If you do, …", and [Effects.CopyTargetSpell] over the triggering spell reads
 * it through last-known information (so it copies a spell already countered, per the ruling)
 * and prompts for new targets itself.
 */
val ClovenCasting = card("Cloven Casting") {
    manaCost = "{5}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a multicolored instant or sorcery spell, you may pay {1}. " +
        "If you do, copy that spell. You may choose new targets for the copy."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery and GameObjectFilter.Multicolored)
        effect = Effects.MayPay(
            cost = Effects.PayMana("{1}"),
            then = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity),
            descriptionOverride = "Pay {1}? If you do, copy that spell. You may choose new " +
                "targets for the copy."
        )
        description = "Whenever you cast a multicolored instant or sorcery spell, you may pay {1}. " +
            "If you do, copy that spell. You may choose new targets for the copy."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "86"
        artist = "Vance Kovacs"
        flavorText = "\"Let us flee to the deep jungle. Our city is no longer safe—and I suspect " +
            "neither is the fallback retreat.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c62ee3ea-8b85-4b14-87ae-7fca1d98b98b.jpg?1783942423"
        ruling(
            "2009-05-01",
            "This ability triggers only once for each multicolored instant or sorcery spell you " +
                "cast. You can't use a single Cloven Casting to copy the same spell twice."
        )
        ruling(
            "2009-05-01",
            "You can copy the spell that caused Cloven Casting's ability to trigger even if it's " +
                "been countered by the time that ability resolves."
        )
        ruling(
            "2009-05-01",
            "The copy will have the same targets as the spell it's copying unless you choose new " +
                "ones. You may change any number of the targets, including all of them or none of " +
                "them. The new targets must be legal."
        )
        ruling("2009-05-01", "If a modal spell is copied, the copy will have the same mode as the original.")
        ruling(
            "2009-05-01",
            "Abilities that trigger when a spell is cast (such as this ability or cascade) won't " +
                "trigger when you create a copy this way."
        )
    }
}
