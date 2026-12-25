package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Fiendlash = card("Fiendlash") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+0 and has reach.\n" +
        "Whenever equipped creature is dealt damage, it deals damage equal to its power to target player " +
        "or planeswalker.\n" +
        "Equip {2}{R}"

    staticAbility {
        ability = ModifyStats(2, 0)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.REACH)
    }

    triggeredAbility {
        trigger = Triggers.attached.isDealtDamage()
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(DynamicAmounts.triggeringPower(), t, damageSource = EffectTarget.TriggeringEntity)
    }

    equipAbility("{2}{R}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Antonio José Manzanedo"
        flavorText = "A fiery scourge for both flesh and soul."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cbc0e7e-b478-431e-abaf-ce7113057730.jpg?1783926246"
        ruling("2021-07-23", "If the equipped creature isn't on the battlefield as the triggered ability resolves but it had lifelink when it left the battlefield, you will gain life.")
        ruling("2021-07-23", "Use the equipped creature's power as the triggered ability resolves to determine how much damage is dealt. If the equipped creature is no longer on the battlefield at that time, use its power as it last existed on the battlefield.")
    }
}
