package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ParallectricFeedback = card("Parallectric Feedback") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Parallectric Feedback deals damage to target spell's controller equal to that spell's mana value."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.DealDamage(
            DynamicAmounts.manaValueOf(spell),
            EffectTarget.PlayerRef(Player.ControllerOf("target spell", spell)),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Mitch Cotie"
        flavorText = "\"You can't have so many people living so close together, all practicing so much magic, and not expect some feedback.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/9/891f1d29-377a-4f71-917f-ff10e785caee.jpg"
    }
}
