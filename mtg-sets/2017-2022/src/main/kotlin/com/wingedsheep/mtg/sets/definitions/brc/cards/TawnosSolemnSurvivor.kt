package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TawnosSolemnSurvivor = card("Tawnos, Solemn Survivor") {
    manaCost = "{1}{U}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Artificer"
    power = 1
    toughness = 3
    oracleText = "{2}, {T}: Create a token that's a copy of up to one target artifact token you control. Mill two " +
        "cards.\n" +
        "{1}{W}{U}{B}, {T}, Sacrifice two artifact tokens, Exile an artifact or creature card from your " +
        "graveyard: Create a token that's a copy of the exiled card, except it's an artifact in addition " +
        "to its other types. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Artifact.token().youControl()), optional = true)
        effect = Effects.CreateTokenCopyOfTarget(t) then Patterns.Library.mill(2)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{W}{U}{B}"), Costs.Tap,
            Costs.SacrificeMultiple(2, GameObjectFilter.Artifact.token()),
            Costs.ExileFromGraveyard(1, GameObjectFilter.Artifact or GameObjectFilter.Creature)
        )
        timing = TimingRule.SorcerySpeed
        effect = Effects.Pipeline {
            val card = gather(CardSource.ExiledAsCost)
            run(Effects.CreateTokenCopyOfTarget(card.asTarget, addCardTypes = setOf("ARTIFACT")))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdf67de0-f468-4f04-99ab-a442347bb16b.jpg?1783919724"
        ruling("2022-10-14", "The token you create with the first ability copies the original characteristics of the token it’s copying as stated by the effect that created that token. The newly created token doesn’t copy whether the original token is tapped or untapped, whether it has any counters on it, whether it has any Auras and/or Equipment attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on.")
        ruling("2022-10-14", "If the original token is copying something else, the token you create will use the copiable values of the original token. In most cases, it will be a copy of whatever the original token is copying.")
        ruling("2022-10-14", "Any enters-the-battlefield abilities of the token you create will trigger when it enters the battlefield. Any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities of the copied token or card will also work.")
        ruling("2022-10-14", "For both abilities, if a token is created copying a token or card with {X} in its mana cost, X is 0.")
    }
}
