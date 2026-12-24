package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FlashPhotography = card("Flash Photography") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "You may cast this spell as though it had flash if it targets a permanent you control.\n" +
        "Create a token that's a copy of target permanent.\n" +
        "Flashback {4}{U}{U}"

    conditionalFlash = Conditions.TargetMatchesFilter(GameObjectFilter.Permanent.youControl())

    spell {
        val t = target(TargetFilter.Permanent)
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    keywordAbility(KeywordAbility.flashback("{4}{U}{U}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "463"
        artist = "Winona Nelson"
        flavorText = "\"Gimme a pose I'll never forget!\""
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bca2cd2-4d4a-44e4-87c3-732692b77921.jpg?1783904649"
        ruling("2025-10-02", "The token copies exactly what was printed on the original permanent (unless that permanent is copying something else or is a token; see below). It doesn't copy whether that permanent is tapped or untapped, whether it has any counters on it or any Auras or Equipment attached to it, or any non-copy effects that have changed its types, color, power and toughness, and so on.")
        ruling("2025-10-02", "If the copied permanent is copying something else, then the token enters as whatever that permanent copied.")
        ruling("2025-10-02", "If the permanent copied by the token had any \"when [this permanent] enters\" abilities, the token also has those abilities, and they'll trigger when it's created. Similarly, any \"as [this permanent] enters\" or \"[this permanent] enters with\" abilities that the token has copied will also work.")
        ruling("2025-10-02", "If the copied permanent has {X} in its mana cost, X is 0.")
        ruling("2025-10-02", "If the copied permanent is a token, the new token that's created copies the original characteristics of that token as stated by the effect that created the token.")
    }
}
