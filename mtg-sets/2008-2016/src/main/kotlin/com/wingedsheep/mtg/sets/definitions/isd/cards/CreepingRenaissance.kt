package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ofChosenCardTypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.OptionType

/**
 * Creeping Renaissance (ISD #174)
 * {3}{G}{G} · Sorcery
 *
 * Choose a permanent type. Return all cards of the chosen type from your graveyard to your hand.
 * Flashback {5}{G}{G}
 *
 * The choice is made on resolution: a card-type choice ([OptionType.CARD_TYPE]) restricted to the
 * permanent types (CR 110.4 — artifact, battle, creature, enchantment, land, planeswalker) by
 * excluding the non-permanent card types, then every graveyard card carrying that type returns.
 */
val CreepingRenaissance = card("Creeping Renaissance") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose a permanent type. Return all cards of the chosen type from your graveyard to your hand.\n" +
        "Flashback {5}{G}{G} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        effect = Effects.Pipeline {
            val type = chooseOption(
                OptionType.CARD_TYPE,
                prompt = "Choose a permanent type",
                excludedOptions = listOf("Instant", "Sorcery", "Kindred"),
            )
            val cards = gather(
                CardSource.FromZone(Zone.GRAVEYARD, filter = GameObjectFilter.Any.ofChosenCardTypeFromVariable(type))
            )
            toHand(cards)
        }
    }

    keywordAbility(KeywordAbility.flashback("{5}{G}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "174"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b965069d-8513-41ab-98f6-3fbd46c19e2d.jpg?1783940922"
        ruling("2011-09-22", "The permanent types are artifact, creature, enchantment, land, and planeswalker.")
    }
}
