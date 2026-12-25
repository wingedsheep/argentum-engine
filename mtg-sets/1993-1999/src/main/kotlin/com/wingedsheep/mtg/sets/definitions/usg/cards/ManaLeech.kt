package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ManaLeech = card("Mana Leech") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Leech"
    power = 1
    toughness = 1
    oracleText = "You may choose not to untap this creature during your untap step.\n" +
        "{T}: Tap target land. It doesn't untap during its controller's untap step for as long as this " +
        "creature remains tapped."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Land)
        effect = Effects.Tap(t) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, t, Duration.WhileSourceTapped())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Mark A. Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a288616-5350-43eb-b718-5bfeb5be4ed4.jpg?1783946342"
    }
}
