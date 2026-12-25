package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShieldmageAdvocate = card("Shieldmage Advocate") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 3
    oracleText = "{T}: Return target card from an opponent's graveyard to their hand. Prevent all damage that would be dealt to any target this turn by a source of your choice."

    activatedAbility {
        cost = Costs.Tap
        val card = target(TargetFilter(GameObjectFilter.Any.ownedByOpponent(), zone = Zone.GRAVEYARD))
        val recipient = target(Targets.Any)
        effect = Effects.ReturnToHandFromGraveyard(card) then
            Effects.PreventDamage(target = recipient, sources = PreventionSourceFilter.Chosen())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2ea66a41-cb2e-49d6-81fe-3f69b0dfd40e.jpg"
    }
}
