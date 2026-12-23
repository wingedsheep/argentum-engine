package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Reiterate — Time Spiral #175 (canonical printing)
 * {1}{R}{R} · Instant
 *
 * Buyback {3}
 * Copy target instant or sorcery spell. You may choose new targets for the copy.
 */
val Reiterate = card("Reiterate") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Copy target instant or sorcery spell. You may choose new targets for the copy."

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        val spell = target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.CopyTargetSpell(spell)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "175"
        artist = "Dan Murayama Scott"
        flavorText = "\"Echoes of the Mirari's power yet linger.\"\n—Zyd, Kamahlite druid"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bc2151b-acec-4237-8f6f-ed97055f3bb9.jpg?1783943217"
        ruling("2021-03-19", "The copy is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger. The copy will resolve before the original spell does.")
        ruling("2021-03-19", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2021-03-19", "You can't choose to pay any alternative or additional costs for the copy. However, effects based on any alternative or additional costs that were paid for the original spell are copied as though those same costs were paid for the copy.")
    }
}
