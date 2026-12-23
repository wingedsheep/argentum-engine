package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val PhyrexianFurnace = card("Phyrexian Furnace") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Exile the bottom card of target player's graveyard.\n" +
        "{1}, Sacrifice this artifact: Exile target card from a graveyard. Draw a card."

    activatedAbility {
        cost = Costs.Tap
        target(Targets.Player)
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, Player.TargetPlayer)
            ifNotEmpty(cards) {
                run(Effects.Exile(cards.asTarget(0), fromZone = Zone.GRAVEYARD))
            }
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.CardInGraveyard)
        effect = Effects.Exile(t, fromZone = Zone.GRAVEYARD) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "155"
        artist = "George Pratt"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e98bca31-8c05-430b-b5d7-331bdc55710a.jpg?1783946712"
    }
}
