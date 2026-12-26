package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ofChosenCardTypeFromVariable
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.OptionType

val BloodOath = card("Blood Oath") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose a card type. Target opponent reveals their hand. Blood Oath deals 3 damage to that player " +
        "for each card of the chosen type revealed this way. (Artifact, battle, creature, enchantment, " +
        "instant, kindred, land, planeswalker, and sorcery are card types.)"

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.CARD_TYPE)
            val hand = gather(CardSource.FromZone(Zone.HAND, t.asPlayer), revealed = true)
            val matches = filter(hand, GameObjectFilter.Any.ofChosenCardTypeFromVariable(type))
            run(Effects.DealDamage(matches.count * 3, t))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "177"
        artist = "Mike Ploog"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1556a12-ff45-4a12-988a-63615b3799a9.jpg?1783945941"
    }
}
