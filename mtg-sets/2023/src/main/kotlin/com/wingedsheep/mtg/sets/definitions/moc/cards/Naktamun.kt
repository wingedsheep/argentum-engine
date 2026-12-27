package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.embalmAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Naktamun = card("Naktamun") {
    colorIdentity = ""
    typeLine = "Plane — Amonkhet"
    oracleText = "Each creature card in your graveyard has embalm. Its embalm cost is equal to its mana cost. (Exile a creature card from your graveyard and pay its embalm cost: Create a token that's a copy of it, except it's a white Zombie in addition to its other types with no mana cost. Embalm only as a sorcery.)\nWhenever chaos ensues, you may discard a card. If you do, draw a card."

    staticAbility {
        ability = GrantActivatedAbility(
            ability = embalmAbility(),
            filter = GroupFilter(GameObjectFilter.Creature.ownedByYou()),
            recipientZone = Zone.GRAVEYARD,
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Patterns.Hand.discardUpToThenDraw(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Robin Olausson"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7ff092bb-e284-4397-a584-6a046145424b.jpg?1783917267"
        ruling("2023-04-14", "Once you’ve activated an embalm ability, the card is immediately exiled. Opponents can’t try to stop the ability by exiling the card or quickly getting the heck off of Naktamun.")
        ruling("2023-04-14", "If a spell or ability resolves during your main phase, causing a creature card to be put into your graveyard, you’ll have priority immediately afterward. You can activate the creature card’s embalm ability before any player can exile it, if it’s legal for you to do so.")
    }
}
