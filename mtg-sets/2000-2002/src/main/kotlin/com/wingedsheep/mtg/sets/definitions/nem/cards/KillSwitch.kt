package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KillSwitch = card("Kill Switch") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Tap all other artifacts. They don't untap during their controllers' untap steps for as " +
        "long as this artifact remains tapped."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Artifact).other(),
            Effects.Tap(EffectTarget.IterationEntity) then Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                EffectTarget.IterationEntity,
                Duration.WhileSourceTapped("this artifact")
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "133"
        artist = "Brian Snõddy"
        flavorText = "Success is largely a matter of knowing which lever to pull."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a94cfd63-7f2b-4c0a-8dcb-f22cf83e1e27.jpg?1783945809"
        ruling("2004-10-04", "Note that you can't choose to leave this card tapped during your untap step (unless some other effect says so).")
        ruling("2004-10-04", "Only the artifacts that it tried to tap when the ability resolved are prevented from untapping. Artifacts that enter after that or permanents that become artifacts after that are not affected.")
    }
}
