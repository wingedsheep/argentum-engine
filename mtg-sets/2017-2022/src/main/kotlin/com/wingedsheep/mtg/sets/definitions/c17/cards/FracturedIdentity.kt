package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val FracturedIdentity = card("Fractured Identity") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Sorcery"
    oracleText = "Exile target nonland permanent. Each player other than its controller creates a token that's a " +
        "copy of it."

    spell {
        val t = target(TargetFilter.NonlandPermanent)
        effect = Effects.Pipeline {
            val recipients = filter(Player.Each, Conditions.Not(Conditions.PlayerIs(Player.You, Player.ControllerOf("that permanent", t))))
            run(Effects.Exile(t))
            run(Effects.ForEachPlayer(
                recipients.asPlayers,
                Effects.CreateTokenCopyOfTarget(t),
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Yongjae Choi"
        flavorText = "Self-reflection is not without its perils."
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2f73f5d-1aad-48c2-9e74-5f7bdd87900f.jpg?1783935938"
        ruling("2017-08-25", "If the exiled permanent was a commander, the tokens won't be commanders.")
        ruling("2017-08-25", "If the copied permanent was copying something else, the tokens enter the battlefield as whatever that permanent was copying.")
        ruling("2017-08-25", "The tokens copy exactly what was printed on the permanent and nothing else (unless that permanent was copying something else or was a token; see below). They don't copy whether that permanent was tapped or untapped, whether it had any counters on it or Auras and/or Equipment attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on.")
        ruling("2017-08-25", "Any enters-the-battlefield abilities of the copied permanent will trigger when the tokens enter the battlefield. Any \"As [this permanent] enters the battlefield\" or \"[This permanent] enters the battlefield with\" abilities of the copied permanent will also work.")
        ruling("2017-08-25", "If the copied permanent is a token, the tokens created by Fractured Identity copy the original characteristics of that token as stated by the effect that put it onto the battlefield.")
        ruling("2017-08-25", "If the copied permanent had {X} in its mana cost, X is 0.")
    }
}
