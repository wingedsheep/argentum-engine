package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SoulSnare = card("Soul Snare") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{W}, Sacrifice this enchantment: Exile target creature that's attacking you or a planeswalker you " +
        "control."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.SacrificeSelf)
        val attacker = target(TargetFilter(GameObjectFilter.Creature.attackingYouOrYourPlaneswalkers()))
        effect = Effects.Exile(attacker)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "32"
        artist = "Carl Critchlow"
        flavorText = "\"Body and spirit are sworn enemies. They will take any excuse to be rid of each other.\"\n—Tariel, Reckoner of Souls"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afc5e47f-cf61-440b-a9c5-35330e50e932.jpg?1783941246"
        ruling("2021-06-18", "Sacrificing Soul Snare is part of the cost to activate the ability. Once you activate the ability, no player can do anything to Soul Snare to stop you from activating it.")
        ruling("2021-06-18", "If Soul Snare's ability targets a creature that's attacking a planeswalker you control, but that planeswalker is no longer on the battlefield as the ability tries to resolve, the attacking creature will be an illegal target and Soul Snare's ability won't exile that creature.")
    }
}
