package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FeldonOfTheThirdPath = card("Feldon of the Third Path") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Artificer"
    power = 2
    toughness = 3
    oracleText = "{2}{R}, {T}: Create a token that's a copy of target creature card in your graveyard, except it's " +
        "an artifact in addition to its other types. It gains haste. Sacrifice it at the beginning of the " +
        "next end step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap)
        val creature = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.CreateTokenCopyOfTarget(
            target = creature,
            addCardTypes = setOf("ARTIFACT"),
            sacrificeAtStep = Step.END,
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens,
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent),
        )
        description = "{2}{R}, {T}: Create a token that's a copy of target creature card in your graveyard, " +
            "except it's an artifact in addition to its other types. It gains haste. Sacrifice it at the " +
            "beginning of the next end step."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "35"
        artist = "Chase Stone"
        flavorText = "\"She will come back to me.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c174e92-bc2a-42ba-9ce7-8c9fdf0a27f0.jpg?1783938867"
        ruling("2021-03-19", "If Feldon's ability creates multiple tokens due to a replacement effect (such as the one Doubling Season creates), each of those tokens will gain haste and you'll sacrifice each of them.")
        ruling("2021-03-19", "The token copies exactly what was printed on the original creature card (except that the copy is also an artifact) and nothing else.")
        ruling("2021-03-19", "If the copied creature card has {X} in its mana cost, X is 0.")
        ruling("2021-03-19", "If another creature becomes a copy of, or enters the battlefield as a copy of the token, that creature will copy the creature card the token is copying, except it will also be an artifact. This is true even if the creature card that was copied by Feldon of the Third Path is no longer in the graveyard at that time. However, the new copy won't gain haste and you won't sacrifice it at the beginning of the next end step.")
        ruling("2021-03-19", "Any enters-the-battlefield abilities of the copied creature card will trigger when the token enters the battlefield. Any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities of the copied creature card will also work.")
    }
}
