package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SharpshooterElf = card("Sharpshooter Elf") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Ranger"
    toughness = 2
    oracleText = "Reach\n" +
        "Sharpshooter Elf's power is equal to the number of creatures you control.\n" +
        "When this creature enters, it deals damage equal to its power to target creature with flying an " +
        "opponent controls."

    keywords(Keyword.REACH)

    dynamicPower(DynamicAmounts.creaturesYouControl())

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING).opponentControls()))
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "253"
        artist = "Caroline Gariba"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfcd60dc-9534-412d-af48-31fcd8ea0843.jpg?1783922703"
        ruling("2022-06-10", "If Sharpshooter Elf leaves the battlefield while its triggered ability is on the stack, use its power as it last existed on the battlefield to determine how much damage it deals.")
    }
}
