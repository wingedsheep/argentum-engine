package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheWaspWinsomeAvenger = card("The Wasp, Winsome Avenger") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Hero"
    power = 2
    toughness = 1
    oracleText = "Flash\n" +
        "Flying\n" +
        "When The Wasp enters, target Hero gains hexproof until end of turn.\n" +
        "Whenever The Wasp attacks, tap target creature defending player controls."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Hero")))
        effect = Effects.GrantKeyword(Keyword.HEXPROOF, t)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Raoul Vitale"
        flavorText = "\"No job too small. No villain too big.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce5fb436-fcc6-426f-a33b-a8ba904df0ff.jpg?1783903288"
    }
}
