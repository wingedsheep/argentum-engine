package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Banishment = card("Banishment") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Flash\n" +
        "When this enchantment enters, exile target nonland permanent an opponent controls and all other " +
        "nonland permanents your opponents control with the same name as that permanent until this " +
        "enchantment leaves the battlefield."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.NonlandPermanentOpponentControls)
        effect = Effects.MoveUntilSourceLeaves(
            GroupFilter(GameObjectFilter.NonlandPermanent.opponentControls().sharingNameWith(t), excludeTarget = true), Zone.EXILE
        ) then Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Darek Zabrocki"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a71caadb-31ab-4b7f-b304-e7d3e8f9d132.jpg?1783922819"
    }
}
