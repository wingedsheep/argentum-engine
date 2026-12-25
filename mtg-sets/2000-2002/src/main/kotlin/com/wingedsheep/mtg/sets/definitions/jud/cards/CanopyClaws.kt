package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CanopyClaws = card("Canopy Claws") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature loses flying until end of turn.\n" +
        "Flashback {G} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.RemoveKeyword(Keyword.FLYING, creature)
    }

    keywordAbility(KeywordAbility.flashback("{G}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "108"
        artist = "Matthew Mitchell"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4530da2-fd04-40d9-ad69-5c2847921509.jpg"
    }
}
