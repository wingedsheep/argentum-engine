package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Necrogenesis
 * {B}{G}
 * Enchantment
 * {2}: Exile target creature card from a graveyard. Create a 1/1 green Saproling creature token.
 *
 * The exile is targeted, so if the card leaves the graveyard before resolution the whole ability
 * fizzles and no Saproling is created (2008-10-01 ruling) — the engine's standard all-targets-illegal
 * handling. Same shape as Pharika's ability, but the token always goes to Necrogenesis's controller.
 */
val Necrogenesis = card("Necrogenesis") {
    manaCost = "{B}{G}"
    colorIdentity = "BG"
    typeLine = "Enchantment"
    oracleText = "{2}: Exile target creature card from a graveyard. Create a 1/1 green Saproling creature token."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val creatureCard = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.Exile(creatureCard) then Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling"),
            imageUri = "https://cards.scryfall.io/normal/front/6/2/622759a9-e68b-48c1-8e03-beaab0a52556.jpg"
        )
        description = "{2}: Exile target creature card from a graveyard. Create a 1/1 green Saproling creature token."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "181"
        artist = "Trevor Claxton"
        flavorText = "\"Those may be the squirms of one life ending or of another beginning. Either way, I'd leave it alone.\"\n—Rakka Mar"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1dc3ea5f-1261-4f27-a87a-2b4475ad6a4b.jpg?1783942543"
        ruling(
            "2008-10-01",
            "If the targeted card is removed from the graveyard before the ability resolves, the ability doesn't " +
                "resolve. You won't get a Saproling token."
        )
    }
}
