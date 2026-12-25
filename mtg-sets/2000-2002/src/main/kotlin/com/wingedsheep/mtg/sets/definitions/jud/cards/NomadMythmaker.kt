package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nomad Mythmaker
 * {2}{W}
 * Creature — Human Nomad Cleric
 * 2/2
 * {W}, {T}: Put target Aura card from a graveyard onto the battlefield under your control attached to a creature you control.
 */
val NomadMythmaker = card("Nomad Mythmaker") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad Cleric"
    oracleText = "{W}, {T}: Put target Aura card from a graveyard onto the battlefield under your control attached to a creature you control."
    power = 2
    toughness = 2
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val aura = target(TargetFilter(GameObjectFilter.Any.withSubtype("Aura"), zone = Zone.GRAVEYARD))
        effect = Effects.PutOntoBattlefieldAttachedToChosen(aura)
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Eric Peterson"
        flavorText = "Nomads weave tales thicker than tapestries."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a5694fe-57d2-4359-857a-63213d986747.jpg"
    }
}
