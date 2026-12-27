package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SosukesSummons = card("Sosuke's Summons") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create two 1/1 green Snake creature tokens.\n" +
        "Whenever a nontoken Snake you control enters, you may return this card from your graveyard to your hand."

    spell {
        effect = Effects.CreateToken(
            count = 2,
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Snake"),
            imageUri = "https://cards.scryfall.io/normal/front/6/a/6aaa8539-8d21-4da1-8410-d4354078390f.jpg?1783936409"
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Snake").nontoken().youControl()).enters()
        triggerZone = Zone.GRAVEYARD
        effect = Effects.May(Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42359e94-9f57-45ae-ae39-d4b939813015.jpg?1783944180"
    }
}
