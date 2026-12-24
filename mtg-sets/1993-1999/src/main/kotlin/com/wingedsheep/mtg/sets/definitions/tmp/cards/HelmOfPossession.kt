package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HelmOfPossession = card("Helm of Possession") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "You may choose not to untap this artifact during your untap step.\n" +
        "{2}, {T}, Sacrifice a creature: Gain control of target creature for as long as you control this " +
        "artifact and this artifact remains tapped."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.WhileYouControlSourceAndSourceTapped("Helm of Possession"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "291"
        artist = "Janet Aulisio"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79e16191-8dca-491b-b892-17696023d581.jpg?1783946604"
    }
}
