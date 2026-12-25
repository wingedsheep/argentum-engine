package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HurlThroughHell = card("Hurl Through Hell") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "Exile target creature. Until the end of your next turn, you may cast that card and you may spend " +
        "mana as though it were mana of any color to cast that spell."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val card = gather(CardSource.Entity(t))
            exile(card)
            run(Effects.GrantMayPlayFromExile(
                card, MayPlayExpiry.UntilEndOfNextTurn, withAnyManaColor = true, nonLandOnly = true
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Olena Richards"
        flavorText = "No one returns unchanged."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47a3321c-28ed-4cd7-84d8-c8cecc09348b.jpg?1783926240"
        ruling("2021-07-23", "You must still follow all normal timing rules for casting the spell.")
        ruling("2021-07-23", "If the creature you exile is actually a land card that was animated, you won't be able to play the land card from exile.")
    }
}
