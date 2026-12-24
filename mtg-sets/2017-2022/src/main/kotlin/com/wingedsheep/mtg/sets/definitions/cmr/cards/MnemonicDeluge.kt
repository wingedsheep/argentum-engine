package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MnemonicDeluge = card("Mnemonic Deluge") {
    manaCost = "{6}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exile target instant or sorcery card from a graveyard. Copy that card three times. You may cast " +
        "the copies without paying their mana costs. Exile Mnemonic Deluge."

    spell {
        target(TargetFilter(GameObjectFilter.InstantOrSorcery, zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            val copies = List(3) { copyCards(exiled) }
            copies.forEach { copy ->
                run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(copy)))
            }
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "82"
        artist = "Chris Rallis"
        flavorText = "Past, present, and future surged through the wizard's mind, bringing a flood of possibilities."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d0e725b-2250-4189-9682-73461b5cfed2.jpg?1783928856"
        ruling("2020-11-10", "You create and cast the copies all during the resolution of Mnemonic Deluge. You can't wait and cast them later. If you don't cast all three copies, the ones you don't cast will cease to exist.")
        ruling("2020-11-10", "Because you're casting the spells during the resolution of Mnemonic Deluge, ignore any timing restrictions based on card type. In other words, you can cast copies of a sorcery card this way.")
        ruling("2020-11-10", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast it.")
        ruling("2020-11-10", "If the card you copy has {X} in its mana cost, you must choose 0 as the value of X when casting the copy without paying its mana cost.")
    }
}
