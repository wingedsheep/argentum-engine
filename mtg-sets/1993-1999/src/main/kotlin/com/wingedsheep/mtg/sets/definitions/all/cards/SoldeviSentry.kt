package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoldeviSentry = card("Soldevi Sentry") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Soldier"
    power = 1
    toughness = 1
    oracleText = "{1}: Choose target opponent. Regenerate this creature. When it regenerates this way, that player " +
        "may draw a card."

    activatedAbility {
        cost = Costs.Mana("{1}")
        target(Targets.Opponent)
        val player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.Regenerate(
            EffectTarget.Self,
            whenRegenerated = Effects.May(
                Effects.DrawCards(1, player), decisionMaker = player, prompt = "Draw a card?"
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132a"
        artist = "Alan Rabinowitz"
        flavorText = "\"A dreadful invention. What ease is there under the watchful eye of cold steel?\"\n—Sorine Relicbane, Soldevi Heretic"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85976b5c-4eed-4cf9-b2b0-a8421a97ab2a.jpg?1783947159"
    }
}
