package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Fable of Wolf and Owl
 * {3}{G/U}{G/U}{G/U}
 * Enchantment
 * Whenever you cast a green spell, you may create a 2/2 green Wolf creature token.
 * Whenever you cast a blue spell, you may create a 1/1 blue Bird creature token with flying.
 */
val FableOfWolfAndOwl = card("Fable of Wolf and Owl") {
    manaCost = "{3}{G/U}{G/U}{G/U}"
    colorIdentity = "GU"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a green spell, you may create a 2/2 green Wolf creature token.\n" +
        "Whenever you cast a blue spell, you may create a 1/1 blue Bird creature token with flying."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        optional = true
        effect = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wolf")
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLUE))
        optional = true
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLUE),
            creatureTypes = setOf("Bird"),
            keywords = setOf(Keyword.FLYING)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Heather Hudson"
        flavorText = "The forest grew fangs. The sky spread its wings."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be364b69-aa59-420c-a613-b1d0b303a4e5.jpg"
    }
}
