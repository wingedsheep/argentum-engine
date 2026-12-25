package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.dsl.Targets

val GreatIntelligencesPlan = card("Great Intelligence's Plan") {
    manaCost = "{4}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Draw three cards. Then target opponent faces a villainous choice — They discard three cards, or " +
        "you may cast a spell from your hand without paying its mana cost."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.DrawCards(3) then Effects.VillainousChoice(listOf(
            EffectChoice("Discard three cards", Effects.Discard(3, t)),
            EffectChoice("Allow a free spell", Effects.Pipeline { castOneForFree(gather(Zone.HAND)) })
        ), player = t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Piotr Dura"
        flavorText = "\"The great swarm is approaching. As humanity celebrates, so shall it end.\"\n—The Great Intelligence"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a798feb4-561b-4bb9-bdc9-771325faec57.jpg?1783914633"
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
    }
}
