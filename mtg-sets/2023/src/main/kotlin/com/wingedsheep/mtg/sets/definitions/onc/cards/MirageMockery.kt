package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MirageMockery = card("Mirage Mockery") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Create a token that's a copy of target artifact creature you control.\n" +
        "• Create a token that's a copy of target nonartifact creature you control.\n" +
        "Entwine {2}{U} (Choose both if you pay the entwine cost.)"

    entwine("{2}{U}")

    spell {
        entwineModal {
            mode("Create a token that's a copy of target artifact creature you control.") {
                val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature.youControl()))
                effect = Effects.CreateTokenCopyOfTarget(creature)
            }
            mode("Create a token that's a copy of target nonartifact creature you control.") {
                val creature = target(TargetFilter.CreatureYouControl.nonartifact())
                effect = Effects.CreateTokenCopyOfTarget(creature)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Anna Pavleeva"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67cead78-26fa-4cae-ba0e-925e28c26d53.jpg?1783918156"
        ruling("2023-02-04", "If you cast the spell by paying its entwine cost, the tokens don't enter the battlefield at the same time. The token that's a copy of the artifact creature enters the battlefield first, followed by the token that's a copy of the nonartifact creature. Then any abilities that triggered due to either of them entering the battlefield are put on the stack.")
        ruling("2023-02-04", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2023-02-04", "If the copied creature is copying something else, then the token enters the battlefield as whatever that creature copied.")
        ruling("2023-02-04", "The token copies exactly what was printed on the original creature and nothing else (unless that permanent is copying something else or it is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, and so on.")
        ruling("2023-02-04", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the chosen creature will also work.")
        ruling("2023-02-04", "If the copied creature is a token, the new token that's created copies the original characteristics of that token as stated by the effect that created that token.")
    }
}
