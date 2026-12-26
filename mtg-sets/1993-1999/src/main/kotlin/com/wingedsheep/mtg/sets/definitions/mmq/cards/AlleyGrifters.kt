package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AlleyGrifters = card("Alley Grifters") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Mercenary"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature becomes blocked, defending player discards a card."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "Paolo Parente"
        flavorText = "One distracts the victim, the other extracts the valuables."
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfb648e3-f5ad-4b33-afa3-d4cda0d369a1.jpg?1783945957"
        ruling("2004-10-04", "It triggers only once even if blocked by more than one creature.")
    }
}
