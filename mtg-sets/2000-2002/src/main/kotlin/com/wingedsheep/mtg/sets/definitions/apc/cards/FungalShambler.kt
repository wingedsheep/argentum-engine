package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FungalShambler = card("Fungal Shambler") {
    manaCost = "{4}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Creature — Fungus Beast"
    power = 6
    toughness = 4
    oracleText = "Trample\n" +
        "Whenever this creature deals damage to an opponent, you draw a card and that opponent discards a " +
        "card."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(to = Recipient.Opponent)
        effect = Effects.DrawCards(1) then Effects.Discard(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b65f96b-019b-40a9-9b4d-acd4abf4a0f9.jpg?1783945334"
    }
}
