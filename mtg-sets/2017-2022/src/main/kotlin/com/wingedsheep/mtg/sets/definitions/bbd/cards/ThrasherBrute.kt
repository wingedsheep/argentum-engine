package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ThrasherBrute = card("Thrasher Brute") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Orc Warrior"
    power = 4
    toughness = 3
    oracleText = "Whenever this creature or another Warrior your team controls enters, target opponent loses 1 life and you gain 1 life."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another(GameObjectFilter.Permanent.withSubtype(Subtype.WARRIOR).yourTeamControls()).enters())
        val opponent = target(Targets.Opponent)
        effect = Effects.LoseLife(1, opponent) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Gabor Szikszai"
        flavorText = "Some competitors fight for glory or money. Some just like hitting people."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c2a6f9c-49c4-433c-9269-fb075f2e0902.jpg?1783934858"
    }
}
