package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Vex = card("Vex") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. That spell's controller may draw a card."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell() then
            Effects.May(
                effect = Effects.DrawCards(1, EffectTarget.TargetController),
                decisionMaker = EffectTarget.TargetController,
                prompt = "Draw a card?"
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Brian Snõddy"
        flavorText = "\"The druids would be better off if they spent more time in the lab and less time watching trees grow.\"\n—Pontifex, elder researcher"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e28a9f15-5469-4dc2-8a73-646f854fec7e.jpg?1783944446"
    }
}
