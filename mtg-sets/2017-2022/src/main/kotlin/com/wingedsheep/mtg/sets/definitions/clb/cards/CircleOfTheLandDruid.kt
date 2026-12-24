package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CircleOfTheLandDruid = card("Circle of the Land Druid") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Gnome Druid"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, you may mill four cards. (You may put the top four cards of your " +
        "library into your graveyard.)\n" +
        "Natural Recovery — When this creature dies, return target land card from your graveyard to your " +
        "hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(Patterns.Library.mill(4), feasibility = FeasibilityCheck.HasCardsInZone(Zone.LIBRARY, count = 4))
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter((GameObjectFilter.Land).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "220"
        artist = "Alexandre Honoré"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e84fc74-5b33-423a-82c7-983320fce7a3.jpg?1783922718"
    }
}
