package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Loyal Gyrfalcon
 * {3}{W}
 * Creature — Bird
 * 3/3
 * Defender, flying
 * Whenever you cast a white spell, this creature loses defender until end of turn.
 */
val LoyalGyrfalcon = card("Loyal Gyrfalcon") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 3
    toughness = 3
    oracleText = "Defender, flying\n" +
        "Whenever you cast a white spell, this creature loses defender until end of turn."

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        effect = Effects.RemoveKeyword(Keyword.DEFENDER, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "11"
        artist = "Darrell Riche"
        flavorText = "It's tethered not to keep it from fleeing but to keep it from eating everything in sight."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/547f9f53-0a54-4097-9bb5-8a39732c7016.jpg"
    }
}
