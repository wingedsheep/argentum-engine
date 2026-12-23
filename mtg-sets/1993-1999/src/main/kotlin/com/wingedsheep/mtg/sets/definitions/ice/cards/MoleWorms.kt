package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MoleWorms = card("Mole Worms") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Worm"
    power = 1
    toughness = 1
    oracleText = "You may choose not to untap this creature during your untap step.\n" +
        "{T}: Tap target land. It doesn't untap during its controller's untap step for as long as this " +
        "creature remains tapped."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Tap
        val land = target(TargetFilter.Land)
        effect = Effects.Tap(land) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, land, Duration.WhileSourceTapped())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Daniel Gelon"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/4914f6fc-e3e7-426b-8688-12157c7df9e7.jpg?1783947497"
    }
}
