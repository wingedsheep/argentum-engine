package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.RedirectDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Pariah — Urza's Saga #28
 * {2}{W} · Enchantment — Aura
 *
 * Enchant creature
 * All damage that would be dealt to you is dealt to enchanted creature instead.
 *
 * The Aura original of the Pariah shape (Pariah's Shield is the Equipment half): a static
 * [RedirectDamage] to [EffectTarget.EnchantedCreature], resolved off the Aura's own
 * `AttachedToComponent`. `Recipient.You` is the Aura's controller, so the shield follows a
 * control change of Pariah itself; combat damage stays combat damage when redirected.
 */
val Pariah = card("Pariah") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nAll damage that would be dealt to you is dealt to enchanted creature instead."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(
        RedirectDamage(
            redirectTo = EffectTarget.EnchantedCreature,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Jon J Muth"
        flavorText = "\"It is *not* sad,\" Radiant chided the lesser angel. \"It is right. Every society must have its outcasts.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/4/0447f9e1-792b-4200-9ef3-7cd95c326b88.jpg?1783946372"

        ruling(
            "2024-04-12",
            "If you would be dealt combat damage, the damage dealt to the enchanted creature instead is still combat damage."
        )
        ruling(
            "2024-04-12",
            "If you control multiple Pariahs enchanting different creatures, you choose which redirection " +
                "effect to apply. You can't divide damage dealt by one source or combat damage dealt by " +
                "multiple creatures simultaneously."
        )
    }
}
