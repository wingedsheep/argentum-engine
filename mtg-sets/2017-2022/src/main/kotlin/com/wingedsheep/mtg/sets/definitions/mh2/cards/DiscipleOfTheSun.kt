package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DiscipleOfTheSun = card("Disciple of the Sun") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 3
    toughness = 3
    oracleText = "Lifelink\n" +
        "When this creature enters, return target permanent card with mana value 3 or less from your graveyard to your hand."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val x = target(TargetFilter(GameObjectFilter.Permanent.manaValueAtMost(3).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHand(x)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11"
        artist = "Eric Deschamps"
        flavorText = "Heart of a titan, faith as bright as the dawn."
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad9723a1-7c5f-49ea-a8c6-24ee572d839f.jpg?1783926892"
    }
}
