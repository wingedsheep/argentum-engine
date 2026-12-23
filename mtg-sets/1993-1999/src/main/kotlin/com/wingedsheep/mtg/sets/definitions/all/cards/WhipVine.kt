package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WhipVine = card("Whip Vine") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant Wall"
    power = 1
    toughness = 4
    oracleText = "Defender; reach (This creature can block creatures with flying.)\n" +
        "You may choose not to untap this creature during your untap step.\n" +
        "{T}: Tap target creature with flying blocked by this creature. That creature doesn't untap during " +
        "its controller's untap step for as long as this creature remains tapped."

    keywords(Keyword.DEFENDER, Keyword.REACH)
    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Tap
        val flyer = target(TargetFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING).blockedBySource()))
        effect = Effects.Tap(flyer) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, flyer, Duration.WhileSourceTapped("Whip Vine"))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103a"
        artist = "Allen Williams"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b66b9fe-47f1-4786-96d5-981d62012663.jpg?1783947168"
    }
}
