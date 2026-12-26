package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val AvengerEnDal = card("Avenger en-Dal") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{2}{W}, {T}, Discard a card: Exile target attacking creature. Its controller gains life equal to " +
        "its toughness."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}"), Costs.Tap, Costs.Discard())
        val t = target(TargetFilter.AttackingCreature)
        effect = Effects.Pipeline {
            val toughness = storeNumber(DynamicAmounts.toughnessOf(t))
            val controller = storePlayer(Player.ControllerOf("that creature", t))
            run(Effects.Exile(t))
            forEachPlayer(controller.asPlayers) {
                run(Effects.GainLife(toughness.amount))
            }
        }
        description = "{2}{W}, {T}, Discard a card: Exile target attacking creature. Its controller gains life " +
            "equal to its toughness."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fcf6f711-c0bc-4e12-b9d0-41581924e13c.jpg?1783945844"
    }
}
