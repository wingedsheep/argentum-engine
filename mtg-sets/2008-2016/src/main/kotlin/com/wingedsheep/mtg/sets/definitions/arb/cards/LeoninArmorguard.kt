package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Leonin Armorguard
 * {2}{G}{W}
 * Creature — Cat Soldier
 * 3/3
 * When this creature enters, creatures you control get +1/+1 until end of turn.
 */
val LeoninArmorguard = card("Leonin Armorguard") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Cat Soldier"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, creatures you control get +1/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.ModifyStats(1, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Steven Belledin"
        flavorText = "Well suited are the nacatl to a coat of steel and forge-tempered claws."
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a57cdbd-3cd2-47c1-aec8-7f4fd7a7b804.jpg"
    }
}
