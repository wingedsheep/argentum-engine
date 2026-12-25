package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThranWeaponry = card("Thran Weaponry") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Echo {4} (At the beginning of your upkeep, if this came under your control since the beginning of " +
        "your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "You may choose not to untap this artifact during your untap step.\n" +
        "{2}, {T}: All creatures get +2/+2 for as long as this artifact remains tapped."

    echo(ManaCost.parse("{4}"))

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.ModifyStats(2, 2, EffectTarget.IterationEntity, Duration.WhileSourceTapped("this artifact")))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60f005ae-fca1-4a48-84a3-4b217ac879ce.jpg?1783946220"
    }
}
