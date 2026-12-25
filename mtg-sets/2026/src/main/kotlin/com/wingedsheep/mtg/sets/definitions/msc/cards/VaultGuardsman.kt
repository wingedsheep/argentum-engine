package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VaultGuardsman = card("Vault Guardsman") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Human Advisor"
    power = 3
    toughness = 4
    oracleText = "Convoke (Your creatures can help cast this spell. Each creature you tap while casting this spell " +
        "pays for {1} or one mana of that creature's color.)\n" +
        "When this creature enters, exile target artifact or creature an opponent controls until this " +
        "creature leaves the battlefield."

    keywords(Keyword.CONVOKE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.CreatureOrArtifact.opponentControls()))
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "612"
        artist = "Ron Lemen"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/069eb83e-da10-4314-aa0a-35c4344e4e34.jpg?1783903077"
    }
}
