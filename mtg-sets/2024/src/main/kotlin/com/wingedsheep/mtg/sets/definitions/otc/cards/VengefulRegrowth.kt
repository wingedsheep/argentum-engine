package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VengefulRegrowth = card("Vengeful Regrowth") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Return up to three target land cards from your graveyard to the battlefield tapped. Create that " +
        "many 4/2 green Plant Warrior creature tokens with reach.\n" +
        "Flashback {6}{G}{G} (You may cast this card from your graveyard for its flashback cost. Then " +
        "exile it.)"

    spell {
        targets(TargetFilter(GameObjectFilter.Land.ownedByYou(), zone = Zone.GRAVEYARD), count = 3, optional = true)
        effect = Effects.Pipeline {
            val lands = moveTracked(
                gather(CardSource.ChosenTargets),
                CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped)
            )
            run(Effects.CreateToken(
                power = 4, toughness = 2, count = lands.count,
                creatureTypes = setOf("Plant", "Warrior"),
                colors = setOf(Color.GREEN),
                keywords = setOf(Keyword.REACH),
                imageUri = "https://cards.scryfall.io/normal/front/e/8/e8d52626-dc94-4897-9c4a-3e1988fb5e11.jpg?1783911675"
            ))
        }
    }

    keywordAbility(KeywordAbility.flashback("{6}{G}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Olivier Bernard"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cccb3db6-6ab2-4ce9-beaa-99b352116676.jpg?1783911961"
        ruling("2024-04-12", "The number of Plant Warrior tokens created is equal to the number of land cards returned from your graveyard to the battlefield by Vengeful Regrowth. For example, if you cast Vengeful Regrowth targeting three Forest cards in your graveyard but two of those Forest cards are exiled in response, you’ll return the remaining Forest card and create one Plant Warrior token.")
    }
}
