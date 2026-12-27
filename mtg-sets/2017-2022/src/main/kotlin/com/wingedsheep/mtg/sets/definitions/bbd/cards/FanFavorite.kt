package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FanFavorite = card("Fan Favorite") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 2
    oracleText = "Assist (Another player can pay up to {3} of this spell's cost.)\n" +
        "{2}: This creature gets +1/+1 until end of turn. Any player may activate this ability."

    keywords(Keyword.ASSIST)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Suzanne Helmigh"
        flavorText = "\"Pathetic! I've heard more noise in a monastery. Let me hear you, Valor's Reach!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/6/062fe308-f892-446d-8f85-f6e77bb00977.jpg?1783934862"
        ruling("2018-06-08", "Only the generic mana portion of a spell's cost can be paid with assist. Any colored mana costs must be paid by the spell's controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell's reminder text.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana \"as though it were mana of any color\" or \"of any type,\" that player must still pay for the colored mana in that spell's total cost. That cost doesn't become generic.")
    }
}
