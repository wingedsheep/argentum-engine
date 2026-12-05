package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate

/**
 * Rumbling Aftershocks — Worldwake #89
 * {4}{R} · Enchantment
 *
 * Whenever you cast a kicked spell, you may have this enchantment deal damage to any target equal
 * to the number of times that spell was kicked.
 *
 * The count is the triggering cast's, frozen as the trigger fires: a multikicker spell kicked three
 * times deals 3, a "kicker [A] and/or [B]" spell with both paid deals 2, and a spell countered in
 * response still deals its count.
 */
val RumblingAftershocks = card("Rumbling Aftershocks") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a kicked spell, you may have this enchantment deal damage to any target " +
        "equal to the number of times that spell was kicked."

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.WasKicked))
        val t = target(Targets.Any)
        effect = Effects.May(
            Effects.DealDamage(DynamicAmounts.timesTriggeringSpellWasKicked(), t),
            descriptionOverride = "have this enchantment deal damage to any target equal to the number of " +
                "times that spell was kicked",
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Tomasz Jedruszek"
        flavorText = "\"I like it here. You always get a little more for your mana.\"\n—Chandra Nalaar"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01fd58c6-5bca-4160-bc1e-63b9cb3996ab.jpg?1783942047"
    }
}
