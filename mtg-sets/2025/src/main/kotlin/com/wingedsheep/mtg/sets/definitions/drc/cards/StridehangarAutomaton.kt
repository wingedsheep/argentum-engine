package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CreateAdditionalToken
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val StridehangarAutomaton = card("Stridehangar Automaton") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 4
    oracleText = "Thopters you control get +1/+1.\n" +
        "If one or more artifact tokens would be created under your control, those tokens plus an " +
        "additional 1/1 colorless Thopter artifact creature token with flying are created instead."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Thopter")))
    }

    replacementEffect(
        CreateAdditionalToken(
            additionalTokenType = "Thopter",
            inheritTapped = true,
            appliesTo = EventPattern.TokenCreationEvent(
                controller = Player.You,
                tokenFilter = GameObjectFilter.Artifact,
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Aaron J. Riley"
        flavorText = "\"Avishkar greets the Multiverse with an open hand, but do not assume we are defenseless.\"\n—Pia Nalaar"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c398d11-a2fc-43e2-96e9-7f3383e1a43c.jpg?1783907749"
        ruling("2025-02-07", "If an effect changes under whose control a token would be created, that effect applies before this creature’s effect applies. If an effect changes under whose control a token would enter the battlefield, that effect applies after this creature’s effect is able to be applied.")
        ruling("2025-02-07", "The additional Thopter token won’t have any abilities the other tokens were created with. Anything else specified in the effect creating the token (such as tapped, attacking, or “Exile that token at end of combat”) applies to both the original tokens and the Thopter. Similarly, if the effect that creates the token has an additional effect that gives the token an ability, such as “That token gains haste,” that effect will also apply to the Thopter.")
        ruling("2025-02-07", "If you copy a permanent spell, that copy becomes a token on the battlefield, but that’s not the same as creating a token. You won’t get an additional Thopter token that way.")
        ruling("2025-02-07", "If another effect modifies which or how many tokens you create, you choose the order to apply those effects. For example, if you control this creature and Anointed Procession (“If an effect would create one or more tokens under your control, it creates twice that many of those tokens instead.”), each time you create tokens, you can choose to apply Anointed Procession’s effect to double those tokens first, then apply this creature’s effect to create an additional Thopter token. Or you can choose to apply this creature’s effect first followed by Anointed Procession’s effect, allowing you to create double the original tokens plus two additional Thopter tokens.")
        ruling("2025-02-07", "You don’t need to control the spell or ability that creates the tokens, but the tokens do need to be created under your control.")
    }
}
