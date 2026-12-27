package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender

val GeminiEngine = card("Gemini Engine") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 3
    toughness = 4
    oracleText = "Whenever this creature attacks, create a colorless Construct artifact creature token named Twin " +
        "that's attacking. Its power is equal to this creature's power and its toughness is equal to this " +
        "creature's toughness. Sacrifice the token at end of combat."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateToken(
            power = 0, toughness = 0,
            dynamicPower = DynamicAmounts.sourcePower(),
            dynamicToughness = DynamicAmounts.sourceToughness(),
            creatureTypes = setOf("Construct"), name = "Twin", artifactToken = true,
            attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            sacrificeAtStep = Step.END_COMBAT
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Nottsuo"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e03e05b-011b-4695-950b-98dd7643b8a0.jpg?1783944425"
        ruling("2004-12-01", "The Twin token enters as an untapped attacking creature. It's not subject to any costs to attack or restrictions on attacking.")
        ruling("2004-12-01", "The Twin token won't trigger any abilities that trigger \"when [a creature] attacks.\"")
        ruling("2004-12-01", "The token's power and toughness are set equal to Gemini Engine's power and toughness. If there's a Glorious Anthem on the battlefield (which gives your creatures +1/+1), Gemini Engine is 4/5. The Twin token starts as a 4/5, and then the Anthem gives it +1/+1, making the Twin a 5/6 creature.")
        ruling("2004-12-01", "Once the token has been created, its power and toughness aren't dependent on Gemini Engine's power and toughness, and they won't change if Gemini Engine's power and toughness change.")
    }
}
