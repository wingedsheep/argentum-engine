package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ChimeOfNight = card("Chime of Night") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura is put into a graveyard from the battlefield, destroy target nonblack creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter(GameObjectFilter.Creature.notColor(Color.BLACK)))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Pete Venters"
        flavorText = "Many sent to serve Davvol carried such instruments, as if to remind him who their true masters were."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1ec7c917-b254-4643-afc2-b6387f267469.jpg?1783946074"
    }
}
