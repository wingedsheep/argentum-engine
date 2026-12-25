package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ErraticPortal = card("Erratic Portal") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}: Return target creature to its owner's hand unless its controller pays {1}."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{1}"),
            suffer = Effects.ReturnToHand(t),
            player = EffectTarget.TargetController
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "John Matson"
        flavorText = "\"In Barrin's name!\" cried Lyna as Hanna's sword passed through her, \"Ertai sends word that the portal is open—but not for long!\""
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e652007-02f0-424f-b52c-c1540d1939bd.jpg?1783946499"
    }
}
