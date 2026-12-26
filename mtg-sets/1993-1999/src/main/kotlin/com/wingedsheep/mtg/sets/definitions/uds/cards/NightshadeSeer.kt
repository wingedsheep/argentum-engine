package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val NightshadeSeer = card("Nightshade Seer") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}{B}, {T}: Reveal any number of black cards in your hand. Target creature gets -X/-X until end " +
        "of turn, where X is the number of cards revealed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.BLACK))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of black cards from your hand"
            )
            reveal(revealed)
            run(Effects.ModifyStats(-revealed.count, -revealed.count, t))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2262467-1354-4aec-84a2-21916c44b9ef.jpg?1783946073"
        ruling("2004-10-04", "You can reveal zero cards to give -0/-0 to a creature.")
    }
}
