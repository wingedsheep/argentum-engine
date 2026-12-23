package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AmberPrison = card("Amber Prison") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "You may choose not to untap this artifact during your untap step.\n" +
        "{4}, {T}: Tap target artifact, creature, or land. That permanent doesn't untap during its " +
        "controller's untap step for as long as this artifact remains tapped."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        val permanent = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.Tap(permanent) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, permanent, Duration.WhileSourceTapped())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "292"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/046475e5-36d1-4b5f-af31-6df715c7a368.jpg?1783947047"
    }
}
