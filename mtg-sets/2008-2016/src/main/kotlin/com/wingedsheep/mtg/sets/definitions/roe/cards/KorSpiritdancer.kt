package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kor Spiritdancer — Rise of the Eldrazi #31 (canonical printing)
 * {1}{W} · Creature — Kor Wizard · 0/2
 *
 * This creature gets +2/+2 for each Aura attached to it.
 * Whenever you cast an Aura spell, you may draw a card.
 *
 * Rabid Wombat's [DynamicAmounts.aurasAttachedToSelf] bonus plus an optional draw on any Aura
 * spell you cast (not only ones targeting this creature).
 */
val KorSpiritdancer = card("Kor Spiritdancer") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Wizard"
    power = 0
    toughness = 2
    oracleText = "This creature gets +2/+2 for each Aura attached to it.\n" +
        "Whenever you cast an Aura spell, you may draw a card."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.aurasAttachedToSelf() * 2,
            toughnessBonus = DynamicAmounts.aurasAttachedToSelf() * 2
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(spell = GameObjectFilter.Enchantment.withSubtype(Subtype.AURA))
        effect = Effects.May(Effects.DrawCards(1))
        description = "Whenever you cast an Aura spell, you may draw a card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Scott Chou"
        flavorText = "She reaches beyond the physical realm, touching the ideals from which all creatures draw their power."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03066fa1-ea16-4a87-9218-120efa976909.jpg?1783942006"
        ruling("2010-06-15", "The second ability triggers when you cast any Aura spell, not just one that targets Kor Spiritdancer.")
        ruling("2010-06-15", "If you cast an Aura spell, Kor Spiritdancer's second ability triggers and goes on the stack on top of it. The ability will resolve before the spell does.")
    }
}
