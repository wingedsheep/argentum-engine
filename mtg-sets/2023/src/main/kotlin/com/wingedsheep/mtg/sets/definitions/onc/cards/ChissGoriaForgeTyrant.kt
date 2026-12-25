package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience

val ChissGoriaForgeTyrant = card("Chiss-Goria, Forge Tyrant") {
    manaCost = "{6}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Dragon"
    power = 5
    toughness = 4
    oracleText = "Affinity for artifacts (This spell costs {1} less to cast for each artifact you control.)\n" +
        "Flying, haste\n" +
        "Whenever Chiss-Goria attacks, exile the top five cards of your library. You may cast an artifact " +
        "spell from among them this turn. If you do, it has affinity for artifacts."

    keywordAbility(KeywordAbility.Affinity(CardType.ARTIFACT))

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(5), lookAudience = LookAudience.None)
            exile(cards)
            run(Effects.GrantMayPlayFromExile(
                from = cards,
                castSpellTypes = setOf(CardType.ARTIFACT),
                nonLandOnly = true,
                maxPlays = 1,
                affinityFor = CardType.ARTIFACT
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "25"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/923eb713-c955-4e12-8a8f-df3b4b361487.jpg?1783918155"
    }
}
