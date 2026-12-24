package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SouvenirSnatcher = card("Souvenir Snatcher") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 4
    toughness = 4
    oracleText = "Mutate {5}{U} (If you cast this spell for its mutate cost, put it over or under target non-Human " +
        "creature you own. They mutate into the creature on top plus all abilities from under it.)\n" +
        "Flying\n" +
        "Whenever this creature mutates, gain control of target noncreature artifact."

    keywordAbility(KeywordAbility.mutate("{5}{U}"))

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.mutates()
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.GainControl(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7845c68-ab08-4fb3-a1af-167ba6c8b82a.jpg?1783931219"
        ruling("2020-04-17", "Once Souvenir Snatcher has snatched a noncreature artifact, you’ll continue to control that artifact if it becomes an artifact creature.")
        ruling("2020-04-17", "The control-change effect of Souvenir Snatcher lasts indefinitely. It doesn’t wear off during the cleanup step, and it doesn’t expire if Souvenir Snatcher leaves the battlefield. In a multiplayer game, it does expire if you leave the game. If the artifact’s owner leaves the game, that artifact leaves with them.")
    }
}
