package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BrudicladTelchorEngineer = card("Brudiclad, Telchor Engineer") {
    manaCost = "{4}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Artifact Creature — Phyrexian Artificer"
    power = 4
    toughness = 4
    oracleText = "Creature tokens you control have haste.\n" +
        "At the beginning of combat on your turn, create a 2/1 blue Phyrexian Myr artifact creature token. " +
        "Then you may choose a token you control. If you do, each other token you control becomes a copy " +
        "of that token."

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.token().youControl()))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.CreateToken(
            power = 2, toughness = 1,
            colors = setOf(Color.BLUE),
            creatureTypes = setOf("Phyrexian", "Myr"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/6/5/656af066-f9b3-4c23-b6c4-3ff55776858f.jpg?1783934356",
        ) then Effects.Pipeline {
            val tokens = GroupFilter(GameObjectFilter.Permanent.token().youControl())
            val chosen = chooseUpTo(
                1, gather(tokens), useTargetingUI = true,
                prompt = "You may choose a token for your other tokens to copy",
            )
            ifNotEmpty(chosen) {
                run(Effects.EachPermanentBecomesCopyOfTarget(chosen.asTarget, filter = tokens, excludeTarget = true))
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "39"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8f6fd4d-7761-482c-a641-97eab1553e6a.jpg?1783934329"
        ruling("2018-07-13", "The effect of Brudiclad's triggered ability lasts indefinitely. It continues to apply after Brudiclad leaves the game.")
        ruling("2018-07-13", "The last effect of Brudiclad's triggered ability affects all tokens you control other than the chosen token, including the token that was just created if that isn't the chosen token.")
        ruling("2018-07-13", "If the chosen token is copying something else (for example, if the chosen token was previously affected by Brudiclad's triggered ability), then your tokens become copies of whatever the chosen token copied.")
        ruling("2018-07-13", "Brudiclad copies only the values defined as the original token was created (unless that token is copying something else; see below). It doesn't copy whether that token is tapped or untapped, whether it has any counters on it or any Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
        ruling("2018-07-13", "All other tokens you control become a copy of the chosen token, even those that aren't of the same type. For example, if you control a Treasure artifact token and choose the Myr token Brudiclad just created, your Treasure will become a copy of the Myr.")
        ruling("2023-04-14", "Once a creature token that came under your control this turn has legally attacked, causing it to lose haste by removing Brudiclad from the battlefield won't cause that token to stop attacking.")
    }
}
