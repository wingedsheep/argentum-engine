package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val UrborgUprising = card("Urborg Uprising") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return up to two target creature cards from your graveyard to your hand.\n" +
        "Draw a card."

    spell {
        target = TargetObject(count = 2, optional = true, filter = TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Pipeline { toHand(gather(CardSource.ChosenTargets)) } then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Adam Rex"
        flavorText = "In Urborg, few things are less permanent than death."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/961619e3-f48b-4099-8a33-ca1e294085dd.jpg?1783945346"
        ruling("2022-12-08", "You can cast Urborg Uprising with no targets if you want to only draw a card.")
        ruling("2022-12-08", "If you chose at least one target and all targets are illegal as Urborg Uprising tries to resolve, the spell won’t resolve and you won’t draw a card.")
    }
}
