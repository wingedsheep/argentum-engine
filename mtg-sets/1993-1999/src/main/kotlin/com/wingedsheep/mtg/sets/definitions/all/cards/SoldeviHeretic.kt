package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SoldeviHeretic = card("Soldevi Heretic") {
    manaCost = "{2}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "{W}, {T}: Prevent the next 2 damage that would be dealt to target creature this turn. Target " +
        "opponent may draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        val opponent = target(Targets.Opponent)
        effect = Effects.PreventNextDamage(2, creature) then Effects.May(
            effect = Effects.DrawCards(1, opponent),
            decisionMaker = opponent,
            descriptionOverride = "Draw a card?",
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33a"
        artist = "Mike Kimble"
        flavorText = "\"In the arms of tragedy, there is little comfort in being right.\"\n—Sorine Relicbane, Soldevi Heretic"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d46accc8-b926-4443-bc12-dfd5870b2d2e.jpg?1783947194"
    }
}
