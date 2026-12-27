package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ConjurersBan = card("Conjurer's Ban") {
    manaCost = "{W}{B}"
    colorIdentity = "WB"
    typeLine = "Sorcery"
    oracleText = "Choose a card name. Until your next turn, spells with the chosen name can't be cast and lands with the chosen name can't be played.\n" +
        "Draw a card."

    spell {
        effect = Effects.Pipeline {
            val name = chooseCardName(prompt = "Choose a card name")
            run(Effects.CantPlayCards(
                target = EffectTarget.PlayerRef(Player.Each),
                duration = Duration.UntilYourNextTurn,
                filter = GameObjectFilter.Any.namedFromVariable(name)
            ))
            run(Effects.DrawCards(1))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Pete Venters"
        flavorText = "Orzhov faithful file past to have their minds purged of \"impure\" desires. There, the guiltwardens eliminate any thoughts of hope or self-sufficiency."
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39849576-b58f-45f0-ad33-a9bf2135d9b7.jpg"
        ruling("2006-02-01", "You may name a land card to prevent it from being played.")
        ruling("2006-02-01", "Conjurer's Ban only affects cards. A copy of a card (for example, one created by Eye of the Storm isn't a card, so it can be played.")
        ruling("2006-02-01", "Players may cast spells while Conjurer's Ban is on the stack. Only after all players pass priority does Conjurer's Ban resolve, and that's when you name a card. Once you name a card, that card can't be played in response.")
        ruling("2008-08-01", "This can't be used as a counterspell. It will have no effect on spells which were on the stack when it was cast, nor on those cast in response to it.")
    }
}
