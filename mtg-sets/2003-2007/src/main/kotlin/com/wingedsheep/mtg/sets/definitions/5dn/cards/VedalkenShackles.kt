package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val VedalkenShackles = card("Vedalken Shackles") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "You may choose not to untap this artifact during your untap step.\n" +
        "{2}, {T}: Gain control of target creature with power less than or equal to the number of Islands " +
        "you control for as long as this artifact remains tapped."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Creature.powerAtMostDynamic(
            DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype("Island"))
        )))
        effect = Effects.GainControl(t, Duration.WhileSourceTapped())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cef06f56-a7a8-4c0f-8755-56b46d2aa82c.jpg?1783944370"
        ruling("2004-12-01", "The creature’s power and the number of Islands you control matter only when the ability is activated and when it resolves. After that, only the fact that Vedalken Shackles remains tapped matters. If the creature stops being a creature, you’ll keep control of it.")
        ruling("2004-12-01", "If Vedalken Shackles becomes untapped before its ability resolves, you won’t gain control of the creature.")
        ruling("2004-12-01", "If Vedalken Shackles leaves the battlefield, it’s no longer tapped, so the control-changing effect ends.")
    }
}
