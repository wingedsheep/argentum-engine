package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MarchOfProgress = card("March of Progress") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose target artifact creature you control. For each creature chosen this way, create a token " +
        "that's a copy of it.\n" +
        "Overload {6}{U} (You may cast this spell for its overload cost. If you do, change its text by " +
        "replacing all instances of \"target\" with \"each.\")"

    keywordAbility(KeywordAbility.overload("{6}{U}"))

    spell {
        val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature.youControl()))
        effect = Effects.CreateTokenCopyOfTarget(creature)
        overloadEffect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.ArtifactCreature.youControl()), Effects.CreateTokenCopyOfTarget(EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Ben Wootten"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac2da0e8-cdc5-4ffc-8a5e-893c34b7dd45.jpg?1783919722"
        ruling("2022-10-14", "Overload doesn’t change when you can cast the spell.")
        ruling("2022-10-14", "If you don’t pay the overload cost of a spell, that spell will have a single target. If you pay the overload cost, the spell won’t have any targets.")
        ruling("2022-10-14", "Each token copies exactly what was printed on the original artifact creature and nothing more (unless that creature is copying something else or is a token; see below. It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2022-10-14", "If you are instructed to cast a spell with overload “without paying its mana cost,” you can’t choose to pay its overload cost instead.")
        ruling("2022-10-14", "If the copied artifact creature has {X} in its mana cost, X is 0.")
        ruling("2022-10-14", "Casting a spell with overload doesn’t change that spell’s mana cost. You just pay the overload cost instead.")
        ruling("2022-10-14", "Because a spell with overload doesn’t target when its overload cost is paid, it may affect permanents with hexproof or with protection from the appropriate color.")
        ruling("2022-10-14", "If the chosen artifact creature is itself a token, the token March of Progress creates copies the original characteristics of that token as stated by the effect that created that token.")
        ruling("2022-10-14", "Any enters-the-battlefield abilities of the copied artifact creature will trigger when the token enters the battlefield. Any “as [this creature] enters the battlefield” or “[this creature] enters the battlefield with” abilities of the chosen creature will also work.")
        ruling("2022-10-14", "If the chosen artifact creature is copying something else, then the token enters the battlefield as whatever the chosen creature is copying.")
        ruling("2022-10-14", "Effects that cause you to pay more or less for a spell will cause you to pay that much more or less while casting it for its overload cost, too.")
    }
}
