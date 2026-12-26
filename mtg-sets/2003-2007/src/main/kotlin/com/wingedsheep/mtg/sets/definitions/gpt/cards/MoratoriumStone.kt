package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val MoratoriumStone = card("Moratorium Stone") {
    manaCost = "{1}"
    colorIdentity = "WB"
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Exile target card from a graveyard.\n" +
        "{2}{W}{B}, {T}, Sacrifice this artifact: Exile target nonland card from a graveyard, all other cards from graveyards with the same name as that card, and all permanents with that name."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val card = target(TargetFilter.CardInGraveyard)
        effect = Effects.Exile(card)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}{B}"), Costs.Tap, Costs.SacrificeSelf)
        val card = target(TargetFilter(GameObjectFilter.Nonland, zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val matches = gather(CardSource.FromMultipleZones(
                zones = listOf(Zone.GRAVEYARD, Zone.BATTLEFIELD),
                player = Player.Each,
                filter = GameObjectFilter.Any.sharingNameWith(card)
            ))
            exile(matches)
        }
        description = "{2}{W}{B}, {T}, Sacrifice this artifact: Exile target nonland card from a graveyard, " +
            "all other cards from graveyards with the same name as that card, and all permanents with that name."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "Martina Pilcerova"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5529edfc-22bd-43dc-878b-6ec9fba74795.jpg"
    }
}
