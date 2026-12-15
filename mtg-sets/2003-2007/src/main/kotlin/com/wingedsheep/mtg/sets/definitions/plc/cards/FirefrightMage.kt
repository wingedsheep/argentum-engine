package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Firefright Mage — Planar Chaos #99
 * {R} · Creature — Goblin Spellshaper · 1/1 · Common
 *
 * {1}{R}, {T}, Discard a card: Target creature can't be blocked this turn except by artifact
 * creatures and/or red creatures.
 *
 * The one-shot, until-end-of-turn counterpart of Skirk Shaman's static restriction, granted to a
 * target through [Effects.GrantCantBeBlockedExceptBy] (as Tatsunari, Toad Rider does).
 */
val FirefrightMage = card("Firefright Mage") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{1}{R}, {T}, Discard a card: Target creature can't be blocked this turn except by " +
        "artifact creatures and/or red creatures."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap, Costs.DiscardCard)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantCantBeBlockedExceptBy(
            target = t,
            blockerFilter = GameObjectFilter.ArtifactCreature or GameObjectFilter.Creature.withColor(Color.RED)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "Greg Staples"
        flavorText = "After millennia of advancement in goblin military theory, Toggo VI realized that almost everyone is afraid of fire."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6e1f374-d5fc-4f39-ad2a-2c9dad74efd3.jpg?1783943147"
    }
}
